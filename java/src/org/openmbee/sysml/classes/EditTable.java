// Generated — do not edit. Source: edit-metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** The metamodel layer of the edit contract (edit-metamodel.json), as the runtime checks a change against
 * it: per metaclass, the properties an edit sets and the relationship ends it retargets, and the
 * metaclasses each containment property creates. */
public final class EditTable {
    private EditTable() { }

    /** Per metaclass, the properties an edit sets (its {@code settable}). */
    public static final Map<String, Set<String>> SETTABLE = settable();

    /** Per metaclass, the relationship ends an edit retargets (its {@code ends}). */
    public static final Map<String, Set<String>> ENDS = ends();

    /** Per metaclass, the names an end is also set by, each to the end that redefines it (its
     * {@code endAliases}: on a FeatureTyping, {@code general} is its {@code type}). */
    public static final Map<String, Map<String, String>> END_ALIASES = endAliases();

    /** The metaclasses an element's new owned relationship can be: the concrete relationships. */
    public static final Set<String> NEW_OWNED_RELATIONSHIP = names("ActorMembership AllocationDefinition AllocationUsage Annotation Association AssociationStructure BindingConnector BindingConnectorAsUsage ConjugatedPortTyping Conjugation ConnectionDefinition ConnectionUsage Connector CrossSubsetting Dependency Differencing Disjoining ElementFilterMembership EndFeatureMembership FeatureChaining FeatureInverting FeatureMembership FeatureTyping FeatureValue Flow FlowDefinition FlowUsage FramedConcernMembership Interaction InterfaceDefinition InterfaceUsage Intersecting Membership MembershipExpose MembershipImport NamespaceExpose NamespaceImport ObjectiveMembership OwningMembership ParameterMembership PortConjugation Redefinition ReferenceSubsetting RequirementConstraintMembership RequirementVerificationMembership ResultExpressionMembership ReturnParameterMembership Specialization StakeholderMembership StateSubactionMembership Subclassification SubjectMembership Subsetting Succession SuccessionAsUsage SuccessionFlow SuccessionFlowUsage TransitionFeatureMembership TypeFeaturing Unioning VariantMembership ViewRenderingMembership");

    /** The metaclasses a relationship's new owned related element can be: the concrete metaclasses. */
    public static final Set<String> NEW_OWNED_RELATED_ELEMENT = names("AcceptActionUsage ActionDefinition ActionUsage ActorMembership AllocationDefinition AllocationUsage AnalysisCaseDefinition AnalysisCaseUsage AnnotatingElement Annotation AssertConstraintUsage AssignmentActionUsage Association AssociationStructure AttributeDefinition AttributeUsage Behavior BindingConnector BindingConnectorAsUsage BooleanExpression CalculationDefinition CalculationUsage CaseDefinition CaseUsage Class Classifier CollectExpression Comment ConcernDefinition ConcernUsage ConjugatedPortDefinition ConjugatedPortTyping Conjugation ConnectionDefinition ConnectionUsage Connector ConstraintDefinition ConstraintUsage ConstructorExpression CrossSubsetting DataType DecisionNode Definition Dependency Differencing Disjoining Documentation ElementFilterMembership EndFeatureMembership EnumerationDefinition EnumerationUsage EventOccurrenceUsage ExhibitStateUsage Expression Feature FeatureChainExpression FeatureChaining FeatureInverting FeatureMembership FeatureReferenceExpression FeatureTyping FeatureValue Flow FlowDefinition FlowEnd FlowUsage ForLoopActionUsage ForkNode FramedConcernMembership Function IfActionUsage IncludeUseCaseUsage IndexExpression Interaction InterfaceDefinition InterfaceUsage Intersecting Invariant InvocationExpression ItemDefinition ItemUsage JoinNode LibraryPackage LiteralBoolean LiteralExpression LiteralInfinity LiteralInteger LiteralRational LiteralString Membership MembershipExpose MembershipImport MergeNode Metaclass MetadataAccessExpression MetadataDefinition MetadataFeature MetadataUsage Multiplicity MultiplicityRange Namespace NamespaceExpose NamespaceImport NullExpression ObjectiveMembership OccurrenceDefinition OccurrenceUsage OperatorExpression OwningMembership Package ParameterMembership PartDefinition PartUsage PayloadFeature PerformActionUsage PortConjugation PortDefinition PortUsage Predicate Redefinition ReferenceSubsetting ReferenceUsage RenderingDefinition RenderingUsage RequirementConstraintMembership RequirementDefinition RequirementUsage RequirementVerificationMembership ResultExpressionMembership ReturnParameterMembership SatisfyRequirementUsage SelectExpression SendActionUsage Specialization StakeholderMembership StateDefinition StateSubactionMembership StateUsage Step Structure Subclassification SubjectMembership Subsetting Succession SuccessionAsUsage SuccessionFlow SuccessionFlowUsage TerminateActionUsage TextualRepresentation TransitionFeatureMembership TransitionUsage TriggerInvocationExpression Type TypeFeaturing Unioning Usage UseCaseDefinition UseCaseUsage VariantMembership VerificationCaseDefinition VerificationCaseUsage ViewDefinition ViewRenderingMembership ViewUsage ViewpointDefinition ViewpointUsage WhileLoopActionUsage");

    /** Whether the metaclass sets the property: a settable property, or a relationship end (by its name,
     * or by the name of an end it redefines). */
    public static boolean settable(String metaclass, String property) {
        return SETTABLE.getOrDefault(metaclass, Set.of()).contains(property)
            || ENDS.getOrDefault(metaclass, Set.of()).contains(property)
            || END_ALIASES.getOrDefault(metaclass, Map.of()).containsKey(property);
    }

    private static Set<String> names(String spaced) {
        return spaced.isEmpty() ? Set.of() : Set.of(spaced.split(" "));
    }

    private static Map<String, String> aliases(String spaced) {
        Map<String, String> m = new LinkedHashMap<>();
        for (String pair : spaced.split(" ")) {
            int eq = pair.indexOf('=');
            m.put(pair.substring(0, eq), pair.substring(eq + 1));
        }
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, Set<String>> settable() {
        Map<String, Set<String>> m = new LinkedHashMap<>();
        m.put("AcceptActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("ActionDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("ActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("ActorMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("AllocationDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("AllocationUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("AnalysisCaseDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("AnalysisCaseUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("AnnotatingElement", names("aliasIds declaredName declaredShortName"));
        m.put("Annotation", names("aliasIds declaredName declaredShortName"));
        m.put("AssertConstraintUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isNegated isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("AssignmentActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Association", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("AssociationStructure", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("AttributeDefinition", names("aliasIds declaredName declaredShortName isAbstract isSufficient isVariation"));
        m.put("AttributeUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariation"));
        m.put("Behavior", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("BindingConnector", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("BindingConnectorAsUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariation"));
        m.put("BooleanExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("CalculationDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("CalculationUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("CaseDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("CaseUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Class", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("Classifier", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("CollectExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable operator"));
        m.put("Comment", names("aliasIds body declaredName declaredShortName locale"));
        m.put("ConcernDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation reqId"));
        m.put("ConcernUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind reqId"));
        m.put("ConjugatedPortDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("ConjugatedPortTyping", names("aliasIds declaredName declaredShortName"));
        m.put("Conjugation", names("aliasIds declaredName declaredShortName"));
        m.put("ConnectionDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("ConnectionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Connector", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("ConnectorAsUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariation"));
        m.put("ConstraintDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("ConstraintUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("ConstructorExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("ControlNode", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("CrossSubsetting", names("aliasIds declaredName declaredShortName"));
        m.put("DataType", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("DecisionNode", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Definition", names("aliasIds declaredName declaredShortName isAbstract isSufficient isVariation"));
        m.put("Dependency", names("aliasIds declaredName declaredShortName"));
        m.put("Differencing", names("aliasIds declaredName declaredShortName"));
        m.put("Disjoining", names("aliasIds declaredName declaredShortName"));
        m.put("Documentation", names("aliasIds body declaredName declaredShortName locale"));
        m.put("Element", names("aliasIds declaredName declaredShortName"));
        m.put("ElementFilterMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("EndFeatureMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("EnumerationDefinition", names("aliasIds declaredName declaredShortName isAbstract isSufficient isVariation"));
        m.put("EnumerationUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariation"));
        m.put("EventOccurrenceUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("ExhibitStateUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isParallel isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Expose", names("aliasIds declaredName declaredShortName isImportAll isRecursive visibility"));
        m.put("Expression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("Feature", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("FeatureChainExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable operator"));
        m.put("FeatureChaining", names("aliasIds declaredName declaredShortName"));
        m.put("FeatureInverting", names("aliasIds declaredName declaredShortName"));
        m.put("FeatureMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("FeatureReferenceExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("FeatureTyping", names("aliasIds declaredName declaredShortName"));
        m.put("FeatureValue", names("aliasIds declaredName declaredShortName isDefault isInitial visibility"));
        m.put("Flow", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("FlowDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("FlowEnd", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("FlowUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("ForLoopActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("ForkNode", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("FramedConcernMembership", names("aliasIds declaredName declaredShortName kind visibility"));
        m.put("Function", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("IfActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Import", names("aliasIds declaredName declaredShortName isImportAll isRecursive visibility"));
        m.put("IncludeUseCaseUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("IndexExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable operator"));
        m.put("InstantiationExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("Interaction", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("InterfaceDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("InterfaceUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Intersecting", names("aliasIds declaredName declaredShortName"));
        m.put("Invariant", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isNegated isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("InvocationExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("ItemDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("ItemUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("JoinNode", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("LibraryPackage", names("aliasIds declaredName declaredShortName isStandard"));
        m.put("LiteralBoolean", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable value"));
        m.put("LiteralExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("LiteralInfinity", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("LiteralInteger", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable value"));
        m.put("LiteralRational", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable value"));
        m.put("LiteralString", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable value"));
        m.put("LoopActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Membership", names("aliasIds declaredName declaredShortName memberName memberShortName visibility"));
        m.put("MembershipExpose", names("aliasIds declaredName declaredShortName isImportAll isRecursive visibility"));
        m.put("MembershipImport", names("aliasIds declaredName declaredShortName isImportAll isRecursive visibility"));
        m.put("MergeNode", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Metaclass", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("MetadataAccessExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("MetadataDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("MetadataFeature", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("MetadataUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Multiplicity", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("MultiplicityRange", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("Namespace", names("aliasIds declaredName declaredShortName"));
        m.put("NamespaceExpose", names("aliasIds declaredName declaredShortName isImportAll isRecursive visibility"));
        m.put("NamespaceImport", names("aliasIds declaredName declaredShortName isImportAll isRecursive visibility"));
        m.put("NullExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("ObjectiveMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("OccurrenceDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("OccurrenceUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("OperatorExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable operator"));
        m.put("OwningMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("Package", names("aliasIds declaredName declaredShortName"));
        m.put("ParameterMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("PartDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("PartUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("PayloadFeature", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("PerformActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("PortConjugation", names("aliasIds declaredName declaredShortName"));
        m.put("PortDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("PortUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Predicate", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("Redefinition", names("aliasIds declaredName declaredShortName"));
        m.put("ReferenceSubsetting", names("aliasIds declaredName declaredShortName"));
        m.put("ReferenceUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariation"));
        m.put("Relationship", names("aliasIds declaredName declaredShortName"));
        m.put("RenderingDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("RenderingUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("RequirementConstraintMembership", names("aliasIds declaredName declaredShortName kind visibility"));
        m.put("RequirementDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation reqId"));
        m.put("RequirementUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind reqId"));
        m.put("RequirementVerificationMembership", names("aliasIds declaredName declaredShortName kind visibility"));
        m.put("ResultExpressionMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("ReturnParameterMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("SatisfyRequirementUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isNegated isOrdered isPortion isSufficient isUnique isVariation portionKind reqId"));
        m.put("SelectExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable operator"));
        m.put("SendActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Specialization", names("aliasIds declaredName declaredShortName"));
        m.put("StakeholderMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("StateDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isParallel isSufficient isVariation"));
        m.put("StateSubactionMembership", names("aliasIds declaredName declaredShortName kind visibility"));
        m.put("StateUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isParallel isPortion isSufficient isUnique isVariation portionKind"));
        m.put("Step", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("Structure", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("Subclassification", names("aliasIds declaredName declaredShortName"));
        m.put("SubjectMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("Subsetting", names("aliasIds declaredName declaredShortName"));
        m.put("Succession", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("SuccessionAsUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariation"));
        m.put("SuccessionFlow", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable"));
        m.put("SuccessionFlowUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("TerminateActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("TextualRepresentation", names("aliasIds body declaredName declaredShortName language"));
        m.put("TransitionFeatureMembership", names("aliasIds declaredName declaredShortName kind visibility"));
        m.put("TransitionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("TriggerInvocationExpression", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariable kind"));
        m.put("Type", names("aliasIds declaredName declaredShortName isAbstract isSufficient"));
        m.put("TypeFeaturing", names("aliasIds declaredName declaredShortName"));
        m.put("Unioning", names("aliasIds declaredName declaredShortName"));
        m.put("Usage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isOrdered isPortion isSufficient isUnique isVariation"));
        m.put("UseCaseDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("UseCaseUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("VariantMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("VerificationCaseDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("VerificationCaseUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("ViewDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation"));
        m.put("ViewRenderingMembership", names("aliasIds declaredName declaredShortName visibility"));
        m.put("ViewUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        m.put("ViewpointDefinition", names("aliasIds declaredName declaredShortName isAbstract isIndividual isSufficient isVariation reqId"));
        m.put("ViewpointUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind reqId"));
        m.put("WhileLoopActionUsage", names("aliasIds declaredName declaredShortName direction isAbstract isComposite isConstant isDerived isEnd isIndividual isOrdered isPortion isSufficient isUnique isVariation portionKind"));
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, Set<String>> ends() {
        Map<String, Set<String>> m = new LinkedHashMap<>();
        m.put("Annotation", names("annotatedElement"));
        m.put("ConjugatedPortTyping", names("conjugatedPortDefinition general type"));
        m.put("Conjugation", names("originalType"));
        m.put("CrossSubsetting", names("crossedFeature general subsettedFeature"));
        m.put("Differencing", names("differencingType"));
        m.put("Disjoining", names("disjoiningType"));
        m.put("FeatureChaining", names("chainingFeature"));
        m.put("FeatureInverting", names("invertingFeature"));
        m.put("FeatureTyping", names("general type"));
        m.put("Intersecting", names("intersectingType"));
        m.put("Membership", names("memberElement"));
        m.put("MembershipExpose", names("importedMembership"));
        m.put("MembershipImport", names("importedMembership"));
        m.put("NamespaceExpose", names("importedNamespace"));
        m.put("NamespaceImport", names("importedNamespace"));
        m.put("PortConjugation", names("originalPortDefinition originalType"));
        m.put("Redefinition", names("general redefinedFeature subsettedFeature"));
        m.put("ReferenceSubsetting", names("general referencedFeature subsettedFeature"));
        m.put("Specialization", names("general"));
        m.put("Subclassification", names("general superclassifier"));
        m.put("Subsetting", names("general subsettedFeature"));
        m.put("TypeFeaturing", names("featuringType"));
        m.put("Unioning", names("unioningType"));
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, Map<String, String>> endAliases() {
        Map<String, Map<String, String>> m = new LinkedHashMap<>();
        m.put("ConjugatedPortTyping", aliases("general=conjugatedPortDefinition type=conjugatedPortDefinition"));
        m.put("CrossSubsetting", aliases("general=crossedFeature subsettedFeature=crossedFeature"));
        m.put("FeatureTyping", aliases("general=type"));
        m.put("PortConjugation", aliases("originalType=originalPortDefinition"));
        m.put("Redefinition", aliases("general=redefinedFeature subsettedFeature=redefinedFeature"));
        m.put("ReferenceSubsetting", aliases("general=referencedFeature subsettedFeature=referencedFeature"));
        m.put("Subclassification", aliases("general=superclassifier"));
        m.put("Subsetting", aliases("general=subsettedFeature"));
        return Collections.unmodifiableMap(m);
    }
}
