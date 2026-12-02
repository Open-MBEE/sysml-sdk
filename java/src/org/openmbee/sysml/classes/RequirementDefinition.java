// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** concrete — SysML 20250201. */
public interface RequirementDefinition extends ConstraintDefinition {
    default java.util.List<PartUsage> getActorParameter() { return $list($model().read(this, "actorParameter", PartUsage.class)); }
    default java.util.List<String> getAliasIds() { return $list($model().read(this, "aliasIds")); }
    default java.util.List<ConstraintUsage> getAssumedConstraint() { return $list($model().read(this, "assumedConstraint", ConstraintUsage.class)); }
    default String getDeclaredName() { return $string($model().read(this, "declaredName")); }
    default String getDeclaredShortName() { return $string($model().read(this, "declaredShortName")); }
    default java.util.List<Type> getDifferencingType() { return $list($model().read(this, "differencingType", Type.class)); }
    default java.util.List<Feature> getDirectedFeature() { return $list($model().read(this, "directedFeature", Feature.class)); }
    default java.util.List<Usage> getDirectedUsage() { return $list($model().read(this, "directedUsage", Usage.class)); }
    default java.util.List<Documentation> getDocumentation() { return $list($model().read(this, "documentation", Documentation.class)); }
    default String getElementId() { return $string($model().read(this, "elementId")); }
    default java.util.List<Feature> getEndFeature() { return $list($model().read(this, "endFeature", Feature.class)); }
    default java.util.List<Expression> getExpression() { return $list($model().read(this, "expression", Expression.class)); }
    default java.util.List<Feature> getFeature() { return $list($model().read(this, "feature", Feature.class)); }
    default java.util.List<FeatureMembership> getFeatureMembership() { return $list($model().read(this, "featureMembership", FeatureMembership.class)); }
    default java.util.List<ConcernUsage> getFramedConcern() { return $list($model().read(this, "framedConcern", ConcernUsage.class)); }
    default java.util.List<Membership> getImportedMembership() { return $list($model().read(this, "importedMembership", Membership.class)); }
    default java.util.List<Feature> getInheritedFeature() { return $list($model().read(this, "inheritedFeature", Feature.class)); }
    default java.util.List<Membership> getInheritedMembership() { return $list($model().read(this, "inheritedMembership", Membership.class)); }
    default java.util.List<Feature> getInput() { return $list($model().read(this, "input", Feature.class)); }
    default java.util.List<Type> getIntersectingType() { return $list($model().read(this, "intersectingType", Type.class)); }
    default Boolean getIsAbstract() { return $bool($model().read(this, "isAbstract")); }
    default Boolean getIsConjugated() { return $bool($model().read(this, "isConjugated")); }
    default Boolean getIsImpliedIncluded() { return $bool($model().read(this, "isImpliedIncluded")); }
    default Boolean getIsIndividual() { return $bool($model().read(this, "isIndividual")); }
    default Boolean getIsLibraryElement() { return $bool($model().read(this, "isLibraryElement")); }
    default Boolean getIsModelLevelEvaluable() { return $bool($model().read(this, "isModelLevelEvaluable")); }
    default Boolean getIsSufficient() { return $bool($model().read(this, "isSufficient")); }
    default Boolean getIsVariation() { return $bool($model().read(this, "isVariation")); }
    default java.util.List<org.openmbee.sysml.Element> getMember() { return $list($model().read(this, "member")); }
    default java.util.List<Membership> getMembership() { return $list($model().read(this, "membership", Membership.class)); }
    default Multiplicity getMultiplicity() { return $ref($model().read(this, "multiplicity", Multiplicity.class)); }
    default String getName() { return $string($model().read(this, "name")); }
    default java.util.List<Feature> getOutput() { return $list($model().read(this, "output", Feature.class)); }
    default java.util.List<ActionUsage> getOwnedAction() { return $list($model().read(this, "ownedAction", ActionUsage.class)); }
    default java.util.List<AllocationUsage> getOwnedAllocation() { return $list($model().read(this, "ownedAllocation", AllocationUsage.class)); }
    default java.util.List<AnalysisCaseUsage> getOwnedAnalysisCase() { return $list($model().read(this, "ownedAnalysisCase", AnalysisCaseUsage.class)); }
    default java.util.List<Annotation> getOwnedAnnotation() { return $list($model().read(this, "ownedAnnotation", Annotation.class)); }
    default java.util.List<AttributeUsage> getOwnedAttribute() { return $list($model().read(this, "ownedAttribute", AttributeUsage.class)); }
    default java.util.List<CalculationUsage> getOwnedCalculation() { return $list($model().read(this, "ownedCalculation", CalculationUsage.class)); }
    default java.util.List<CaseUsage> getOwnedCase() { return $list($model().read(this, "ownedCase", CaseUsage.class)); }
    default java.util.List<ConcernUsage> getOwnedConcern() { return $list($model().read(this, "ownedConcern", ConcernUsage.class)); }
    default Conjugation getOwnedConjugator() { return $ref($model().read(this, "ownedConjugator", Conjugation.class)); }
    default java.util.List<ConnectorAsUsage> getOwnedConnection() { return $list($model().read(this, "ownedConnection", ConnectorAsUsage.class)); }
    default java.util.List<ConstraintUsage> getOwnedConstraint() { return $list($model().read(this, "ownedConstraint", ConstraintUsage.class)); }
    default java.util.List<Differencing> getOwnedDifferencing() { return $list($model().read(this, "ownedDifferencing", Differencing.class)); }
    default java.util.List<Disjoining> getOwnedDisjoining() { return $list($model().read(this, "ownedDisjoining", Disjoining.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedElement() { return $list($model().read(this, "ownedElement")); }
    default java.util.List<Feature> getOwnedEndFeature() { return $list($model().read(this, "ownedEndFeature", Feature.class)); }
    default java.util.List<EnumerationUsage> getOwnedEnumeration() { return $list($model().read(this, "ownedEnumeration", EnumerationUsage.class)); }
    default java.util.List<Feature> getOwnedFeature() { return $list($model().read(this, "ownedFeature", Feature.class)); }
    default java.util.List<FeatureMembership> getOwnedFeatureMembership() { return $list($model().read(this, "ownedFeatureMembership", FeatureMembership.class)); }
    default java.util.List<FlowUsage> getOwnedFlow() { return $list($model().read(this, "ownedFlow", FlowUsage.class)); }
    default java.util.List<Import> getOwnedImport() { return $list($model().read(this, "ownedImport", Import.class)); }
    default java.util.List<InterfaceUsage> getOwnedInterface() { return $list($model().read(this, "ownedInterface", InterfaceUsage.class)); }
    default java.util.List<Intersecting> getOwnedIntersecting() { return $list($model().read(this, "ownedIntersecting", Intersecting.class)); }
    default java.util.List<ItemUsage> getOwnedItem() { return $list($model().read(this, "ownedItem", ItemUsage.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedMember() { return $list($model().read(this, "ownedMember")); }
    default java.util.List<Membership> getOwnedMembership() { return $list($model().read(this, "ownedMembership", Membership.class)); }
    default java.util.List<MetadataUsage> getOwnedMetadata() { return $list($model().read(this, "ownedMetadata", MetadataUsage.class)); }
    default java.util.List<OccurrenceUsage> getOwnedOccurrence() { return $list($model().read(this, "ownedOccurrence", OccurrenceUsage.class)); }
    default java.util.List<PartUsage> getOwnedPart() { return $list($model().read(this, "ownedPart", PartUsage.class)); }
    default java.util.List<PortUsage> getOwnedPort() { return $list($model().read(this, "ownedPort", PortUsage.class)); }
    default java.util.List<ReferenceUsage> getOwnedReference() { return $list($model().read(this, "ownedReference", ReferenceUsage.class)); }
    default java.util.List<Relationship> getOwnedRelationship() { return $list($model().read(this, "ownedRelationship", Relationship.class)); }
    default java.util.List<RenderingUsage> getOwnedRendering() { return $list($model().read(this, "ownedRendering", RenderingUsage.class)); }
    default java.util.List<RequirementUsage> getOwnedRequirement() { return $list($model().read(this, "ownedRequirement", RequirementUsage.class)); }
    default java.util.List<Specialization> getOwnedSpecialization() { return $list($model().read(this, "ownedSpecialization", Specialization.class)); }
    default java.util.List<StateUsage> getOwnedState() { return $list($model().read(this, "ownedState", StateUsage.class)); }
    default java.util.List<Subclassification> getOwnedSubclassification() { return $list($model().read(this, "ownedSubclassification", Subclassification.class)); }
    default java.util.List<TransitionUsage> getOwnedTransition() { return $list($model().read(this, "ownedTransition", TransitionUsage.class)); }
    default java.util.List<Unioning> getOwnedUnioning() { return $list($model().read(this, "ownedUnioning", Unioning.class)); }
    default java.util.List<Usage> getOwnedUsage() { return $list($model().read(this, "ownedUsage", Usage.class)); }
    default java.util.List<UseCaseUsage> getOwnedUseCase() { return $list($model().read(this, "ownedUseCase", UseCaseUsage.class)); }
    default java.util.List<VerificationCaseUsage> getOwnedVerificationCase() { return $list($model().read(this, "ownedVerificationCase", VerificationCaseUsage.class)); }
    default java.util.List<ViewUsage> getOwnedView() { return $list($model().read(this, "ownedView", ViewUsage.class)); }
    default java.util.List<ViewpointUsage> getOwnedViewpoint() { return $list($model().read(this, "ownedViewpoint", ViewpointUsage.class)); }
    default org.openmbee.sysml.Element getOwner() { return $ref($model().read(this, "owner")); }
    default OwningMembership getOwningMembership() { return $ref($model().read(this, "owningMembership", OwningMembership.class)); }
    default Namespace getOwningNamespace() { return $ref($model().read(this, "owningNamespace", Namespace.class)); }
    default Relationship getOwningRelationship() { return $ref($model().read(this, "owningRelationship", Relationship.class)); }
    default java.util.List<Feature> getParameter() { return $list($model().read(this, "parameter", Feature.class)); }
    default String getQualifiedName() { return $string($model().read(this, "qualifiedName")); }
    default String getReqId() { return $string($model().read(this, "reqId")); }
    default java.util.List<ConstraintUsage> getRequiredConstraint() { return $list($model().read(this, "requiredConstraint", ConstraintUsage.class)); }
    default Feature getResult() { return $ref($model().read(this, "result", Feature.class)); }
    default String getShortName() { return $string($model().read(this, "shortName")); }
    default java.util.List<PartUsage> getStakeholderParameter() { return $list($model().read(this, "stakeholderParameter", PartUsage.class)); }
    default java.util.List<Step> getStep() { return $list($model().read(this, "step", Step.class)); }
    default Usage getSubjectParameter() { return $ref($model().read(this, "subjectParameter", Usage.class)); }
    default java.util.List<String> getText() { return $list($model().read(this, "text")); }
    default java.util.List<TextualRepresentation> getTextualRepresentation() { return $list($model().read(this, "textualRepresentation", TextualRepresentation.class)); }
    default java.util.List<Type> getUnioningType() { return $list($model().read(this, "unioningType", Type.class)); }
    default java.util.List<Usage> getUsage() { return $list($model().read(this, "usage", Usage.class)); }
    default java.util.List<Usage> getVariant() { return $list($model().read(this, "variant", Usage.class)); }
    default java.util.List<VariantMembership> getVariantMembership() { return $list($model().read(this, "variantMembership", VariantMembership.class)); }
    default java.util.List<Feature> allRedefinedFeaturesOf(Membership membership) { return $list($model().call(this, "allRedefinedFeaturesOf", new Object[] {membership})); }
    default java.util.List<Type> allSupertypes() { return $list($model().call(this, "allSupertypes", new Object[] {})); }
    default String directionOf(Feature feature) { return $string($model().call(this, "directionOf", new Object[] {feature})); }
    default String directionOfExcluding(Feature feature, java.util.List<Type> excluded) { return $string($model().call(this, "directionOfExcluding", new Object[] {feature, excluded})); }
    default String effectiveName() { return $string($model().call(this, "effectiveName", new Object[] {})); }
    default String effectiveShortName() { return $string($model().call(this, "effectiveShortName", new Object[] {})); }
    default String escapedName() { return $string($model().call(this, "escapedName", new Object[] {})); }
    default java.util.List<Membership> importedMemberships(java.util.List<Namespace> excluded) { return $list($model().call(this, "importedMemberships", new Object[] {excluded})); }
    default java.util.List<Membership> inheritableMemberships(java.util.List<Namespace> excludedNamespaces, java.util.List<Type> excludedTypes, Boolean excludeImplied) { return $list($model().call(this, "inheritableMemberships", new Object[] {excludedNamespaces, excludedTypes, excludeImplied})); }
    default java.util.List<Membership> inheritedMemberships(java.util.List<Namespace> excludedNamespaces, java.util.List<Type> excludedTypes, Boolean excludeImplied) { return $list($model().call(this, "inheritedMemberships", new Object[] {excludedNamespaces, excludedTypes, excludeImplied})); }
    default Boolean isCompatibleWith(Type otherType) { return $bool($model().call(this, "isCompatibleWith", new Object[] {otherType})); }
    default Namespace libraryNamespace() { return $ref($model().call(this, "libraryNamespace", new Object[] {})); }
    default java.util.List<Membership> membershipsOfVisibility(String visibility, java.util.List<Namespace> excluded) { return $list($model().call(this, "membershipsOfVisibility", new Object[] {visibility, excluded})); }
    default java.util.List<Multiplicity> multiplicities() { return $list($model().call(this, "multiplicities", new Object[] {})); }
    default java.util.List<String> namesOf(org.openmbee.sysml.Element element) { return $list($model().call(this, "namesOf", new Object[] {element})); }
    default java.util.List<Membership> nonPrivateMemberships(java.util.List<Namespace> excludedNamespaces, java.util.List<Type> excludedTypes, Boolean excludeImplied) { return $list($model().call(this, "nonPrivateMemberships", new Object[] {excludedNamespaces, excludedTypes, excludeImplied})); }
    default String path() { return $string($model().call(this, "path", new Object[] {})); }
    default String qualificationOf(String qualifiedName) { return $string($model().call(this, "qualificationOf", new Object[] {qualifiedName})); }
    default java.util.List<Membership> removeRedefinedFeatures(java.util.List<Membership> memberships) { return $list($model().call(this, "removeRedefinedFeatures", new Object[] {memberships})); }
    default Membership resolve(String qualifiedName) { return $ref($model().call(this, "resolve", new Object[] {qualifiedName})); }
    default Membership resolveGlobal(String qualifiedName) { return $ref($model().call(this, "resolveGlobal", new Object[] {qualifiedName})); }
    default Membership resolveLocal(String name) { return $ref($model().call(this, "resolveLocal", new Object[] {name})); }
    default Membership resolveVisible(String name) { return $ref($model().call(this, "resolveVisible", new Object[] {name})); }
    default Boolean specializes(Type supertype) { return $bool($model().call(this, "specializes", new Object[] {supertype})); }
    default Boolean specializesFromLibrary(String libraryTypeName) { return $bool($model().call(this, "specializesFromLibrary", new Object[] {libraryTypeName})); }
    default java.util.List<Type> supertypes(Boolean excludeImplied) { return $list($model().call(this, "supertypes", new Object[] {excludeImplied})); }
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
    /** Sets {@code isAbstract} in the model's open edit (NoOpenEditException without one). */
    default void setIsAbstract(boolean value) { $set("isAbstract", value); }
    /** Sets {@code isIndividual} in the model's open edit (NoOpenEditException without one). */
    default void setIsIndividual(boolean value) { $set("isIndividual", value); }
    /** Sets {@code isSufficient} in the model's open edit (NoOpenEditException without one). */
    default void setIsSufficient(boolean value) { $set("isSufficient", value); }
    /** Sets {@code isVariation} in the model's open edit (NoOpenEditException without one). */
    default void setIsVariation(boolean value) { $set("isVariation", value); }
    /** Sets {@code reqId} in the model's open edit (NoOpenEditException without one). */
    default void setReqId(String value) { $set("reqId", value); }
}
