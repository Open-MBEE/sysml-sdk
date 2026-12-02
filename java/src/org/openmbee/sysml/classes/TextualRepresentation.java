// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** concrete — KerML 20250201. */
public interface TextualRepresentation extends AnnotatingElement {
    default java.util.List<String> getAliasIds() { return $list($model().read(this, "aliasIds")); }
    default java.util.List<org.openmbee.sysml.Element> getAnnotatedElement() { return $list($model().read(this, "annotatedElement")); }
    default java.util.List<Annotation> getAnnotation() { return $list($model().read(this, "annotation", Annotation.class)); }
    default String getBody() { return $string($model().read(this, "body")); }
    default String getDeclaredName() { return $string($model().read(this, "declaredName")); }
    default String getDeclaredShortName() { return $string($model().read(this, "declaredShortName")); }
    default java.util.List<Documentation> getDocumentation() { return $list($model().read(this, "documentation", Documentation.class)); }
    default String getElementId() { return $string($model().read(this, "elementId")); }
    default Boolean getIsImpliedIncluded() { return $bool($model().read(this, "isImpliedIncluded")); }
    default Boolean getIsLibraryElement() { return $bool($model().read(this, "isLibraryElement")); }
    default String getLanguage() { return $string($model().read(this, "language")); }
    default String getName() { return $string($model().read(this, "name")); }
    default java.util.List<Annotation> getOwnedAnnotatingRelationship() { return $list($model().read(this, "ownedAnnotatingRelationship", Annotation.class)); }
    default java.util.List<Annotation> getOwnedAnnotation() { return $list($model().read(this, "ownedAnnotation", Annotation.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedElement() { return $list($model().read(this, "ownedElement")); }
    default java.util.List<Relationship> getOwnedRelationship() { return $list($model().read(this, "ownedRelationship", Relationship.class)); }
    default org.openmbee.sysml.Element getOwner() { return $ref($model().read(this, "owner")); }
    default Annotation getOwningAnnotatingRelationship() { return $ref($model().read(this, "owningAnnotatingRelationship", Annotation.class)); }
    default OwningMembership getOwningMembership() { return $ref($model().read(this, "owningMembership", OwningMembership.class)); }
    default Namespace getOwningNamespace() { return $ref($model().read(this, "owningNamespace", Namespace.class)); }
    default Relationship getOwningRelationship() { return $ref($model().read(this, "owningRelationship", Relationship.class)); }
    default String getQualifiedName() { return $string($model().read(this, "qualifiedName")); }
    default org.openmbee.sysml.Element getRepresentedElement() { return $ref($model().read(this, "representedElement")); }
    default String getShortName() { return $string($model().read(this, "shortName")); }
    default java.util.List<TextualRepresentation> getTextualRepresentation() { return $list($model().read(this, "textualRepresentation", TextualRepresentation.class)); }
    default String effectiveName() { return $string($model().call(this, "effectiveName", new Object[] {})); }
    default String effectiveShortName() { return $string($model().call(this, "effectiveShortName", new Object[] {})); }
    default String escapedName() { return $string($model().call(this, "escapedName", new Object[] {})); }
    default Namespace libraryNamespace() { return $ref($model().call(this, "libraryNamespace", new Object[] {})); }
    default String path() { return $string($model().call(this, "path", new Object[] {})); }
    /** Sets {@code aliasIds} in the model's open edit (NoOpenEditException without one). */
    default void setAliasIds(java.util.List<String> value) { $set("aliasIds", value); }
    /** Sets {@code body} in the model's open edit (NoOpenEditException without one). */
    default void setBody(String value) { $set("body", value); }
    /** Sets {@code declaredName} in the model's open edit (NoOpenEditException without one). */
    default void setDeclaredName(String value) { $set("declaredName", value); }
    /**
     * Sets {@code declaredShortName} in the model's open edit (NoOpenEditException without one).
     */
    default void setDeclaredShortName(String value) { $set("declaredShortName", value); }
    /** Sets {@code language} in the model's open edit (NoOpenEditException without one). */
    default void setLanguage(String value) { $set("language", value); }
}
