// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** concrete — SysML 20250201. */
public interface RequirementVerificationMembership extends RequirementConstraintMembership {
    default java.util.List<String> getAliasIds() { return $list($model().read(this, "aliasIds")); }
    default String getDeclaredName() { return $string($model().read(this, "declaredName")); }
    default String getDeclaredShortName() { return $string($model().read(this, "declaredShortName")); }
    default java.util.List<Documentation> getDocumentation() { return $list($model().read(this, "documentation", Documentation.class)); }
    default String getElementId() { return $string($model().read(this, "elementId")); }
    default Boolean getIsImplied() { return $bool($model().read(this, "isImplied")); }
    default Boolean getIsImpliedIncluded() { return $bool($model().read(this, "isImpliedIncluded")); }
    default Boolean getIsLibraryElement() { return $bool($model().read(this, "isLibraryElement")); }
    default String getKind() { return $string($model().read(this, "kind")); }
    default org.openmbee.sysml.Element getMemberElement() { return $ref($model().read(this, "memberElement")); }
    default String getMemberElementId() { return $string($model().read(this, "memberElementId")); }
    default String getMemberName() { return $string($model().read(this, "memberName")); }
    default String getMemberShortName() { return $string($model().read(this, "memberShortName")); }
    default Namespace getMembershipOwningNamespace() { return $ref($model().read(this, "membershipOwningNamespace", Namespace.class)); }
    default String getName() { return $string($model().read(this, "name")); }
    default java.util.List<Annotation> getOwnedAnnotation() { return $list($model().read(this, "ownedAnnotation", Annotation.class)); }
    default ConstraintUsage getOwnedConstraint() { return $ref($model().read(this, "ownedConstraint", ConstraintUsage.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedElement() { return $list($model().read(this, "ownedElement")); }
    default org.openmbee.sysml.Element getOwnedMemberElement() { return $ref($model().read(this, "ownedMemberElement")); }
    default String getOwnedMemberElementId() { return $string($model().read(this, "ownedMemberElementId")); }
    default Feature getOwnedMemberFeature() { return $ref($model().read(this, "ownedMemberFeature", Feature.class)); }
    default String getOwnedMemberName() { return $string($model().read(this, "ownedMemberName")); }
    default String getOwnedMemberShortName() { return $string($model().read(this, "ownedMemberShortName")); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedRelatedElement() { return $list($model().read(this, "ownedRelatedElement")); }
    default java.util.List<Relationship> getOwnedRelationship() { return $list($model().read(this, "ownedRelationship", Relationship.class)); }
    default RequirementUsage getOwnedRequirement() { return $ref($model().read(this, "ownedRequirement", RequirementUsage.class)); }
    default org.openmbee.sysml.Element getOwner() { return $ref($model().read(this, "owner")); }
    default OwningMembership getOwningMembership() { return $ref($model().read(this, "owningMembership", OwningMembership.class)); }
    default Namespace getOwningNamespace() { return $ref($model().read(this, "owningNamespace", Namespace.class)); }
    default org.openmbee.sysml.Element getOwningRelatedElement() { return $ref($model().read(this, "owningRelatedElement")); }
    default Relationship getOwningRelationship() { return $ref($model().read(this, "owningRelationship", Relationship.class)); }
    default Type getOwningType() { return $ref($model().read(this, "owningType", Type.class)); }
    default String getQualifiedName() { return $string($model().read(this, "qualifiedName")); }
    default ConstraintUsage getReferencedConstraint() { return $ref($model().read(this, "referencedConstraint", ConstraintUsage.class)); }
    default java.util.List<org.openmbee.sysml.Element> getRelatedElement() { return $list($model().read(this, "relatedElement")); }
    default String getShortName() { return $string($model().read(this, "shortName")); }
    default java.util.List<org.openmbee.sysml.Element> getSource() { return $list($model().read(this, "source")); }
    default java.util.List<org.openmbee.sysml.Element> getTarget() { return $list($model().read(this, "target")); }
    default java.util.List<TextualRepresentation> getTextualRepresentation() { return $list($model().read(this, "textualRepresentation", TextualRepresentation.class)); }
    default RequirementUsage getVerifiedRequirement() { return $ref($model().read(this, "verifiedRequirement", RequirementUsage.class)); }
    default String getVisibility() { return $string($model().read(this, "visibility")); }
    default String effectiveName() { return $string($model().call(this, "effectiveName", new Object[] {})); }
    default String effectiveShortName() { return $string($model().call(this, "effectiveShortName", new Object[] {})); }
    default String escapedName() { return $string($model().call(this, "escapedName", new Object[] {})); }
    default Boolean isDistinguishableFrom(Membership other) { return $bool($model().call(this, "isDistinguishableFrom", new Object[] {other})); }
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
    /** Sets {@code kind} in the model's open edit (NoOpenEditException without one). */
    default void setKind(String value) { $set("kind", value); }
    /**
     * The metaclass RequirementVerificationMembership does not set {@code memberElement}: it is not
     * set through an edit here (edit-metamodel.json). Throws UnsupportedOperationException.
     */
    default void setMemberElement(org.openmbee.sysml.Element value) { throw new UnsupportedOperationException("RequirementVerificationMembership.memberElement is not set through an edit (edit-metamodel.json)"); }
    /**
     * The metaclass RequirementVerificationMembership does not set {@code memberName}: it is not
     * set through an edit here (edit-metamodel.json). Throws UnsupportedOperationException.
     */
    default void setMemberName(String value) { throw new UnsupportedOperationException("RequirementVerificationMembership.memberName is not set through an edit (edit-metamodel.json)"); }
    /**
     * The metaclass RequirementVerificationMembership does not set {@code memberShortName}: it is
     * not set through an edit here (edit-metamodel.json). Throws UnsupportedOperationException.
     */
    default void setMemberShortName(String value) { throw new UnsupportedOperationException("RequirementVerificationMembership.memberShortName is not set through an edit (edit-metamodel.json)"); }
    /** Sets {@code visibility} in the model's open edit (NoOpenEditException without one). */
    default void setVisibility(String value) { $set("visibility", value); }
}
