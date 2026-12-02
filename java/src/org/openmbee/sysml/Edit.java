package org.openmbee.sysml;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openmbee.sysml.classes.ClassMap;
import org.openmbee.sysml.classes.EditTable;
import org.openmbee.sysml.classes.Feature;
import org.openmbee.sysml.classes.FeatureMembership;
import org.openmbee.sysml.classes.OwningMembership;
import org.openmbee.sysml.classes.Type;

/**
 * An open edit on a model ({@link Model#edit()}): it collects changes; {@link #check()} reports what
 * committing them would do, {@link #commit()} applies all of them or none, {@link #abort()} drops them. One
 * edit is open per model at a time, and reads during it see the model as it was before it.
 *
 * <pre>{@code
 * EditReport report = model.edit(e -> {
 *     e.createValue(vehicle, mass, new Quantity(1500, kilogram));   // Vehicle's own mass
 *     e.createValue(car, mass, 1800);                               // car's mass, which car inherits
 *     e.set(vehicle, "declaredName", "Truck");
 * });
 * }</pre>
 *
 * <p>Each change is also a method of the element it is called on, into the model's open edit, or into an
 * edit given as the last argument; with neither it throws {@link NoOpenEditException}. A property's setter
 * is the change {@link #set} on the model's open edit:
 *
 * <pre>{@code
 * model.edit(e -> {
 *     car.createValue(mass, 1800);          // or: mass.createValueIn(car, 1800)
 *     vehicle.setDeclaredName("Truck");
 * });
 * }</pre>
 *
 * <p>Creating elements: {@link #newOwnedRelationship} on any element and {@link #newOwnedRelatedElement} on a
 * relationship create what an element owns, as the specification stores it, with the new element's
 * properties; {@link #createMember} creates a member and its membership in one call. What each metaclass sets
 * and creates is the contract's table (edit-metamodel.json). A new element is pending until the edit
 * commits: changes may name it (set its properties, create in it, refer to it), and reading it throws
 * {@link PendingException}. After the commit it is the element created; after an abort, gone
 * ({@link GoneException}).
 *
 * <p>Values are data, never text: an integer ({@code Integer}, {@code Long}, {@code BigInteger}, ...), a
 * real ({@code Double} or {@code Float}, written as its shortest round-trip text; {@code BigDecimal},
 * written exactly), a {@code Boolean}, a {@code String}, null, a {@link Quantity}, or an element (a reference
 * to a feature). After a commit every element held before it is the same element, or is gone.
 *
 * <p>The changes throw {@link RefusedException} where the contract refuses them, {@link NotAnsweredException}
 * where the backend cannot make them, {@link GoneException} for an element not in the model any more, and
 * {@link IllegalArgumentException} for an argument of the wrong kind (an element of another model, a
 * property the metaclass does not set, a value of the wrong type).
 */
public final class Edit {
    private final Model model;
    private final EditBackend backend;
    private boolean open = true;
    private EditReport report;
    private final Libraries libraries;
    /** The handles of the elements the edit removes (with what they own): a cleanup is not called for a
     *  reference from one of them, and a removal inside one is not staged again. */
    private final java.util.Set<String> removing = new java.util.HashSet<>();

    Edit(Model model, EditBackend backend, Libraries libraries) {
        this.model = model;
        this.backend = backend;
        this.libraries = libraries == null ? Libraries.NONE : libraries;
        backend.editBegin(this.libraries);
        model.openEdit(this);
    }

    /** The edit a change called on {@code element} goes into: {@code edit} if given (an edit of the
     *  element's model), else the model's open edit. */
    static Edit of(Element element, Edit edit, String where) {
        Model model = element.$model();
        if (edit != null) {
            if (edit.model != model)
                throw new IllegalArgumentException(where + ": an edit of this element's model, not of another model");
            return edit;
        }
        if (!(model.backend() instanceof EditBackend))
            throw new ReadOnlyException(where + ": " + model.backend().getClass().getSimpleName() + ": this backend does not edit");
        Edit open = model.openEdit();
        if (open == null)
            throw new NoOpenEditException(where + ": no edit is open on the model; open one (model.edit()) or pass an edit");
        return open;
    }

    /** The model this edit changes. */
    public Model model() {
        return model;
    }

    /** Which libraries this edit may change ({@link Model#edit(Libraries)}): none, the model's own elements only
     *  (the default); user, a user's library packages too; all, the standard library too. */
    public Libraries libraries() {
        return libraries;
    }

    /** Whether the edit is open: until it commits or aborts. A refused commit leaves it open. */
    public boolean isOpen() {
        return open;
    }

    /** The report of this edit's commit; null until it commits, and after an abort. */
    public EditReport report() {
        return report;
    }

    // -- the changes ------------------------------------------------------------------------------

    /** {@link #createValue(Element, Element, Object, Boolean, Boolean)} keeping the kind of the value
     *  replaced (bound for a new value). */
    public void createValue(Element ctx, Element feature, Object value) {
        createValue(ctx, feature, value, null, null);
    }

    /**
     * In the namespace {@code ctx} (the context), give {@code feature} the value, replacing the one there;
     * only the value clause changes. {@code ctx} the feature's owner: the feature's own value. {@code ctx} a
     * definition or usage that has the feature (owned or inherited): the context's member that redefines the
     * feature takes the value, or a new one is added ({@code attribute :>> mass = 1800;}).
     *
     * @param ctx the context
     * @param feature the feature
     * @param value the value (see the class comment for the kinds of value)
     * @param isDefault whether the value is a default ({@code default =}); null keeps the kind of the value
     *     replaced (false for a new value)
     * @param isInitial whether the value is initial ({@code :=}); null keeps the kind of the value replaced
     *     (false for a new value)
     */
    public void createValue(Element ctx, Element feature, Object value, Boolean isDefault, Boolean isInitial) {
        requireOpen();
        String c = handle(ctx, "createValue");
        String h = handle(feature, "createValue");
        backend.editCreateValue(h, Json.write(value(value)), isDefault, isInitial, c);
    }

    /**
     * In the namespace {@code ctx} (the context), remove {@code feature}'s value: its own value when
     * {@code ctx} is its owner, else the value of the context's member that redefines it, which stays as a
     * redefinition without a value. Where there is no such value, nothing changes.
     */
    public void clearValue(Element ctx, Element feature) {
        requireOpen();
        String c = handle(ctx, "clearValue");
        backend.editClearValue(handle(feature, "clearValue"), c);
    }

    /**
     * Set a property of {@code element}, by its specification name: what its setter does
     * ({@code element.setDeclaredName("Truck")}, {@code typing.setType(engine)}). A settable property takes
     * a {@code String}, a {@code Boolean}, a number, an enumeration literal's name, or null where its
     * multiplicity allows ({@code aliasIds}: a list of strings); an end takes an element, which may be one
     * the edit creates, and is also set by the name of an end it redefines. Renaming an element of the
     * model makes the references to it follow.
     *
     * @throws IllegalArgumentException where the element's metaclass does not set the property
     *     (edit-metamodel.json), or the value is not of its type
     */
    public void set(Element element, String property, Object value) {
        requireOpen();
        String h = handle(element, "set");
        String mc = element.$metaclass();
        if (!EditTable.settable(mc, property))
            throw new IllegalArgumentException(mc + "." + property + " is not set through an edit (edit-metamodel.json)");
        backend.editSet(h, property, Json.write(data(value, "set " + property)));
    }

    /** {@link #newOwnedRelationship(Element, java.lang.Class, Map)} without properties. */
    public <T extends Element> T newOwnedRelationship(Element owner, java.lang.Class<T> metaclass) {
        return newOwnedRelationship(owner, metaclass, Map.of());
    }

    /**
     * Create a relationship {@code owner} owns (its new last ownedRelationship): a membership, a typing, a
     * specialization, an import. Pending until the commit; a structure the edit leaves incomplete (a
     * membership without its member) is refused at the commit.
     *
     * @param owner the element that owns the new relationship
     * @param metaclass a concrete relationship metaclass ({@code FeatureTyping.class})
     * @param properties values of the new relationship's settable properties and ends, as {@link #set} takes
     *     them; null for none
     * @return the new relationship, pending until the commit
     */
    public <T extends Element> T newOwnedRelationship(Element owner, java.lang.Class<T> metaclass, Map<String, ?> properties) {
        String mc = metaclassName(metaclass, "newOwnedRelationship");
        if (!EditTable.NEW_OWNED_RELATIONSHIP.contains(mc))
            throw new IllegalArgumentException("newOwnedRelationship: " + mc + " is not a concrete relationship metaclass");
        return newOwned(owner, "ownedRelationship", metaclass, mc, properties, "newOwnedRelationship");
    }

    /** {@link #newOwnedRelatedElement(Element, java.lang.Class, Map)} without properties. */
    public <T extends Element> T newOwnedRelatedElement(Element owner, java.lang.Class<T> metaclass) {
        return newOwnedRelatedElement(owner, metaclass, Map.of());
    }

    /**
     * Create an element the relationship {@code owner} owns (its new last ownedRelatedElement): the member of
     * a membership, the value of a feature value. Pending until the commit.
     *
     * @param owner the relationship that owns the new element
     * @param metaclass a concrete metaclass ({@code LiteralInteger.class})
     * @param properties values of the new element's settable properties and ends, as {@link #set} takes
     *     them; null for none
     * @return the new element, pending until the commit
     */
    public <T extends Element> T newOwnedRelatedElement(Element owner, java.lang.Class<T> metaclass, Map<String, ?> properties) {
        String mc = metaclassName(metaclass, "newOwnedRelatedElement");
        if (!EditTable.NEW_OWNED_RELATED_ELEMENT.contains(mc))
            throw new IllegalArgumentException("newOwnedRelatedElement: " + mc + " is not a concrete metaclass");
        return newOwned(owner, "ownedRelatedElement", metaclass, mc, properties, "newOwnedRelatedElement");
    }

    /** {@link #createMember(Element, java.lang.Class, java.lang.Class, String, Map)} with the notation's
     *  membership and visibility, without properties. */
    public <T extends Element> T createMember(Element ns, java.lang.Class<T> metaclass) {
        return createMember(ns, metaclass, null, null, Map.of());
    }

    /** {@link #createMember(Element, java.lang.Class, java.lang.Class, String, Map)} with the notation's
     *  membership and visibility. */
    public <T extends Element> T createMember(Element ns, java.lang.Class<T> metaclass, Map<String, ?> properties) {
        return createMember(ns, metaclass, null, null, properties);
    }

    /**
     * Create a member of the namespace {@code ns}: a membership {@code ns} owns and the member in it
     * ({@link #newOwnedRelationship}, then {@link #newOwnedRelatedElement}). When the member is refused, the
     * membership is taken back, and nothing is left in the edit.
     *
     * @param ns the namespace
     * @param metaclass the member's concrete metaclass ({@code PartUsage.class})
     * @param membership the membership's concrete metaclass; null for the one the textual notation gives, a
     *     FeatureMembership for a feature in a type, else an OwningMembership
     * @param visibility the membership's visibility, a VisibilityKind literal's name ({@code "private"});
     *     null for the notation's default
     * @param properties values of the member's settable properties and ends, as {@link #set} takes them;
     *     null for none
     * @return the member, pending until the commit
     */
    public <T extends Element> T createMember(Element ns, java.lang.Class<T> metaclass, java.lang.Class<? extends Element> membership,
                                              String visibility, Map<String, ?> properties) {
        requireOpen();
        metaclassName(metaclass, "createMember");
        java.lang.Class<? extends Element> kind = membership;
        if (kind == null)
            kind = Feature.class.isAssignableFrom(metaclass) && ns instanceof Type ? FeatureMembership.class : OwningMembership.class;
        Map<String, Object> props = visibility == null ? Map.of() : Map.of("visibility", visibility);
        Element m = newOwnedRelationship(ns, kind, props);
        try {
            return newOwnedRelatedElement(m, metaclass, properties);
        } catch (RuntimeException | Error e) {
            try {
                backend.editDiscard(m.$handle());
            } catch (RuntimeException x) {
                e.addSuppressed(x);
            }
            throw e;
        }
    }

    /** {@link #remove(Element, Cleanup)} without a cleanup: refused at the commit if anything refers to
     *  what goes. */
    public void remove(Element element) {
        remove(element, null);
    }

    /**
     * Remove {@code element}, with everything it owns and the membership that declares it. For each element that
     * refers to a removed one and stays, {@code cleanup} is called first (for the references to what the element
     * owns, deepest first, then for those to the element); it changes the edit as it wants
     * ({@link Cleanup#removeReferrer}, {@link Cleanup#removeReferringMember}, or code of its own). Without a
     * cleanup, a reference left to a removed element refuses the commit. A removal inside an element the edit
     * already removes changes nothing.
     */
    public void remove(Element element, Cleanup cleanup) {
        requireOpen();
        String h = handle(element, "remove");
        if (removing.contains(h)) return;
        List<Element> gone;
        try {
            gone = removedWith(element);
        } catch (PendingException pending) {
            backend.editRemove(h);  // an element the edit creates: refused (take it back with discard)
            throw pending;
        }
        for (Element x : gone) removing.add(x.$handle());
        if (cleanup != null)
            for (int i = gone.size() - 1; i >= 0; i--) {
                Element x = gone.get(i);
                for (Object o : (List<?>) Json.parse(backend.referencesTo(x.$handle()))) {
                    Map<?, ?> r = (Map<?, ?>) o;
                    Object ref = r.get("referrer");
                    String rh = ref instanceof Number n ? Long.toString(n.longValue()) : String.valueOf(ref);
                    if (removing.contains(rh)) continue;
                    cleanup.clean(this, model.element(rh), String.valueOf(r.get("property")), x);
                }
            }
        backend.editRemove(h);
    }

    /** What removing {@code element} removes, parents before children: the element, what it owns (not the
     *  relationships the backend implies), and its owning relationship when that owns only it. */
    private List<Element> removedWith(Element element) {
        List<Element> out = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        out.add(element);
        seen.add(element.$handle());
        for (int i = 0; i < out.size(); i++) {
            Element x = out.get(i);
            for (Object r : (List<?>) model.read(x, "ownedRelationship"))
                if (r instanceof Element rel && !Boolean.TRUE.equals(model.read(rel, "isImplied")) && seen.add(rel.$handle()))
                    out.add(rel);
            if (x instanceof org.openmbee.sysml.classes.Relationship)
                for (Object c : (List<?>) model.read(x, "ownedRelatedElement"))
                    if (c instanceof Element el && seen.add(el.$handle())) out.add(el);
        }
        if (model.read(element, "owningRelationship") instanceof Element owning
            && ((List<?>) model.read(owning, "ownedRelatedElement")).size() == 1)
            out.add(0, owning);
        return out;
    }

    // -- the protocol -----------------------------------------------------------------------------

    /** What committing would do, without changing the model: the same report, or the same refusal, as
     *  {@link #commit()}, its {@code created} empty. The edit stays open. */
    public EditReport check() {
        requireOpen();
        return report(backend.editCheck());
    }

    /**
     * Apply every collected change, or none. On success the edit closes, every element held before denotes
     * the same element (or is gone), and every read answers from the changed model. On a refusal the model is
     * unchanged and the edit stays open, its new elements pending.
     */
    public EditReport commit() {
        requireOpen();
        report = report(backend.editCommit());
        close();
        return report;
    }

    /** Drop the collected changes and close the edit; the elements it was creating are gone. Nothing, on an
     *  edit already closed. */
    public void abort() {
        if (open) {
            backend.editAbort();
            close();
        }
    }

    // -- helpers ----------------------------------------------------------------------------------

    private void close() {
        open = false;
        model.closeEdit(this);
    }

    private void requireOpen() {
        if (!open) throw new SdkException("the edit is closed (committed or aborted)");
    }

    private String handle(Element e, String where) {
        if (e == null || e.$model() != model)
            throw new IllegalArgumentException(where + ": an element of this model, not " + e);
        return e.$handle();
    }

    /** An element's handle as the backend's JSON carries it: a number, where the handle is one. */
    private Object handleData(Element e, String where) {
        String h = handle(e, where);
        try {
            return Long.parseLong(h);
        } catch (NumberFormatException notNumeric) {
            return h;
        }
    }

    private static String metaclassName(java.lang.Class<?> c, String where) {
        if (c != null && ClassMap.TYPE_MAP.get(c.getSimpleName()) == c) return c.getSimpleName();
        throw new IllegalArgumentException(where + ": a metaclass is an interface of org.openmbee.sysml.classes "
            + "(PartUsage.class), not " + c);
    }

    private <T extends Element> T newOwned(Element owner, String containment, java.lang.Class<T> metaclass, String mc,
                                           Map<String, ?> properties, String where) {
        requireOpen();
        String h = handle(owner, where);
        Map<String, Object> props = new LinkedHashMap<>();
        if (properties != null)
            for (Map.Entry<String, ?> e : properties.entrySet())
                props.put(e.getKey(), data(e.getValue(), where + " " + e.getKey()));
        return metaclass.cast(model.element(backend.editNewOwned(h, containment, mc, Json.write(props))));
    }

    /** A real's text: a whole number gets a fraction, so that it is written as a real. */
    private static String realText(String text) {
        return text.indexOf('.') >= 0 || text.indexOf('e') >= 0 || text.indexOf('E') >= 0 ? text : text + ".0";
    }

    private static boolean isInteger(Number n) {
        return n instanceof Integer || n instanceof Long || n instanceof Short || n instanceof Byte || n instanceof BigInteger;
    }

    private static Map<String, Object> number(Number n, String where) {
        if (isInteger(n)) return Map.of("integer", n.toString());
        if (n instanceof Double || n instanceof Float) {
            if (!Double.isFinite(n.doubleValue())) throw new IllegalArgumentException(where + ": " + n + " has no literal");
            return Map.of("real", realText(n.toString()));  // the shortest text that reads back as the same binary value
        }
        if (n instanceof BigDecimal b) return Map.of("real", realText(b.toString()));
        throw new IllegalArgumentException(where + ": a number is an integer (Integer, Long, BigInteger, ...) or a real "
            + "(Double, Float, BigDecimal), not a " + (n == null ? "null" : n.getClass().getSimpleName()));
    }

    /** A value as the backend takes it: tagged JSON, elements by handle. */
    private Map<String, Object> value(Object v) {
        if (v == null) return Map.of("null", true);
        if (v instanceof Boolean b) return Map.of("boolean", b);
        if (v instanceof Number n) return number(n, "createValue");
        if (v instanceof String s) return Map.of("string", s);
        if (v instanceof Quantity q && q.unit() == null) return number(q.number(), "createValue: Quantity");
        if (v instanceof Quantity q) {
            Map<String, Object> quantity = new LinkedHashMap<>();
            quantity.put("number", number(q.number(), "createValue: Quantity"));
            quantity.put("unit", handleData(q.unit(), "createValue: the Quantity's unit"));
            return Map.of("quantity", quantity);
        }
        if (v instanceof Element e) return Map.of("reference", handleData(e, "createValue"));
        throw new IllegalArgumentException("createValue: not a value: " + v + " (a number, a Boolean, a String, null, a Quantity or an element)");
    }

    /** A property's value as the backend takes it: JSON, an element as {"@id": handle}. */
    private Object data(Object v, String where) {
        if (v == null || v instanceof Boolean || v instanceof String) return v;
        if (v instanceof Element e) return Map.of("@id", handleData(e, where));
        if (v instanceof Number n && isInteger(n)) return n;
        if (v instanceof Double || v instanceof Float) {
            if (!Double.isFinite(((Number) v).doubleValue())) throw new IllegalArgumentException(where + ": " + v + " has no literal");
            return v instanceof Float f ? Double.valueOf(Float.toString(f)) : v;
        }
        if (v instanceof BigDecimal b) return b.toString();  // exact decimal text; the backend reads it as a real
        if (v instanceof Collection<?> c) {
            List<Object> out = new ArrayList<>(c.size());
            for (Object x : c) out.add(data(x, where));
            return out;
        }
        throw new IllegalArgumentException(where + ": not a property value: " + v
            + " (a String, a Boolean, a number, an enumeration literal's name, an element, or a list of them)");
    }

    private static List<?> list(Object v) {
        return v instanceof List<?> l ? l : List.of();
    }

    private static String handleText(Object h) {
        return h instanceof Number n ? Long.toString(n.longValue()) : String.valueOf(h);
    }

    private EditReport report(String raw) {
        Map<?, ?> r = (Map<?, ?>) Json.parse(raw == null || raw.isEmpty() ? "{}" : raw);
        List<TextEdit> edits = new ArrayList<>();
        for (Object o : list(r.get("textEdits"))) {
            Map<?, ?> t = (Map<?, ?>) o;
            edits.add(new TextEdit((String) t.get("file"), ((Number) t.get("start")).longValue(),
                ((Number) t.get("end")).longValue(), (String) t.get("text")));
        }
        List<Element> created = new ArrayList<>();
        for (Object h : list(r.get("created"))) created.add(model.element(handleText(h)));
        List<String> removed = new ArrayList<>();
        for (Object id : list(r.get("removed"))) removed.add(String.valueOf(id));
        List<Finding> findings = new ArrayList<>();
        for (Object o : list(r.get("findings"))) {
            Map<?, ?> f = (Map<?, ?>) o;
            Object el = f.get("element");
            findings.add(new Finding((String) f.get("rule"), el == null ? null : model.element(handleText(el)), (String) f.get("message")));
        }
        List<MovedReference> moved = new ArrayList<>();
        for (Object o : list(r.get("moved"))) {
            Map<?, ?> x = (Map<?, ?>) o;
            Object to = x.get("newTarget");
            moved.add(new MovedReference(model.element(handleText(x.get("referrer"))), (String) x.get("property"),
                model.element(handleText(x.get("oldTarget"))), to == null ? null : model.element(handleText(to))));
        }
        return new EditReport(edits, created, removed, findings, moved);
    }
}
