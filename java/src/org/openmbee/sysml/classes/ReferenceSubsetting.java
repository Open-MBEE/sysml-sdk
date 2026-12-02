// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** concrete — KerML 20250201. */
public interface ReferenceSubsetting extends Subsetting {
    default java.util.List<String> getAliasIds() { return $list($model().read(this, "aliasIds")); }
    default String getDeclaredName() { return $string($model().read(this, "declaredName")); }
    default String getDeclaredShortName() { return $string($model().read(this, "declaredShortName")); }
    default java.util.List<Documentation> getDocumentation() { return $list($model().read(this, "documentation", Documentation.class)); }
    default String getElementId() { return $string($model().read(this, "elementId")); }
    default Type getGeneral() { return $ref($model().read(this, "general", Type.class)); }
    default Boolean getIsImplied() { return $bool($model().read(this, "isImplied")); }
    default Boolean getIsImpliedIncluded() { return $bool($model().read(this, "isImpliedIncluded")); }
    default Boolean getIsLibraryElement() { return $bool($model().read(this, "isLibraryElement")); }
    default String getName() { return $string($model().read(this, "name")); }
    default java.util.List<Annotation> getOwnedAnnotation() { return $list($model().read(this, "ownedAnnotation", Annotation.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedElement() { return $list($model().read(this, "ownedElement")); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedRelatedElement() { return $list($model().read(this, "ownedRelatedElement")); }
    default java.util.List<Relationship> getOwnedRelationship() { return $list($model().read(this, "ownedRelationship", Relationship.class)); }
    default org.openmbee.sysml.Element getOwner() { return $ref($model().read(this, "owner")); }
    default Feature getOwningFeature() { return $ref($model().read(this, "owningFeature", Feature.class)); }
    default OwningMembership getOwningMembership() { return $ref($model().read(this, "owningMembership", OwningMembership.class)); }
    default Namespace getOwningNamespace() { return $ref($model().read(this, "owningNamespace", Namespace.class)); }
    default org.openmbee.sysml.Element getOwningRelatedElement() { return $ref($model().read(this, "owningRelatedElement")); }
    default Relationship getOwningRelationship() { return $ref($model().read(this, "owningRelationship", Relationship.class)); }
    default Type getOwningType() { return $ref($model().read(this, "owningType", Type.class)); }
    default String getQualifiedName() { return $string($model().read(this, "qualifiedName")); }
    default Feature getReferencedFeature() { return $ref($model().read(this, "referencedFeature", Feature.class)); }
    default Feature getReferencingFeature() { return $ref($model().read(this, "referencingFeature", Feature.class)); }
    default java.util.List<org.openmbee.sysml.Element> getRelatedElement() { return $list($model().read(this, "relatedElement")); }
    default String getShortName() { return $string($model().read(this, "shortName")); }
    default java.util.List<org.openmbee.sysml.Element> getSource() { return $list($model().read(this, "source")); }
    default Type getSpecific() { return $ref($model().read(this, "specific", Type.class)); }
    default Feature getSubsettedFeature() { return $ref($model().read(this, "subsettedFeature", Feature.class)); }
    default Feature getSubsettingFeature() { return $ref($model().read(this, "subsettingFeature", Feature.class)); }
    default java.util.List<org.openmbee.sysml.Element> getTarget() { return $list($model().read(this, "target")); }
    default java.util.List<TextualRepresentation> getTextualRepresentation() { return $list($model().read(this, "textualRepresentation", TextualRepresentation.class)); }
    default String effectiveName() { return $string($model().call(this, "effectiveName", new Object[] {})); }
    default String effectiveShortName() { return $string($model().call(this, "effectiveShortName", new Object[] {})); }
    default String escapedName() { return $string($model().call(this, "escapedName", new Object[] {})); }
    default Namespace libraryNamespace() { return $ref($model().call(this, "libraryNamespace", new Object[] {})); }
    default String path() { return $string($model().call(this, "path", new Object[] {})); }
    /** Sets {@code aliasIds} in the model's open edit (NoOpenEditException without one). */
    default void setAliasIds(java.util.List<String> value) { $set("aliasIds", value); }
    /** Sets {@code declaredName} in the model's open edit (NoOpenEditException without one). */
    default void setDeclaredName(String value) { $set("declaredName", value); }
    /**
     * Sets {@code declaredShortName} in the model's open edit (NoOpenEditException without one).
     */
    default void setDeclaredShortName(String value) { $set("declaredShortName", value); }
    /**
     * Sets the end {@code referencedFeature}, which redefines {@code general}, in the model's open
     * edit (NoOpenEditException without one).
     */
    default void setGeneral(Type value) { $set("general", value); }
    /**
     * Makes this relationship relate {@code value} at its end {@code referencedFeature}, in the
     * model's open edit (NoOpenEditException without one).
     */
    default void setReferencedFeature(Feature value) { $set("referencedFeature", value); }
    /**
     * Sets the end {@code referencedFeature}, which redefines {@code subsettedFeature}, in the
     * model's open edit (NoOpenEditException without one).
     */
    default void setSubsettedFeature(Feature value) { $set("subsettedFeature", value); }
}
