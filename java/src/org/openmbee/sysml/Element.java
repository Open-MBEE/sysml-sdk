package org.openmbee.sysml;

/**
 * Runtime core of every element. Spec properties live on the generated
 * interfaces (org.openmbee.sysml.classes) as default methods; identity and
 * escape hatches live here.
 *
 * Collision rule: runtime members are {@code $}-prefixed —
 * spec camelCase can never start with {@code $}, so a generated member
 * can never shadow a runtime one. tools/gen_classes_java.py enforces
 * the invariant at generation time.
 */
public interface Element {
    /** The element's stable id, via the backend's elementId(handle). */
    String $id();

    /** The backend handle this wrapper holds (= id for payload backends). */
    String $handle();

    String $metaclass();

    Model $model();

    /** Escape hatch: raw backend value, no wrapping. */
    Object $raw(String prop);

    // --- typed-getter converters (generated members call these) ---------
    // Lists are erased, so the blind cast is safe: the backend mints
    // wrappers by @type, and the table types match the mint (table 0.5.0).

    @SuppressWarnings("unchecked")
    default <T> java.util.List<T> $list(Object v) {
        return v == null ? java.util.List.of() : (java.util.List<T>) v;
    }

    @SuppressWarnings("unchecked")
    default <T> T $ref(Object v) {
        return (T) v;
    }

    @SuppressWarnings("unchecked")
    default <T> java.util.Map<String, T> $map(Object v) {
        return v == null ? java.util.Map.of() : (java.util.Map<String, T>) v;
    }

    /** An enumeration literal's name, as the convenience members answer one: the backends carry it as a
     *  tagged literal holding the name ({@code {"string": "user"}}). */
    default String $enum(Object v) {
        if (v == null) return null;
        if (Model.decodeLiteral(v) instanceof Literal.StringValue(String name)) return name;
        throw new SdkException("an enumeration literal was expected, not " + v);
    }

    default Boolean $bool(Object v) {
        return (Boolean) v;
    }

    default String $string(Object v) {
        return (String) v;
    }

    default Long $int(Object v) {
        return v == null ? null : ((Number) v).longValue();
    }

    default Double $real(Object v) {
        return v == null ? null : ((Number) v).doubleValue();
    }

    /** An UnlimitedNatural operation result, as the convenience members' bounds: {@code *} (the
     *  binding library's {@code Long.MAX_VALUE}, an engine's {@code "*"}) is {@link Literal.Unbounded}. */
    default Literal $unlimited(Object v) {
        if (v == null) return null;
        if ("*".equals(v) || ((Number) v).longValue() == Long.MAX_VALUE) return new Literal.Unbounded();
        return new Literal.IntegerValue(((Number) v).longValue());
    }

    // --- edits (Edit), called on the element: into the edit given last, else the model's open edit
    // (NoOpenEditException when there is none; ReadOnlyException on a backend that does not edit)

    /**
     * The setter of a property, by its specification name: {@link Edit#set} into the model's open edit. The
     * generated setters ({@code setDeclaredName}) call it.
     *
     * @throws IllegalArgumentException where the element's metaclass does not set the property
     *     (edit-metamodel.json), or the value is not of its type
     * @throws NoOpenEditException when the model has no edit open
     */
    default void $set(String property, Object value) {
        if (!org.openmbee.sysml.classes.EditTable.settable($metaclass(), property))
            throw new IllegalArgumentException($metaclass() + "." + property + " is not set through an edit (edit-metamodel.json)");
        Edit.of(this, null, property).set(this, property, value);
    }

    /** In this element (the context), give {@code feature} the value: {@link Edit#createValue(Element,
     *  Element, Object) edit.createValue(this, feature, value)} on the model's open edit. */
    default void createValue(Element feature, Object value) {
        createValue(feature, value, null, null, null);
    }

    /** In this element (the context), give {@code feature} the value: {@code edit.createValue(this, feature,
     *  value)}. */
    default void createValue(Element feature, Object value, Edit edit) {
        createValue(feature, value, null, null, edit);
    }

    /** In this element (the context), give {@code feature} the value, a default or initial one as given:
     *  {@link Edit#createValue(Element, Element, Object, Boolean, Boolean)} on the model's open edit. */
    default void createValue(Element feature, Object value, Boolean isDefault, Boolean isInitial) {
        createValue(feature, value, isDefault, isInitial, null);
    }

    /** In this element (the context), give {@code feature} the value, a default or initial one as given:
     *  {@code edit.createValue(this, feature, value, isDefault, isInitial)}; {@code edit} null for the model's
     *  open edit. */
    default void createValue(Element feature, Object value, Boolean isDefault, Boolean isInitial, Edit edit) {
        Edit.of(this, edit, "createValue").createValue(this, feature, value, isDefault, isInitial);
    }

    /** Give this feature the value in {@code ctx}: {@code ctx.createValue(this, value)}. */
    default void createValueIn(Element ctx, Object value) {
        ctx.createValue(this, value, null, null, null);
    }

    /** Give this feature the value in {@code ctx}: {@code ctx.createValue(this, value, edit)}. */
    default void createValueIn(Element ctx, Object value, Edit edit) {
        ctx.createValue(this, value, null, null, edit);
    }

    /** Give this feature the value in {@code ctx}, a default or initial one as given:
     *  {@code ctx.createValue(this, value, isDefault, isInitial)}. */
    default void createValueIn(Element ctx, Object value, Boolean isDefault, Boolean isInitial) {
        ctx.createValue(this, value, isDefault, isInitial, null);
    }

    /** Give this feature the value in {@code ctx}, a default or initial one as given:
     *  {@code ctx.createValue(this, value, isDefault, isInitial, edit)}. */
    default void createValueIn(Element ctx, Object value, Boolean isDefault, Boolean isInitial, Edit edit) {
        ctx.createValue(this, value, isDefault, isInitial, edit);
    }

    /** In this element (the context), remove {@code feature}'s value: {@link Edit#clearValue
     *  edit.clearValue(this, feature)} on the model's open edit. */
    default void clearValue(Element feature) {
        clearValue(feature, null);
    }

    /** In this element (the context), remove {@code feature}'s value: {@code edit.clearValue(this, feature)};
     *  {@code edit} null for the model's open edit. */
    default void clearValue(Element feature, Edit edit) {
        Edit.of(this, edit, "clearValue").clearValue(this, feature);
    }

    /** Remove this feature's value in {@code ctx}: {@code ctx.clearValue(this)}. */
    default void clearValueIn(Element ctx) {
        ctx.clearValue(this, null);
    }

    /** Remove this feature's value in {@code ctx}: {@code ctx.clearValue(this, edit)}. */
    default void clearValueIn(Element ctx, Edit edit) {
        ctx.clearValue(this, edit);
    }

    /** Remove this element, with everything it owns, without a cleanup: {@link Edit#remove(Element)} on the
     *  model's open edit (refused at the commit if anything refers to what goes). */
    default void remove() {
        remove(null, null);
    }

    /** Remove this element, with everything it owns: {@link Edit#remove(Element, Cleanup) edit.remove(this,
     *  cleanup)} on the model's open edit; {@code cleanup} is called for each element that refers to a removed
     *  one ({@link Cleanup#removeReferrer}, {@link Cleanup#removeReferringMember}, or code of your own). */
    default void remove(Cleanup cleanup) {
        remove(cleanup, null);
    }

    /** {@code edit.remove(this, cleanup)}; {@code edit} null for the model's open edit. */
    default void remove(Cleanup cleanup, Edit edit) {
        Edit.of(this, edit, "remove").remove(this, cleanup);
    }

    /** Create a relationship this element owns, without properties: {@link Edit#newOwnedRelationship(Element,
     *  java.lang.Class) edit.newOwnedRelationship(this, metaclass)} on the model's open edit. */
    default <T extends Element> T newOwnedRelationship(java.lang.Class<T> metaclass) {
        return newOwnedRelationship(metaclass, java.util.Map.of(), null);
    }

    /** Create a relationship this element owns (its new last ownedRelationship), with these properties:
     *  {@link Edit#newOwnedRelationship(Element, java.lang.Class, java.util.Map) edit.newOwnedRelationship(this,
     *  metaclass, properties)} on the model's open edit. The new relationship is pending until the commit. */
    default <T extends Element> T newOwnedRelationship(java.lang.Class<T> metaclass, java.util.Map<String, ?> properties) {
        return newOwnedRelationship(metaclass, properties, null);
    }

    /** Create a relationship this element owns, with these properties: {@code edit.newOwnedRelationship(this,
     *  metaclass, properties)}; {@code edit} null for the model's open edit. */
    default <T extends Element> T newOwnedRelationship(java.lang.Class<T> metaclass, java.util.Map<String, ?> properties, Edit edit) {
        return Edit.of(this, edit, "newOwnedRelationship").newOwnedRelationship(this, metaclass, properties);
    }

    // --- the members of the metaclass Element, which every element has ------
    // Written by tools/gen_classes_java.py between the two marker lines.

    // BEGIN GENERATED
    default java.util.List<String> getAliasIds() { return $list($model().read(this, "aliasIds")); }
    default String getDeclaredName() { return $string($model().read(this, "declaredName")); }
    default String getDeclaredShortName() { return $string($model().read(this, "declaredShortName")); }
    default java.util.List<org.openmbee.sysml.classes.Documentation> getDocumentation() { return $list($model().read(this, "documentation", org.openmbee.sysml.classes.Documentation.class)); }
    default String getElementId() { return $string($model().read(this, "elementId")); }
    default Boolean getIsImpliedIncluded() { return $bool($model().read(this, "isImpliedIncluded")); }
    default Boolean getIsLibraryElement() { return $bool($model().read(this, "isLibraryElement")); }
    default String getName() { return $string($model().read(this, "name")); }
    default java.util.List<org.openmbee.sysml.classes.Annotation> getOwnedAnnotation() { return $list($model().read(this, "ownedAnnotation", org.openmbee.sysml.classes.Annotation.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedElement() { return $list($model().read(this, "ownedElement")); }
    default java.util.List<org.openmbee.sysml.classes.Relationship> getOwnedRelationship() { return $list($model().read(this, "ownedRelationship", org.openmbee.sysml.classes.Relationship.class)); }
    default org.openmbee.sysml.Element getOwner() { return $ref($model().read(this, "owner")); }
    default org.openmbee.sysml.classes.OwningMembership getOwningMembership() { return $ref($model().read(this, "owningMembership", org.openmbee.sysml.classes.OwningMembership.class)); }
    default org.openmbee.sysml.classes.Namespace getOwningNamespace() { return $ref($model().read(this, "owningNamespace", org.openmbee.sysml.classes.Namespace.class)); }
    default org.openmbee.sysml.classes.Relationship getOwningRelationship() { return $ref($model().read(this, "owningRelationship", org.openmbee.sysml.classes.Relationship.class)); }
    default String getQualifiedName() { return $string($model().read(this, "qualifiedName")); }
    default String getShortName() { return $string($model().read(this, "shortName")); }
    default java.util.List<org.openmbee.sysml.classes.TextualRepresentation> getTextualRepresentation() { return $list($model().read(this, "textualRepresentation", org.openmbee.sysml.classes.TextualRepresentation.class)); }
    default String effectiveName() { return $string($model().call(this, "effectiveName", new Object[] {})); }
    default String effectiveShortName() { return $string($model().call(this, "effectiveShortName", new Object[] {})); }
    default String escapedName() { return $string($model().call(this, "escapedName", new Object[] {})); }
    default org.openmbee.sysml.classes.Namespace libraryNamespace() { return $ref($model().call(this, "libraryNamespace", new Object[] {})); }
    default String path() { return $string($model().call(this, "path", new Object[] {})); }
    /**
     * Which kind of library package this element is in: none (the model's own), a user's library
     * package, or the standard library. The kind the lists' and the edit's `libraries` setting tell
     * apart.
     *
     * @return The enumeration literal's name, a string.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default String findLibraryKind() { return $enum($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_LIBRARY_KIND)); }
    /**
     * Metadata applied to an element by an owned annotation, or as an owned member annotating it
     * (#M part p;, part p { &#64;M; }). Metadata placed elsewhere (metadata M about p;) is not
     * found.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default org.openmbee.sysml.classes.MetadataFeatureList findAppliedMetadata() { return new org.openmbee.sysml.classes.MetadataFeatureList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_APPLIED_METADATA))); }
    /**
     * The bodies of the element's documentation comments, in order.
     *
     * @return The texts, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.List<String> findDocText() { return $list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_DOC_TEXT)); }
    /** Sets {@code aliasIds} in the model's open edit (NoOpenEditException without one). */
    default void setAliasIds(java.util.List<String> value) { $set("aliasIds", value); }
    /** Sets {@code declaredName} in the model's open edit (NoOpenEditException without one). */
    default void setDeclaredName(String value) { $set("declaredName", value); }
    /**
     * Sets {@code declaredShortName} in the model's open edit (NoOpenEditException without one).
     */
    default void setDeclaredShortName(String value) { $set("declaredShortName", value); }
    // END GENERATED
}
