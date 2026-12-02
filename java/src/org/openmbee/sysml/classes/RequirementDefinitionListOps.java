// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** The convenience members of RequirementDefinition over a list of RequirementDefinition elements (see org.openmbee.sysml.ElementList). */
public interface RequirementDefinitionListOps {
    /** The list's elements. */
    java.util.List<? extends org.openmbee.sysml.Element> $elements();

    /**
     * The subject of a case or requirement, owned or inherited: its own where it declares one
     * (which redefines the one it inherits), else the one it inherits, from the library at the
     * latest (a requirement's `RequirementCheck::subj`). The specification's subjectParameter. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UsageList findSubject() { return new UsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_SUBJECT)); }
    /**
     * The actors of a case or requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's actorParameter (the library declares no actors: its `actors` are not
     * actor parameters). Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findActors(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PartUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ACTORS, scope, visibility, libraries)); }
    /**
     * The actors of a case or requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's actorParameter (the library declares no actors: its `actors` are not
     * actor parameters). Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findActors(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findActors(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actors of a case or requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's actorParameter (the library declares no actors: its `actors` are not
     * actor parameters). Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findActors(org.openmbee.sysml.Scope scope) { return findActors(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actors of a case or requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's actorParameter (the library declares no actors: its `actors` are not
     * actor parameters). Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findActors() { return findActors(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stakeholders of a requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's stakeholderParameter (the library declares none: its `stakeholders`
     * are not stakeholder parameters). Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findStakeholders(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PartUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_STAKEHOLDERS, scope, visibility, libraries)); }
    /**
     * The stakeholders of a requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's stakeholderParameter (the library declares none: its `stakeholders`
     * are not stakeholder parameters). Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findStakeholders(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findStakeholders(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stakeholders of a requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's stakeholderParameter (the library declares none: its `stakeholders`
     * are not stakeholder parameters). Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves visibility and libraries at their
     * defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findStakeholders(org.openmbee.sysml.Scope scope) { return findStakeholders(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stakeholders of a requirement, scoped like the kind lists. With scope all and libraries
     * all, the specification's stakeholderParameter (the library declares none: its `stakeholders`
     * are not stakeholder parameters). Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findStakeholders() { return findStakeholders(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
}
