// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** concrete — KerML 20250201. */
public interface Feature extends Type {
    default java.util.List<String> getAliasIds() { return $list($model().read(this, "aliasIds")); }
    default java.util.List<Feature> getChainingFeature() { return $list($model().read(this, "chainingFeature", Feature.class)); }
    default Feature getCrossFeature() { return $ref($model().read(this, "crossFeature", Feature.class)); }
    default String getDeclaredName() { return $string($model().read(this, "declaredName")); }
    default String getDeclaredShortName() { return $string($model().read(this, "declaredShortName")); }
    default java.util.List<Type> getDifferencingType() { return $list($model().read(this, "differencingType", Type.class)); }
    default java.util.List<Feature> getDirectedFeature() { return $list($model().read(this, "directedFeature", Feature.class)); }
    default String getDirection() { return $string($model().read(this, "direction")); }
    default java.util.List<Documentation> getDocumentation() { return $list($model().read(this, "documentation", Documentation.class)); }
    default String getElementId() { return $string($model().read(this, "elementId")); }
    default java.util.List<Feature> getEndFeature() { return $list($model().read(this, "endFeature", Feature.class)); }
    default Type getEndOwningType() { return $ref($model().read(this, "endOwningType", Type.class)); }
    default java.util.List<Feature> getFeature() { return $list($model().read(this, "feature", Feature.class)); }
    default java.util.List<FeatureMembership> getFeatureMembership() { return $list($model().read(this, "featureMembership", FeatureMembership.class)); }
    default Feature getFeatureTarget() { return $ref($model().read(this, "featureTarget", Feature.class)); }
    default java.util.List<Type> getFeaturingType() { return $list($model().read(this, "featuringType", Type.class)); }
    default java.util.List<Membership> getImportedMembership() { return $list($model().read(this, "importedMembership", Membership.class)); }
    default java.util.List<Feature> getInheritedFeature() { return $list($model().read(this, "inheritedFeature", Feature.class)); }
    default java.util.List<Membership> getInheritedMembership() { return $list($model().read(this, "inheritedMembership", Membership.class)); }
    default java.util.List<Feature> getInput() { return $list($model().read(this, "input", Feature.class)); }
    default java.util.List<Type> getIntersectingType() { return $list($model().read(this, "intersectingType", Type.class)); }
    default Boolean getIsAbstract() { return $bool($model().read(this, "isAbstract")); }
    default Boolean getIsComposite() { return $bool($model().read(this, "isComposite")); }
    default Boolean getIsConjugated() { return $bool($model().read(this, "isConjugated")); }
    default Boolean getIsConstant() { return $bool($model().read(this, "isConstant")); }
    default Boolean getIsDerived() { return $bool($model().read(this, "isDerived")); }
    default Boolean getIsEnd() { return $bool($model().read(this, "isEnd")); }
    default Boolean getIsImpliedIncluded() { return $bool($model().read(this, "isImpliedIncluded")); }
    default Boolean getIsLibraryElement() { return $bool($model().read(this, "isLibraryElement")); }
    default Boolean getIsOrdered() { return $bool($model().read(this, "isOrdered")); }
    default Boolean getIsPortion() { return $bool($model().read(this, "isPortion")); }
    default Boolean getIsSufficient() { return $bool($model().read(this, "isSufficient")); }
    default Boolean getIsUnique() { return $bool($model().read(this, "isUnique")); }
    default Boolean getIsVariable() { return $bool($model().read(this, "isVariable")); }
    default java.util.List<org.openmbee.sysml.Element> getMember() { return $list($model().read(this, "member")); }
    default java.util.List<Membership> getMembership() { return $list($model().read(this, "membership", Membership.class)); }
    default Multiplicity getMultiplicity() { return $ref($model().read(this, "multiplicity", Multiplicity.class)); }
    default String getName() { return $string($model().read(this, "name")); }
    default java.util.List<Feature> getOutput() { return $list($model().read(this, "output", Feature.class)); }
    default java.util.List<Annotation> getOwnedAnnotation() { return $list($model().read(this, "ownedAnnotation", Annotation.class)); }
    default Conjugation getOwnedConjugator() { return $ref($model().read(this, "ownedConjugator", Conjugation.class)); }
    default CrossSubsetting getOwnedCrossSubsetting() { return $ref($model().read(this, "ownedCrossSubsetting", CrossSubsetting.class)); }
    default java.util.List<Differencing> getOwnedDifferencing() { return $list($model().read(this, "ownedDifferencing", Differencing.class)); }
    default java.util.List<Disjoining> getOwnedDisjoining() { return $list($model().read(this, "ownedDisjoining", Disjoining.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedElement() { return $list($model().read(this, "ownedElement")); }
    default java.util.List<Feature> getOwnedEndFeature() { return $list($model().read(this, "ownedEndFeature", Feature.class)); }
    default java.util.List<Feature> getOwnedFeature() { return $list($model().read(this, "ownedFeature", Feature.class)); }
    default java.util.List<FeatureChaining> getOwnedFeatureChaining() { return $list($model().read(this, "ownedFeatureChaining", FeatureChaining.class)); }
    default java.util.List<FeatureInverting> getOwnedFeatureInverting() { return $list($model().read(this, "ownedFeatureInverting", FeatureInverting.class)); }
    default java.util.List<FeatureMembership> getOwnedFeatureMembership() { return $list($model().read(this, "ownedFeatureMembership", FeatureMembership.class)); }
    default java.util.List<Import> getOwnedImport() { return $list($model().read(this, "ownedImport", Import.class)); }
    default java.util.List<Intersecting> getOwnedIntersecting() { return $list($model().read(this, "ownedIntersecting", Intersecting.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedMember() { return $list($model().read(this, "ownedMember")); }
    default java.util.List<Membership> getOwnedMembership() { return $list($model().read(this, "ownedMembership", Membership.class)); }
    default java.util.List<Redefinition> getOwnedRedefinition() { return $list($model().read(this, "ownedRedefinition", Redefinition.class)); }
    default ReferenceSubsetting getOwnedReferenceSubsetting() { return $ref($model().read(this, "ownedReferenceSubsetting", ReferenceSubsetting.class)); }
    default java.util.List<Relationship> getOwnedRelationship() { return $list($model().read(this, "ownedRelationship", Relationship.class)); }
    default java.util.List<Specialization> getOwnedSpecialization() { return $list($model().read(this, "ownedSpecialization", Specialization.class)); }
    default java.util.List<Subsetting> getOwnedSubsetting() { return $list($model().read(this, "ownedSubsetting", Subsetting.class)); }
    default java.util.List<TypeFeaturing> getOwnedTypeFeaturing() { return $list($model().read(this, "ownedTypeFeaturing", TypeFeaturing.class)); }
    default java.util.List<FeatureTyping> getOwnedTyping() { return $list($model().read(this, "ownedTyping", FeatureTyping.class)); }
    default java.util.List<Unioning> getOwnedUnioning() { return $list($model().read(this, "ownedUnioning", Unioning.class)); }
    default org.openmbee.sysml.Element getOwner() { return $ref($model().read(this, "owner")); }
    default FeatureMembership getOwningFeatureMembership() { return $ref($model().read(this, "owningFeatureMembership", FeatureMembership.class)); }
    default OwningMembership getOwningMembership() { return $ref($model().read(this, "owningMembership", OwningMembership.class)); }
    default Namespace getOwningNamespace() { return $ref($model().read(this, "owningNamespace", Namespace.class)); }
    default Relationship getOwningRelationship() { return $ref($model().read(this, "owningRelationship", Relationship.class)); }
    default Type getOwningType() { return $ref($model().read(this, "owningType", Type.class)); }
    default String getQualifiedName() { return $string($model().read(this, "qualifiedName")); }
    default String getShortName() { return $string($model().read(this, "shortName")); }
    default java.util.List<TextualRepresentation> getTextualRepresentation() { return $list($model().read(this, "textualRepresentation", TextualRepresentation.class)); }
    default java.util.List<Type> getType() { return $list($model().read(this, "type", Type.class)); }
    default java.util.List<Type> getUnioningType() { return $list($model().read(this, "unioningType", Type.class)); }
    default java.util.List<Feature> allRedefinedFeatures() { return $list($model().call(this, "allRedefinedFeatures", new Object[] {})); }
    default java.util.List<Feature> allRedefinedFeaturesOf(Membership membership) { return $list($model().call(this, "allRedefinedFeaturesOf", new Object[] {membership})); }
    default java.util.List<Type> allSupertypes() { return $list($model().call(this, "allSupertypes", new Object[] {})); }
    default java.util.List<Type> asCartesianProduct() { return $list($model().call(this, "asCartesianProduct", new Object[] {})); }
    default Boolean canAccess(Feature feature) { return $bool($model().call(this, "canAccess", new Object[] {feature})); }
    default String directionFor(Type type) { return $string($model().call(this, "directionFor", new Object[] {type})); }
    default String directionOf(Feature feature) { return $string($model().call(this, "directionOf", new Object[] {feature})); }
    default String directionOfExcluding(Feature feature, java.util.List<Type> excluded) { return $string($model().call(this, "directionOfExcluding", new Object[] {feature, excluded})); }
    default String effectiveName() { return $string($model().call(this, "effectiveName", new Object[] {})); }
    default String effectiveShortName() { return $string($model().call(this, "effectiveShortName", new Object[] {})); }
    default String escapedName() { return $string($model().call(this, "escapedName", new Object[] {})); }
    default java.util.List<Membership> importedMemberships(java.util.List<Namespace> excluded) { return $list($model().call(this, "importedMemberships", new Object[] {excluded})); }
    default java.util.List<Membership> inheritableMemberships(java.util.List<Namespace> excludedNamespaces, java.util.List<Type> excludedTypes, Boolean excludeImplied) { return $list($model().call(this, "inheritableMemberships", new Object[] {excludedNamespaces, excludedTypes, excludeImplied})); }
    default java.util.List<Membership> inheritedMemberships(java.util.List<Namespace> excludedNamespaces, java.util.List<Type> excludedTypes, Boolean excludeImplied) { return $list($model().call(this, "inheritedMemberships", new Object[] {excludedNamespaces, excludedTypes, excludeImplied})); }
    default Boolean isCartesianProduct() { return $bool($model().call(this, "isCartesianProduct", new Object[] {})); }
    default Boolean isCompatibleWith(Type otherType) { return $bool($model().call(this, "isCompatibleWith", new Object[] {otherType})); }
    default Boolean isFeaturedWithin(Type type) { return $bool($model().call(this, "isFeaturedWithin", new Object[] {type})); }
    default Boolean isFeaturingType(Type type) { return $bool($model().call(this, "isFeaturingType", new Object[] {type})); }
    default Boolean isOwnedCrossFeature() { return $bool($model().call(this, "isOwnedCrossFeature", new Object[] {})); }
    default Namespace libraryNamespace() { return $ref($model().call(this, "libraryNamespace", new Object[] {})); }
    default java.util.List<Membership> membershipsOfVisibility(String visibility, java.util.List<Namespace> excluded) { return $list($model().call(this, "membershipsOfVisibility", new Object[] {visibility, excluded})); }
    default java.util.List<Multiplicity> multiplicities() { return $list($model().call(this, "multiplicities", new Object[] {})); }
    default java.util.List<String> namesOf(org.openmbee.sysml.Element element) { return $list($model().call(this, "namesOf", new Object[] {element})); }
    default Feature namingFeature() { return $ref($model().call(this, "namingFeature", new Object[] {})); }
    default java.util.List<Membership> nonPrivateMemberships(java.util.List<Namespace> excludedNamespaces, java.util.List<Type> excludedTypes, Boolean excludeImplied) { return $list($model().call(this, "nonPrivateMemberships", new Object[] {excludedNamespaces, excludedTypes, excludeImplied})); }
    default Feature ownedCrossFeature() { return $ref($model().call(this, "ownedCrossFeature", new Object[] {})); }
    default String path() { return $string($model().call(this, "path", new Object[] {})); }
    default String qualificationOf(String qualifiedName) { return $string($model().call(this, "qualificationOf", new Object[] {qualifiedName})); }
    default Boolean redefines(Feature redefinedFeature) { return $bool($model().call(this, "redefines", new Object[] {redefinedFeature})); }
    default Boolean redefinesFromLibrary(String libraryFeatureName) { return $bool($model().call(this, "redefinesFromLibrary", new Object[] {libraryFeatureName})); }
    default java.util.List<Membership> removeRedefinedFeatures(java.util.List<Membership> memberships) { return $list($model().call(this, "removeRedefinedFeatures", new Object[] {memberships})); }
    default Membership resolve(String qualifiedName) { return $ref($model().call(this, "resolve", new Object[] {qualifiedName})); }
    default Membership resolveGlobal(String qualifiedName) { return $ref($model().call(this, "resolveGlobal", new Object[] {qualifiedName})); }
    default Membership resolveLocal(String name) { return $ref($model().call(this, "resolveLocal", new Object[] {name})); }
    default Membership resolveVisible(String name) { return $ref($model().call(this, "resolveVisible", new Object[] {name})); }
    default Boolean specializes(Type supertype) { return $bool($model().call(this, "specializes", new Object[] {supertype})); }
    default Boolean specializesFromLibrary(String libraryTypeName) { return $bool($model().call(this, "specializesFromLibrary", new Object[] {libraryTypeName})); }
    default Boolean subsetsChain(Feature first, Feature second) { return $bool($model().call(this, "subsetsChain", new Object[] {first, second})); }
    default java.util.List<Type> supertypes(Boolean excludeImplied) { return $list($model().call(this, "supertypes", new Object[] {excludeImplied})); }
    default java.util.List<Feature> typingFeatures() { return $list($model().call(this, "typingFeatures", new Object[] {})); }
    default String unqualifiedNameOf(String qualifiedName) { return $string($model().call(this, "unqualifiedNameOf", new Object[] {qualifiedName})); }
    default String visibilityOf(Membership mem) { return $string($model().call(this, "visibilityOf", new Object[] {mem})); }
    default java.util.List<Membership> visibleMemberships(java.util.List<Namespace> excluded, Boolean isRecursive, Boolean includeAll) { return $list($model().call(this, "visibleMemberships", new Object[] {excluded, isRecursive, includeAll})); }
    /**
     * Whether a type of this feature conforms to Actions::Action; refused where the model's library
     * has no Actions::Action.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticAction() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_ACTION)); }
    /**
     * Whether a type of this feature conforms to Allocations::Allocation; refused where the model's
     * library has no Allocations::Allocation.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticAllocation() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_ALLOCATION)); }
    /**
     * Whether a type of this feature conforms to AnalysisCases::AnalysisCase; refused where the
     * model's library has no AnalysisCases::AnalysisCase.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticAnalysisCase() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_ANALYSIS_CASE)); }
    /**
     * Whether a type of this feature conforms to Base::DataValue; refused where the model's library
     * has no Base::DataValue.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticAttribute() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_ATTRIBUTE)); }
    /**
     * Whether a type of this feature conforms to Calculations::Calculation; refused where the
     * model's library has no Calculations::Calculation.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticCalculation() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_CALCULATION)); }
    /**
     * Whether a type of this feature conforms to Cases::Case; refused where the model's library has
     * no Cases::Case.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticCase() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_CASE)); }
    /**
     * Whether a type of this feature conforms to Requirements::ConcernCheck; refused where the
     * model's library has no Requirements::ConcernCheck.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticConcern() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_CONCERN)); }
    /**
     * Whether a type of this feature conforms to Connections::Connection; refused where the model's
     * library has no Connections::Connection.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticConnection() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_CONNECTION)); }
    /**
     * Whether a type of this feature conforms to Constraints::ConstraintCheck; refused where the
     * model's library has no Constraints::ConstraintCheck.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticConstraint() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_CONSTRAINT)); }
    /**
     * Whether a type of this feature conforms to Flows::MessageAction; refused where the model's
     * library has no Flows::MessageAction.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticFlow() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_FLOW)); }
    /**
     * Whether a type of this feature conforms to Interfaces::Interface; refused where the model's
     * library has no Interfaces::Interface.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticInterface() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_INTERFACE)); }
    /**
     * Whether a type of this feature conforms to Items::Item; refused where the model's library has
     * no Items::Item.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticItem() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_ITEM)); }
    /**
     * Whether a type of this feature conforms to Occurrences::Occurrence; refused where the model's
     * library has no Occurrences::Occurrence.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticOccurrence() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_OCCURRENCE)); }
    /**
     * Whether a type of this feature conforms to Parts::Part; refused where the model's library has
     * no Parts::Part.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticPart() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_PART)); }
    /**
     * Whether a type of this feature conforms to Ports::Port; refused where the model's library has
     * no Ports::Port.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticPort() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_PORT)); }
    /**
     * Whether a type of this feature conforms to Views::Rendering; refused where the model's
     * library has no Views::Rendering.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticRendering() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_RENDERING)); }
    /**
     * Whether a type of this feature conforms to Requirements::RequirementCheck; refused where the
     * model's library has no Requirements::RequirementCheck.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticRequirement() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_REQUIREMENT)); }
    /**
     * Whether a type of this feature conforms to States::StateAction; refused where the model's
     * library has no States::StateAction.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticState() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_STATE)); }
    /**
     * Whether a type of this feature conforms to UseCases::UseCase; refused where the model's
     * library has no UseCases::UseCase.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticUseCase() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_USE_CASE)); }
    /**
     * Whether a type of this feature conforms to VerificationCases::VerificationCase; refused where
     * the model's library has no VerificationCases::VerificationCase.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticVerificationCase() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_VERIFICATION_CASE)); }
    /**
     * Whether a type of this feature conforms to Views::View; refused where the model's library has
     * no Views::View.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticView() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_VIEW)); }
    /**
     * Whether a type of this feature conforms to Views::ViewpointCheck; refused where the model's
     * library has no Views::ViewpointCheck.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsSemanticViewpoint() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_SEMANTIC_VIEWPOINT)); }
    /**
     * The types this feature is declared with.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findDeclaredTypes() { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_DECLARED_TYPES))); }
    /**
     * The features this feature subsets as written (redefinitions and reference subsettings left
     * out).
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FeatureList findSubsettedFeatures() { return new FeatureList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_SUBSETTED_FEATURES))); }
    /**
     * The features this feature redefines as written.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FeatureList findRedefinedFeatures() { return new FeatureList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_REDEFINED_FEATURES))); }
    /**
     * The feature this feature references (::&gt;), or none.
     *
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Feature findReferencedFeature() { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_REFERENCED_FEATURE)); }
    /**
     * The feature a chain of written redefinitions starts from, following the first at each step
     * (Truck::mass to Frame::mass); itself when it redefines nothing.
     *
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Feature findRedefinitionRoot() { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_REDEFINITION_ROOT)); }
    /**
     * The value expression this feature is declared with (=, :=, default), or none.
     *
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Expression findValue() { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VALUE)); }
    /**
     * Whether the value is a default (default = or default :=).
     *
     * @return true or false.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findHasDefaultValue() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_HAS_DEFAULT_VALUE)); }
    /**
     * Whether the value is an initial value (:=).
     *
     * @return true or false.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findHasInitialValue() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_HAS_INITIAL_VALUE)); }
    /**
     * Ordered: declared, or through a feature it subsets or redefines, implied ones included, as
     * the Pilot's FeatureUtil.checkIsOrdered.
     *
     * @return true or false.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default boolean findIsEffectivelyOrdered() { return Boolean.TRUE.equals($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_IS_EFFECTIVELY_ORDERED)); }
    /**
     * A feature chain as its features (battery.powerOut gives [battery, powerOut]); else [self].
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FeatureList findPath() { return new FeatureList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PATH))); }
    /** Sets {@code aliasIds} in the model's open edit (NoOpenEditException without one). */
    default void setAliasIds(java.util.List<String> value) { $set("aliasIds", value); }
    /** Sets {@code declaredName} in the model's open edit (NoOpenEditException without one). */
    default void setDeclaredName(String value) { $set("declaredName", value); }
    /**
     * Sets {@code declaredShortName} in the model's open edit (NoOpenEditException without one).
     */
    default void setDeclaredShortName(String value) { $set("declaredShortName", value); }
    /** Sets {@code direction} in the model's open edit (NoOpenEditException without one). */
    default void setDirection(String value) { $set("direction", value); }
    /** Sets {@code isAbstract} in the model's open edit (NoOpenEditException without one). */
    default void setIsAbstract(boolean value) { $set("isAbstract", value); }
    /** Sets {@code isComposite} in the model's open edit (NoOpenEditException without one). */
    default void setIsComposite(boolean value) { $set("isComposite", value); }
    /** Sets {@code isConstant} in the model's open edit (NoOpenEditException without one). */
    default void setIsConstant(boolean value) { $set("isConstant", value); }
    /** Sets {@code isDerived} in the model's open edit (NoOpenEditException without one). */
    default void setIsDerived(boolean value) { $set("isDerived", value); }
    /** Sets {@code isEnd} in the model's open edit (NoOpenEditException without one). */
    default void setIsEnd(boolean value) { $set("isEnd", value); }
    /** Sets {@code isOrdered} in the model's open edit (NoOpenEditException without one). */
    default void setIsOrdered(boolean value) { $set("isOrdered", value); }
    /** Sets {@code isPortion} in the model's open edit (NoOpenEditException without one). */
    default void setIsPortion(boolean value) { $set("isPortion", value); }
    /** Sets {@code isSufficient} in the model's open edit (NoOpenEditException without one). */
    default void setIsSufficient(boolean value) { $set("isSufficient", value); }
    /** Sets {@code isUnique} in the model's open edit (NoOpenEditException without one). */
    default void setIsUnique(boolean value) { $set("isUnique", value); }
    /** Sets {@code isVariable} in the model's open edit (NoOpenEditException without one). */
    default void setIsVariable(boolean value) { $set("isVariable", value); }
}
