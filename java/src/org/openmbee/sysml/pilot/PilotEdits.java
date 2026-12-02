package org.openmbee.sysml.pilot;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The edit contract (edit.toml) on the Pilot's model: changes collected in an edit and applied, at the commit,
 * to the model's EMF objects themselves. The Pilot writes no SysML text, so the SDK writes none either: a
 * commit changes the model in memory, and its report has no text edits.
 *
 * <p>An edit collects changes as records, as the SDK's binding library does: values given to features
 * (their own, or in a definition or usage that has them, by a member redefining them), properties and
 * relationship ends set, elements created (pending until the commit). The commit applies them under an EMF
 * change recorder: the elements a change touches lose their implied relationships, get a fresh adapter (their
 * element id kept) and are elaborated again as the Pilot elaborates a model ({@code ElementUtil.transformAll});
 * new elements are elaborated with them. A check does the same and rolls it back, as does a refusal: the
 * recorder undoes the changes, and the touched elements get their old adapters back.
 *
 * <p>Handles: an element changed in place keeps its handle; an element the commit removes (a value replaced
 * or cleared, an implied relationship elaborated again) is gone; a pending handle becomes the element created
 * for it, or is gone when the edit is aborted.
 *
 * <p>Like the engine, this reaches the Pilot's classes by reflection, through the Pilot's class loader.
 */
final class PilotEdits {
    private final PilotEngine engine;
    private final ClassLoader loader;
    private final Object pkg, factory;
    private final Class<?> elementAdapterClass;
    private final Map<String, List<Method>> methods = new HashMap<>();

    /** The open edit, or null. */
    private Edit edit;
    /** The validator's issues on the model as it is (null: to be read again). */
    private List<Map<String, Object>> issues;

    PilotEdits(PilotEngine engine) {
        this.engine = engine;
        this.loader = engine.pilot().loader();
        try {
            pkg = loader.loadClass("org.omg.sysml.lang.sysml.SysMLPackage").getField("eINSTANCE").get(null);
            factory = call(pkg, "getEFactoryInstance");
            elementAdapterClass = loader.loadClass("org.omg.sysml.adapter.ElementAdapter");
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new PilotException("unavailable", engine.pilot() + " lacks the API the SDK edits with (" + e + ")");
        }
    }

    // -- the records ---------------------------------------------------------------------------

    /** A value as the SDK passes it (edit.toml, values). */
    sealed interface Value permits Num, Bool, Str, Null, Ref, Quantity {}
    record Num(boolean real, String text) implements Value {}
    record Bool(boolean value) implements Value {}
    record Str(String value) implements Value {}
    record Null() implements Value {}
    /** A reference to a feature. */
    record Ref(Object target) implements Value {}
    /** A number with a unit: a unit element (a feature), or a unit expression as findQuantity reads it. */
    record Quantity(Num number, Object unit) implements Value {}

    /** An element the edit creates, by its record's index. */
    record Pending(int index) {}

    /** An element the edit creates: its metaclass, where (its owner, live or pending), what it was given. */
    static final class Creation {
        final String metaclass;
        final Object owner;
        final String containment;
        final Map<String, Object> props = new LinkedHashMap<>();
        final Map<String, Object> ends = new LinkedHashMap<>();
        Value value;
        Boolean isDefault, isInitial;
        final String handle;

        Creation(String metaclass, Object owner, String containment, String handle) {
            this.metaclass = metaclass;
            this.owner = owner;
            this.containment = containment;
            this.handle = handle;
        }
    }

    sealed interface Change permits OwnValue, Override, ClearValue, SetLive, Remove {}
    /** The feature's own value (createValue in its owner, or in a place whose own member it is). */
    record OwnValue(Object feature, Value value, Boolean isDefault, Boolean isInitial) implements Change {}
    /** A value in {@code place} for {@code feature}, which the place sees as {@code redefined} and has no member of its own for: a new member redefining it. */
    record Override(Object place, Object feature, Object redefined, Value value, Boolean isDefault, Boolean isInitial) implements Change {}
    record ClearValue(Object feature) implements Change {}
    /** A property or an end of an element of the model set ({@code value} as given, an end's target live or pending). */
    record SetLive(Object element, String prop, Object value, boolean end) implements Change {}
    /** The element goes, with everything it owns and the relationship that owns only it (its membership). */
    record Remove(Object element) implements Change {}

    static final class Edit {
        final List<Change> changes = new ArrayList<>();
        final List<Creation> creations = new ArrayList<>();
        /** Which libraries the edit may change: none (the model's own elements only), user, all. */
        String libraries = "none";
    }

    // -- staging (the contract's preconditions) -------------------------------------------------

    Object begin(String libraries) {
        if (edit != null) throw new PilotException("invalid", "an edit is already open on this model");
        String l = libraries == null ? "none" : libraries;
        if (!List.of("none", "user", "all").contains(l))
            throw new PilotException("badRequest", "editBegin: libraries " + l + ": none, user, or all");
        edit = new Edit();
        edit.libraries = l;
        return null;
    }

    Object abort() {
        if (edit == null) return null;
        for (Creation c : edit.creations) engine.markGone(c.handle);
        modelChanged();
        edit = null;
        return null;
    }

    private Edit open() {
        if (edit == null) throw new PilotException("badRequest", "no edit is open: begin one first");
        return edit;
    }

    Object createValue(String h, Object valueJson, Boolean isDefault, Boolean isInitial, String placeH) throws ReflectiveOperationException {
        Edit e = open();
        Object f = engine.target(h);
        Object place = placeH == null ? null : engine.target(placeH);
        Value v = value(valueJson);
        if (f instanceof Pending p) return pendingValue(p, place, v, isDefault, isInitial);
        if (place instanceof Pending)
            throw new PilotException("refused", "createValue: a value for a feature of the model in an element the edit creates is not written yet");
        Object[] at = placeOf(f, place, "createValue");
        if (at == null) {
            ownValue(e, f, v, isDefault, isInitial);
        } else if ((Boolean) at[2]) {
            e.changes.removeIf(c -> c instanceof Override o && o.place() == at[0] && o.feature() == f);
            ownValue(e, at[1], v, isDefault, isInitial);
        } else {
            valueTargets(v);
            e.changes.removeIf(c -> c instanceof Override o && o.place() == at[0] && o.feature() == f);
            e.changes.add(new Override(at[0], f, at[1], v, isDefault, isInitial));
        }
        return null;
    }

    private void ownValue(Edit e, Object f, Value v, Boolean isDefault, Boolean isInitial) throws ReflectiveOperationException {
        editable(f, "createValue");
        valueTargets(v);
        e.changes.removeIf(c -> c instanceof OwnValue o && o.feature() == f || c instanceof ClearValue x && x.feature() == f);
        e.changes.add(new OwnValue(f, v, isDefault, isInitial));
    }

    private Object pendingValue(Pending p, Object place, Value v, Boolean isDefault, Boolean isInitial) throws ReflectiveOperationException {
        Creation c = open().creations.get(p.index());
        if (!conforms(c.metaclass, "Feature"))
            throw new PilotException("notApplicable", "createValue applies to a Feature, not a " + c.metaclass);
        Object ns = c.owner instanceof Pending m ? open().creations.get(m.index()).owner : null;
        if (place != null && place != ns && !(place instanceof Pending q && ns instanceof Pending r && q.index() == r.index()))
            throw new PilotException("refused", "createValue: a feature the edit creates takes its own value (in its namespace); a value for it elsewhere is not written yet");
        valueTargets(v);
        c.value = v;
        c.isDefault = isDefault;
        c.isInitial = isInitial;
        return null;
    }

    Object clearValue(String h, String placeH) throws ReflectiveOperationException {
        Edit e = open();
        Object f = engine.target(h);
        Object place = placeH == null ? null : engine.target(placeH);
        if (f instanceof Pending p) {
            open().creations.get(p.index()).value = null;
            return null;
        }
        if (place instanceof Pending) return null;
        Object[] at = placeOf(f, place, "clearValue");
        Object g = f;
        if (at != null) {
            e.changes.removeIf(c -> c instanceof Override o && o.place() == at[0] && o.feature() == f);
            if (!(Boolean) at[2]) return null;  // the place has no value of its own for the feature
            g = at[1];
        }
        editable(g, "clearValue");
        Object held = g;
        e.changes.removeIf(c -> c instanceof OwnValue o && o.feature() == held || c instanceof ClearValue x && x.feature() == held);
        if (featureValue(g) != null) e.changes.add(new ClearValue(g));
        return null;
    }

    /**
     * The place a value change applies to, when it is not the feature's own value: a type other than the
     * feature's owning namespace; its feature that is or redefines {@code f} (the one it sees), and whether
     * the place owns that feature. Null for the feature's own value.
     */
    private Object[] placeOf(Object f, Object place, String change) throws ReflectiveOperationException {
        if (!engine.isKind(f, "Feature"))
            throw new PilotException("notApplicable", change + " applies to a Feature, not a " + engine.metaclassOf(f));
        if (place == null || place == get(f, "owningNamespace")) return null;
        if (!engine.isKind(place, "Type"))
            throw new PilotException("notApplicable", change + ": a value applies in a definition or usage (a Type), not a " + engine.metaclassOf(place));
        editable(place, change);
        Object seen = null;
        for (Object x : list(place, "feature")) {
            if (allRedefined(x).contains(f)) {
                if (get(x, "owningType") == place) return new Object[] {place, x, true};
                if (seen == null) seen = x;
            }
        }
        if (seen == null) throw new PilotException("invalid", change + ": the place has no feature that is, or redefines, the feature");
        return new Object[] {place, seen, false};
    }

    /** The feature and every feature it redefines, directly or indirectly. */
    private List<Object> allRedefined(Object x) throws ReflectiveOperationException {
        List<Object> out = new ArrayList<>();
        out.add(x);
        for (int i = 0; i < out.size(); i++)
            for (Object rd : list(out.get(i), "ownedRedefinition")) {
                Object z = get(rd, "redefinedFeature");
                if (z != null && !out.contains(z)) out.add(z);
            }
        return out;
    }

    /** A reference or a unit in a value must be a Feature (a FeatureReferenceExpression's referent). */
    private void valueTargets(Value v) {
        Object t = v instanceof Ref r ? r.target() : v instanceof Quantity q ? q.unit() : null;
        if (t == null || t instanceof Pending) return;
        if (!engine.isKind(t, "Feature") && !(v instanceof Quantity && engine.isKind(t, "Expression")))
            throw new PilotException("invalid", "createValue: a value refers to a feature (a FeatureReferenceExpression's referent), not a " + metaclassOf(t));
    }

    Object set(String h, String prop, Object valueJson) throws ReflectiveOperationException {
        Edit e = open();
        Object t = engine.target(h);
        if (!(t instanceof Pending)) editable(t, "set");
        String mc = t instanceof Pending p ? e.creations.get(p.index()).metaclass : engine.metaclassOf(t);
        Map<String, Object> entry = EditTable.classEntry(mc);
        if (entry == null) throw new PilotException("failed", "set: " + mc + " is not in the edit table");
        @SuppressWarnings("unchecked") Map<String, Object> aliases = (Map<String, Object>) entry.get("endAliases");
        if (aliases.get(prop) instanceof String a) prop = a;
        @SuppressWarnings("unchecked") Map<String, Object> types = (Map<String, Object>) entry.get("types");
        String ty = String.valueOf(types.get(prop));
        if (((List<?>) entry.get("settable")).contains(prop)) {
            checkValue(mc, prop, ty, valueJson);
            if (prop.equals("declaredName") && !(t instanceof Pending)) renameCheck(t, valueJson);
            if (t instanceof Pending p) {
                e.creations.get(p.index()).props.put(prop, valueJson);
            } else {
                String key = prop;
                e.changes.removeIf(c -> c instanceof SetLive s && s.element() == t && s.prop().equals(key));
                e.changes.add(new SetLive(t, prop, valueJson, false));
            }
        } else if (((List<?>) entry.get("ends")).contains(prop)) {
            if (!(valueJson instanceof Map<?, ?> m) || m.get("@id") == null)
                throw new PilotException("badRequest", "set: " + mc + "::" + prop + " is an element ({\"@id\": handle}), not " + valueJson);
            Object to = engine.target(handleOf(m.get("@id")));
            String tmc = to instanceof Pending p ? e.creations.get(p.index()).metaclass : engine.metaclassOf(to);
            if (!conforms(tmc, ty)) throw new PilotException("invalid", "set: " + mc + "::" + prop + " is a " + ty + ", not a " + tmc);
            if (t instanceof Pending p) {
                e.creations.get(p.index()).ends.put(prop, to);
            } else {
                String key = prop;
                e.changes.removeIf(c -> c instanceof SetLive s && s.element() == t && s.prop().equals(key));
                e.changes.add(new SetLive(t, prop, to, true));
            }
        } else {
            throw new PilotException("invalid", "set: " + mc + " sets no " + prop
                + " (derived properties, those the backend manages, a relationship's source end and the containment properties are not set)");
        }
        return null;
    }

    /** setDeclaredName's precondition: a name, not one another member of the owning namespace has. */
    private void renameCheck(Object e, Object valueJson) throws ReflectiveOperationException {
        // An empty name is a name (KerML 8.2.2.3: `''`), and no name is allowed (declaredName is [0..1]): only a
        // name another member has is refused.
        if (valueJson == null) return;
        if (!(valueJson instanceof String name)) throw new PilotException("invalid", "setDeclaredName: the name is not a string");
        Object ns = get(e, "owningNamespace");
        if (ns == null) return;
        for (Object m : list(ns, "ownedMembership")) {
            if (get(m, "memberElement") == e) continue;
            if (name.equals(get(m, "memberName")) || name.equals(get(m, "memberShortName")))
                throw new PilotException("invalid", "setDeclaredName: another member of the owning namespace is named " + name);
        }
    }

    private void checkValue(String mc, String prop, String ty, Object v) {
        List<String> lits = EditTable.literals(ty);
        boolean ok = switch (ty) {
            case "String" -> prop.equals("aliasIds") ? v instanceof List<?> l && l.stream().allMatch(String.class::isInstance) : v == null || v instanceof String;
            case "Boolean" -> v instanceof Boolean;
            case "Integer" -> v instanceof Long;
            case "Real" -> v instanceof Number || v instanceof String s && isFinite(s);
            case "UnlimitedNatural" -> v instanceof Long n && n >= 0 || "*".equals(v);
            default -> lits != null && (v == null || v instanceof String s && lits.contains(s));
        };
        if (!ok) throw new PilotException("badRequest", "set: " + mc + "::" + prop + " is "
            + (lits != null ? "a " + ty + " (" + String.join(", ", lits) + ")" : prop.equals("aliasIds") ? "a list of strings" : "a " + ty) + ", not " + v);
    }

    private static boolean isFinite(String s) {
        try {
            return Double.isFinite(Double.parseDouble(s));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Whether a feature has a value: an owned FeatureValue, or one this edit creates in it. */
    private boolean hasFeatureValue(Object owner, Edit e) throws ReflectiveOperationException {
        if (!(owner instanceof Pending))
            for (Object r : list(owner, "ownedRelationship")) if (engine.isKind(r, "FeatureValue")) return true;
        for (Creation c : e.creations)
            if (java.util.Objects.equals(c.owner, owner) && c.containment.equals("ownedRelationship") && conforms(c.metaclass, "FeatureValue"))
                return true;
        return false;
    }

    Object newOwned(String ownerH, String containment, String metaclass, Map<?, ?> props) throws ReflectiveOperationException {
        Edit e = open();
        String factoryName = switch (containment) {
            case "ownedRelationship" -> "newOwnedRelationship";
            case "ownedRelatedElement" -> "newOwnedRelatedElement";
            default -> throw new PilotException("badRequest", "new: " + containment
                + " is not a containment property an edit creates in (ownedRelationship, ownedRelatedElement)");
        };
        if (!EditTable.factories(containment).contains(metaclass))
            throw new PilotException("invalid", factoryName + ": " + metaclass + " is not created here: "
                + (containment.equals("ownedRelationship") ? "an owned relationship is of a concrete relationship metaclass" : "an owned related element is of a concrete metaclass"));
        Object owner = engine.target(ownerH);
        if (!(owner instanceof Pending)) editable(owner, factoryName);
        String omc = owner instanceof Pending p ? e.creations.get(p.index()).metaclass : engine.metaclassOf(owner);
        if (containment.equals("ownedRelatedElement") && !conforms(omc, "Relationship"))
            throw new PilotException("notApplicable", factoryName + " applies to a Relationship, not a " + omc);
        if (containment.equals("ownedRelationship")) {
            // An owner that becomes the relationship's source end is of that end's type in the metaclass (a Type that
            // owns a specialization is its specific; a subclassification's subclassifier is a Classifier).
            Map<String, Object> entry = EditTable.classEntry(metaclass);
            if (entry != null && entry.get("sourceEnd") instanceof Map<?, ?> s
                    && conforms(omc, (String) s.get("ownerType")) && !conforms(omc, (String) s.get("type")))
                throw new PilotException("invalid", factoryName + ": a " + omc + " that owns a " + metaclass + " is its "
                    + s.get("property") + ", which is a " + s.get("type"));
            // The upper bounds are the backend's to keep: a feature has at most one value.
            if (conforms(metaclass, "FeatureValue") && conforms(omc, "Feature") && hasFeatureValue(owner, e))
                throw new PilotException("invalid", factoryName + ": a Feature has at most one FeatureValue (KerML 8.3.4.10.2), and this one has one");
        }
        int index = e.creations.size();
        String handle = engine.mintPending(new Pending(index));
        Creation c = new Creation(metaclass, owner, containment, handle);
        e.creations.add(c);
        try {
            for (Map.Entry<?, ?> p : props.entrySet()) set(handle, String.valueOf(p.getKey()), p.getValue());
        } catch (PilotException x) {
            e.creations.remove(index);
            engine.markGone(handle);
            throw new PilotException(x.kind(), factoryName + ": " + x.getMessage());
        }
        return handle;
    }

    /** Remove an element of the model (one the edit creates is taken back with discard). */
    Object remove(String h) throws ReflectiveOperationException {
        Edit e = open();
        Object t = engine.target(h);
        if (t instanceof Pending)
            throw new PilotException("invalid", "remove: the element is one the edit creates; take it back with discard");
        editable(t, "remove");
        for (Change c : e.changes) if (c instanceof Remove r && r.element() == t) return null;
        e.changes.add(new Remove(t));
        return null;
    }

    /**
     * The references to an element in the model as it is (an open edit's changes not applied): for each,
     * the element that carries it and the property, as {referrer, property}. References from the
     * relationships the Pilot implies are left out: elaboration makes them again.
     */
    List<Map<String, Object>> referencesTo(String h) throws ReflectiveOperationException {
        Object target = engine.object(h);
        Set<Object> targets = Collections.newSetFromMap(new IdentityHashMap<>());
        targets.add(target);
        // The Pilot keeps one reference under several stored properties (a typing's target, general and
        // type): one entry per referrer, named as the edit table names the end.
        Map<Object, List<String>> names = new IdentityHashMap<>();
        List<Object> order = new ArrayList<>();
        for (Object[] r : references(targets)) {
            if ((Boolean) r[3]) continue;
            if (!names.containsKey(r[0])) order.add(r[0]);
            names.computeIfAbsent(r[0], k -> new ArrayList<>()).add((String) r[1]);
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object o : order) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("referrer", engine.handleFor(o));
            m.put("property", endName((String) call(call(o, "eClass"), "getName"), names.get(o)));
            out.add(m);
        }
        return out;
    }

    /**
     * Of the stored properties that hold one reference, the one an edit sets: an end of the metaclass that
     * is not another end's alias (a typing's type, not general), else an end, else the first.
     */
    @SuppressWarnings("unchecked")
    private static String endName(String metaclass, List<String> held) {
        Map<String, Object> entry = EditTable.classEntry(metaclass);
        if (entry == null) return held.get(0);
        List<String> ends = (List<String>) entry.getOrDefault("ends", List.of());
        Map<String, Object> aliases = (Map<String, Object>) entry.getOrDefault("endAliases", Map.of());
        for (String n : held) if (ends.contains(n) && !aliases.containsKey(n)) return n;
        for (String n : held) if (ends.contains(n)) return n;
        return held.get(0);
    }

    /**
     * The stored references (not containments, not derived) from the model's objects to any of
     * {@code targets}: {referrer, property, target, whether the referrer is part of an implied relationship}.
     * A reference counts under the properties the specification stores for the referrer's metaclass
     * (EditTable's {@code references}); the Pilot also keeps derived values in stored fields (a connection
     * definition's source and target, an owning membership's target), which are not references an edit makes.
     */
    @SuppressWarnings("unchecked")
    private List<Object[]> references(Set<Object> targets) throws ReflectiveOperationException {
        List<Object[]> out = new ArrayList<>();
        for (Object o : contents(engine.inputResources())) {
            Object eClass = call(o, "eClass");
            Map<String, Object> entry = EditTable.classEntry((String) call(eClass, "getName"));
            List<String> stored = entry == null ? null : (List<String>) entry.get("references");
            Set<String> seen = new java.util.HashSet<>();
            for (Object ref : (List<?>) call(eClass, "getEAllReferences")) {
                if (Boolean.TRUE.equals(call(ref, "isContainment")) || Boolean.TRUE.equals(call(ref, "isContainer"))
                    || Boolean.TRUE.equals(call(ref, "isDerived")) || Boolean.TRUE.equals(call(ref, "isTransient"))
                    || Boolean.TRUE.equals(call(ref, "isVolatile"))) continue;
                String name = (String) call(ref, "getName");
                if (stored != null && !stored.contains(name)) continue;
                Object v = call(o, "eGet", ref, false);
                List<?> vs = v instanceof List<?> l ? l : v == null ? List.of() : List.of(v);
                for (Object x : vs) {
                    if (x == null || !targets.contains(x)) continue;
                    if (seen.add(name + "/" + System.identityHashCode(x))) out.add(new Object[] {o, name, x, underImplied(o)});
                }
            }
        }
        return out;
    }

    /** Whether the object is, or is inside, a relationship the Pilot implies. */
    private boolean underImplied(Object o) throws ReflectiveOperationException {
        for (Object x = o; x != null; x = call(x, "eContainer"))
            if (engine.isKind(x, "Relationship") && isImplied(x)) return true;
        return false;
    }

    /** The element that owns the implied relationship {@code o} is part of: what to elaborate again. */
    private Object impliedOwner(Object o) throws ReflectiveOperationException {
        Object top = null;
        for (Object x = o; x != null; x = call(x, "eContainer"))
            if (engine.isKind(x, "Relationship") && isImplied(x)) top = x;
        return top == null ? null : call(top, "eContainer");
    }

    /** What a removal of {@code e} removes: the element, what it contains, and the relationship that owns only it. */
    private Set<Object> removedWith(Object e) throws ReflectiveOperationException {
        Set<Object> out = Collections.newSetFromMap(new IdentityHashMap<>());
        Object top = removalRoot(e);
        out.add(top);
        for (Iterator<?> it = (Iterator<?>) call(top, "eAllContents"); it.hasNext(); ) out.add(it.next());
        return out;
    }

    /**
     * What is detached to remove {@code e}: its owning relationship when that owns only it, else the element. A
     * relationship too: one that is a member (a dependency, a specialization declared on its own) goes with its
     * owning membership; one an element owns directly has no owning relationship.
     */
    private Object removalRoot(Object e) throws ReflectiveOperationException {
        Object owning = get(e, "owningRelationship");
        if (owning != null && list(owning, "ownedRelatedElement").size() == 1) return owning;
        return e;
    }

    /**
     * Remove the elements (one inside another the edit removes is part of that one), then check that no
     * element that stays refers to a removed one. A reference from an implied relationship is not a
     * leftover: its owner is elaborated again ({@code touched}).
     */
    private void removeAll(List<Object> removals, Set<Object> touched) throws ReflectiveOperationException {
        Map<Object, Set<Object>> goneOf = new IdentityHashMap<>();
        for (Object x : removals) goneOf.put(x, removedWith(x));
        Set<Object> gone = Collections.newSetFromMap(new IdentityHashMap<>());
        List<Object> tops = new ArrayList<>();
        for (Object x : removals) {
            boolean inside = false;
            for (Object y : removals) if (y != x && goneOf.get(y).contains(x)) inside = true;
            if (inside) continue;
            tops.add(x);
            gone.addAll(goneOf.get(x));
        }
        Class<?> util = loader.loadClass("org.eclipse.emf.ecore.util.EcoreUtil");
        Class<?> eObject = loader.loadClass("org.eclipse.emf.ecore.EObject");
        for (Object x : tops) {
            Object owner = call(removalRoot(x), "eContainer");
            if (owner != null) touched.add(owner);
            util.getMethod("remove", eObject).invoke(null, removalRoot(x));
        }
        touched.removeAll(gone);
        for (Object[] r : references(gone)) {
            if ((Boolean) r[3]) {
                Object o = impliedOwner(r[0]);
                if (o != null) touched.add(o);
                continue;
            }
            Object by = r[0];
            Object in = engine.isKind(by, "Relationship") ? get(by, "owningRelatedElement") : get(by, "owner");
            throw new PilotException("invalid", "remove: " + describe(r[2]) + " is still referred to, by the " + r[1] + " of a "
                + describe(by) + (in == null ? "" : " in " + describe(in)) + "; a cleanup removes or changes what refers to it");
        }
    }

    private String describe(Object x) throws ReflectiveOperationException {
        Object qn = get(x, "qualifiedName");
        return qn != null ? String.valueOf(qn) : metaclassOf(x);
    }

    Object discard(String h) {
        Edit e = open();
        Object t = engine.target(h);
        int last = e.creations.size() - 1;
        boolean ok = t instanceof Pending p && p.index() == last && !named(e, last);
        if (!ok) throw new PilotException("invalid", "discard: only the element the edit created last, which nothing in the edit names, is taken back");
        e.creations.remove(last);
        engine.markGone(h);
        return null;
    }

    private static boolean named(Edit e, int i) {
        Pending p = new Pending(i);
        for (Creation c : e.creations)
            if (p.equals(c.owner) || c.ends.containsValue(p)) return true;
        for (Change c : e.changes)
            if (c instanceof SetLive s && p.equals(s.value())) return true;
        return false;
    }

    /** The metaclass of a pending element. */
    String pendingMetaclass(Pending p) {
        return edit == null || p.index() >= edit.creations.size() ? null : edit.creations.get(p.index()).metaclass;
    }

    /** The contract's {@code editable()}: the model's own elements always; a user's library package's where the
     *  edit's libraries is user or all; the standard library's where it is all. */
    private void editable(Object e, String change) throws ReflectiveOperationException {
        if (!Boolean.TRUE.equals(get(e, "isLibraryElement"))) return;
        String libraries = edit == null ? "none" : edit.libraries;
        boolean standard = inStandardLibrary(e);
        boolean allowed = standard ? libraries.equals("all") : !libraries.equals("none");
        if (!allowed)
            throw new PilotException("invalid", change + ": an element of " + (standard ? "the standard library" : "a user's library package")
                + " is not edited (the edit's libraries: " + (standard ? "all" : "user or all") + " edits it)");
    }

    /** Whether a library element is in a standard library package (its nearest library package's isStandard). */
    private boolean inStandardLibrary(Object e) throws ReflectiveOperationException {
        for (Object ns = get(e, "owningNamespace"); ns != null; ns = get(ns, "owningNamespace"))
            if (engine.isKind(ns, "LibraryPackage")) return Boolean.TRUE.equals(get(ns, "isStandard"));
        return false;
    }

    private Value value(Object v) {
        if (!(v instanceof Map<?, ?> m)) throw new PilotException("badRequest", "createValue: not a value: " + v);
        if (m.containsKey("integer")) return new Num(false, String.valueOf(m.get("integer")));
        if (m.containsKey("real")) return new Num(true, String.valueOf(m.get("real")));
        if (m.get("boolean") instanceof Boolean b) return new Bool(b);
        if (m.get("string") instanceof String s) return new Str(s);
        if (m.containsKey("null")) return new Null();
        // an element a value refers to is one of the model: one the edit creates is read (Pending) after the commit
        if (m.get("reference") != null) return new Ref(engine.object(handleOf(m.get("reference"))));
        if (m.get("quantity") instanceof Map<?, ?> q) {
            if (!(value(q.get("number")) instanceof Num n)) throw new PilotException("badRequest", "createValue: a quantity's number is a number: " + v);
            if (q.get("unit") == null) throw new PilotException("badRequest", "createValue: a quantity's unit is an element: " + v);
            Object unit = engine.object(handleOf(q.get("unit")));
            return new Quantity(n, unit);
        }
        throw new PilotException("badRequest", "createValue: not a value: " + v);
    }

    private static String handleOf(Object h) {
        return h instanceof Number n ? Long.toString(n.longValue()) : String.valueOf(h);
    }

    // -- check and commit ------------------------------------------------------------------------

    /** What the commit would do, without doing it: its report, or its refusal. The edit stays open. */
    Map<String, Object> check() throws ReflectiveOperationException {
        return run(false);
    }

    /** Apply every change or none; the report. On a refusal nothing changes and the edit stays open. */
    Map<String, Object> commit() throws ReflectiveOperationException {
        return run(true);
    }

    private Map<String, Object> run(boolean keep) throws ReflectiveOperationException {
        Edit e = open();
        if (issues == null) issues = validate();
        List<Object> resources = engine.inputResources();
        Set<Object> before = contents(resources);
        Object recorder = loader.loadClass("org.eclipse.emf.ecore.change.util.ChangeRecorder").getConstructor().newInstance();
        // EMF's change recorder cannot record an enumeration attribute that had no value: ending the recording
        // turns the old value back into a literal, and the Pilot's factory refuses null. Those attributes get
        // their new value before the recording, and lose it again on a rollback.
        List<Object[]> unsetEnums = presetUnsetEnums(e);
        call(recorder, "beginRecording", new ArrayList<>(resources));
        Map<Object, Object> oldAdapters = new IdentityHashMap<>();
        Object[] made = new Object[e.creations.size()];
        boolean recording = true;
        try {
            Set<Object> touched = Collections.newSetFromMap(new IdentityHashMap<>());
            List<Object> roots = new ArrayList<>();
            apply(e, made, touched, roots, recorder);
            elaborate(touched, roots, oldAdapters);
            clearCaches(resources);
            List<Object[]> moves = moveRedefinitions(before, resources, oldAdapters);
            Set<Object> after = contents(resources);
            List<Map<String, Object>> now = validate();
            Map<String, Object> report = new LinkedHashMap<>();
            report.put("textEdits", List.of());
            List<String> created = new ArrayList<>();
            List<String> removed = new ArrayList<>();
            for (Object o : before) if (!after.contains(o) && engine.isKind(o, "Element")) removed.add(elementIdOf(o));
            // a pending handle denotes the element created for it before the new elements get their handles
            if (keep) for (int i = 0; i < made.length; i++) engine.resolvePending(e.creations.get(i).handle, made[i]);
            if (keep) for (Object o : after) if (!before.contains(o) && engine.isKind(o, "Element")) created.add(engine.handleFor(o));
            report.put("created", created);
            report.put("removed", removed);
            report.put("findings", findings(issues, now));
            List<Map<String, Object>> moved = new ArrayList<>();
            for (Object[] m : moves) {
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("referrer", engine.handleFor(m[0]));
                entry.put("property", "redefinedFeature");
                entry.put("oldTarget", engine.handleFor(m[1]));
                // from check, an element the commit creates has no handle yet (as `created` is empty)
                entry.put("newTarget", keep || before.contains(m[2]) ? engine.handleFor(m[2]) : null);
                moved.add(entry);
            }
            report.put("moved", moved);
            if (keep) {
                call(recorder, "dispose");  // the changes stay: the recording ends without consolidating what it holds
                recording = false;
                for (Object o : before) if (!after.contains(o)) engine.markGoneObject(o);
                edit = null;
                issues = now;
            } else {
                rollBack(recorder, oldAdapters, resources);
                recording = false;
                unset(unsetEnums);
            }
            return report;
        } catch (Throwable t) {
            // Undo, and keep what went wrong in front: a rollback that fails too is attached to it.
            if (recording) {
                recording = false;
                try {
                    rollBack(recorder, oldAdapters, resources);
                    unset(unsetEnums);
                } catch (Throwable r) {
                    t.addSuppressed(r);
                }
            }
            throw t;
        } finally {
            if (recording) {
                rollBack(recorder, oldAdapters, resources);
                unset(unsetEnums);
            }
        }
    }

    /**
     * Give each enumeration attribute without a value that the edit sets its new value now, before the
     * recording: {element, attribute} for each, to unset again on a rollback.
     */
    private List<Object[]> presetUnsetEnums(Edit e) throws ReflectiveOperationException {
        List<Object[]> out = new ArrayList<>();
        Class<?> eenum = loader.loadClass("org.eclipse.emf.ecore.EEnum");
        for (Change c : e.changes) {
            if (!(c instanceof SetLive s) || s.end() || s.value() == null) continue;
            Object f = feature(s.element(), s.prop());
            if (f == null || !eenum.isInstance(call(f, "getEType"))) continue;
            if (call(s.element(), "eGet", f) != null) continue;
            setProperty(s.element(), s.prop(), s.value());
            out.add(new Object[] {s.element(), f});
        }
        return out;
    }

    private void unset(List<Object[]> attributes) throws ReflectiveOperationException {
        for (Object[] a : attributes) call(a[0], "eUnset", a[1]);
    }

    /**
     * The contract's one exception to references staying on their elements: for each redefinition the edit created,
     * a feature g of a type T redefining a feature F, each redefinition of F by a feature of a type that specializes
     * T, where F is no longer inherited, comes to redefine g (redefinition takes the redefined feature out of what
     * is inherited). The types whose redefinitions moved are elaborated again. {referrer, from, to} for each.
     */
    private List<Object[]> moveRedefinitions(Set<Object> before, List<Object> resources, Map<Object, Object> oldAdapters)
            throws ReflectiveOperationException {
        List<Object[]> out = new ArrayList<>();
        Set<Object> now = contents(resources);
        List<Object> redefinitions = new ArrayList<>();
        for (Object o : now) if (engine.isKind(o, "Redefinition") && !isImplied(o)) redefinitions.add(o);
        Set<Object> retouched = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Object created : redefinitions) {
            if (before.contains(created)) continue;
            Object f = get(created, "redefinedFeature"), g = get(created, "redefiningFeature");
            Object t = g == null ? null : get(g, "owningType");
            if (f == null || t == null) continue;
            for (Object r : redefinitions) {
                if (r == created || !before.contains(r) || get(r, "redefinedFeature") != f) continue;
                Object rf = get(r, "redefiningFeature");
                Object rt = rf == null ? null : get(rf, "owningType");
                if (rt == null || rt == t || !Boolean.TRUE.equals(call(rt, "specializes", t))) continue;
                if (list(rt, "inheritedFeature").contains(f)) continue;
                set(r, "redefinedFeature", g);
                out.add(new Object[] {r, f, g});
                retouched.add(rt);
            }
        }
        if (!retouched.isEmpty()) {
            elaborate(retouched, List.of(), oldAdapters);
            clearCaches(resources);
        }
        return out;
    }

    /** Undo what the recorder recorded, and give the touched elements their adapters back. */
    private void rollBack(Object recorder, Map<Object, Object> oldAdapters, List<Object> resources) throws ReflectiveOperationException {
        Object description = call(recorder, "endRecording");
        call(description, "apply");
        call(recorder, "dispose");
        for (Map.Entry<Object, Object> a : oldAdapters.entrySet()) {
            @SuppressWarnings("unchecked") List<Object> adapters = (List<Object>) call(a.getKey(), "eAdapters");
            adapters.removeIf(elementAdapterClass::isInstance);
            if (a.getValue() != null) adapters.add(a.getValue());
        }
        clearCaches(resources);
    }

    /** Take the recorder off a new element and everything in it. */
    private void stopRecording(Object recorder, Object element) throws ReflectiveOperationException {
        ((List<?>) call(element, "eAdapters")).remove(recorder);
        for (java.util.Iterator<?> it = (java.util.Iterator<?>) call(element, "eAllContents"); it.hasNext(); )
            ((List<?>) call(it.next(), "eAdapters")).remove(recorder);
    }

    /** Apply the records to the model: elements created and put in place, properties and ends set, values given. */
    private void apply(Edit e, Object[] made, Set<Object> touched, List<Object> roots, Object recorder) throws ReflectiveOperationException {
        for (int i = 0; i < made.length; i++) made[i] = create(e.creations.get(i).metaclass);
        java.util.function.Function<Object, Object> live = t -> t instanceof Pending p ? made[p.index()] : t;
        for (int i = 0; i < made.length; i++) {
            Creation c = e.creations.get(i);
            for (Map.Entry<String, Object> p : c.props.entrySet()) setProperty(made[i], p.getKey(), p.getValue());
            for (Map.Entry<String, Object> p : c.ends.entrySet()) set(made[i], p.getKey(), live.apply(p.getValue()));
        }
        for (int i = 0; i < made.length; i++) {
            Creation c = e.creations.get(i);
            Object owner = live.apply(c.owner);
            list(owner, c.containment).add(made[i]);
            // a new element is elaborated on its own: what it is put in keeps its elaboration (its caches are cleared)
            if (!(c.owner instanceof Pending)) roots.add(made[i]);
        }
        // What happens inside a new element needs no record: a rollback takes it out whole, through the recorded
        // change to its owner. And EMF's recorder cannot record an enumeration attribute that had no value (a
        // parameter's direction, set as the element is completed): ending the recording would fail.
        for (int i = 0; i < made.length; i++) if (!(e.creations.get(i).owner instanceof Pending)) stopRecording(recorder, made[i]);
        List<Object> fresh = new ArrayList<>();  // the new elements' tops, in the order made
        for (int i = 0; i < made.length; i++) {
            Creation c = e.creations.get(i);
            Object owner = live.apply(c.owner);
            if (engine.isKind(made[i], "Relationship") && c.containment.equals("ownedRelationship")) sourceEnd(made[i], owner);
            complete(made[i], c, owner);
            if (c.value != null) giveValue(made[i], c.value, c.isDefault, c.isInitial);
            if (!(c.owner instanceof Pending)) fresh.add(made[i]);
        }
        List<Object> removals = new ArrayList<>();
        for (Change c : e.changes) {
            if (c instanceof OwnValue o) {
                fresh.add(giveValue(o.feature(), o.value(), o.isDefault(), o.isInitial()));
                touched.add(o.feature());
            } else if (c instanceof Override o) {
                Object member = create(metaclassOf(o.redefined()));
                Object redefinition = create("Redefinition");
                set(redefinition, "redefinedFeature", o.redefined());
                set(redefinition, "redefiningFeature", member);
                list(member, "ownedRelationship").add(redefinition);
                giveValue(member, o.value(), o.isDefault(), o.isInitial());
                Object membership = create("FeatureMembership");
                list(membership, "ownedRelatedElement").add(member);
                list(o.place(), "ownedRelationship").add(membership);
                roots.add(membership);
                fresh.add(membership);
            } else if (c instanceof ClearValue x) {
                Object fv = featureValue(x.feature());
                if (fv != null) list(x.feature(), "ownedRelationship").remove(fv);
                touched.add(x.feature());
            } else if (c instanceof Remove r) {
                removals.add(r.element());
            } else if (c instanceof SetLive s) {
                if (s.end()) set(s.element(), s.prop(), live.apply(s.value()));
                else setProperty(s.element(), s.prop(), s.value());
                // names do not change what elaboration implies; anything else does, for the element and, for a
                // relationship, for the element that owns it
                if (!NAMES.contains(s.prop())) {
                    touched.add(s.element());
                    if (engine.isKind(s.element(), "Relationship") && get(s.element(), "owningRelatedElement") != null)
                        touched.add(get(s.element(), "owningRelatedElement"));
                }
            }
        }
        if (!removals.isEmpty()) removeAll(removals, touched);
        postProcess(fresh);
        // What the edit gave explicitly stands over the notation's defaults: the post-processors overwrite some
        // properties whatever was written (a parameter's direction, isEnd, a variation's isAbstract, ...).
        for (int i = 0; i < made.length; i++)
            for (Map.Entry<String, Object> p : e.creations.get(i).props.entrySet()) setProperty(made[i], p.getKey(), p.getValue());
    }

    /**
     * Complete the new elements as the Pilot's parser completes the elements it reads, with its own parser
     * post-processors, each element after the one owning it: a usage's composite default, a default
     * multiplicity, a parameter's direction, an end feature's {@code isEnd}, a relationship's ends. The
     * post-processors also undo the textual notation's escapes in names, strings and comment bodies; an edit
     * gives them as they are, so the text properties are put back as given. Run after the edit's own checks,
     * so what the contract refuses (a required end left out) stays refused. First, the elements the Pilot's
     * grammar adds where no post-processor does: a port definition's conjugated port definition, and an
     * individual definition's empty multiplicity.
     */
    private void postProcess(List<Object> fresh) throws ReflectiveOperationException {
        Class<?> elementClass = loader.loadClass("org.omg.sysml.lang.sysml.Element");
        Method factory = loader.loadClass("org.omg.sysml.xtext.postprocessing.SysMLParserPostProcessorFactory")
            .getMethod("getPostProcessor", elementClass);
        for (Object top : fresh) {
            List<Object> all = new ArrayList<>(List.of(top));
            for (Iterator<?> it = (Iterator<?>) call(top, "eAllContents"); it.hasNext(); ) all.add(it.next());
            for (Object x : all) grammarMembers(x);
        }
        for (Object top : fresh) {
            List<Object> all = new ArrayList<>(List.of(top));
            for (Iterator<?> it = (Iterator<?>) call(top, "eAllContents"); it.hasNext(); ) all.add(it.next());
            for (Object x : all) {
                if (!elementClass.isInstance(x)) continue;
                Map<Object, Object> texts = new LinkedHashMap<>();
                for (Object a : (List<?>) call(call(x, "eClass"), "getEAllAttributes"))
                    if (String.class.equals(call(call(a, "getEType"), "getInstanceClass"))
                        && !Boolean.TRUE.equals(call(a, "isMany")) && !Boolean.TRUE.equals(call(a, "isDerived"))
                        && !Boolean.TRUE.equals(call(a, "isVolatile")) && Boolean.TRUE.equals(call(a, "isChangeable")))
                        texts.put(a, call(x, "eGet", a));
                Object pp = factory.invoke(null, x);
                if (pp != null) call(pp, "postProcess");
                for (Map.Entry<Object, Object> t : texts.entrySet())
                    if (!java.util.Objects.equals(call(x, "eGet", t.getKey()), t.getValue())) call(x, "eSet", t.getKey(), t.getValue());
            }
        }
    }

    /**
     * The members the Pilot's grammar gives a declaration (SysML 8.2.2.12 Note 1, 8.2.2.9.1): a port definition
     * owns, last, a conjugated port definition with its port conjugation (`ConjugatedPortDefinitionMember`); an
     * individual definition owns, first, an empty multiplicity (`EmptyMultiplicityMember`). Added where the new
     * element has none; the post-processors then fill the conjugation's ends.
     */
    private void grammarMembers(Object x) throws ReflectiveOperationException {
        if (engine.isKind(x, "PortDefinition") && !engine.isKind(x, "ConjugatedPortDefinition")) {
            boolean has = false;
            for (Object r : list(x, "ownedRelationship"))
                for (Object m : list(r, "ownedRelatedElement")) has |= engine.isKind(m, "ConjugatedPortDefinition");
            if (!has) {
                Object conjugated = create("ConjugatedPortDefinition");
                list(conjugated, "ownedRelationship").add(create("PortConjugation"));
                Object membership = create("OwningMembership");
                list(membership, "ownedRelatedElement").add(conjugated);
                list(x, "ownedRelationship").add(membership);
            }
        }
        if (engine.isKind(x, "OccurrenceDefinition") && Boolean.TRUE.equals(get(x, "isIndividual"))) {
            boolean has = false;
            for (Object r : list(x, "ownedRelationship"))
                if (engine.isKind(r, "OwningMembership"))
                    for (Object m : list(r, "ownedRelatedElement")) has |= engine.isKind(m, "Multiplicity");
            if (!has) {
                Object membership = create("OwningMembership");
                list(membership, "ownedRelatedElement").add(create("Multiplicity"));
                list(x, "ownedRelationship").add(0, membership);
            }
        }
    }

    private static final Set<String> NAMES = Set.of("declaredName", "declaredShortName", "aliasIds");

    /** The Pilot's issue codes spelled otherwise than the specification names the rule. */
    private static final Map<String, String> RULE_NAMES = Map.of(
        "validateNamespaceDistinguishablity", "validateNamespaceDistinguishibility");

    /** The ends that relate a relationship to the element owning it, most specific first. */
    private static final List<String> SOURCE_ENDS = List.of("typedFeature", "subsettingFeature", "redefiningFeature",
        "referencingFeature", "crossingFeature", "subclassifier", "specific", "featureOfType", "conjugatedType",
        "typeDisjoined", "featureInverted");

    /**
     * A new relationship owned by an element relates that element at its source end, as a parsed one does (the
     * Pilot stores the typed feature of a typing, the specific type of a specialization): the first of
     * {@link #SOURCE_ENDS} the relationship's metaclass has, where it is unset.
     */
    private void sourceEnd(Object rel, Object owner) throws ReflectiveOperationException {
        for (String end : SOURCE_ENDS) {
            Object f = feature(rel, end);
            if (f == null || Boolean.TRUE.equals(call(f, "isDerived")) || !Boolean.TRUE.equals(call(f, "isChangeable"))) continue;
            if (call(rel, "eGet", f) != null) return;
            Object type = call(f, "getEType");
            if (!Boolean.TRUE.equals(call(type, "isInstance", owner))) continue;
            call(rel, "eSet", f, owner);
            return;
        }
    }

    /**
     * What the specification requires of a new element and the edit left out, refused (as the SysML Toolkit
     * backend refuses it): a membership's one member, a feature membership's owning type, a feature value's
     * one value, a required end or a required text property unset.
     */
    private void complete(Object x, Creation c, Object owner) throws ReflectiveOperationException {
        String mc = c.metaclass;
        if (engine.isKind(x, "OwningMembership") && list(x, "ownedRelatedElement").size() != 1)
            throw new PilotException("invalid", mc + "::ownedMemberElement [1]: the new " + mc + " has " + list(x, "ownedRelatedElement").size() + " owned related elements");
        if (engine.isKind(x, "FeatureMembership") && !engine.isKind(owner, "Type"))
            throw new PilotException("invalid", "FeatureMembership::owningType: a feature membership is owned by a Type");
        if (engine.isKind(x, "FeatureValue") && list(x, "ownedRelatedElement").size() != 1)
            throw new PilotException("invalid", "FeatureValue::value [1]: the new FeatureValue has " + list(x, "ownedRelatedElement").size() + " owned related elements");
        Map<String, Object> entry = EditTable.classEntry(mc);
        if (entry == null) return;
        @SuppressWarnings("unchecked") Map<String, Object> aliases = (Map<String, Object>) entry.get("endAliases");
        List<String> required = new ArrayList<>();
        for (Object p : (List<?>) entry.get("ends")) if (!aliases.containsKey(p)) required.add((String) p);
        for (Object p : (List<?>) entry.get("settable")) if (!"aliasIds".equals(p)) required.add((String) p);
        for (String p : required) {
            Object f = feature(x, p);
            if (f == null || ((Number) call(f, "getLowerBound")).intValue() < 1 || Boolean.TRUE.equals(call(f, "isMany"))) continue;
            if (call(x, "eGet", f) == null) throw new PilotException("invalid", mc + "::" + p + " [1]: the new " + mc + " has none");
        }
    }

    /** Give {@code f} the value as its own, replacing the value it has: the kind as given, else as the value replaced, else bound. */
    private Object giveValue(Object f, Value v, Boolean isDefault, Boolean isInitial) throws ReflectiveOperationException {
        Object old = featureValue(f);
        boolean d = isDefault != null ? isDefault : old != null && Boolean.TRUE.equals(get(old, "isDefault"));
        boolean i = isInitial != null ? isInitial : old != null && Boolean.TRUE.equals(get(old, "isInitial"));
        Object fv = create("FeatureValue");
        set(fv, "isDefault", d);
        set(fv, "isInitial", i);
        list(fv, "ownedRelatedElement").add(expression(v));
        List<Object> rels = list(f, "ownedRelationship");
        int at = old == null ? -1 : rels.indexOf(old);
        if (at >= 0) {
            rels.set(at, fv);
            return fv;
        }
        // where the parser puts a value: before the feature's default multiplicity (a Multiplicity without
        // bounds, which the Pilot adds after the declaration), else last
        for (int k = 0; k < rels.size(); k++) {
            Object r = rels.get(k);
            if (engine.isKind(r, "OwningMembership") && !isImplied(r))
                for (Object m : list(r, "ownedRelatedElement"))
                    if ("Multiplicity".equals(metaclassOf(m))) {
                        rels.add(k, fv);
                        return fv;
                    }
        }
        rels.add(fv);
        return fv;
    }

    /** The feature's own value relationship (not an implied one), or null. */
    private Object featureValue(Object f) throws ReflectiveOperationException {
        for (Object r : list(f, "ownedRelationship"))
            if (engine.isKind(r, "FeatureValue") && !Boolean.TRUE.equals(get(r, "isImplied"))) return r;
        return null;
    }

    // -- values as the Pilot's expressions -------------------------------------------------------

    /** The expression a value is, built as the Pilot's parser builds it from the textual notation. */
    private Object expression(Value v) throws ReflectiveOperationException {
        if (v instanceof Num n) return number(n);
        if (v instanceof Bool b) return literal("LiteralBoolean", b.value());
        if (v instanceof Str s) return literal("LiteralString", s.value());
        if (v instanceof Null) return create("NullExpression");
        if (v instanceof Ref r) return reference(r.target());
        Quantity q = (Quantity) v;
        Object unit = engine.isKind(q.unit(), "Expression") ? copyUnit(q.unit()) : reference(q.unit());
        return operator("[", List.of(number(q.number()), unit));
    }

    private Object number(Num n) throws ReflectiveOperationException {
        BigDecimal d;
        try {
            d = new BigDecimal(n.text());
        } catch (NumberFormatException e) {
            throw new PilotException("badRequest", "createValue: not a number: " + n.text());
        }
        boolean negative = d.signum() < 0;
        BigDecimal magnitude = d.abs();
        Object lit;
        if (!n.real()) {
            BigInteger b;
            try {
                b = magnitude.toBigIntegerExact();
            } catch (ArithmeticException e) {
                throw new PilotException("badRequest", "createValue: not an integer: " + n.text());
            }
            if (b.bitLength() > 31)
                throw new PilotException("refused", "createValue: the Pilot holds an integer literal as a 32-bit integer; " + n.text() + " does not fit");
            lit = literal("LiteralInteger", b.intValue());
        } else {
            lit = literal("LiteralRational", magnitude.doubleValue());
        }
        return negative ? operator("-", List.of(lit)) : lit;
    }

    private Object literal(String metaclass, Object value) throws ReflectiveOperationException {
        Object lit = create(metaclass);
        set(lit, "value", value);
        return lit;
    }

    /** A FeatureReferenceExpression to {@code target}: a Membership of it, and the result parameter. */
    private Object reference(Object target) throws ReflectiveOperationException {
        Object fre = create("FeatureReferenceExpression");
        Object m = create("Membership");
        set(m, "memberElement", target);
        list(fre, "ownedRelationship").add(m);
        resultParameter(fre);
        return fre;
    }

    /** An OperatorExpression: each operand an `in` parameter bound to it, then the result parameter. */
    private Object operator(String op, List<Object> operands) throws ReflectiveOperationException {
        Object oe = create("OperatorExpression");
        set(oe, "operator", op);
        for (Object operand : operands) {
            Object pm = create("ParameterMembership");
            setProperty(pm, "visibility", "private");
            Object param = create("Feature");
            setProperty(param, "direction", "in");
            Object fv = create("FeatureValue");
            list(fv, "ownedRelatedElement").add(operand);
            list(param, "ownedRelationship").add(fv);
            list(pm, "ownedRelatedElement").add(param);
            list(oe, "ownedRelationship").add(pm);
        }
        resultParameter(oe);
        return oe;
    }

    private void resultParameter(Object expression) throws ReflectiveOperationException {
        Object rpm = create("ReturnParameterMembership");
        Object result = create("Feature");
        setProperty(result, "direction", "out");
        list(rpm, "ownedRelatedElement").add(result);
        list(expression, "ownedRelationship").add(rpm);
    }

    /** A unit as written (as findQuantity reads it), built again: references, operators over units, numbers. */
    private Object copyUnit(Object e) throws ReflectiveOperationException {
        if (engine.isKind(e, "FeatureReferenceExpression")) return reference(get(e, "referent"));
        if (engine.isKind(e, "LiteralInteger")) return literal("LiteralInteger", get(e, "value"));
        if (engine.isKind(e, "LiteralRational")) return literal("LiteralRational", get(e, "value"));
        if (engine.isKind(e, "OperatorExpression")) {
            List<Object> operands = new ArrayList<>();
            for (Object a : list(e, "argument")) operands.add(copyUnit(a));
            return operator((String) get(e, "operator"), operands);
        }
        throw new PilotException("refused", "createValue: a unit written as a " + metaclassOf(e) + " is not written again (references, operators over units and numbers are)");
    }

    // -- elaboration ---------------------------------------------------------------------------

    /**
     * Elaborate the touched elements again, as the Pilot elaborates a model: each, with everything it owns (an
     * element and its multiplicity and value share implicit featuring types, which elaboration makes once per
     * subtree), loses its implied relationships (and the memberships of its implied binding connectors), gets
     * a fresh adapter (its element id kept; the old adapter kept in {@code oldAdapters} for a rollback) and is
     * transformed with its implicit relationships inserted again. New elements are elaborated on their own.
     */
    private void elaborate(Set<Object> touched, List<Object> roots, Map<Object, Object> oldAdapters) throws ReflectiveOperationException {
        boolean implied = engine.elaborated();
        Class<?> elementClass = loader.loadClass("org.omg.sysml.lang.sysml.Element");
        Class<?> util = loader.loadClass("org.omg.sysml.util.ElementUtil");
        Method transform = util.getMethod("transform", elementClass);
        Method transformAll = util.getMethod("transformAll", elementClass, boolean.class);
        // The elements to elaborate: the touched ones, and the new ones (a new relationship stands for the
        // elements it owns: the Pilot elaborates elements, and an element what its relationships own).
        List<Object> tops = new ArrayList<>();
        for (Object x : touched) if (inModel(x)) tops.add(x);
        for (Object r : roots) {
            if (!engine.isKind(r, "Relationship")) {
                tops.add(r);
                continue;
            }
            List<Object> rels = new ArrayList<>(List.of(r));
            for (int i = 0; i < rels.size(); i++)
                for (Object e : list(rels.get(i), "ownedRelatedElement")) {
                    if (engine.isKind(e, "Relationship")) rels.add(e);
                    else tops.add(e);
                }
        }
        for (Object x : tops) {
            List<Object> subtree = owned(x);
            for (Object y : subtree) {
                if (implied) {
                    List<Object> rels = list(y, "ownedRelationship");
                    for (Object r : new ArrayList<>(rels)) if (isImplied(r)) rels.remove(r);
                }
                freshAdapter(y, oldAdapters);
            }
            // In the order the Pilot reads a model: a value expression first. Its transformation transforms the
            // feature it is the value of, which computes its featuring types, and the expression takes them;
            // transformed the other way round, the feature's (its derived isVariable) transforms the expression
            // before it has featuring types, and the expression gets none. Then the implied relationships are
            // inserted from the top.
            for (Object y : subtree)
                if (engine.isKind(y, "Expression") && engine.isKind(call(y, "eContainer"), "FeatureValue")) transform.invoke(null, y);
        }
        for (Object x : tops) transformAll.invoke(null, x, implied);
    }

    /** The element and the elements it owns, through relationships that are not implied, at any depth. */
    private List<Object> owned(Object x) throws ReflectiveOperationException {
        List<Object> out = new ArrayList<>();
        out.add(x);
        for (int i = 0; i < out.size(); i++)
            for (Object r : list(out.get(i), "ownedRelationship")) {
                if (isImplied(r)) continue;
                for (Object e : list(r, "ownedRelatedElement")) out.add(e);
            }
        return out;
    }

    /** An implied relationship, or the membership of an implied binding connector (which the Pilot does not flag). */
    private boolean isImplied(Object r) throws ReflectiveOperationException {
        if (Boolean.TRUE.equals(get(r, "isImplied"))) return true;
        if (!engine.isKind(r, "OwningMembership")) return false;
        for (Object m : list(r, "ownedRelatedElement"))
            if (engine.isKind(m, "BindingConnector") && Boolean.TRUE.equals(get(m, "isImplied"))) return true;
        return false;
    }

    private void freshAdapter(Object x, Map<Object, Object> oldAdapters) throws ReflectiveOperationException {
        Class<?> util = loader.loadClass("org.omg.sysml.util.ElementUtil");
        Class<?> elementClass = loader.loadClass("org.omg.sysml.lang.sysml.Element");
        String id = (String) util.getMethod("getElementIdOf", elementClass).invoke(null, x);
        @SuppressWarnings("unchecked") List<Object> adapters = (List<Object>) call(x, "eAdapters");
        if (!oldAdapters.containsKey(x)) oldAdapters.put(x, adapters.stream().filter(elementAdapterClass::isInstance).findFirst().orElse(null));
        adapters.removeIf(elementAdapterClass::isInstance);
        util.getMethod("setElementIdOf", elementClass, String.class).invoke(null, x, id);
    }

    private boolean inModel(Object x) throws ReflectiveOperationException {
        return call(x, "eResource") != null;
    }

    /** Clear every model element's adapter caches (inherited memberships, types, names...). */
    private void clearCaches(List<Object> resources) throws ReflectiveOperationException {
        for (Object o : contents(resources)) {
            for (Object a : (List<?>) call(o, "eAdapters"))
                if (elementAdapterClass.isInstance(a)) call(a, "clearCaches");
        }
    }

    private Set<Object> contents(List<Object> resources) throws ReflectiveOperationException {
        Set<Object> out = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Object r : resources)
            for (Iterator<?> it = (Iterator<?>) call(r, "getAllContents"); it.hasNext(); ) out.add(it.next());
        return out;
    }

    // -- validation ----------------------------------------------------------------------------

    /** The validator's issues on the model's resources: rule (the issue's code), severity, message, element. */
    private List<Map<String, Object>> validate() throws ReflectiveOperationException {
        List<Map<String, Object>> out = new ArrayList<>();
        Class<?> checkMode = loader.loadClass("org.eclipse.xtext.validation.CheckMode");
        Object all = checkMode.getField("ALL").get(null);
        Object never = loader.loadClass("org.eclipse.xtext.util.CancelIndicator").getField("NullImpl").get(null);
        for (Object r : engine.inputResources()) {
            Object provider = call(r, "getResourceServiceProvider");
            if (provider == null) continue;
            Object validator = call(provider, "getResourceValidator");
            for (Object issue : (List<?>) call(validator, "validate", r, all, never)) {
                Map<String, Object> m = new LinkedHashMap<>();
                String code = String.valueOf(call(issue, "getCode"));
                m.put("rule", RULE_NAMES.getOrDefault(code, code));
                m.put("severity", String.valueOf(call(issue, "getSeverity")));
                m.put("message", String.valueOf(call(issue, "getMessage")));
                Object uri = call(issue, "getUriToProblem");
                Object at = uri == null ? null : call(r, "getEObject", call(uri, "fragment"));
                m.put("at", at);
                out.add(m);
            }
        }
        return out;
    }

    /** The issues after that were not there before (by rule, severity and message), as the report's findings. */
    private List<Map<String, Object>> findings(List<Map<String, Object>> was, List<Map<String, Object>> now) {
        Map<String, Integer> count = new HashMap<>();
        for (Map<String, Object> m : was) count.merge(key(m), 1, Integer::sum);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> m : now) {
            String k = key(m);
            Integer n = count.get(k);
            if (n != null && n > 0) {
                count.put(k, n - 1);
                continue;
            }
            Map<String, Object> f = new LinkedHashMap<>();
            f.put("rule", m.get("rule"));
            f.put("element", m.get("at") == null ? null : engine.handleFor(m.get("at")));
            f.put("message", m.get("message"));
            f.put("severity", m.get("severity"));
            out.add(f);
        }
        return out;
    }

    private static String key(Map<String, Object> m) {
        return m.get("rule") + "\n" + m.get("severity") + "\n" + m.get("message");
    }

    /** Forget the validation of the model as it was (the model changed). */
    void modelChanged() {
        issues = null;
    }

    // -- EMF by reflection -----------------------------------------------------------------------

    private Object create(String metaclass) throws ReflectiveOperationException {
        Object eClass = call(pkg, "getEClassifier", metaclass);
        if (eClass == null || !loader.loadClass("org.eclipse.emf.ecore.EClass").isInstance(eClass))
            throw new PilotException("refused", "the Pilot has no metaclass " + metaclass);
        if (Boolean.TRUE.equals(call(eClass, "isAbstract")))
            throw new PilotException("invalid", metaclass + " is abstract: an element is of a concrete metaclass");
        return call(factory, "create", eClass);
    }

    private Object feature(Object o, String prop) throws ReflectiveOperationException {
        return call(call(o, "eClass"), "getEStructuralFeature", prop);
    }

    private Object get(Object o, String prop) throws ReflectiveOperationException {
        Object f = feature(o, prop);
        return f == null ? null : call(o, "eGet", f);
    }

    @SuppressWarnings("unchecked")
    private List<Object> list(Object o, String prop) throws ReflectiveOperationException {
        Object f = feature(o, prop);
        if (f == null) throw new PilotException("failed", metaclassOf(o) + " has no property " + prop);
        return (List<Object>) call(o, "eGet", f);
    }

    /** Set a property to an EMF value as it is (an element, a Boolean, an int, a string). */
    private void set(Object o, String prop, Object value) throws ReflectiveOperationException {
        Object f = feature(o, prop);
        if (f == null) throw new PilotException("failed", metaclassOf(o) + " has no property " + prop);
        call(o, "eSet", f, value);
    }

    /** Set a property from its JSON value: converted to the attribute's type (enumeration literals by name). */
    private void setProperty(Object o, String prop, Object json) throws ReflectiveOperationException {
        Object f = feature(o, prop);
        if (f == null) throw new PilotException("failed", metaclassOf(o) + " has no property " + prop);
        Object type = call(f, "getEType");
        Class<?> c = (Class<?>) call(type, "getInstanceClass");
        Object v = json;
        if (loader.loadClass("org.eclipse.emf.ecore.EEnum").isInstance(type)) {
            if (json == null) {
                call(o, "eUnset", f);
                return;
            }
            Object lit = call(type, "getEEnumLiteralByLiteral", String.valueOf(json));
            if (lit == null) throw new PilotException("badRequest", prop + ": no literal " + json);
            v = call(lit, "getInstance");
        } else if (Boolean.TRUE.equals(call(f, "isMany"))) {
            @SuppressWarnings("unchecked") List<Object> l = (List<Object>) call(o, "eGet", f);
            l.clear();
            if (json instanceof List<?> items) l.addAll(items);
            return;
        } else if (json instanceof Number n && (c == int.class || c == Integer.class)) {
            v = n.intValue();
        } else if (json instanceof Number n && (c == double.class || c == Double.class)) {
            v = n.doubleValue();
        } else if (json instanceof String s && (c == double.class || c == Double.class)) {
            v = Double.parseDouble(s);
        } else if ("*".equals(json) && (c == int.class || c == Integer.class)) {
            v = -1;
        }
        call(o, "eSet", f, v);
    }

    private String metaclassOf(Object o) {
        try {
            return engine.metaclassOf(o);
        } catch (ReflectiveOperationException e) {
            return String.valueOf(o);
        }
    }

    private String elementIdOf(Object o) throws ReflectiveOperationException {
        Class<?> elementClass = loader.loadClass("org.omg.sysml.lang.sysml.Element");
        return (String) loader.loadClass("org.omg.sysml.util.ElementUtil").getMethod("getElementIdOf", elementClass).invoke(null, o);
    }

    /** Whether the metaclass {@code mc} is {@code general} or specializes it (the Pilot's metamodel). */
    private boolean conforms(String mc, String general) throws ReflectiveOperationException {
        Object c = call(pkg, "getEClassifier", mc);
        Object g = call(pkg, "getEClassifier", general);
        if (c == null || g == null) return false;
        return c == g || Boolean.TRUE.equals(call(g, "isSuperTypeOf", c));
    }

    /** Call the public method {@code name} of {@code target} that takes these arguments. */
    private Object call(Object target, String name, Object... args) throws ReflectiveOperationException {
        Method m = method(target.getClass(), name, args);
        try {
            return m.invoke(target, args);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof PilotException p) throw p;
            throw e;
        }
    }

    private Method method(Class<?> c, String name, Object[] args) throws NoSuchMethodException {
        String key = c.getName() + "#" + name + "/" + args.length;
        List<Method> candidates = methods.computeIfAbsent(key, k -> {
            List<Method> l = new ArrayList<>();
            for (Method m : c.getMethods()) if (m.getName().equals(name) && m.getParameterCount() == args.length) l.add(m);
            return l;
        });
        for (Method m : candidates) {
            Class<?>[] p = m.getParameterTypes();
            boolean ok = true;
            for (int i = 0; i < p.length && ok; i++) ok = accepts(p[i], args[i]);
            if (ok) {
                m.setAccessible(true);
                return m;
            }
        }
        throw new NoSuchMethodException(c.getName() + "." + name + " taking " + args.length + " argument(s)");
    }

    private static boolean accepts(Class<?> p, Object a) {
        if (a == null) return !p.isPrimitive();
        if (p.isPrimitive()) {
            return p == boolean.class && a instanceof Boolean || p == int.class && a instanceof Integer
                || p == long.class && a instanceof Long || p == double.class && a instanceof Double;
        }
        return p.isInstance(a);
    }
}
