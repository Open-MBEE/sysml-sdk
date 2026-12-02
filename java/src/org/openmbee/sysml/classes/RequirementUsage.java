// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** concrete — SysML 20250201. */
public interface RequirementUsage extends ConstraintUsage {
    default java.util.List<PartUsage> getActorParameter() { return $list($model().read(this, "actorParameter", PartUsage.class)); }
    default java.util.List<String> getAliasIds() { return $list($model().read(this, "aliasIds")); }
    default java.util.List<ConstraintUsage> getAssumedConstraint() { return $list($model().read(this, "assumedConstraint", ConstraintUsage.class)); }
    default java.util.List<Behavior> getBehavior() { return $list($model().read(this, "behavior", Behavior.class)); }
    default java.util.List<Feature> getChainingFeature() { return $list($model().read(this, "chainingFeature", Feature.class)); }
    default Predicate getConstraintDefinition() { return $ref($model().read(this, "constraintDefinition", Predicate.class)); }
    default Feature getCrossFeature() { return $ref($model().read(this, "crossFeature", Feature.class)); }
    default String getDeclaredName() { return $string($model().read(this, "declaredName")); }
    default String getDeclaredShortName() { return $string($model().read(this, "declaredShortName")); }
    default java.util.List<Classifier> getDefinition() { return $list($model().read(this, "definition", Classifier.class)); }
    default java.util.List<Type> getDifferencingType() { return $list($model().read(this, "differencingType", Type.class)); }
    default java.util.List<Feature> getDirectedFeature() { return $list($model().read(this, "directedFeature", Feature.class)); }
    default java.util.List<Usage> getDirectedUsage() { return $list($model().read(this, "directedUsage", Usage.class)); }
    default String getDirection() { return $string($model().read(this, "direction")); }
    default java.util.List<Documentation> getDocumentation() { return $list($model().read(this, "documentation", Documentation.class)); }
    default String getElementId() { return $string($model().read(this, "elementId")); }
    default java.util.List<Feature> getEndFeature() { return $list($model().read(this, "endFeature", Feature.class)); }
    default Type getEndOwningType() { return $ref($model().read(this, "endOwningType", Type.class)); }
    default java.util.List<Feature> getFeature() { return $list($model().read(this, "feature", Feature.class)); }
    default java.util.List<FeatureMembership> getFeatureMembership() { return $list($model().read(this, "featureMembership", FeatureMembership.class)); }
    default Feature getFeatureTarget() { return $ref($model().read(this, "featureTarget", Feature.class)); }
    default java.util.List<Type> getFeaturingType() { return $list($model().read(this, "featuringType", Type.class)); }
    default java.util.List<ConcernUsage> getFramedConcern() { return $list($model().read(this, "framedConcern", ConcernUsage.class)); }
    default Function getFunction() { return $ref($model().read(this, "function", Function.class)); }
    default java.util.List<Membership> getImportedMembership() { return $list($model().read(this, "importedMembership", Membership.class)); }
    default OccurrenceDefinition getIndividualDefinition() { return $ref($model().read(this, "individualDefinition", OccurrenceDefinition.class)); }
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
    default Boolean getIsIndividual() { return $bool($model().read(this, "isIndividual")); }
    default Boolean getIsLibraryElement() { return $bool($model().read(this, "isLibraryElement")); }
    default Boolean getIsModelLevelEvaluable() { return $bool($model().read(this, "isModelLevelEvaluable")); }
    default Boolean getIsOrdered() { return $bool($model().read(this, "isOrdered")); }
    default Boolean getIsPortion() { return $bool($model().read(this, "isPortion")); }
    default Boolean getIsReference() { return $bool($model().read(this, "isReference")); }
    default Boolean getIsSufficient() { return $bool($model().read(this, "isSufficient")); }
    default Boolean getIsUnique() { return $bool($model().read(this, "isUnique")); }
    default Boolean getIsVariable() { return $bool($model().read(this, "isVariable")); }
    default Boolean getIsVariation() { return $bool($model().read(this, "isVariation")); }
    default Boolean getMayTimeVary() { return $bool($model().read(this, "mayTimeVary")); }
    default java.util.List<org.openmbee.sysml.Element> getMember() { return $list($model().read(this, "member")); }
    default java.util.List<Membership> getMembership() { return $list($model().read(this, "membership", Membership.class)); }
    default Multiplicity getMultiplicity() { return $ref($model().read(this, "multiplicity", Multiplicity.class)); }
    default String getName() { return $string($model().read(this, "name")); }
    default java.util.List<ActionUsage> getNestedAction() { return $list($model().read(this, "nestedAction", ActionUsage.class)); }
    default java.util.List<AllocationUsage> getNestedAllocation() { return $list($model().read(this, "nestedAllocation", AllocationUsage.class)); }
    default java.util.List<AnalysisCaseUsage> getNestedAnalysisCase() { return $list($model().read(this, "nestedAnalysisCase", AnalysisCaseUsage.class)); }
    default java.util.List<AttributeUsage> getNestedAttribute() { return $list($model().read(this, "nestedAttribute", AttributeUsage.class)); }
    default java.util.List<CalculationUsage> getNestedCalculation() { return $list($model().read(this, "nestedCalculation", CalculationUsage.class)); }
    default java.util.List<CaseUsage> getNestedCase() { return $list($model().read(this, "nestedCase", CaseUsage.class)); }
    default java.util.List<ConcernUsage> getNestedConcern() { return $list($model().read(this, "nestedConcern", ConcernUsage.class)); }
    default java.util.List<ConnectorAsUsage> getNestedConnection() { return $list($model().read(this, "nestedConnection", ConnectorAsUsage.class)); }
    default java.util.List<ConstraintUsage> getNestedConstraint() { return $list($model().read(this, "nestedConstraint", ConstraintUsage.class)); }
    default java.util.List<EnumerationUsage> getNestedEnumeration() { return $list($model().read(this, "nestedEnumeration", EnumerationUsage.class)); }
    default java.util.List<FlowUsage> getNestedFlow() { return $list($model().read(this, "nestedFlow", FlowUsage.class)); }
    default java.util.List<InterfaceUsage> getNestedInterface() { return $list($model().read(this, "nestedInterface", InterfaceUsage.class)); }
    default java.util.List<ItemUsage> getNestedItem() { return $list($model().read(this, "nestedItem", ItemUsage.class)); }
    default java.util.List<MetadataUsage> getNestedMetadata() { return $list($model().read(this, "nestedMetadata", MetadataUsage.class)); }
    default java.util.List<OccurrenceUsage> getNestedOccurrence() { return $list($model().read(this, "nestedOccurrence", OccurrenceUsage.class)); }
    default java.util.List<PartUsage> getNestedPart() { return $list($model().read(this, "nestedPart", PartUsage.class)); }
    default java.util.List<PortUsage> getNestedPort() { return $list($model().read(this, "nestedPort", PortUsage.class)); }
    default java.util.List<ReferenceUsage> getNestedReference() { return $list($model().read(this, "nestedReference", ReferenceUsage.class)); }
    default java.util.List<RenderingUsage> getNestedRendering() { return $list($model().read(this, "nestedRendering", RenderingUsage.class)); }
    default java.util.List<RequirementUsage> getNestedRequirement() { return $list($model().read(this, "nestedRequirement", RequirementUsage.class)); }
    default java.util.List<StateUsage> getNestedState() { return $list($model().read(this, "nestedState", StateUsage.class)); }
    default java.util.List<TransitionUsage> getNestedTransition() { return $list($model().read(this, "nestedTransition", TransitionUsage.class)); }
    default java.util.List<Usage> getNestedUsage() { return $list($model().read(this, "nestedUsage", Usage.class)); }
    default java.util.List<UseCaseUsage> getNestedUseCase() { return $list($model().read(this, "nestedUseCase", UseCaseUsage.class)); }
    default java.util.List<VerificationCaseUsage> getNestedVerificationCase() { return $list($model().read(this, "nestedVerificationCase", VerificationCaseUsage.class)); }
    default java.util.List<ViewUsage> getNestedView() { return $list($model().read(this, "nestedView", ViewUsage.class)); }
    default java.util.List<ViewpointUsage> getNestedViewpoint() { return $list($model().read(this, "nestedViewpoint", ViewpointUsage.class)); }
    default java.util.List<Class> getOccurrenceDefinition() { return $list($model().read(this, "occurrenceDefinition", Class.class)); }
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
    default Definition getOwningDefinition() { return $ref($model().read(this, "owningDefinition", Definition.class)); }
    default FeatureMembership getOwningFeatureMembership() { return $ref($model().read(this, "owningFeatureMembership", FeatureMembership.class)); }
    default OwningMembership getOwningMembership() { return $ref($model().read(this, "owningMembership", OwningMembership.class)); }
    default Namespace getOwningNamespace() { return $ref($model().read(this, "owningNamespace", Namespace.class)); }
    default Relationship getOwningRelationship() { return $ref($model().read(this, "owningRelationship", Relationship.class)); }
    default Type getOwningType() { return $ref($model().read(this, "owningType", Type.class)); }
    default Usage getOwningUsage() { return $ref($model().read(this, "owningUsage", Usage.class)); }
    default java.util.List<Feature> getParameter() { return $list($model().read(this, "parameter", Feature.class)); }
    default String getPortionKind() { return $string($model().read(this, "portionKind")); }
    default Predicate getPredicate() { return $ref($model().read(this, "predicate", Predicate.class)); }
    default String getQualifiedName() { return $string($model().read(this, "qualifiedName")); }
    default String getReqId() { return $string($model().read(this, "reqId")); }
    default java.util.List<ConstraintUsage> getRequiredConstraint() { return $list($model().read(this, "requiredConstraint", ConstraintUsage.class)); }
    default RequirementDefinition getRequirementDefinition() { return $ref($model().read(this, "requirementDefinition", RequirementDefinition.class)); }
    default Feature getResult() { return $ref($model().read(this, "result", Feature.class)); }
    default String getShortName() { return $string($model().read(this, "shortName")); }
    default java.util.List<PartUsage> getStakeholderParameter() { return $list($model().read(this, "stakeholderParameter", PartUsage.class)); }
    default Usage getSubjectParameter() { return $ref($model().read(this, "subjectParameter", Usage.class)); }
    default java.util.List<String> getText() { return $list($model().read(this, "text")); }
    default java.util.List<TextualRepresentation> getTextualRepresentation() { return $list($model().read(this, "textualRepresentation", TextualRepresentation.class)); }
    default java.util.List<Type> getType() { return $list($model().read(this, "type", Type.class)); }
    default java.util.List<Type> getUnioningType() { return $list($model().read(this, "unioningType", Type.class)); }
    default java.util.List<Usage> getUsage() { return $list($model().read(this, "usage", Usage.class)); }
    default java.util.List<Usage> getVariant() { return $list($model().read(this, "variant", Usage.class)); }
    default java.util.List<VariantMembership> getVariantMembership() { return $list($model().read(this, "variantMembership", VariantMembership.class)); }
    default java.util.List<Feature> allRedefinedFeatures() { return $list($model().call(this, "allRedefinedFeatures", new Object[] {})); }
    default java.util.List<Feature> allRedefinedFeaturesOf(Membership membership) { return $list($model().call(this, "allRedefinedFeaturesOf", new Object[] {membership})); }
    default java.util.List<Type> allSupertypes() { return $list($model().call(this, "allSupertypes", new Object[] {})); }
    default java.util.List<Type> asCartesianProduct() { return $list($model().call(this, "asCartesianProduct", new Object[] {})); }
    default Boolean canAccess(Feature feature) { return $bool($model().call(this, "canAccess", new Object[] {feature})); }
    default Boolean checkCondition(org.openmbee.sysml.Element target) { return $bool($model().call(this, "checkCondition", new Object[] {target})); }
    default String directionFor(Type type) { return $string($model().call(this, "directionFor", new Object[] {type})); }
    default String directionOf(Feature feature) { return $string($model().call(this, "directionOf", new Object[] {feature})); }
    default String directionOfExcluding(Feature feature, java.util.List<Type> excluded) { return $string($model().call(this, "directionOfExcluding", new Object[] {feature, excluded})); }
    default String effectiveName() { return $string($model().call(this, "effectiveName", new Object[] {})); }
    default String effectiveShortName() { return $string($model().call(this, "effectiveShortName", new Object[] {})); }
    default String escapedName() { return $string($model().call(this, "escapedName", new Object[] {})); }
    default java.util.List<org.openmbee.sysml.Element> evaluate(org.openmbee.sysml.Element target) { return $list($model().call(this, "evaluate", new Object[] {target})); }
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
    default Boolean modelLevelEvaluable(java.util.List<Feature> visited) { return $bool($model().call(this, "modelLevelEvaluable", new Object[] {visited})); }
    default java.util.List<Multiplicity> multiplicities() { return $list($model().call(this, "multiplicities", new Object[] {})); }
    default java.util.List<String> namesOf(org.openmbee.sysml.Element element) { return $list($model().call(this, "namesOf", new Object[] {element})); }
    default Feature namingFeature() { return $ref($model().call(this, "namingFeature", new Object[] {})); }
    default java.util.List<Membership> nonPrivateMemberships(java.util.List<Namespace> excludedNamespaces, java.util.List<Type> excludedTypes, Boolean excludeImplied) { return $list($model().call(this, "nonPrivateMemberships", new Object[] {excludedNamespaces, excludedTypes, excludeImplied})); }
    default Feature ownedCrossFeature() { return $ref($model().call(this, "ownedCrossFeature", new Object[] {})); }
    default String path() { return $string($model().call(this, "path", new Object[] {})); }
    default String qualificationOf(String qualifiedName) { return $string($model().call(this, "qualificationOf", new Object[] {qualifiedName})); }
    default Boolean redefines(Feature redefinedFeature) { return $bool($model().call(this, "redefines", new Object[] {redefinedFeature})); }
    default Boolean redefinesFromLibrary(String libraryFeatureName) { return $bool($model().call(this, "redefinesFromLibrary", new Object[] {libraryFeatureName})); }
    default Feature referencedFeatureTarget() { return $ref($model().call(this, "referencedFeatureTarget", new Object[] {})); }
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
     * The subject of a case or requirement, owned or inherited: its own where it declares one
     * (which redefines the one it inherits), else the one it inherits, from the library at the
     * latest (a requirement's `RequirementCheck::subj`). The specification's subjectParameter.
     *
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Usage findSubject() { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_SUBJECT)); }
    /**
     * The actors of a case or requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's actorParameter (the library declares no actors: its `actors` are not
     * actor parameters).
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findActors(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PartUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ACTORS, scope, visibility, libraries))); }
    /**
     * The actors of a case or requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's actorParameter (the library declares no actors: its `actors` are not
     * actor parameters). Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findActors(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findActors(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actors of a case or requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's actorParameter (the library declares no actors: its `actors` are not
     * actor parameters). Leaves visibility and libraries at their defaults: VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findActors(org.openmbee.sysml.Scope scope) { return findActors(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actors of a case or requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's actorParameter (the library declares no actors: its `actors` are not
     * actor parameters). Leaves scope, visibility and libraries at their defaults: Scope.OWNED,
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findActors() { return findActors(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stakeholders of a requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's stakeholderParameter (the library declares none: its `stakeholders`
     * are not stakeholder parameters).
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findStakeholders(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PartUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_STAKEHOLDERS, scope, visibility, libraries))); }
    /**
     * The stakeholders of a requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's stakeholderParameter (the library declares none: its `stakeholders`
     * are not stakeholder parameters). Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findStakeholders(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findStakeholders(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stakeholders of a requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's stakeholderParameter (the library declares none: its `stakeholders`
     * are not stakeholder parameters). Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findStakeholders(org.openmbee.sysml.Scope scope) { return findStakeholders(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stakeholders of a requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's stakeholderParameter (the library declares none: its `stakeholders`
     * are not stakeholder parameters). Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findStakeholders() { return findStakeholders(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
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
    /** Sets {@code isIndividual} in the model's open edit (NoOpenEditException without one). */
    default void setIsIndividual(boolean value) { $set("isIndividual", value); }
    /** Sets {@code isOrdered} in the model's open edit (NoOpenEditException without one). */
    default void setIsOrdered(boolean value) { $set("isOrdered", value); }
    /** Sets {@code isPortion} in the model's open edit (NoOpenEditException without one). */
    default void setIsPortion(boolean value) { $set("isPortion", value); }
    /** Sets {@code isSufficient} in the model's open edit (NoOpenEditException without one). */
    default void setIsSufficient(boolean value) { $set("isSufficient", value); }
    /** Sets {@code isUnique} in the model's open edit (NoOpenEditException without one). */
    default void setIsUnique(boolean value) { $set("isUnique", value); }
    /**
     * The metaclass RequirementUsage does not set {@code isVariable}: it is not set through an edit
     * here (edit-metamodel.json). Throws UnsupportedOperationException.
     */
    default void setIsVariable(boolean value) { throw new UnsupportedOperationException("RequirementUsage.isVariable is not set through an edit (edit-metamodel.json)"); }
    /** Sets {@code isVariation} in the model's open edit (NoOpenEditException without one). */
    default void setIsVariation(boolean value) { $set("isVariation", value); }
    /** Sets {@code portionKind} in the model's open edit (NoOpenEditException without one). */
    default void setPortionKind(String value) { $set("portionKind", value); }
    /** Sets {@code reqId} in the model's open edit (NoOpenEditException without one). */
    default void setReqId(String value) { $set("reqId", value); }
}
