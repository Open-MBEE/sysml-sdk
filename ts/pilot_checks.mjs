// JavaScript reading through the SysML v2 Pilot Implementation, in a Java process. Skips itself
// when no Pilot is at hand (SYSML_PILOT_HOME unset and none in the user's cache) or no Pilot engine
// (SYSML_PILOT_SERVER unset and none in the package), so the other checks run everywhere without
// downloading the Pilot; with SYSML_REQUIRE_PILOT=1 nothing is a reason to skip.
import { existsSync, readdirSync } from "node:fs";
import { homedir, tmpdir } from "node:os";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { BackendError, Gone, Model, Pending, PilotBackend, Refused, UnresolvedReference, is, removeReferringMember } from "./index.mjs";

function check(cond, what) { if (!cond) throw new Error(`FAILED: ${what}`); }

function cacheRoot() {
  if (process.env.SYSML_CACHE_DIR) return process.env.SYSML_CACHE_DIR;
  if (process.platform === "win32") return join(process.env.LOCALAPPDATA || join(homedir(), "AppData", "Local"), "sysml", "Cache");
  if (process.platform === "darwin") return join(homedir(), "Library", "Caches", "sysml");
  return join(process.env.XDG_CACHE_HOME || join(homedir(), ".cache"), "sysml");
}

function whyNot() {
  if (process.env.SYSML_REQUIRE_PILOT === "1") return null;
  const carried = join(dirname(fileURLToPath(import.meta.url)), "pilot", "sysml-pilot-server.jar");
  if (!process.env.SYSML_PILOT_SERVER && !existsSync(carried)) return "no Pilot engine (set SYSML_PILOT_SERVER)";
  if (process.env.SYSML_PILOT_HOME) return null;
  const cache = cacheRoot();
  if (existsSync(cache) && readdirSync(cache).some((d) => d.startsWith("pilot-") && existsSync(join(cache, d, ".complete"))))
    return null;
  return "no Pilot at hand (set SYSML_PILOT_HOME, or SYSML_REQUIRE_PILOT=1 to download it)";
}

const why = whyNot();
if (why) {
  console.log(`Pilot checks skipped: ${why}`);
  process.exit(0);
}

const sources = {
  "demo.sysml": "package Demo { part def Wheel; part def Car { part wheels : Wheel[4]; attribute mass; } part def Sports :> Car { part spoiler; } part def Link { part a; part b; connect a to b; } }",
  "größe.sysml": "package Sizes { doc /* Größe und Wärme */ requirement def Light { doc /* Keep it light. */ } part def Last; }",
  "bad.sysml": "package Bad { part p : Missing; }",
};
const be = await PilotBackend.open({ sources, heap: "2g" });
try {
  const m = new Model(be);
  console.log(`checking with the Pilot ${be.pilotVersion}`);
  check(be.stats.pilot === be.pilotVersion, "stats name the Pilot's version");

  const car = m.resolve("Demo::Car");
  check(is(car, "PartDefinition") && car.qualifiedName === "Demo::Car", "qualifiedName");
  check(is(car.owner, "Package"), "owner is the package");
  const feats = car.ownedFeature;
  check(feats.length === 2 && feats[0].declaredName === "wheels" && is(feats[0], "PartUsage"), "ownedFeature");
  check(feats[0].type.length === 1 && feats[0].type[0].declaredName === "Wheel", "type");
  check(feats[0].isComposite === true, "isComposite");
  const sports = m.resolve("Demo::Sports");
  check(sports.inheritedFeature.some((f) => f.declaredName === "wheels"), "inheritedFeature includes Car's wheels");
  check(car === m.resolve("Demo::Car"), "wrappers are cached by handle");
  check(car.$id.length === 36, "elementId is a UUID");
  check(m.resolve("Demo::Nothing") === null, "an unknown name resolves to null");
  check(m.resolve("ScalarValues::Real") !== null, "library names resolve");

  check(car.effectiveName() === "Car", "effectiveName");
  check(sports.specializes(car) === true, "specializes");
  check(sports.isCompatibleWith(car) === true, "isCompatibleWith");
  check(sports.inheritedMemberships([], [], false).some((ms) => ms.memberName === "wheels"), "inheritedMemberships");
  const connection = m.resolve("Demo::Link").ownedFeature.find((f) => is(f, "ConnectionUsage"));
  const end = connection.connectorEnd[0];
  check(end.declaredName == null && end.effectiveName() === "source",
    `an unnamed connection end is named by the end it redefines: ${end.effectiveName()}`);

  check(m.resolve("Sizes").documentation[0].body.includes("Größe und Wärme"), "text beyond ASCII comes back intact");
  const light = m.resolve("Sizes::Light");
  check(light.text.length === 1 && light.text[0].startsWith("Keep it light."), "a requirement's text is a list of strings");
  check(m.roots().flatMap((r) => r.ownedMember).some((x) => x.name === "Sizes"), "roots");

  const p = m.resolve("Bad::p");
  let unresolved = false;
  try { p.ownedTyping[0].type; } catch (e) { unresolved = e instanceof UnresolvedReference; }
  check(unresolved, "an unresolved reference throws UnresolvedReference");
  let gone = false;
  try { be.metaclass("999999999"); } catch (e) { gone = e instanceof Gone; }
  check(gone, "an unknown handle is gone");
  check(be.get(p.$handle, "noSuchProperty") === null, "a property the metaclass lacks reads as absent");
  let refused = false;
  try { be.call(p.$handle, "noSuchOperation", []); } catch (e) { refused = e instanceof BackendError && e.message.includes("noSuchOperation"); }
  check(refused, "an operation the Pilot does not have throws BackendError");

  // Edits, made on the Pilot's model itself: no text edits; values, new members and handles as the contract has them.
  const mass = m.resolve("Demo::Car::mass");
  const report = m.edit(() => { car.createValue(mass, 1500); });
  check(report.textEdits.length === 0, "the Pilot writes no text");
  check(mass.ownedRelationship.some((r) => is(r, "FeatureValue") && r.value.value === 1500), "a value given on the Pilot reads back");
  let pendingRead = false, created = null;
  const report2 = m.edit(() => {
    created = car.createMember("PartUsage", { properties: { declaredName: "spare" } });
    try { created.declaredName; } catch (e) { pendingRead = e instanceof Pending; }
  });
  check(pendingRead, "a new member reads as Pending until the commit");
  check(created.declaredName === "spare" && report2.created.includes(created), "after the commit the new member is the element created");
  check(created.owningNamespace === car, "the new member is Car's");
  const edit = m.edit();
  const dropped = car.createMember("PartUsage", { properties: { declaredName: "dropped" } });
  edit.abort();
  let goneAfterAbort = false;
  try { dropped.declaredName; } catch (e) { goneAfterAbort = e instanceof Gone; }
  check(goneAfterAbort, "a member an aborted edit was creating is gone");

  // Removal: refused while something refers to the element; with a cleanup, the member referring to it goes too.
  const wheel = m.resolve("Demo::Wheel"), wheels = m.resolve("Demo::Car::wheels");
  const refusing = m.edit();
  wheel.remove();
  let refusedRemoval = false;
  try { refusing.commit(); } catch (e) { refusedRemoval = e instanceof Refused && e.message.includes("still referred to"); }
  check(refusedRemoval, "a removal of an element still referred to is refused");
  refusing.abort();
  m.edit(() => { wheel.remove({ cleanup: removeReferringMember }); });
  let wheelGone = false, wheelsGone = false;
  try { wheel.declaredName; } catch (e) { wheelGone = e instanceof Gone; }
  try { wheels.declaredName; } catch (e) { wheelsGone = e instanceof Gone; }
  check(wheelGone && wheelsGone, "the removed element and the member referring to it are gone");
} finally {
  be.close();
}
let missing = false;
try {
  (await PilotBackend.open({ sources: { "a.sysml": "package A;" }, pilotHome: tmpdir(), heap: "1g" })).close();
} catch (e) { missing = e instanceof BackendError && e.message.includes("holds no Pilot"); }
check(missing, "a missing Pilot throws BackendError");
console.log("ALL JAVASCRIPT PILOT CHECKS PASSED");
