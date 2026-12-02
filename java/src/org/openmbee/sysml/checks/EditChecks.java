// The edit contract (edit.json) through Java on the SysML Toolkit: every example and every script is run
// as python/tests/test_edit_examples.py and test_edit_scripts.py run them, and the edit API's behaviour in
// Java is checked as python/tests/test_edit_create.py checks it (pending elements, abort, check, the
// scoped form, setters, NoOpenEditException, a refused commit, a factory that takes its element back).
//
// Each example and script starts from its model as written. The commit's text edits, applied to the
// model's text as an editor applies them, must add the lines expected and remove the ones listed (by
// default one for each line added), and change no other line; the commit reports the rules listed and no
// others. Skips when the binding library or the release's standard library is not at hand;
// SYSML_REQUIRE_TOOLKIT=1 makes a skip a failure.
package org.openmbee.sysml.checks;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.openmbee.sysml.Edit;
import org.openmbee.sysml.EditReport;
import org.openmbee.sysml.Element;
import org.openmbee.sysml.Finding;
import org.openmbee.sysml.GoneException;
import org.openmbee.sysml.Json;
import org.openmbee.sysml.Libraries;
import org.openmbee.sysml.Literal;
import org.openmbee.sysml.Model;
import org.openmbee.sysml.NoOpenEditException;
import org.openmbee.sysml.NotAnsweredException;
import org.openmbee.sysml.PendingException;
import org.openmbee.sysml.Quantity;
import org.openmbee.sysml.ReadOnlyException;
import org.openmbee.sysml.RefusedException;
import org.openmbee.sysml.SdkException;
import org.openmbee.sysml.TextEdit;
import org.openmbee.sysml.ToolkitBackend;
import org.openmbee.sysml.classes.AttributeUsage;
import org.openmbee.sysml.classes.ClassMap;
import org.openmbee.sysml.classes.Documentation;
import org.openmbee.sysml.classes.Feature;
import org.openmbee.sysml.classes.FeatureTyping;
import org.openmbee.sysml.classes.FeatureValue;
import org.openmbee.sysml.classes.LiteralInteger;
import org.openmbee.sysml.classes.OwningMembership;
import org.openmbee.sysml.classes.Package;
import org.openmbee.sysml.classes.PartDefinition;
import org.openmbee.sysml.classes.PartUsage;
import org.openmbee.sysml.classes.Redefinition;
import org.openmbee.sysml.classes.Relationship;

public final class EditChecks {
    private EditChecks() { }

    private static Map<String, Object> table;
    private static Path libraryDir;
    private static ToolkitBackend.Library library;
    private static final List<ToolkitBackend> SESSIONS = new ArrayList<>();
    private static final List<String> FAILURES = new ArrayList<>();

    private static final String APPLIED = "applied", REFUSED = "refused, as the contract says",
        NOT_ANSWERED = "not answered, as noted", FAILED = "failed";

    /** A check's body. */
    private interface Body {
        void run() throws Exception;
    }

    /** An example's or a script's run: its outcome. */
    private interface Run {
        String run() throws Exception;
    }

    private record Opened(Model model, String text) { }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        Path root = Checks.findRepoRoot();
        libraryDir = root.getParent().resolve("sysml-toolkit/spec-refs/SysML-v2-Release/sysml.library");
        Path libPath;
        try {
            libPath = ToolkitBackend.Library.defaultPath();
        } catch (SdkException e) {
            skipOrFail("the binding library (" + e.getMessage() + ")");
            return;
        }
        if (!Files.isDirectory(libraryDir)) {
            skipOrFail("the release library at " + libraryDir);
            return;
        }
        library = new ToolkitBackend.Library(libPath);
        table = (Map<String, Object>) Json.parse(Files.readString(root.resolve("edit.json")));

        Map<String, Integer> examples = counts();
        for (Object o : (List<Object>) table.get("examples")) {
            Map<String, Object> ex = (Map<String, Object>) o;
            tally(examples, "example " + label(ex), () -> example(ex));
        }
        System.out.println("edit examples on the SysML Toolkit (Java): " + examples);

        int survivors = 0;
        for (Object o : (List<Object>) table.get("examples")) {
            Map<String, Object> ex = (Map<String, Object>) o;
            if (!ex.containsKey("survive")) continue;
            survivors++;
            behaviour("the survivors of example " + label(ex) + " keep their elements", () -> survivors(ex));
        }
        System.out.println("edit examples' survivors on the SysML Toolkit (Java): " + survivors + " examples checked");

        Map<String, Integer> scripts = counts();
        for (Object o : (List<Object>) table.get("scripts")) {
            Map<String, Object> sc = (Map<String, Object>) o;
            tally(scripts, "script " + sc.get("name"), () -> script(sc));
        }
        System.out.println("edit scripts on the SysML Toolkit (Java): " + scripts);

        int before = FAILURES.size();
        int ran = behaviours();
        int failed = FAILURES.size() - before;
        System.out.println("edit behaviours on the SysML Toolkit (Java): {passed=" + (ran - failed) + ", failed=" + failed + "}");

        if (!FAILURES.isEmpty()) throw new AssertionError("FAILED:\n" + String.join("\n", FAILURES));
        System.out.println("ALL JAVA EDIT CHECKS PASSED");
    }

    private static void skipOrFail(String what) {
        if ("1".equals(System.getenv("SYSML_REQUIRE_TOOLKIT")))
            throw new AssertionError("SYSML_REQUIRE_TOOLKIT=1 but " + what + " is missing");
        System.out.println("edit checks on the SysML Toolkit skipped: " + what + " is missing");
    }

    // -- running and counting ------------------------------------------------------------------------

    private static Map<String, Integer> counts() {
        Map<String, Integer> c = new LinkedHashMap<>();
        for (String k : List.of(APPLIED, REFUSED, NOT_ANSWERED, FAILED)) c.put(k, 0);
        return c;
    }

    private static String describe(Throwable t) {
        return t instanceof AssertionError ? String.valueOf(t.getMessage()) : t.getClass().getSimpleName() + ": " + t.getMessage();
    }

    private static void tally(Map<String, Integer> counts, String what, Run run) {
        String outcome;
        try {
            outcome = run.run();
        } catch (Throwable t) {
            FAILURES.add(what + ": " + describe(t));
            outcome = FAILED;
        } finally {
            closeSessions();
        }
        counts.merge(outcome, 1, Integer::sum);
    }

    private static int behaviourCount;

    private static void behaviour(String what, Body body) {
        behaviourCount++;
        try {
            body.run();
        } catch (Throwable t) {
            FAILURES.add("behaviour: " + what + ": " + describe(t));
        } finally {
            closeSessions();
        }
    }

    private static void closeSessions() {
        for (ToolkitBackend b : SESSIONS) {
            try {
                b.close();
            } catch (RuntimeException ignored) {
                // the next check opens its own session
            }
        }
        SESSIONS.clear();
    }

    private static void check(boolean cond, String what) {
        if (!cond) throw new AssertionError("FAILED: " + what);
    }

    /** The exception {@code body} throws, of {@code type} and with {@code contains} in its message (when
     *  given); anything else is a failure. */
    private static <X extends Throwable> X raises(java.lang.Class<X> type, String contains, Body body) {
        String want = type.getSimpleName() + (contains == null ? "" : " with '" + contains + "'");
        try {
            body.run();
        } catch (Throwable t) {
            if (type.isInstance(t) && (contains == null || String.valueOf(t.getMessage()).contains(contains))) return type.cast(t);
            throw new AssertionError("expected " + want + ", got " + t.getClass().getSimpleName() + ": " + t.getMessage(), t);
        }
        throw new AssertionError("expected " + want + ", nothing was thrown");
    }

    // -- models and text ---------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static Opened open(String name) {
        Map<String, Object> m = (Map<String, Object>) ((Map<String, Object>) table.get("models")).get(name);
        String text = (String) m.get("text");
        String file = m.get("file") instanceof String f ? f : name + ".sysml";
        ToolkitBackend backend = ToolkitBackend.open(library, List.of(), Map.of(file, text), libraryDir.toString());
        SESSIONS.add(backend);
        return new Opened(new Model(backend), text);
    }

    /** The text with the edits applied as an editor applies them: offsets in UTF-8 bytes, the last first. */
    static String apply(String text, List<TextEdit> edits) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        List<TextEdit> sorted = new ArrayList<>(edits);
        sorted.sort(Comparator.comparingLong(TextEdit::start).reversed());
        for (TextEdit e : sorted) {
            byte[] with = e.text().getBytes(StandardCharsets.UTF_8);
            int start = (int) e.start(), end = (int) e.end();
            byte[] out = new byte[start + with.length + data.length - end];
            System.arraycopy(data, 0, out, 0, start);
            System.arraycopy(with, 0, out, start, with.length);
            System.arraycopy(data, end, out, start + with.length, data.length - end);
            data = out;
        }
        return new String(data, StandardCharsets.UTF_8);
    }

    /** The text's lines, without their line breaks; a final line break ends the last line. */
    private static List<String> lines(String text) {
        List<String> out = new ArrayList<>(Arrays.asList(text.split("\\R", -1)));
        if (!out.isEmpty() && out.get(out.size() - 1).isEmpty()) out.remove(out.size() - 1);
        return out;
    }

    /** The lines of {@code a} that {@code b} does not have, each as often as {@code a} has it more often,
     *  trimmed, sorted. */
    private static List<String> minus(List<String> a, List<String> b) {
        Map<String, Integer> count = new HashMap<>();
        for (String l : b) count.merge(l, 1, Integer::sum);
        List<String> out = new ArrayList<>();
        for (String l : a) {
            int n = count.getOrDefault(l, 0);
            if (n > 0) count.put(l, n - 1);
            else out.add(l.strip());
        }
        Collections.sort(out);
        return out;
    }

    @SuppressWarnings("unchecked")
    private static List<String> sorted(Object xs) {
        List<String> out = new ArrayList<>();
        for (Object x : xs instanceof List<?> l ? l : List.of()) out.add((String) x);
        Collections.sort(out);
        return out;
    }

    private static List<String> rules(EditReport report) {
        List<String> out = new ArrayList<>();
        for (Finding f : report.findings()) out.add(f.rule());
        Collections.sort(out);
        return out;
    }

    private static List<String> messages(EditReport report) {
        List<String> out = new ArrayList<>();
        for (Finding f : report.findings()) out.add(f.message());
        return out;
    }

    /** The text lines an example or script documents (`after`, `removed`) against the text the backend wrote:
     *  a mismatch means the documentation is out of date, not that the change is wrong (the reads decide that). */
    private static void documentation(String text, EditReport report, Map<String, Object> expected) {
        if (!expected.containsKey("after")) return;
        List<String> now = lines(apply(text, report.textEdits())), was = lines(text);
        List<String> added = minus(now, was), gone = minus(was, now);
        check(added.equals(sorted(expected.get("after"))), "the documentation is out of date: lines added " + added);
        if (expected.containsKey("removed")) check(gone.equals(sorted(expected.get("removed"))), "the documentation is out of date: lines gone " + gone);
        else check(gone.size() == added.size(), "the documentation is out of date: lines gone " + gone);
    }

    // -- reading the tables ------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object v) {
        return v instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }

    private static String label(Map<String, Object> ex) {
        return ex.get("change") + " " + ex.get("at") + " " + map(ex.get("args"));
    }

    /** A value as the tables write it: a one-key map (integer, real, boolean, string, null, reference,
     *  quantity). */
    private static Object value(Model model, Map<String, Object> v) {
        Map.Entry<String, Object> e = v.entrySet().iterator().next();
        Object x = e.getValue();
        return switch (e.getKey()) {
            case "integer" -> ((Number) x).longValue();
            case "real" -> x instanceof String s ? new BigDecimal(s) : x;
            case "boolean", "string" -> x;
            case "null" -> null;
            case "reference" -> model.find((String) x);
            case "quantity" -> {
                Map<String, Object> q = map(x);
                Object n = q.get("number");
                yield new Quantity(n instanceof String s ? new BigDecimal(s) : (Number) n, model.find((String) q.get("unit")));
            }
            default -> throw new IllegalStateException("a value of an unknown kind: " + v);
        };
    }

    /** A metaclass by name, as its interface. */
    @SuppressWarnings("unchecked")
    private static java.lang.Class<? extends Element> metaclass(String name) {
        java.lang.Class<?> c = ClassMap.TYPE_MAP.get(name);
        check(c != null, "no metaclass " + name);
        return (java.lang.Class<? extends Element>) c;
    }

    /** A property of an element, through its getter on the element's interface. */
    private static Object property(Element el, String prop) throws Exception {
        String getter = "get" + Character.toUpperCase(prop.charAt(0)) + prop.substring(1);
        Method m = ClassMap.TYPE_MAP.getOrDefault(el.$metaclass(), Element.class).getMethod(getter);
        try {
            return m.invoke(el);
        } catch (InvocationTargetException x) {
            throw x.getCause() instanceof Exception c ? c : x;
        }
    }

    // -- what a change makes true, read from the model (edit.toml's postconditions) -------------------

    private static boolean kind(Object x, String metaclass) {
        java.lang.Class<?> c = ClassMap.TYPE_MAP.get(metaclass);
        return x != null && c != null && c.isInstance(x);
    }

    private static List<Element> elements(Object v) {
        List<Element> out = new ArrayList<>();
        if (v instanceof List<?> l) for (Object x : l) if (x instanceof Element e) out.add(e);
        return out;
    }

    /** The feature and every feature it redefines, transitively (KerML: allRedefinedFeatures). */
    private static List<Element> allRedefined(Element f) throws Exception {
        List<Element> out = new ArrayList<>(List.of(f));
        for (int i = 0; i < out.size(); i++)
            for (Element r : elements(property(out.get(i), "ownedRedefinition")))
                if (property(r, "redefinedFeature") instanceof Element x && !out.contains(x)) out.add(x);
        return out;
    }

    /** featureIn: the feature of {@code place}, owned or inherited, that is {@code feature} or redefines it. */
    private static Element featureIn(Element feature, Element place) throws Exception {
        Element first = null;
        for (Element x : elements(property(place, "feature"))) {
            if (!allRedefined(x).contains(feature)) continue;
            if (place.equals(property(x, "owningType"))) return x;
            if (first == null) first = x;
        }
        return first;
    }

    /** valueHolder: the feature itself when {@code place} owns it; else the member of {@code place} that is or redefines it. */
    private static Element valueHolder(Element feature, Element place) throws Exception {
        if (place.equals(feature.getOwningNamespace())) return feature;
        for (Element x : elements(property(place, "ownedMember")))
            if (kind(x, "Feature") && allRedefined(x).contains(feature)) return x;
        return null;
    }

    /** featureValue: the feature's own value relationship. */
    private static Element featureValue(Element g) throws Exception {
        if (g == null) return null;
        for (Element r : elements(property(g, "ownedRelationship"))) if (kind(r, "FeatureValue")) return r;
        return null;
    }

    /** The literal value {@code feature} has in {@code place}, read from the model (null: no value). */
    private static Literal valueIn(Element feature, Element place) throws Exception {
        Element fv = featureValue(valueHolder(feature, place));
        return fv == null ? null : ((org.openmbee.sysml.classes.Expression) property(fv, "value")).findLiteral();
    }

    /** The members of {@code place} that are or redefine {@code feature}. */
    private static List<Element> holders(Element feature, Element place) throws Exception {
        List<Element> out = new ArrayList<>();
        for (Element x : elements(property(place, "ownedMember")))
            if (kind(x, "Feature") && allRedefined(x).contains(feature)) out.add(x);
        return out;
    }

    private static Literal integer(long n) {
        return new Literal.IntegerValue(n);
    }

    private static Literal real(double x) {
        return new Literal.RealValue(x);
    }

    /** isDefault and isInitial of the value {@code feature} has in {@code place}. */
    private static List<Boolean> valueFlags(Element feature, Element place) throws Exception {
        Element fv = featureValue(valueHolder(feature, place));
        check(fv != null, "no value for " + feature.getQualifiedName());
        return List.of(Boolean.TRUE.equals(property(fv, "isDefault")), Boolean.TRUE.equals(property(fv, "isInitial")));
    }

    private static Element[] place(Model model, Map<String, Object> ex) {
        Element at = model.find((String) ex.get("at"));
        Map<String, Object> args = map(ex.get("args"));
        Element place = args.containsKey("ctx") ? model.find((String) args.get("ctx")) : at.getOwningNamespace();
        return new Element[] {at, place};
    }

    /** What the postcondition compares with, read before the edit. */
    private static Map<String, Object> before(Model model, Map<String, Object> ex) throws Exception {
        Map<String, Object> pre = new HashMap<>();
        Element[] ap = place(model, ex);
        pre.put("at", ap[0]);
        if (!"createValue".equals(ex.get("change")) && !"clearValue".equals(ex.get("change"))) return pre;
        Element g = valueHolder(ap[0], ap[1]);
        Element fv = featureValue(g);
        pre.put("holder", g);
        pre.put("isDefault", fv == null ? null : Boolean.TRUE.equals(property(fv, "isDefault")));
        pre.put("isInitial", fv == null ? null : Boolean.TRUE.equals(property(fv, "isInitial")));
        Element over = ap[1].equals(ap[0].getOwningNamespace()) ? null : featureIn(ap[0], ap[1]);
        pre.put("overridden", over);
        pre.put("overriddenMetaclass", over == null ? null : over.$metaclass());
        return pre;
    }

    /** The value kinds' denotes (edit.toml [values]). */
    private static boolean denotes(Model model, Map<String, Object> v, Object eo) throws Exception {
        Map.Entry<String, Object> kv = v.entrySet().iterator().next();
        Object x = kv.getValue();
        Element e = eo instanceof Element el ? el : null;
        switch (kv.getKey()) {
            case "integer", "real", "boolean", "string" -> {
                if (!(e instanceof org.openmbee.sysml.classes.Expression ex) || !ex.findIsLiteral()) return false;
                org.openmbee.sysml.Literal lit = ex.findLiteral();
                return switch (kv.getKey()) {
                    case "integer" -> lit.isInteger() && lit.asLong() == ((Number) x).longValue();
                    case "real" -> (lit.isReal() || lit.isInteger())
                        && new BigDecimal(String.valueOf(lit.isReal() ? lit.asDouble() : lit.asLong())).compareTo(new BigDecimal(String.valueOf(x))) == 0;
                    case "boolean" -> lit.isBoolean() && lit.asBoolean() == (Boolean) x;
                    default -> lit.isString() && lit.asString().equals(x);
                };
            }
            case "null" -> { return kind(e, "NullExpression"); }
            case "reference" -> { return kind(e, "FeatureReferenceExpression") && model.find((String) x).equals(property(e, "referent")); }
            case "quantity" -> {
                if (!(e instanceof org.openmbee.sysml.classes.Expression ex)) return false;
                Quantity q = ex.findQuantity();
                if (q == null) return false;
                Map<String, Object> qq = map(x);
                if (new BigDecimal(q.number().toString()).compareTo(new BigDecimal(String.valueOf(qq.get("number")))) != 0) return false;
                Element unit = model.find((String) qq.get("unit"));
                return unit.equals(q.unit()) || (kind(q.unit(), "FeatureReferenceExpression") && unit.equals(property(q.unit(), "referent")));
            }
            default -> throw new IllegalStateException("a value of an unknown kind: " + v);
        }
    }

    /** The postcondition of the example's change, read from the model after the commit. */
    private static void postcondition(Model model, Map<String, Object> ex, Map<String, Object> pre) throws Exception {
        Map<String, Object> args = map(ex.get("args"));
        if ("setDeclaredName".equals(ex.get("change"))) {
            Element at = (Element) pre.get("at");  // held from before: the name it was found by is gone
            check(Objects.equals(at.getDeclaredName(), args.get("value")), "declaredName reads " + at.getDeclaredName());
            return;
        }
        Element[] ap = place(model, ex);
        Element g = valueHolder(ap[0], ap[1]);
        Element fv = featureValue(g);
        if ("clearValue".equals(ex.get("change"))) {
            check(g == null || fv == null, "the feature still has a value");
            return;
        }
        check(g != null, "no feature of the context holds the value");
        check(fv != null, "the feature has no value");
        check(denotes(model, map(args.get("value")), property(fv, "value")), "the value does not denote " + args.get("value"));
        for (String flag : List.of("isDefault", "isInitial")) {
            Object want = args.get(flag);
            if (want == null) want = pre.get(flag) != null ? pre.get(flag) : Boolean.FALSE;
            check(want.equals(Boolean.TRUE.equals(property(fv, flag))), flag + " reads " + property(fv, flag) + ", the contract says " + want);
        }
        if (pre.get("holder") == null) {
            check(ap[1].equals(property(g, "owningType")), "the new member is not owned by the context");
            check(g.$metaclass().equals(pre.get("overriddenMetaclass")), "the new member is a " + g.$metaclass());
            boolean redefines = false;
            for (Element r : elements(property(g, "ownedRedefinition")))
                redefines |= Objects.equals(property(r, "redefinedFeature"), pre.get("overridden"));
            check(redefines, "the new member does not redefine the feature");
        }
    }

    /** edit.toml removedWith: the element, what it owns at any depth (not the relationships the backend implies),
     *  and its owning relationship when that owns nothing else. */
    private static List<Element> removedWith(Element e) throws Exception {
        List<Element> out = new ArrayList<>(List.of(e));
        for (int i = 0; i < out.size(); i++) {
            Element x = out.get(i);
            for (Element r : elements(property(x, "ownedRelationship")))
                if (!Boolean.TRUE.equals(property(r, "isImplied")) && !out.contains(r)) out.add(r);
            if (kind(x, "Relationship"))
                for (Element c : elements(property(x, "ownedRelatedElement"))) if (!out.contains(c)) out.add(c);
        }
        if (property(e, "owningRelationship") instanceof Element owning && elements(property(owning, "ownedRelatedElement")).size() == 1)
            out.add(0, owning);
        return out;
    }

    /** The abstract syntax's multiplicity over the whole model after a commit: every owning membership owns
     *  exactly one element. A removal that takes a member and leaves its membership breaks it. */
    private static void memberships(Model model) throws Exception {
        for (Element e : model.all())
            if (kind(e, "OwningMembership")) {
                int n = elements(property(e, "ownedRelatedElement")).size();
                check(n == 1, "an owning membership owns " + n + " elements");
            }
    }

    /** One of a script's reads: { of, property, is | metaclass } or { valueOf, in, is, isDefault, isInitial }. */
    private static void read(Model model, Map<String, Element> made, Map<String, Object> r) throws Exception {
        if (r.containsKey("valueOf")) {
            Element feature = element(model, made, map(r.get("valueOf")));
            Element place = r.containsKey("in") ? element(model, made, map(r.get("in"))) : feature.getOwningNamespace();
            Element fv = featureValue(valueHolder(feature, place));
            check(fv != null, r + ": no value");
            check(denotes(model, map(r.get("is")), property(fv, "value")), r + ": the value does not denote it");
            for (String flag : List.of("isDefault", "isInitial"))
                if (r.containsKey(flag)) check(r.get(flag).equals(Boolean.TRUE.equals(property(fv, flag))), r + ": " + flag);
            return;
        }
        Object got = property(element(model, made, map(r.get("of"))), (String) r.get("property"));
        if (r.containsKey("metaclass")) {
            check(got instanceof Element g && g.$metaclass().equals(r.get("metaclass")), r + ": " + got);
        } else if (r.get("is") instanceof List<?> want) {
            List<?> g = got instanceof List<?> l ? l : List.of();
            boolean ok = g.size() == want.size();
            for (int i = 0; ok && i < want.size(); i++) ok = same(data(model, made, want.get(i)), g.get(i));
            check(ok, r + ": " + got);
        } else {
            check(same(data(model, made, r.get("is")), got), r + ": " + got);
        }
    }

    // -- the examples --------------------------------------------------------------------------------

    private static void stage(Edit edit, Model model, Map<String, Object> ex) {
        Element at = model.find((String) ex.get("at"));
        check(at != null, ex.get("at") + " not in the model");
        Map<String, Object> args = map(ex.get("args"));
        Element ctx = at.getOwningNamespace();
        if (args.containsKey("ctx")) {
            ctx = model.find((String) args.get("ctx"));
            check(ctx != null, args.get("ctx") + " not in the model");
        }
        switch ((String) ex.get("change")) {
            case "createValue" -> edit.createValue(ctx, at, value(model, map(args.get("value"))),
                (Boolean) args.get("isDefault"), (Boolean) args.get("isInitial"));
            case "clearValue" -> edit.clearValue(ctx, at);
            case "setDeclaredName" -> edit.set(at, "declaredName", args.get("value"));
            default -> throw new IllegalStateException("an unknown change: " + ex.get("change"));
        }
    }

    private static String example(Map<String, Object> ex) {
        Opened o = open((String) ex.get("model"));
        Model model = o.model();
        List<Object[]> held = new ArrayList<>();
        for (Element e : model.all()) held.add(new Object[] {e, e.$metaclass(), e.$raw("declaredName")});
        Edit edit = model.edit();
        if (Boolean.TRUE.equals(ex.get("refused"))) {
            raises(RefusedException.class, null, () -> {
                stage(edit, model, ex);
                edit.commit();
            });
            edit.abort();
            return REFUSED;
        }
        if (ex.containsKey("note")) {
            NotAnsweredException refusal = raises(NotAnsweredException.class, null, () -> {
                stage(edit, model, ex);
                edit.commit();
            });
            check(!(refusal instanceof RefusedException), "the contract allows this change; the backend cannot make it: " + refusal.getMessage());
            edit.abort();
            return NOT_ANSWERED;
        }
        Map<String, Object> pre;
        try {
            pre = before(model, ex);
        } catch (Exception x) {
            throw new IllegalStateException(x);
        }
        stage(edit, model, ex);
        EditReport dry = edit.check();
        EditReport report = edit.commit();
        check(new HashSet<>(dry.removed()).equals(new HashSet<>(report.removed())), "check reports what commit removes");
        try {
            postcondition(model, ex, pre);
        } catch (Exception x) {
            throw new IllegalStateException(x);
        }
        check(rules(report).equals(sorted(ex.get("findings"))), "findings " + rules(report) + ": " + messages(report));
        if (Boolean.TRUE.equals(ex.get("same"))) check(apply(o.text(), report.textEdits()).equals(o.text()), "the documentation is out of date: the text changed");
        else documentation(o.text(), report, ex);
        boolean renamed = "setDeclaredName".equals(ex.get("change"));
        for (Object[] h : held) {
            Element e = (Element) h[0];
            String mc;
            Object name;
            try {
                mc = e.$metaclass();
                name = e.$raw("declaredName");
            } catch (GoneException gone) {
                continue;  // removed by the commit
            }
            check(mc.equals(h[1]), "a handle now denotes a " + mc + ", before a " + h[1]);
            if (h[2] != null && !renamed) check(h[2].equals(name), h[2] + " is now " + name);
        }
        return APPLIED;
    }

    /** The handles of an example's {@code survive} elements, taken before the commit, read the same element
     *  after it: its metaclass, and its name (the new one for the renamed element). */
    private static void survivors(Map<String, Object> ex) {
        Opened o = open((String) ex.get("model"));
        Model model = o.model();
        Map<String, Element> kept = new LinkedHashMap<>();
        Map<String, String[]> before = new HashMap<>();
        for (Object q : (List<?>) ex.get("survive")) {
            Element e = model.find((String) q);
            check(e != null, q + " not in the model");
            kept.put((String) q, e);
            before.put((String) q, new String[] {e.$metaclass(), e.getDeclaredName()});
        }
        model.edit(edit -> stage(edit, model, ex));
        for (Map.Entry<String, Element> k : kept.entrySet()) {
            String[] was = before.get(k.getKey());
            Element e = k.getValue();
            check(e.$metaclass().equals(was[0]), k.getKey() + " is now a " + e.$metaclass());
            Object expected = "setDeclaredName".equals(ex.get("change")) && k.getKey().equals(ex.get("at"))
                ? map(ex.get("args")).get("value") : was[1];
            check(Objects.equals(e.getDeclaredName(), expected), k.getKey() + " reads " + e.getDeclaredName());
        }
    }

    // -- the scripts ---------------------------------------------------------------------------------

    private static Element element(Model model, Map<String, Element> made, Map<String, Object> ref) throws Exception {
        Element e = ref.containsKey("find") ? model.find((String) ref.get("find")) : made.get((String) ref.get("new"));
        check(e != null, "no element " + ref);
        if (ref.containsKey("first")) {
            // a property, or a path of them: each step its first value (a single value as it is)
            Object steps = ref.get("first");
            for (Object p : steps instanceof List<?> l ? l : List.of(steps)) {
                Object v = property(e, (String) p);
                e = (Element) (v instanceof List<?> vs ? vs.get(0) : v);
            }
        }
        return e;
    }

    private static Object data(Model model, Map<String, Element> made, Object v) throws Exception {
        return v instanceof Map<?, ?> ? element(model, made, map(v)) : v;
    }

    private static Element step(Edit edit, Model model, Map<String, Element> made, Map<String, Object> s) throws Exception {
        Map<String, Object> props = new LinkedHashMap<>();
        for (Map.Entry<String, Object> p : map(s.get("props")).entrySet()) props.put(p.getKey(), data(model, made, p.getValue()));
        String mc = (String) s.get("metaclass");
        switch ((String) s.get("do")) {
            case "createMember":
                return edit.createMember(element(model, made, map(s.get("on"))), metaclass(mc),
                    s.get("membership") == null ? null : metaclass((String) s.get("membership")), (String) s.get("visibility"), props);
            case "newOwnedRelationship":
                return edit.newOwnedRelationship(element(model, made, map(s.get("on"))), metaclass(mc), props);
            case "newOwnedRelatedElement":
                return edit.newOwnedRelatedElement(element(model, made, map(s.get("on"))), metaclass(mc), props);
            case "set":
                edit.set(element(model, made, map(s.get("on"))), (String) s.get("property"), data(model, made, s.get("value")));
                return null;
            case "createValue":
                edit.createValue(element(model, made, map(s.get("ctx"))), element(model, made, map(s.get("feature"))),
                    value(model, map(s.get("value"))), (Boolean) s.get("isDefault"), (Boolean) s.get("isInitial"));
                return null;
            case "remove":
                edit.remove(element(model, made, map(s.get("on"))), cleanup((String) s.get("cleanup")));
                return null;
            default:
                throw new IllegalStateException("an unknown step: " + s.get("do"));
        }
    }

    /** A standard cleanup by its edit.toml name; null for none. */
    private static org.openmbee.sysml.Cleanup cleanup(String name) {
        if (name == null) return null;
        return switch (name) {
            case "removeReferrer" -> org.openmbee.sysml.Cleanup::removeReferrer;
            case "removeReferringMember" -> org.openmbee.sysml.Cleanup::removeReferringMember;
            default -> throw new IllegalStateException("an unknown cleanup: " + name);
        };
    }

    private static boolean same(Object want, Object got) {
        if (want instanceof Number w && got instanceof Number g)
            return new BigDecimal(w.toString()).compareTo(new BigDecimal(g.toString())) == 0;
        return Objects.equals(want, got);
    }

    @SuppressWarnings("unchecked")
    private static String script(Map<String, Object> sc) throws Exception {
        Opened o = open((String) sc.get("model"));
        Model model = o.model();
        List<Element> gone = new ArrayList<>();
        List<String> goneIds = new ArrayList<>();
        for (Object g : (List<Object>) sc.getOrDefault("gone", List.of())) {
            Element x = element(model, new LinkedHashMap<>(), map(g));
            gone.add(x);
            goneIds.add(x.getElementId());
        }
        // What each removal removes (edit.toml removedWith), read before the edit: gone after the commit too.
        for (Object so : (List<Object>) sc.get("steps")) {
            Map<String, Object> s = map(so);
            if ("remove".equals(s.get("do")) && !s.containsKey("refused") && map(s.get("on")).containsKey("find"))
                for (Element x : removedWith(element(model, new LinkedHashMap<>(), map(s.get("on")))))
                    if (!gone.contains(x)) {
                        gone.add(x);
                        goneIds.add(x.getElementId());
                    }
        }
        // A script may let its edit change libraries ("libraries": "user" or "all"); none by default.
        Edit edit = model.edit(Libraries.of((String) sc.getOrDefault("libraries", "none")));
        Map<String, Element> made = new LinkedHashMap<>();
        for (Object so : (List<Object>) sc.get("steps")) {
            Map<String, Object> s = map(so);
            if (s.containsKey("refused")) {
                raises(RefusedException.class, (String) s.get("refused"), () -> step(edit, model, made, s));
                edit.abort();
                return REFUSED;
            }
            Element e;
            try {
                e = step(edit, model, made, s);
            } catch (NotAnsweredException x) {
                // A backend may answer NotAnswered when the change is staged, not only at the commit.
                check(Boolean.TRUE.equals(sc.get("notAnswered")) || sc.containsKey("note"), "the backend does not make a step: " + x.getMessage());
                check(!(x instanceof RefusedException), "the contract allows this; the backend cannot make it: " + x.getMessage());
                edit.abort();
                return NOT_ANSWERED;
            }
            if (s.containsKey("as")) made.put((String) s.get("as"), e);
        }
        if (sc.containsKey("refused")) {
            raises(RefusedException.class, (String) sc.get("refused"), edit::commit);
            check(edit.isOpen(), "a refused commit leaves the edit open");
            edit.abort();
            check(model.find((String) sc.get("model")) != null, "the model is there after the refusal");
            return REFUSED;
        }
        if (Boolean.TRUE.equals(sc.get("notAnswered")) || sc.containsKey("note")) {
            NotAnsweredException refusal = raises(NotAnsweredException.class, null, edit::commit);
            check(!(refusal instanceof RefusedException), "the contract allows this; the backend cannot make it: " + refusal.getMessage());
            edit.abort();
            return NOT_ANSWERED;
        }
        EditReport dry = edit.check();
        EditReport report = edit.commit();
        check(new java.util.HashSet<>(dry.removed()).equals(new java.util.HashSet<>(report.removed())), "check reports what commit removes");
        check(report.removed().containsAll(goneIds), "removed " + report.removed());
        for (Element x : gone) raises(GoneException.class, null, x::getDeclaredName);
        memberships(model);
        check(rules(report).equals(sorted(sc.get("findings"))), "findings " + rules(report) + ": " + messages(report));
        for (Element e : made.values())
            check(report.created().contains(e), e.$metaclass() + " is not among the elements the commit created");
        for (Object ro : (List<Object>) sc.getOrDefault("reads", List.of())) read(model, made, map(ro));
        documentation(o.text(), report, sc);
        return APPLIED;
    }

    // -- the edit API's behaviour in Java ------------------------------------------------------------

    private static boolean hasMethod(java.lang.Class<?> type, String name) {
        for (Method m : type.getMethods()) if (m.getName().equals(name)) return true;
        return false;
    }

    /** The behaviour checks; their number. */
    private static int behaviours() {
        int start = behaviourCount;

        behaviour("a cleanup of one's own: called with the edit, the referrer, the property and the removed element", () -> {
            Opened o = open("Removing");
            Model m = o.model();
            Element engine = m.find("Removing::Engine"), unused = m.find("Removing::Unused");
            PartUsage usage = (PartUsage) m.find("Removing::Vehicle::engine");
            List<String> calls = new ArrayList<>();
            m.edit(e -> e.remove(engine, (edit, referrer, property, removed) -> {
                calls.add(referrer.$metaclass() + " " + property + " " + removed.equals(engine));
                edit.set(referrer, property, unused);
            }));
            check(calls.equals(List.of("FeatureTyping type true")), "calls " + calls);
            check(usage.getType().equals(List.of(unused)), "retyped: " + usage.getType());
        });

        behaviour("removal: both call forms, check changes nothing, the removed elements are gone", () -> {
            Opened o = open("Removing");
            Model m = o.model();
            Element unused = m.find("Removing::Unused"), mass = m.find("Removing::Vehicle::mass");
            String unusedId = unused.getElementId(), massId = mass.getElementId();
            Edit edit = m.edit();
            mass.remove(org.openmbee.sysml.Cleanup::removeReferringMember);
            edit.remove(unused);
            EditReport dry = edit.check();
            check("Unused".equals(unused.getDeclaredName()), "check leaves the model as it was");
            EditReport report = edit.commit();
            check(new java.util.HashSet<>(dry.removed()).equals(new java.util.HashSet<>(report.removed())), "check reports what commit removes");
            check(report.removed().containsAll(List.of(unusedId, massId)), "removed " + report.removed());
            raises(GoneException.class, null, unused::getDeclaredName);
            raises(GoneException.class, null, mass::getDeclaredName);
        });

        behaviour("a removal of an element still referred to is refused at the commit, the edit left open", () -> {
            Model m = open("Removing").model();
            Element engine = m.find("Removing::Engine");
            Edit edit = m.edit();
            engine.remove();
            raises(RefusedException.class, "still referred to", edit::commit);
            check(edit.isOpen(), "the edit stays open");
            edit.abort();
            check("Engine".equals(engine.getDeclaredName()), "the model is unchanged");
        });

        behaviour("an element the edit creates is taken back with discard, not removed", () -> {
            Model m = open("Removing").model();
            Package pkg = (Package) m.find("Removing");
            Edit edit = m.edit();
            PartDefinition fresh = pkg.createMember(PartDefinition.class, Map.of("declaredName", "Fresh"));
            raises(RefusedException.class, "discard", fresh::remove);
            edit.abort();
        });

        behaviour("a new element is pending: its class is its metaclass, its reads throw PendingException", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            Package pkg = (Package) m.find("Creating");
            PartDefinition[] engine = new PartDefinition[1];
            List<Element> members = new ArrayList<>(elements(property(pkg, "ownedMember")));
            EditReport report = m.edit(e -> {
                engine[0] = pkg.createMember(PartDefinition.class, Map.of("declaredName", "Engine", "isAbstract", true));
                check(engine[0] instanceof PartDefinition && engine[0].$metaclass().equals("PartDefinition"), "a PartDefinition");
                raises(PendingException.class, null, () -> engine[0].getDeclaredName());
            });
            members.add(engine[0]);
            check(elements(property(pkg, "ownedMember")).equals(members), "the package's members are those before and the new one: "
                + elements(property(pkg, "ownedMember")));
            check(report.created().contains(engine[0]), "the new element is among the created");
            check("Engine".equals(engine[0].getDeclaredName()) && Boolean.TRUE.equals(engine[0].getIsAbstract())
                && "Creating::Engine".equals(engine[0].getQualifiedName()), "the new element reads back after the commit");
            check(engine[0].getOwningMembership().$metaclass().equals("OwningMembership"), "an OwningMembership in a package");
            check(engine[0].equals(m.find("Creating::Engine")), "found by its name");
        });

        behaviour("a typed feature refers to a new definition", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            Package pkg = (Package) m.find("Creating");
            PartDefinition vehicle = (PartDefinition) m.find("Creating::Vehicle");
            Element[] made = new Element[3];
            EditReport report = m.edit(e -> {
                PartDefinition engine = pkg.createMember(PartDefinition.class, Map.of("declaredName", "Engine"));
                PartUsage part = vehicle.createMember(PartUsage.class, Map.of("declaredName", "engine"));
                FeatureTyping typing = part.newOwnedRelationship(FeatureTyping.class, Map.of("type", engine));
                made[0] = engine;
                made[1] = part;
                made[2] = typing;
            });
            PartUsage part = (PartUsage) made[1];
            FeatureTyping typing = (FeatureTyping) made[2];
            check("Engine".equals(made[0].getDeclaredName()) && pkg.equals(made[0].getOwningNamespace()) && made[0].equals(m.find("Creating::Engine")),
                "the new definition reads back in the package");
            check("engine".equals(part.getDeclaredName()) && vehicle.equals(part.getOwningType())
                && elements(property(vehicle, "ownedMember")).contains(part), "the new part reads back in Vehicle");
            check(part.getOwnedTyping().equals(List.of(typing)), "the part's one typing is the new one: " + part.getOwnedTyping());
            check(part.getOwningMembership().$metaclass().equals("FeatureMembership"), "a FeatureMembership for a feature in a type");
            check(part.getType().equals(List.of(made[0])) && typing.getType().equals(made[0]) && typing.getTypedFeature().equals(part),
                "the typing relates the new elements");
            check(rules(report).equals(List.of("validateNamespaceDistinguishibility")), "findings " + rules(report));
        });

        behaviour("values of new features, changes called on the elements", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            PartDefinition vehicle = (PartDefinition) m.find("Creating::Vehicle");
            Feature[] made = new Feature[2];
            EditReport report = m.edit(e -> {
                AttributeUsage wheels = vehicle.createMember(AttributeUsage.class, Map.of("declaredName", "wheels"));
                wheels.createValueIn(vehicle, 4);
                AttributeUsage doors = vehicle.createMember(AttributeUsage.class, Map.of("declaredName", "doors"));
                FeatureValue value = doors.newOwnedRelationship(FeatureValue.class, Map.of("isDefault", true));
                value.newOwnedRelatedElement(LiteralInteger.class, Map.of("value", 5));
                made[0] = wheels;
                made[1] = doors;
            });
            check("wheels".equals(made[0].getDeclaredName()) && vehicle.equals(made[0].getOwningType())
                && "doors".equals(made[1].getDeclaredName()) && vehicle.equals(made[1].getOwningType()), "the new features read back in Vehicle");
            check(integer(4).equals(valueIn(made[0], vehicle)) && integer(5).equals(valueIn(made[1], vehicle)),
                "the values in Vehicle read " + valueIn(made[0], vehicle) + ", " + valueIn(made[1], vehicle));
            check(valueFlags(made[0], vehicle).equals(List.of(false, false)), "wheels' value is bound: isDefault, isInitial " + valueFlags(made[0], vehicle));
            check(valueFlags(made[1], vehicle).equals(List.of(true, false)), "doors' value is a default: isDefault, isInitial " + valueFlags(made[1], vehicle));
            check(((LiteralInteger) made[0].findValue()).getValue() == 4 && ((LiteralInteger) made[1].findValue()).getValue() == 5,
                "the values read back");
            List<Boolean> defaults = new ArrayList<>();
            for (Relationship r : made[1].getOwnedRelationship()) if (r instanceof FeatureValue fv) defaults.add(fv.getIsDefault());
            check(defaults.equals(List.of(true)), "isDefault " + defaults);
        });

        behaviour("an end set by its setter, and by the name of the end it redefines", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            PartUsage engine = (PartUsage) m.find("Creating::car::engine");
            FeatureTyping typing = engine.getOwnedTyping().get(0);
            PartDefinition motor = (PartDefinition) m.find("Creating::Motor");
            m.edit(e -> typing.setType(motor));
            check(engine.getType().equals(List.of(motor)) && typing.getType().equals(motor), "the typing relates the new type");
            check(engine.getOwnedTyping().equals(List.of(typing)) && typing.getTypedFeature().equals(engine),
                "the same one typing, of the same feature: " + engine.getOwnedTyping());
            check("engine".equals(engine.getDeclaredName()) && engine.equals(m.find("Creating::car::engine")), "the part is as it was");
            PartDefinition old = (PartDefinition) m.find("Creating::OldEngine");
            m.edit(e -> typing.setGeneral(old));
            check(typing.getType().equals(old), "general sets the typing's type");
        });

        behaviour("an end set to a new element", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            Package pkg = (Package) m.find("Creating");
            PartUsage engine = (PartUsage) m.find("Creating::car::engine");
            PartDefinition[] made = new PartDefinition[1];
            FeatureTyping typing = engine.getOwnedTyping().get(0);
            EditReport report = m.edit(e -> {
                made[0] = pkg.createMember(PartDefinition.class, Map.of("declaredName", "NewEngine"));
                typing.setType(made[0]);
            });
            check(report.created().contains(made[0]) && "NewEngine".equals(made[0].getDeclaredName()) && pkg.equals(made[0].getOwningNamespace())
                && made[0].equals(m.find("Creating::NewEngine")), "the new definition reads back in the package");
            check(engine.getType().equals(List.of(made[0])), "the typing relates the new definition");
            check(engine.getOwnedTyping().equals(List.of(typing)) && typing.getType().equals(made[0]), "the same one typing: " + engine.getOwnedTyping());
        });

        behaviour("one edit per model; an abort leaves the new elements gone", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            Package pkg = (Package) m.find("Creating");
            List<Element> members = elements(property(pkg, "ownedMember"));
            Edit edit = m.edit();
            raises(RefusedException.class, "already open", m::edit);
            PartDefinition nope = pkg.createMember(PartDefinition.class, Map.of("declaredName", "Nope"), edit);
            edit.abort();
            check(!edit.isOpen(), "an abort closes the edit");
            raises(GoneException.class, null, nope::getDeclaredName);
            check(m.find("Creating::Nope") == null, "the model is unchanged");
            EditReport next = m.edit(e -> { });
            check(next.created().isEmpty() && next.removed().isEmpty(), "the next edit opens, and an empty one creates and removes nothing: "
                + next.created() + " " + next.removed());
            check(elements(property(pkg, "ownedMember")).equals(members), "the package's members read as before");
        });

        behaviour("check reports and leaves the new elements pending", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            Package pkg = (Package) m.find("Creating");
            PartDefinition[] engine = new PartDefinition[1];
            EditReport committed = m.edit(e -> {
                engine[0] = pkg.createMember(PartDefinition.class, Map.of("declaredName", "Engine"));
                EditReport report = e.check();  // passes: a refusal would throw here
                check(report.created().isEmpty() && report.removed().isEmpty(), "check's report: created " + report.created() + ", removed " + report.removed());
                raises(PendingException.class, null, () -> engine[0].getDeclaredName());
                check(m.find("Creating::Engine") == null, "check leaves the model without the new element");
                check(e.isOpen(), "check leaves the edit open");
            });
            check(committed.created().contains(engine[0]), "the commit creates it: " + committed.created());
            check("PartDefinition".equals(engine[0].$metaclass()) && "Engine".equals(engine[0].getDeclaredName())
                && pkg.equals(engine[0].getOwningNamespace()) && engine[0].equals(m.find("Creating::Engine")), "the commit makes it");
        });

        behaviour("a refused commit leaves the edit open, its new elements pending", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            Package pkg = (Package) m.find("Creating");
            Edit edit = m.edit();
            pkg.newOwnedRelationship(OwningMembership.class);
            raises(RefusedException.class, "ownedMemberElement", edit::commit);
            check(edit.isOpen(), "the edit stays open");
            edit.abort();
            PartDefinition vehicle = (PartDefinition) m.find("Creating::Vehicle");
            Edit again = m.edit();
            PartUsage part = vehicle.createMember(PartUsage.class, Map.of("declaredName", "p"));
            part.newOwnedRelationship(FeatureTyping.class);
            raises(RefusedException.class, "FeatureTyping::type [1]", again::commit);
            raises(PendingException.class, null, part::getDeclaredName);
            check(again.isOpen(), "the edit stays open");
            again.abort();
            check(!again.isOpen(), "abort closes it");
        });

        behaviour("what the contract refuses when collected; a member refused takes its membership back", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            Package pkg = (Package) m.find("Creating");
            PartDefinition vehicle = (PartDefinition) m.find("Creating::Vehicle");
            check(!hasMethod(PartDefinition.class, "newOwnedRelatedElement") && hasMethod(FeatureTyping.class, "newOwnedRelatedElement"),
                "only a relationship owns related elements");
            check(!hasMethod(FeatureTyping.class, "createMember") && hasMethod(PartDefinition.class, "createMember"),
                "only a namespace has members");
            EditReport report = m.edit(e -> {
                raises(IllegalArgumentException.class, "concrete relationship", () -> pkg.newOwnedRelationship(PartDefinition.class));
                raises(IllegalArgumentException.class, "not set through an edit", () -> e.set(vehicle, "elementId", "x"));
                raises(IllegalArgumentException.class, "isAbstract is a Boolean",
                    () -> pkg.createMember(PartDefinition.class, Map.of("declaredName", "Bad", "isAbstract", "yes")));
                // A membership left behind without its member refuses the check, as it refuses the commit.
                EditReport dry = e.check();
                check(dry.created().isEmpty() && dry.removed().isEmpty() && dry.findings().isEmpty(),
                    "the member refused left nothing behind, its membership included: " + dry.removed() + " " + rules(dry));
                PartUsage part = vehicle.createMember(PartUsage.class, Map.of("declaredName", "p"));
                raises(RefusedException.class, "Type, not a Package", () -> part.newOwnedRelationship(FeatureTyping.class, Map.of("type", pkg)));
                e.abort();
            });
            check(report == null, "the scoped form returns no report for an edit aborted in it");
            List<Element> owned = elements(property(pkg, "ownedRelationship"));
            EditReport refusedOnly = m.edit(e -> raises(IllegalArgumentException.class, "isAbstract is a Boolean",
                () -> pkg.createMember(PartDefinition.class, Map.of("declaredName", "Bad", "isAbstract", "yes"))));
            check(refusedOnly.created().isEmpty() && refusedOnly.removed().isEmpty(), "a refused member creates nothing: " + refusedOnly.created());
            check(elements(property(pkg, "ownedRelationship")).equals(owned) && m.find("Creating::Bad") == null,
                "the package reads as before: the member refused left nothing behind, its membership included");
        });

        behaviour("changes called on elements: into the open edit, an explicit edit, or NoOpenEditException", () -> {
            Opened o = open("Overrides");
            Model m = o.model();
            Element car = m.find("Overrides::car"), van = m.find("Overrides::van");
            PartDefinition truck = (PartDefinition) m.find("Overrides::Truck");
            Element mass = m.find("Overrides::Vehicle::mass"), count = m.find("Overrides::Vehicle::wheelCount"),
                label = m.find("Overrides::Vehicle::label");
            raises(NoOpenEditException.class, null, () -> car.createValue(mass, 1800));
            m.edit(e -> {
                car.createValue(mass, 1800);
                count.createValueIn(car, 6);
                mass.clearValueIn(van);
                truck.setDeclaredName("Lorry");
            });
            check(holders(mass, car).size() == 1 && holders(count, car).size() == 1, "one new member of car each: " + holders(mass, car) + " " + holders(count, car));
            check(integer(1800).equals(valueIn(mass, car)) && integer(6).equals(valueIn(count, car)),
                "the values in car read " + valueIn(mass, car) + ", " + valueIn(count, car));
            check(holders(mass, van).size() == 1 && valueIn(mass, van) == null, "van's member stays, without a value: " + valueIn(mass, van));
            check("Lorry".equals(truck.getDeclaredName()), "the name reads " + truck.getDeclaredName());
            check(((Feature) m.find("Overrides::truck")).getType().equals(List.of(truck)), "truck's typing follows the rename");
            raises(NoOpenEditException.class, null, () -> van.clearValue(mass));
            Opened other = open("Overrides");
            Edit explicit = m.edit();
            Edit foreign = other.model().edit();
            raises(IllegalArgumentException.class, null, () -> car.createValue(mass, 1, foreign));
            car.createValue(label, "racer", explicit);
            EditReport r = explicit.commit();
            check(rules(r).equals(List.of("validateFeatureValueOverriding")), "findings " + rules(r));
            foreign.abort();
        });

        behaviour("a setter collects into the open edit; NoOpenEditException outside one; no setter where none is", () -> {
            Opened o = open("Edits");
            Model m = o.model();
            PartDefinition vehicle = (PartDefinition) m.find("Edits::Vehicle");
            PartUsage car = (PartUsage) m.find("Edits::car");
            raises(NoOpenEditException.class, null, () -> vehicle.setDeclaredName("Truck"));
            check(!hasMethod(PartDefinition.class, "setQualifiedName") && !hasMethod(PartDefinition.class, "setElementId"),
                "a derived property, and one the backend manages, have no setter");
            raises(UnsupportedOperationException.class, "PartUsage.isVariable", () -> car.setIsVariable(true));
            m.edit(e -> {
                vehicle.setDeclaredName("Truck");
                check("Vehicle".equals(vehicle.getDeclaredName()), "reads see the model before the edit");
                raises(NotAnsweredException.class, "existing element", () -> vehicle.setIsAbstract(true));
                raises(IllegalArgumentException.class, null, () -> e.set(vehicle, "qualifiedName", "Edits::Truck"));
            });
            check("Truck".equals(vehicle.getDeclaredName()), "the setter's name after the commit");
            check(car.getType().equals(List.of(vehicle)), "car's typing follows the rename: " + car.getType());
        });

        behaviour("a comment's body set on an existing comment is not answered at the commit", () -> {
            Opened o = open("Creating");
            Model m = o.model();
            Documentation doc = ((PartDefinition) m.find("Creating::Vehicle")).getDocumentation().get(0);
            Edit edit = m.edit();
            doc.setBody("A thing that moves.");
            raises(NotAnsweredException.class, "reads back", edit::commit);
            edit.abort();
        });

        behaviour("an edit is all or nothing; a closed edit takes no changes; a library element is refused", () -> {
            Opened o = open("Edits");
            Model m = o.model();
            Element vehicle = m.find("Edits::Vehicle"), mass = m.find("Edits::Vehicle::mass");
            Edit edit = m.edit();
            edit.createValue(vehicle, mass, 7);
            raises(RefusedException.class, null, () -> edit.set(m.find("Edits::Vehicle::ratio"), "declaredName", "label"));
            edit.commit();
            check(integer(7).equals(valueIn(mass, vehicle)), "mass reads " + valueIn(mass, vehicle));
            check("ratio".equals(m.find("Edits::Vehicle::ratio").getDeclaredName()), "the refused change is not made");
            raises(SdkException.class, "closed", () -> edit.createValue(vehicle, mass, 8));
            Element kg = m.find("SI::kilogram");
            raises(RefusedException.class, null, () -> m.edit().createValue(kg.getOwningNamespace(), kg, 1));
        });

        behaviour("a later change replaces an earlier one", () -> {
            Opened o = open("Edits");
            Model m = o.model();
            PartDefinition vehicle = (PartDefinition) m.find("Edits::Vehicle");
            Element mass = m.find("Edits::Vehicle::mass"), ratio = m.find("Edits::Vehicle::ratio");
            m.edit(e -> {
                e.createValue(vehicle, mass, 1);
                e.createValue(vehicle, mass, 2);
                e.createValue(vehicle, ratio, 3);
                e.clearValue(vehicle, ratio);
                e.set(vehicle, "declaredName", "Car");
                vehicle.setDeclaredName("Truck");
            });
            check(integer(2).equals(valueIn(mass, vehicle)), "mass reads " + valueIn(mass, vehicle));
            check(valueIn(ratio, vehicle) == null, "ratio reads " + valueIn(ratio, vehicle));
            check("Truck".equals(vehicle.getDeclaredName()), "the name reads " + vehicle.getDeclaredName());
            check(((Feature) m.find("Edits::car")).getType().equals(List.of(vehicle)), "car's typing follows the rename");
        });

        behaviour("the scoped form aborts when its body throws or its commit is refused, and propagates", () -> {
            Opened o = open("Engines");
            Model m = o.model();
            Element torque = m.find("Engines::Engine::maxTorque"), engine = m.find("Engines::Car::engine");
            raises(NotAnsweredException.class, null, () -> m.edit(e -> e.createValue(engine, torque, 300)));
            raises(IllegalStateException.class, "stop", () -> m.edit(e -> {
                e.createValue(m.find("Engines::Engine"), torque, 1);
                throw new IllegalStateException("stop");
            }));
            Element engineDef = m.find("Engines::Engine");
            check(valueIn(torque, engineDef) == null && holders(torque, engine).isEmpty(), "the aborted edits left nothing: " + valueIn(torque, engineDef));
            m.edit(e -> e.createValue(engineDef, torque, 250));
            check(integer(250).equals(valueIn(torque, engineDef)), "maxTorque reads " + valueIn(torque, engineDef));
        });

        behaviour("a value given and cleared in one edit leaves nothing", () -> {
            Opened o = open("Overrides");
            Model m = o.model();
            Element car = m.find("Overrides::car"), mass = m.find("Overrides::Vehicle::mass");
            EditReport report = m.edit(e -> {
                e.createValue(car, mass, 1);
                e.clearValue(car, mass);
            });
            check(holders(mass, car).isEmpty(), "no member of car redefines mass: " + holders(mass, car));
            check(report.created().isEmpty() && report.removed().isEmpty(), "created " + report.created() + ", removed " + report.removed());
        });

        behaviour("a new member for a value is reported and reads back", () -> {
            Opened o = open("Overrides");
            Model m = o.model();
            Element car = m.find("Overrides::car");
            Feature mass = (Feature) m.find("Overrides::Vehicle::mass");
            EditReport report = m.edit(e -> e.createValue(car, mass, 1800));
            List<AttributeUsage> made = new ArrayList<>();
            for (Element e : report.created()) if (e.$metaclass().equals("AttributeUsage")) made.add((AttributeUsage) e);
            check(made.size() == 1, "created " + report.created());
            AttributeUsage a = made.get(0);
            check(car.equals(a.getOwningType()), "owned by the usage");
            List<Element> redefined = new ArrayList<>();
            for (Redefinition r : a.getOwnedRedefinition()) redefined.add(r.getRedefinedFeature());
            check(redefined.equals(List.of(mass)), "redefines the feature");
            check(a.findValue().findLiteral().asLong() == 1800 && mass.findValue() == null, "the value is the new member's");
        });

        behaviour("reads during an edit see the model before it", () -> {
            Opened o = open("Edits");
            Model m = o.model();
            Feature count = (Feature) m.find("Edits::Vehicle::wheelCount");
            m.edit(e -> {
                e.createValue(m.find("Edits::Vehicle"), count, 6);
                check(count.findValue().findLiteral().asLong() == 4, "the value before the edit");
            });
            check(count.findValue().findLiteral().asLong() == 6, "the value after the commit");
        });

        behaviour("values of each Java kind: a binary float as its shortest text, a whole real with a fraction", () -> {
            Opened o = open("Edits");
            Model m = o.model();
            Element vehicle = m.find("Edits::Vehicle");
            Element mass = m.find("Edits::Vehicle::mass"), ratio = m.find("Edits::Vehicle::ratio"),
                count = m.find("Edits::Vehicle::wheelCount"), speed = m.find("Edits::Vehicle::speed");
            m.edit(e -> {
                raises(IllegalArgumentException.class, "no literal", () -> e.createValue(vehicle, mass, Double.NaN));
                raises(IllegalArgumentException.class, "not a value", () -> e.createValue(vehicle, mass, new Object()));
                raises(IllegalArgumentException.class, "a number is", () -> e.createValue(vehicle, mass, new java.util.concurrent.atomic.AtomicLong(1)));
                e.createValue(vehicle, mass, 2.0);
                e.createValue(vehicle, ratio, 0.1f);
                e.createValue(vehicle, count, java.math.BigInteger.valueOf(7));
                e.createValue(vehicle, speed, new BigDecimal("1500"));
            });
            // A double stays a real; a float is its shortest decimal (0.1, not the float widened, 0.10000000149011612);
            // a BigInteger is an integer; a whole BigDecimal is a real. A value's kind (bound, default, initial)
            // given before is kept.
            check(real(2.0).equals(valueIn(mass, vehicle)), "mass reads " + valueIn(mass, vehicle));
            check(real(0.1).equals(valueIn(ratio, vehicle)), "ratio reads " + valueIn(ratio, vehicle));
            check(integer(7).equals(valueIn(count, vehicle)), "wheelCount reads " + valueIn(count, vehicle));
            check(real(1500.0).equals(valueIn(speed, vehicle)), "speed reads " + valueIn(speed, vehicle));
            check(valueFlags(mass, vehicle).equals(List.of(false, false)) && valueFlags(ratio, vehicle).equals(List.of(false, false)),
                "mass and ratio are bound: " + valueFlags(mass, vehicle) + " " + valueFlags(ratio, vehicle));
            check(valueFlags(count, vehicle).equals(List.of(true, false)), "wheelCount stays a default: " + valueFlags(count, vehicle));
            check(valueFlags(speed, vehicle).equals(List.of(false, true)), "speed stays initial: " + valueFlags(speed, vehicle));
        });

        behaviour("a payload model does not edit", () -> {
            Opened o = open("Edits");
            ToolkitBackend backend = SESSIONS.get(SESSIONS.size() - 1);
            Model payload = Model.fromFullJson(backend.fullJson());
            raises(ReadOnlyException.class, null, payload::edit);
            PartDefinition vehicle = (PartDefinition) payload.find("Edits::Vehicle");
            raises(ReadOnlyException.class, null, () -> vehicle.setDeclaredName("Truck"));
            raises(ReadOnlyException.class, null, () -> vehicle.createValue(payload.find("Edits::Vehicle::mass"), 1));
            check(o.model() != payload, "two models");
        });

        return behaviourCount - start;
    }
}
