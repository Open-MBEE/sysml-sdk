// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** The convenience members of Namespace over a list of Namespace elements (see org.openmbee.sysml.ElementList). */
public interface NamespaceListOps {
    /** The list's elements. */
    java.util.List<? extends org.openmbee.sysml.Element> $elements();

    /**
     * The features that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default FeatureList findMemberFeatures(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new FeatureList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_FEATURES, scope, visibility, libraries)); }
    /**
     * The features that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default FeatureList findMemberFeatures(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberFeatures(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The features that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default FeatureList findMemberFeatures(org.openmbee.sysml.Scope scope) { return findMemberFeatures(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The features that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FeatureList findMemberFeatures() { return findMemberFeatures(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The feature that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default FeatureList findMemberFeature(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new FeatureList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_FEATURE, name, scope, visibility, libraries)); }
    /**
     * The feature that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default FeatureList findMemberFeature(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberFeature(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The feature that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FeatureList findMemberFeature(String name, org.openmbee.sysml.Scope scope) { return findMemberFeature(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The feature that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FeatureList findMemberFeature(String name) { return findMemberFeature(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usages that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default UsageList findMemberUsages(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new UsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_USAGES, scope, visibility, libraries)); }
    /**
     * The usages that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default UsageList findMemberUsages(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberUsages(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usages that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default UsageList findMemberUsages(org.openmbee.sysml.Scope scope) { return findMemberUsages(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usages that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UsageList findMemberUsages() { return findMemberUsages(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usage that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default UsageList findMemberUsage(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new UsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_USAGE, name, scope, visibility, libraries)); }
    /**
     * The usage that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default UsageList findMemberUsage(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberUsage(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usage that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UsageList findMemberUsage(String name, org.openmbee.sysml.Scope scope) { return findMemberUsage(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usage that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UsageList findMemberUsage(String name) { return findMemberUsage(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ActionUsageList findMemberActions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ActionUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ACTIONS, scope, visibility, libraries)); }
    /**
     * The actions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ActionUsageList findMemberActions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberActions(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ActionUsageList findMemberActions(org.openmbee.sysml.Scope scope) { return findMemberActions(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionUsageList findMemberActions() { return findMemberActions(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The action that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ActionUsageList findMemberAction(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ActionUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ACTION, name, scope, visibility, libraries)); }
    /**
     * The action that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ActionUsageList findMemberAction(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAction(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The action that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionUsageList findMemberAction(String name, org.openmbee.sysml.Scope scope) { return findMemberAction(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The action that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionUsageList findMemberAction(String name) { return findMemberAction(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default AllocationUsageList findMemberAllocations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new AllocationUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ALLOCATIONS, scope, visibility, libraries)); }
    /**
     * The allocations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default AllocationUsageList findMemberAllocations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAllocations(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default AllocationUsageList findMemberAllocations(org.openmbee.sysml.Scope scope) { return findMemberAllocations(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AllocationUsageList findMemberAllocations() { return findMemberAllocations(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocation that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default AllocationUsageList findMemberAllocation(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new AllocationUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ALLOCATION, name, scope, visibility, libraries)); }
    /**
     * The allocation that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default AllocationUsageList findMemberAllocation(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAllocation(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocation that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AllocationUsageList findMemberAllocation(String name, org.openmbee.sysml.Scope scope) { return findMemberAllocation(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocation that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AllocationUsageList findMemberAllocation(String name) { return findMemberAllocation(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default AnalysisCaseUsageList findMemberAnalysisCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new AnalysisCaseUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ANALYSIS_CASES, scope, visibility, libraries)); }
    /**
     * The analysisCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default AnalysisCaseUsageList findMemberAnalysisCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAnalysisCases(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default AnalysisCaseUsageList findMemberAnalysisCases(org.openmbee.sysml.Scope scope) { return findMemberAnalysisCases(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AnalysisCaseUsageList findMemberAnalysisCases() { return findMemberAnalysisCases(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCase that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default AnalysisCaseUsageList findMemberAnalysisCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new AnalysisCaseUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ANALYSIS_CASE, name, scope, visibility, libraries)); }
    /**
     * The analysisCase that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default AnalysisCaseUsageList findMemberAnalysisCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAnalysisCase(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCase that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AnalysisCaseUsageList findMemberAnalysisCase(String name, org.openmbee.sysml.Scope scope) { return findMemberAnalysisCase(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCase that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AnalysisCaseUsageList findMemberAnalysisCase(String name) { return findMemberAnalysisCase(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributes that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default AttributeUsageList findMemberAttributes(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new AttributeUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ATTRIBUTES, scope, visibility, libraries)); }
    /**
     * The attributes that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default AttributeUsageList findMemberAttributes(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAttributes(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributes that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default AttributeUsageList findMemberAttributes(org.openmbee.sysml.Scope scope) { return findMemberAttributes(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributes that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeUsageList findMemberAttributes() { return findMemberAttributes(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attribute that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default AttributeUsageList findMemberAttribute(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new AttributeUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ATTRIBUTE, name, scope, visibility, libraries)); }
    /**
     * The attribute that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default AttributeUsageList findMemberAttribute(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAttribute(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attribute that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeUsageList findMemberAttribute(String name, org.openmbee.sysml.Scope scope) { return findMemberAttribute(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attribute that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeUsageList findMemberAttribute(String name) { return findMemberAttribute(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default CalculationUsageList findMemberCalculations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new CalculationUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CALCULATIONS, scope, visibility, libraries)); }
    /**
     * The calculations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default CalculationUsageList findMemberCalculations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberCalculations(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default CalculationUsageList findMemberCalculations(org.openmbee.sysml.Scope scope) { return findMemberCalculations(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationUsageList findMemberCalculations() { return findMemberCalculations(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculation that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default CalculationUsageList findMemberCalculation(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new CalculationUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CALCULATION, name, scope, visibility, libraries)); }
    /**
     * The calculation that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default CalculationUsageList findMemberCalculation(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberCalculation(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculation that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationUsageList findMemberCalculation(String name, org.openmbee.sysml.Scope scope) { return findMemberCalculation(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculation that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationUsageList findMemberCalculation(String name) { return findMemberCalculation(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The cases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default CaseUsageList findMemberCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new CaseUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CASES, scope, visibility, libraries)); }
    /**
     * The cases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default CaseUsageList findMemberCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberCases(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The cases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default CaseUsageList findMemberCases(org.openmbee.sysml.Scope scope) { return findMemberCases(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The cases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseUsageList findMemberCases() { return findMemberCases(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The case that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default CaseUsageList findMemberCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new CaseUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CASE, name, scope, visibility, libraries)); }
    /**
     * The case that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default CaseUsageList findMemberCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberCase(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The case that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseUsageList findMemberCase(String name, org.openmbee.sysml.Scope scope) { return findMemberCase(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The case that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseUsageList findMemberCase(String name) { return findMemberCase(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concerns that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ConcernUsageList findMemberConcerns(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ConcernUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CONCERNS, scope, visibility, libraries)); }
    /**
     * The concerns that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ConcernUsageList findMemberConcerns(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConcerns(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concerns that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ConcernUsageList findMemberConcerns(org.openmbee.sysml.Scope scope) { return findMemberConcerns(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concerns that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConcernUsageList findMemberConcerns() { return findMemberConcerns(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concern that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ConcernUsageList findMemberConcern(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ConcernUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CONCERN, name, scope, visibility, libraries)); }
    /**
     * The concern that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ConcernUsageList findMemberConcern(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConcern(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concern that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConcernUsageList findMemberConcern(String name, org.openmbee.sysml.Scope scope) { return findMemberConcern(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concern that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConcernUsageList findMemberConcern(String name) { return findMemberConcern(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connections that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ConnectorAsUsageList findMemberConnections(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ConnectorAsUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CONNECTIONS, scope, visibility, libraries)); }
    /**
     * The connections that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ConnectorAsUsageList findMemberConnections(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConnections(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connections that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ConnectorAsUsageList findMemberConnections(org.openmbee.sysml.Scope scope) { return findMemberConnections(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connections that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectorAsUsageList findMemberConnections() { return findMemberConnections(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connection that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ConnectorAsUsageList findMemberConnection(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ConnectorAsUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CONNECTION, name, scope, visibility, libraries)); }
    /**
     * The connection that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ConnectorAsUsageList findMemberConnection(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConnection(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connection that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectorAsUsageList findMemberConnection(String name, org.openmbee.sysml.Scope scope) { return findMemberConnection(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connection that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectorAsUsageList findMemberConnection(String name) { return findMemberConnection(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ConstraintUsageList findMemberConstraints(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ConstraintUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CONSTRAINTS, scope, visibility, libraries)); }
    /**
     * The constraints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ConstraintUsageList findMemberConstraints(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConstraints(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ConstraintUsageList findMemberConstraints(org.openmbee.sysml.Scope scope) { return findMemberConstraints(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintUsageList findMemberConstraints() { return findMemberConstraints(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraint that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ConstraintUsageList findMemberConstraint(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ConstraintUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_CONSTRAINT, name, scope, visibility, libraries)); }
    /**
     * The constraint that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ConstraintUsageList findMemberConstraint(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConstraint(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraint that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintUsageList findMemberConstraint(String name, org.openmbee.sysml.Scope scope) { return findMemberConstraint(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraint that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintUsageList findMemberConstraint(String name) { return findMemberConstraint(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default EnumerationUsageList findMemberEnumerations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new EnumerationUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ENUMERATIONS, scope, visibility, libraries)); }
    /**
     * The enumerations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default EnumerationUsageList findMemberEnumerations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberEnumerations(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default EnumerationUsageList findMemberEnumerations(org.openmbee.sysml.Scope scope) { return findMemberEnumerations(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default EnumerationUsageList findMemberEnumerations() { return findMemberEnumerations(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumeration that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default EnumerationUsageList findMemberEnumeration(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new EnumerationUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ENUMERATION, name, scope, visibility, libraries)); }
    /**
     * The enumeration that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default EnumerationUsageList findMemberEnumeration(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberEnumeration(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumeration that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default EnumerationUsageList findMemberEnumeration(String name, org.openmbee.sysml.Scope scope) { return findMemberEnumeration(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumeration that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default EnumerationUsageList findMemberEnumeration(String name) { return findMemberEnumeration(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flows that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default FlowUsageList findMemberFlows(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new FlowUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_FLOWS, scope, visibility, libraries)); }
    /**
     * The flows that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default FlowUsageList findMemberFlows(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberFlows(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flows that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default FlowUsageList findMemberFlows(org.openmbee.sysml.Scope scope) { return findMemberFlows(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flows that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FlowUsageList findMemberFlows() { return findMemberFlows(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flow that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default FlowUsageList findMemberFlow(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new FlowUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_FLOW, name, scope, visibility, libraries)); }
    /**
     * The flow that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default FlowUsageList findMemberFlow(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberFlow(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flow that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FlowUsageList findMemberFlow(String name, org.openmbee.sysml.Scope scope) { return findMemberFlow(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flow that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FlowUsageList findMemberFlow(String name) { return findMemberFlow(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaces that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default InterfaceUsageList findMemberInterfaces(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new InterfaceUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_INTERFACES, scope, visibility, libraries)); }
    /**
     * The interfaces that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default InterfaceUsageList findMemberInterfaces(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberInterfaces(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaces that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default InterfaceUsageList findMemberInterfaces(org.openmbee.sysml.Scope scope) { return findMemberInterfaces(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaces that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default InterfaceUsageList findMemberInterfaces() { return findMemberInterfaces(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interface that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default InterfaceUsageList findMemberInterface(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new InterfaceUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_INTERFACE, name, scope, visibility, libraries)); }
    /**
     * The interface that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default InterfaceUsageList findMemberInterface(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberInterface(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interface that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default InterfaceUsageList findMemberInterface(String name, org.openmbee.sysml.Scope scope) { return findMemberInterface(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interface that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default InterfaceUsageList findMemberInterface(String name) { return findMemberInterface(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The items that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ItemUsageList findMemberItems(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ItemUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ITEMS, scope, visibility, libraries)); }
    /**
     * The items that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ItemUsageList findMemberItems(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberItems(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The items that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ItemUsageList findMemberItems(org.openmbee.sysml.Scope scope) { return findMemberItems(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The items that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemUsageList findMemberItems() { return findMemberItems(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The item that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ItemUsageList findMemberItem(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ItemUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_ITEM, name, scope, visibility, libraries)); }
    /**
     * The item that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ItemUsageList findMemberItem(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberItem(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The item that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemUsageList findMemberItem(String name, org.openmbee.sysml.Scope scope) { return findMemberItem(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The item that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemUsageList findMemberItem(String name) { return findMemberItem(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrences that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default OccurrenceUsageList findMemberOccurrences(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new OccurrenceUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_OCCURRENCES, scope, visibility, libraries)); }
    /**
     * The occurrences that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default OccurrenceUsageList findMemberOccurrences(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberOccurrences(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrences that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default OccurrenceUsageList findMemberOccurrences(org.openmbee.sysml.Scope scope) { return findMemberOccurrences(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrences that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceUsageList findMemberOccurrences() { return findMemberOccurrences(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrence that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default OccurrenceUsageList findMemberOccurrence(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new OccurrenceUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_OCCURRENCE, name, scope, visibility, libraries)); }
    /**
     * The occurrence that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default OccurrenceUsageList findMemberOccurrence(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberOccurrence(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrence that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceUsageList findMemberOccurrence(String name, org.openmbee.sysml.Scope scope) { return findMemberOccurrence(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrence that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceUsageList findMemberOccurrence(String name) { return findMemberOccurrence(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The parts that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default PartUsageList findMemberParts(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PartUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_PARTS, scope, visibility, libraries)); }
    /**
     * The parts that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default PartUsageList findMemberParts(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberParts(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The parts that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default PartUsageList findMemberParts(org.openmbee.sysml.Scope scope) { return findMemberParts(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The parts that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findMemberParts() { return findMemberParts(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The part that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default PartUsageList findMemberPart(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PartUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_PART, name, scope, visibility, libraries)); }
    /**
     * The part that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default PartUsageList findMemberPart(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberPart(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The part that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findMemberPart(String name, org.openmbee.sysml.Scope scope) { return findMemberPart(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The part that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartUsageList findMemberPart(String name) { return findMemberPart(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The ports that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default PortUsageList findMemberPorts(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PortUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_PORTS, scope, visibility, libraries)); }
    /**
     * The ports that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default PortUsageList findMemberPorts(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberPorts(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The ports that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default PortUsageList findMemberPorts(org.openmbee.sysml.Scope scope) { return findMemberPorts(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The ports that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortUsageList findMemberPorts() { return findMemberPorts(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The port that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default PortUsageList findMemberPort(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PortUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_PORT, name, scope, visibility, libraries)); }
    /**
     * The port that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default PortUsageList findMemberPort(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberPort(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The port that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortUsageList findMemberPort(String name, org.openmbee.sysml.Scope scope) { return findMemberPort(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The port that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortUsageList findMemberPort(String name) { return findMemberPort(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The references that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ReferenceUsageList findMemberReferences(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ReferenceUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_REFERENCES, scope, visibility, libraries)); }
    /**
     * The references that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ReferenceUsageList findMemberReferences(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberReferences(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The references that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ReferenceUsageList findMemberReferences(org.openmbee.sysml.Scope scope) { return findMemberReferences(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The references that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ReferenceUsageList findMemberReferences() { return findMemberReferences(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The reference that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ReferenceUsageList findMemberReference(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ReferenceUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_REFERENCE, name, scope, visibility, libraries)); }
    /**
     * The reference that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ReferenceUsageList findMemberReference(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberReference(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The reference that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ReferenceUsageList findMemberReference(String name, org.openmbee.sysml.Scope scope) { return findMemberReference(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The reference that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ReferenceUsageList findMemberReference(String name) { return findMemberReference(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderings that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default RenderingUsageList findMemberRenderings(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new RenderingUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_RENDERINGS, scope, visibility, libraries)); }
    /**
     * The renderings that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default RenderingUsageList findMemberRenderings(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberRenderings(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderings that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default RenderingUsageList findMemberRenderings(org.openmbee.sysml.Scope scope) { return findMemberRenderings(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderings that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RenderingUsageList findMemberRenderings() { return findMemberRenderings(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The rendering that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default RenderingUsageList findMemberRendering(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new RenderingUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_RENDERING, name, scope, visibility, libraries)); }
    /**
     * The rendering that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default RenderingUsageList findMemberRendering(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberRendering(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The rendering that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RenderingUsageList findMemberRendering(String name, org.openmbee.sysml.Scope scope) { return findMemberRendering(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The rendering that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RenderingUsageList findMemberRendering(String name) { return findMemberRendering(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirements that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default RequirementUsageList findMemberRequirements(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new RequirementUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_REQUIREMENTS, scope, visibility, libraries)); }
    /**
     * The requirements that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default RequirementUsageList findMemberRequirements(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberRequirements(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirements that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default RequirementUsageList findMemberRequirements(org.openmbee.sysml.Scope scope) { return findMemberRequirements(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirements that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementUsageList findMemberRequirements() { return findMemberRequirements(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirement that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default RequirementUsageList findMemberRequirement(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new RequirementUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_REQUIREMENT, name, scope, visibility, libraries)); }
    /**
     * The requirement that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default RequirementUsageList findMemberRequirement(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberRequirement(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirement that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementUsageList findMemberRequirement(String name, org.openmbee.sysml.Scope scope) { return findMemberRequirement(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirement that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementUsageList findMemberRequirement(String name) { return findMemberRequirement(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The states that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default StateUsageList findMemberStates(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new StateUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_STATES, scope, visibility, libraries)); }
    /**
     * The states that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default StateUsageList findMemberStates(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberStates(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The states that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default StateUsageList findMemberStates(org.openmbee.sysml.Scope scope) { return findMemberStates(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The states that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default StateUsageList findMemberStates() { return findMemberStates(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The state that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default StateUsageList findMemberState(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new StateUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_STATE, name, scope, visibility, libraries)); }
    /**
     * The state that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default StateUsageList findMemberState(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberState(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The state that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default StateUsageList findMemberState(String name, org.openmbee.sysml.Scope scope) { return findMemberState(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The state that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default StateUsageList findMemberState(String name) { return findMemberState(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transitions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default TransitionUsageList findMemberTransitions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new TransitionUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_TRANSITIONS, scope, visibility, libraries)); }
    /**
     * The transitions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default TransitionUsageList findMemberTransitions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberTransitions(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transitions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default TransitionUsageList findMemberTransitions(org.openmbee.sysml.Scope scope) { return findMemberTransitions(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transitions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TransitionUsageList findMemberTransitions() { return findMemberTransitions(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transition that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default TransitionUsageList findMemberTransition(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new TransitionUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_TRANSITION, name, scope, visibility, libraries)); }
    /**
     * The transition that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default TransitionUsageList findMemberTransition(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberTransition(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transition that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TransitionUsageList findMemberTransition(String name, org.openmbee.sysml.Scope scope) { return findMemberTransition(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transition that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TransitionUsageList findMemberTransition(String name) { return findMemberTransition(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default UseCaseUsageList findMemberUseCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new UseCaseUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_USE_CASES, scope, visibility, libraries)); }
    /**
     * The useCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default UseCaseUsageList findMemberUseCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberUseCases(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default UseCaseUsageList findMemberUseCases(org.openmbee.sysml.Scope scope) { return findMemberUseCases(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UseCaseUsageList findMemberUseCases() { return findMemberUseCases(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCase that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default UseCaseUsageList findMemberUseCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new UseCaseUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_USE_CASE, name, scope, visibility, libraries)); }
    /**
     * The useCase that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default UseCaseUsageList findMemberUseCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberUseCase(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCase that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UseCaseUsageList findMemberUseCase(String name, org.openmbee.sysml.Scope scope) { return findMemberUseCase(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCase that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UseCaseUsageList findMemberUseCase(String name) { return findMemberUseCase(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCases that are members of this namespace through any membership (owned,
     * aliased, imported, inherited), each once. Over the list's elements, in order: list answers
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
    default VerificationCaseUsageList findMemberVerificationCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new VerificationCaseUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_VERIFICATION_CASES, scope, visibility, libraries)); }
    /**
     * The verificationCases that are members of this namespace through any membership (owned,
     * aliased, imported, inherited), each once. Over the list's elements, in order: list answers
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
    default VerificationCaseUsageList findMemberVerificationCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberVerificationCases(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCases that are members of this namespace through any membership (owned,
     * aliased, imported, inherited), each once. Over the list's elements, in order: list answers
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
    default VerificationCaseUsageList findMemberVerificationCases(org.openmbee.sysml.Scope scope) { return findMemberVerificationCases(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCases that are members of this namespace through any membership (owned,
     * aliased, imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default VerificationCaseUsageList findMemberVerificationCases() { return findMemberVerificationCases(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCase that is a member under this simple name (an alias's name included), or
     * none. Over the list's elements, in order: list answers concatenated, absent single answers
     * dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default VerificationCaseUsageList findMemberVerificationCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new VerificationCaseUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_VERIFICATION_CASE, name, scope, visibility, libraries)); }
    /**
     * The verificationCase that is a member under this simple name (an alias's name included), or
     * none. Over the list's elements, in order: list answers concatenated, absent single answers
     * dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default VerificationCaseUsageList findMemberVerificationCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberVerificationCase(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCase that is a member under this simple name (an alias's name included), or
     * none. Over the list's elements, in order: list answers concatenated, absent single answers
     * dropped. Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default VerificationCaseUsageList findMemberVerificationCase(String name, org.openmbee.sysml.Scope scope) { return findMemberVerificationCase(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCase that is a member under this simple name (an alias's name included), or
     * none. Over the list's elements, in order: list answers concatenated, absent single answers
     * dropped. Leaves scope, visibility and libraries at their defaults: Scope.OWNED,
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default VerificationCaseUsageList findMemberVerificationCase(String name) { return findMemberVerificationCase(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The views that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ViewUsageList findMemberViews(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ViewUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_VIEWS, scope, visibility, libraries)); }
    /**
     * The views that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ViewUsageList findMemberViews(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberViews(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The views that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ViewUsageList findMemberViews(org.openmbee.sysml.Scope scope) { return findMemberViews(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The views that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewUsageList findMemberViews() { return findMemberViews(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The view that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ViewUsageList findMemberView(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ViewUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_VIEW, name, scope, visibility, libraries)); }
    /**
     * The view that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ViewUsageList findMemberView(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberView(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The view that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewUsageList findMemberView(String name, org.openmbee.sysml.Scope scope) { return findMemberView(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The view that is a member under this simple name (an alias's name included), or none. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewUsageList findMemberView(String name) { return findMemberView(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ViewpointUsageList findMemberViewpoints(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ViewpointUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_VIEWPOINTS, scope, visibility, libraries)); }
    /**
     * The viewpoints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ViewpointUsageList findMemberViewpoints(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberViewpoints(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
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
    default ViewpointUsageList findMemberViewpoints(org.openmbee.sysml.Scope scope) { return findMemberViewpoints(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewpointUsageList findMemberViewpoints() { return findMemberViewpoints(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoint that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ViewpointUsageList findMemberViewpoint(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ViewpointUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_VIEWPOINT, name, scope, visibility, libraries)); }
    /**
     * The viewpoint that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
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
    default ViewpointUsageList findMemberViewpoint(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberViewpoint(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoint that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewpointUsageList findMemberViewpoint(String name, org.openmbee.sysml.Scope scope) { return findMemberViewpoint(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoint that is a member under this simple name (an alias's name included), or none.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewpointUsageList findMemberViewpoint(String name) { return findMemberViewpoint(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definitions of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default DefinitionList findDefinitions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new DefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_DEFINITIONS, scope, libraries)); }
    /**
     * The definitions of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default DefinitionList findDefinitions(org.openmbee.sysml.Scope scope) { return findDefinitions(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definitions of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default DefinitionList findDefinitions() { return findDefinitions(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definition with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default DefinitionList findDefinition(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new DefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_DEFINITION, name, scope, libraries)); }
    /**
     * The definition with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default DefinitionList findDefinition(String name, org.openmbee.sysml.Scope scope) { return findDefinition(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definition with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default DefinitionList findDefinition(String name) { return findDefinition(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionDefinitionList findActionDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ActionDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ACTION_DEFS, scope, libraries)); }
    /**
     * The actionDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionDefinitionList findActionDefs(org.openmbee.sysml.Scope scope) { return findActionDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionDefinitionList findActionDefs() { return findActionDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs whose metaclass is exactly ActionDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionDefinitionList findActionDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ActionDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ACTION_DEFS_EXACT, scope, libraries)); }
    /**
     * The actionDefs whose metaclass is exactly ActionDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionDefinitionList findActionDefsExact(org.openmbee.sysml.Scope scope) { return findActionDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs whose metaclass is exactly ActionDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionDefinitionList findActionDefsExact() { return findActionDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Actions::Action; refused where the model's library has no
     * Actions::Action. Over the list's elements, in order: list answers concatenated, absent single
     * answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findActionDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ACTION_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Actions::Action; refused where the model's library has no
     * Actions::Action. Over the list's elements, in order: list answers concatenated, absent single
     * answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findActionDefsSemantic(org.openmbee.sysml.Scope scope) { return findActionDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Actions::Action; refused where the model's library has no
     * Actions::Action. Over the list's elements, in order: list answers concatenated, absent single
     * answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findActionDefsSemantic() { return findActionDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionDefinitionList findActionDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ActionDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ACTION_DEF, name, scope, libraries)); }
    /**
     * The actionDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionDefinitionList findActionDef(String name, org.openmbee.sysml.Scope scope) { return findActionDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ActionDefinitionList findActionDef(String name) { return findActionDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AllocationDefinitionList findAllocationDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AllocationDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ALLOCATION_DEFS, scope, libraries)); }
    /**
     * The allocationDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AllocationDefinitionList findAllocationDefs(org.openmbee.sysml.Scope scope) { return findAllocationDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AllocationDefinitionList findAllocationDefs() { return findAllocationDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Allocations::Allocation; refused where the model's library has no
     * Allocations::Allocation. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findAllocationDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ALLOCATION_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Allocations::Allocation; refused where the model's library has no
     * Allocations::Allocation. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findAllocationDefsSemantic(org.openmbee.sysml.Scope scope) { return findAllocationDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Allocations::Allocation; refused where the model's library has no
     * Allocations::Allocation. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findAllocationDefsSemantic() { return findAllocationDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AllocationDefinitionList findAllocationDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AllocationDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ALLOCATION_DEF, name, scope, libraries)); }
    /**
     * The allocationDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AllocationDefinitionList findAllocationDef(String name, org.openmbee.sysml.Scope scope) { return findAllocationDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AllocationDefinitionList findAllocationDef(String name) { return findAllocationDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AnalysisCaseDefinitionList findAnalysisCaseDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AnalysisCaseDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ANALYSIS_CASE_DEFS, scope, libraries)); }
    /**
     * The analysisCaseDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AnalysisCaseDefinitionList findAnalysisCaseDefs(org.openmbee.sysml.Scope scope) { return findAnalysisCaseDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AnalysisCaseDefinitionList findAnalysisCaseDefs() { return findAnalysisCaseDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize AnalysisCases::AnalysisCase; refused where the model's library has
     * no AnalysisCases::AnalysisCase. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findAnalysisCaseDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ANALYSIS_CASE_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize AnalysisCases::AnalysisCase; refused where the model's library has
     * no AnalysisCases::AnalysisCase. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findAnalysisCaseDefsSemantic(org.openmbee.sysml.Scope scope) { return findAnalysisCaseDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize AnalysisCases::AnalysisCase; refused where the model's library has
     * no AnalysisCases::AnalysisCase. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope and libraries at their defaults:
     * Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findAnalysisCaseDefsSemantic() { return findAnalysisCaseDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AnalysisCaseDefinitionList findAnalysisCaseDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AnalysisCaseDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ANALYSIS_CASE_DEF, name, scope, libraries)); }
    /**
     * The analysisCaseDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AnalysisCaseDefinitionList findAnalysisCaseDef(String name, org.openmbee.sysml.Scope scope) { return findAnalysisCaseDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AnalysisCaseDefinitionList findAnalysisCaseDef(String name) { return findAnalysisCaseDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeDefinitionList findAttributeDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AttributeDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ATTRIBUTE_DEFS, scope, libraries)); }
    /**
     * The attributeDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeDefinitionList findAttributeDefs(org.openmbee.sysml.Scope scope) { return findAttributeDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeDefinitionList findAttributeDefs() { return findAttributeDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs whose metaclass is exactly AttributeDefinition, its subkinds left out. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeDefinitionList findAttributeDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AttributeDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ATTRIBUTE_DEFS_EXACT, scope, libraries)); }
    /**
     * The attributeDefs whose metaclass is exactly AttributeDefinition, its subkinds left out. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeDefinitionList findAttributeDefsExact(org.openmbee.sysml.Scope scope) { return findAttributeDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs whose metaclass is exactly AttributeDefinition, its subkinds left out. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeDefinitionList findAttributeDefsExact() { return findAttributeDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Base::DataValue; refused where the model's library has no
     * Base::DataValue. Over the list's elements, in order: list answers concatenated, absent single
     * answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findAttributeDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ATTRIBUTE_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Base::DataValue; refused where the model's library has no
     * Base::DataValue. Over the list's elements, in order: list answers concatenated, absent single
     * answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findAttributeDefsSemantic(org.openmbee.sysml.Scope scope) { return findAttributeDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Base::DataValue; refused where the model's library has no
     * Base::DataValue. Over the list's elements, in order: list answers concatenated, absent single
     * answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findAttributeDefsSemantic() { return findAttributeDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeDefinitionList findAttributeDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AttributeDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ATTRIBUTE_DEF, name, scope, libraries)); }
    /**
     * The attributeDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeDefinitionList findAttributeDef(String name, org.openmbee.sysml.Scope scope) { return findAttributeDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default AttributeDefinitionList findAttributeDef(String name) { return findAttributeDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationDefinitionList findCalculationDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CalculationDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CALCULATION_DEFS, scope, libraries)); }
    /**
     * The calculationDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationDefinitionList findCalculationDefs(org.openmbee.sysml.Scope scope) { return findCalculationDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationDefinitionList findCalculationDefs() { return findCalculationDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs whose metaclass is exactly CalculationDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationDefinitionList findCalculationDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CalculationDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CALCULATION_DEFS_EXACT, scope, libraries)); }
    /**
     * The calculationDefs whose metaclass is exactly CalculationDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationDefinitionList findCalculationDefsExact(org.openmbee.sysml.Scope scope) { return findCalculationDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs whose metaclass is exactly CalculationDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationDefinitionList findCalculationDefsExact() { return findCalculationDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Calculations::Calculation; refused where the model's library has no
     * Calculations::Calculation. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findCalculationDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CALCULATION_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Calculations::Calculation; refused where the model's library has no
     * Calculations::Calculation. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findCalculationDefsSemantic(org.openmbee.sysml.Scope scope) { return findCalculationDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Calculations::Calculation; refused where the model's library has no
     * Calculations::Calculation. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findCalculationDefsSemantic() { return findCalculationDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationDefinitionList findCalculationDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CalculationDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CALCULATION_DEF, name, scope, libraries)); }
    /**
     * The calculationDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationDefinitionList findCalculationDef(String name, org.openmbee.sysml.Scope scope) { return findCalculationDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CalculationDefinitionList findCalculationDef(String name) { return findCalculationDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseDefinitionList findCaseDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CaseDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CASE_DEFS, scope, libraries)); }
    /**
     * The caseDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseDefinitionList findCaseDefs(org.openmbee.sysml.Scope scope) { return findCaseDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseDefinitionList findCaseDefs() { return findCaseDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs whose metaclass is exactly CaseDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseDefinitionList findCaseDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CaseDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CASE_DEFS_EXACT, scope, libraries)); }
    /**
     * The caseDefs whose metaclass is exactly CaseDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseDefinitionList findCaseDefsExact(org.openmbee.sysml.Scope scope) { return findCaseDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs whose metaclass is exactly CaseDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseDefinitionList findCaseDefsExact() { return findCaseDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Cases::Case; refused where the model's library has no Cases::Case.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findCaseDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CASE_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Cases::Case; refused where the model's library has no Cases::Case.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findCaseDefsSemantic(org.openmbee.sysml.Scope scope) { return findCaseDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Cases::Case; refused where the model's library has no Cases::Case.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findCaseDefsSemantic() { return findCaseDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseDefinitionList findCaseDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CaseDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CASE_DEF, name, scope, libraries)); }
    /**
     * The caseDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseDefinitionList findCaseDef(String name, org.openmbee.sysml.Scope scope) { return findCaseDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default CaseDefinitionList findCaseDef(String name) { return findCaseDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConcernDefinitionList findConcernDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConcernDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONCERN_DEFS, scope, libraries)); }
    /**
     * The concernDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConcernDefinitionList findConcernDefs(org.openmbee.sysml.Scope scope) { return findConcernDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConcernDefinitionList findConcernDefs() { return findConcernDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Requirements::ConcernCheck; refused where the model's library has
     * no Requirements::ConcernCheck. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findConcernDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONCERN_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Requirements::ConcernCheck; refused where the model's library has
     * no Requirements::ConcernCheck. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findConcernDefsSemantic(org.openmbee.sysml.Scope scope) { return findConcernDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Requirements::ConcernCheck; refused where the model's library has
     * no Requirements::ConcernCheck. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findConcernDefsSemantic() { return findConcernDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConcernDefinitionList findConcernDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConcernDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONCERN_DEF, name, scope, libraries)); }
    /**
     * The concernDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConcernDefinitionList findConcernDef(String name, org.openmbee.sysml.Scope scope) { return findConcernDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConcernDefinitionList findConcernDef(String name) { return findConcernDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectionDefinitionList findConnectionDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConnectionDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONNECTION_DEFS, scope, libraries)); }
    /**
     * The connectionDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectionDefinitionList findConnectionDefs(org.openmbee.sysml.Scope scope) { return findConnectionDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectionDefinitionList findConnectionDefs() { return findConnectionDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs whose metaclass is exactly ConnectionDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectionDefinitionList findConnectionDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConnectionDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONNECTION_DEFS_EXACT, scope, libraries)); }
    /**
     * The connectionDefs whose metaclass is exactly ConnectionDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectionDefinitionList findConnectionDefsExact(org.openmbee.sysml.Scope scope) { return findConnectionDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs whose metaclass is exactly ConnectionDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectionDefinitionList findConnectionDefsExact() { return findConnectionDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Connections::Connection; refused where the model's library has no
     * Connections::Connection. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findConnectionDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONNECTION_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Connections::Connection; refused where the model's library has no
     * Connections::Connection. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findConnectionDefsSemantic(org.openmbee.sysml.Scope scope) { return findConnectionDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Connections::Connection; refused where the model's library has no
     * Connections::Connection. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findConnectionDefsSemantic() { return findConnectionDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectionDefinitionList findConnectionDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConnectionDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONNECTION_DEF, name, scope, libraries)); }
    /**
     * The connectionDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectionDefinitionList findConnectionDef(String name, org.openmbee.sysml.Scope scope) { return findConnectionDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConnectionDefinitionList findConnectionDef(String name) { return findConnectionDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintDefinitionList findConstraintDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConstraintDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONSTRAINT_DEFS, scope, libraries)); }
    /**
     * The constraintDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintDefinitionList findConstraintDefs(org.openmbee.sysml.Scope scope) { return findConstraintDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintDefinitionList findConstraintDefs() { return findConstraintDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs whose metaclass is exactly ConstraintDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintDefinitionList findConstraintDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConstraintDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONSTRAINT_DEFS_EXACT, scope, libraries)); }
    /**
     * The constraintDefs whose metaclass is exactly ConstraintDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintDefinitionList findConstraintDefsExact(org.openmbee.sysml.Scope scope) { return findConstraintDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs whose metaclass is exactly ConstraintDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintDefinitionList findConstraintDefsExact() { return findConstraintDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Constraints::ConstraintCheck; refused where the model's library has
     * no Constraints::ConstraintCheck. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findConstraintDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONSTRAINT_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Constraints::ConstraintCheck; refused where the model's library has
     * no Constraints::ConstraintCheck. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findConstraintDefsSemantic(org.openmbee.sysml.Scope scope) { return findConstraintDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Constraints::ConstraintCheck; refused where the model's library has
     * no Constraints::ConstraintCheck. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope and libraries at their defaults:
     * Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findConstraintDefsSemantic() { return findConstraintDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintDefinitionList findConstraintDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConstraintDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_CONSTRAINT_DEF, name, scope, libraries)); }
    /**
     * The constraintDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintDefinitionList findConstraintDef(String name, org.openmbee.sysml.Scope scope) { return findConstraintDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ConstraintDefinitionList findConstraintDef(String name) { return findConstraintDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default EnumerationDefinitionList findEnumerationDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new EnumerationDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ENUMERATION_DEFS, scope, libraries)); }
    /**
     * The enumerationDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default EnumerationDefinitionList findEnumerationDefs(org.openmbee.sysml.Scope scope) { return findEnumerationDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default EnumerationDefinitionList findEnumerationDefs() { return findEnumerationDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default EnumerationDefinitionList findEnumerationDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new EnumerationDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ENUMERATION_DEF, name, scope, libraries)); }
    /**
     * The enumerationDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default EnumerationDefinitionList findEnumerationDef(String name, org.openmbee.sysml.Scope scope) { return findEnumerationDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default EnumerationDefinitionList findEnumerationDef(String name) { return findEnumerationDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FlowDefinitionList findFlowDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new FlowDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_FLOW_DEFS, scope, libraries)); }
    /**
     * The flowDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FlowDefinitionList findFlowDefs(org.openmbee.sysml.Scope scope) { return findFlowDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FlowDefinitionList findFlowDefs() { return findFlowDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Flows::MessageAction; refused where the model's library has no
     * Flows::MessageAction. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findFlowDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_FLOW_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Flows::MessageAction; refused where the model's library has no
     * Flows::MessageAction. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findFlowDefsSemantic(org.openmbee.sysml.Scope scope) { return findFlowDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Flows::MessageAction; refused where the model's library has no
     * Flows::MessageAction. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findFlowDefsSemantic() { return findFlowDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FlowDefinitionList findFlowDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new FlowDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_FLOW_DEF, name, scope, libraries)); }
    /**
     * The flowDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FlowDefinitionList findFlowDef(String name, org.openmbee.sysml.Scope scope) { return findFlowDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FlowDefinitionList findFlowDef(String name) { return findFlowDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default InterfaceDefinitionList findInterfaceDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new InterfaceDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_INTERFACE_DEFS, scope, libraries)); }
    /**
     * The interfaceDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default InterfaceDefinitionList findInterfaceDefs(org.openmbee.sysml.Scope scope) { return findInterfaceDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default InterfaceDefinitionList findInterfaceDefs() { return findInterfaceDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Interfaces::Interface; refused where the model's library has no
     * Interfaces::Interface. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findInterfaceDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_INTERFACE_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Interfaces::Interface; refused where the model's library has no
     * Interfaces::Interface. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findInterfaceDefsSemantic(org.openmbee.sysml.Scope scope) { return findInterfaceDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Interfaces::Interface; refused where the model's library has no
     * Interfaces::Interface. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findInterfaceDefsSemantic() { return findInterfaceDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default InterfaceDefinitionList findInterfaceDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new InterfaceDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_INTERFACE_DEF, name, scope, libraries)); }
    /**
     * The interfaceDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default InterfaceDefinitionList findInterfaceDef(String name, org.openmbee.sysml.Scope scope) { return findInterfaceDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default InterfaceDefinitionList findInterfaceDef(String name) { return findInterfaceDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemDefinitionList findItemDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ItemDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ITEM_DEFS, scope, libraries)); }
    /**
     * The itemDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemDefinitionList findItemDefs(org.openmbee.sysml.Scope scope) { return findItemDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemDefinitionList findItemDefs() { return findItemDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs whose metaclass is exactly ItemDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemDefinitionList findItemDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ItemDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ITEM_DEFS_EXACT, scope, libraries)); }
    /**
     * The itemDefs whose metaclass is exactly ItemDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemDefinitionList findItemDefsExact(org.openmbee.sysml.Scope scope) { return findItemDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs whose metaclass is exactly ItemDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemDefinitionList findItemDefsExact() { return findItemDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Items::Item; refused where the model's library has no Items::Item.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findItemDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ITEM_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Items::Item; refused where the model's library has no Items::Item.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findItemDefsSemantic(org.openmbee.sysml.Scope scope) { return findItemDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Items::Item; refused where the model's library has no Items::Item.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findItemDefsSemantic() { return findItemDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemDefinitionList findItemDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ItemDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_ITEM_DEF, name, scope, libraries)); }
    /**
     * The itemDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemDefinitionList findItemDef(String name, org.openmbee.sysml.Scope scope) { return findItemDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ItemDefinitionList findItemDef(String name) { return findItemDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default MetadataDefinitionList findMetadataDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new MetadataDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_METADATA_DEFS, scope, libraries)); }
    /**
     * The metadataDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default MetadataDefinitionList findMetadataDefs(org.openmbee.sysml.Scope scope) { return findMetadataDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default MetadataDefinitionList findMetadataDefs() { return findMetadataDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default MetadataDefinitionList findMetadataDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new MetadataDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_METADATA_DEF, name, scope, libraries)); }
    /**
     * The metadataDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default MetadataDefinitionList findMetadataDef(String name, org.openmbee.sysml.Scope scope) { return findMetadataDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default MetadataDefinitionList findMetadataDef(String name) { return findMetadataDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceDefinitionList findOccurrenceDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new OccurrenceDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_OCCURRENCE_DEFS, scope, libraries)); }
    /**
     * The occurrenceDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceDefinitionList findOccurrenceDefs(org.openmbee.sysml.Scope scope) { return findOccurrenceDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceDefinitionList findOccurrenceDefs() { return findOccurrenceDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs whose metaclass is exactly OccurrenceDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceDefinitionList findOccurrenceDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new OccurrenceDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_OCCURRENCE_DEFS_EXACT, scope, libraries)); }
    /**
     * The occurrenceDefs whose metaclass is exactly OccurrenceDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceDefinitionList findOccurrenceDefsExact(org.openmbee.sysml.Scope scope) { return findOccurrenceDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs whose metaclass is exactly OccurrenceDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceDefinitionList findOccurrenceDefsExact() { return findOccurrenceDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Occurrences::Occurrence; refused where the model's library has no
     * Occurrences::Occurrence. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findOccurrenceDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_OCCURRENCE_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Occurrences::Occurrence; refused where the model's library has no
     * Occurrences::Occurrence. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findOccurrenceDefsSemantic(org.openmbee.sysml.Scope scope) { return findOccurrenceDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Occurrences::Occurrence; refused where the model's library has no
     * Occurrences::Occurrence. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findOccurrenceDefsSemantic() { return findOccurrenceDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceDefinitionList findOccurrenceDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new OccurrenceDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_OCCURRENCE_DEF, name, scope, libraries)); }
    /**
     * The occurrenceDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceDefinitionList findOccurrenceDef(String name, org.openmbee.sysml.Scope scope) { return findOccurrenceDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default OccurrenceDefinitionList findOccurrenceDef(String name) { return findOccurrenceDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartDefinitionList findPartDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PartDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PART_DEFS, scope, libraries)); }
    /**
     * The partDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartDefinitionList findPartDefs(org.openmbee.sysml.Scope scope) { return findPartDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartDefinitionList findPartDefs() { return findPartDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs whose metaclass is exactly PartDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartDefinitionList findPartDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PartDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PART_DEFS_EXACT, scope, libraries)); }
    /**
     * The partDefs whose metaclass is exactly PartDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartDefinitionList findPartDefsExact(org.openmbee.sysml.Scope scope) { return findPartDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs whose metaclass is exactly PartDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartDefinitionList findPartDefsExact() { return findPartDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Parts::Part; refused where the model's library has no Parts::Part.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findPartDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PART_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Parts::Part; refused where the model's library has no Parts::Part.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findPartDefsSemantic(org.openmbee.sysml.Scope scope) { return findPartDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Parts::Part; refused where the model's library has no Parts::Part.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findPartDefsSemantic() { return findPartDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartDefinitionList findPartDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PartDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PART_DEF, name, scope, libraries)); }
    /**
     * The partDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartDefinitionList findPartDef(String name, org.openmbee.sysml.Scope scope) { return findPartDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PartDefinitionList findPartDef(String name) { return findPartDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortDefinitionList findPortDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PortDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PORT_DEFS, scope, libraries)); }
    /**
     * The portDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortDefinitionList findPortDefs(org.openmbee.sysml.Scope scope) { return findPortDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortDefinitionList findPortDefs() { return findPortDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs whose metaclass is exactly PortDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortDefinitionList findPortDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PortDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PORT_DEFS_EXACT, scope, libraries)); }
    /**
     * The portDefs whose metaclass is exactly PortDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortDefinitionList findPortDefsExact(org.openmbee.sysml.Scope scope) { return findPortDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs whose metaclass is exactly PortDefinition, its subkinds left out. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortDefinitionList findPortDefsExact() { return findPortDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Ports::Port; refused where the model's library has no Ports::Port.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findPortDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PORT_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Ports::Port; refused where the model's library has no Ports::Port.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findPortDefsSemantic(org.openmbee.sysml.Scope scope) { return findPortDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Ports::Port; refused where the model's library has no Ports::Port.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findPortDefsSemantic() { return findPortDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortDefinitionList findPortDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PortDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PORT_DEF, name, scope, libraries)); }
    /**
     * The portDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortDefinitionList findPortDef(String name, org.openmbee.sysml.Scope scope) { return findPortDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PortDefinitionList findPortDef(String name) { return findPortDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RenderingDefinitionList findRenderingDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new RenderingDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_RENDERING_DEFS, scope, libraries)); }
    /**
     * The renderingDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RenderingDefinitionList findRenderingDefs(org.openmbee.sysml.Scope scope) { return findRenderingDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RenderingDefinitionList findRenderingDefs() { return findRenderingDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::Rendering; refused where the model's library has no
     * Views::Rendering. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findRenderingDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_RENDERING_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Views::Rendering; refused where the model's library has no
     * Views::Rendering. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findRenderingDefsSemantic(org.openmbee.sysml.Scope scope) { return findRenderingDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::Rendering; refused where the model's library has no
     * Views::Rendering. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findRenderingDefsSemantic() { return findRenderingDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RenderingDefinitionList findRenderingDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new RenderingDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_RENDERING_DEF, name, scope, libraries)); }
    /**
     * The renderingDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RenderingDefinitionList findRenderingDef(String name, org.openmbee.sysml.Scope scope) { return findRenderingDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RenderingDefinitionList findRenderingDef(String name) { return findRenderingDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementDefinitionList findRequirementDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new RequirementDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_REQUIREMENT_DEFS, scope, libraries)); }
    /**
     * The requirementDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementDefinitionList findRequirementDefs(org.openmbee.sysml.Scope scope) { return findRequirementDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs of this namespace: owned, imported (and inherited) only, or both. Over
     * the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementDefinitionList findRequirementDefs() { return findRequirementDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs whose metaclass is exactly RequirementDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementDefinitionList findRequirementDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new RequirementDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_REQUIREMENT_DEFS_EXACT, scope, libraries)); }
    /**
     * The requirementDefs whose metaclass is exactly RequirementDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementDefinitionList findRequirementDefsExact(org.openmbee.sysml.Scope scope) { return findRequirementDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs whose metaclass is exactly RequirementDefinition, its subkinds left out.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementDefinitionList findRequirementDefsExact() { return findRequirementDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Requirements::RequirementCheck; refused where the model's library
     * has no Requirements::RequirementCheck. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findRequirementDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_REQUIREMENT_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Requirements::RequirementCheck; refused where the model's library
     * has no Requirements::RequirementCheck. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findRequirementDefsSemantic(org.openmbee.sysml.Scope scope) { return findRequirementDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Requirements::RequirementCheck; refused where the model's library
     * has no Requirements::RequirementCheck. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped. Leaves scope and libraries at their defaults:
     * Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findRequirementDefsSemantic() { return findRequirementDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementDefinitionList findRequirementDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new RequirementDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_REQUIREMENT_DEF, name, scope, libraries)); }
    /**
     * The requirementDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementDefinitionList findRequirementDef(String name, org.openmbee.sysml.Scope scope) { return findRequirementDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default RequirementDefinitionList findRequirementDef(String name) { return findRequirementDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default StateDefinitionList findStateDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new StateDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_STATE_DEFS, scope, libraries)); }
    /**
     * The stateDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default StateDefinitionList findStateDefs(org.openmbee.sysml.Scope scope) { return findStateDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default StateDefinitionList findStateDefs() { return findStateDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize States::StateAction; refused where the model's library has no
     * States::StateAction. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findStateDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_STATE_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize States::StateAction; refused where the model's library has no
     * States::StateAction. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findStateDefsSemantic(org.openmbee.sysml.Scope scope) { return findStateDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize States::StateAction; refused where the model's library has no
     * States::StateAction. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findStateDefsSemantic() { return findStateDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default StateDefinitionList findStateDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new StateDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_STATE_DEF, name, scope, libraries)); }
    /**
     * The stateDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default StateDefinitionList findStateDef(String name, org.openmbee.sysml.Scope scope) { return findStateDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default StateDefinitionList findStateDef(String name) { return findStateDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UseCaseDefinitionList findUseCaseDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new UseCaseDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_USE_CASE_DEFS, scope, libraries)); }
    /**
     * The useCaseDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UseCaseDefinitionList findUseCaseDefs(org.openmbee.sysml.Scope scope) { return findUseCaseDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UseCaseDefinitionList findUseCaseDefs() { return findUseCaseDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize UseCases::UseCase; refused where the model's library has no
     * UseCases::UseCase. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findUseCaseDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_USE_CASE_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize UseCases::UseCase; refused where the model's library has no
     * UseCases::UseCase. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findUseCaseDefsSemantic(org.openmbee.sysml.Scope scope) { return findUseCaseDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize UseCases::UseCase; refused where the model's library has no
     * UseCases::UseCase. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findUseCaseDefsSemantic() { return findUseCaseDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UseCaseDefinitionList findUseCaseDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new UseCaseDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_USE_CASE_DEF, name, scope, libraries)); }
    /**
     * The useCaseDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UseCaseDefinitionList findUseCaseDef(String name, org.openmbee.sysml.Scope scope) { return findUseCaseDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default UseCaseDefinitionList findUseCaseDef(String name) { return findUseCaseDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDefs of this namespace: owned, imported (and inherited) only, or both.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default VerificationCaseDefinitionList findVerificationCaseDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new VerificationCaseDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_VERIFICATION_CASE_DEFS, scope, libraries)); }
    /**
     * The verificationCaseDefs of this namespace: owned, imported (and inherited) only, or both.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default VerificationCaseDefinitionList findVerificationCaseDefs(org.openmbee.sysml.Scope scope) { return findVerificationCaseDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDefs of this namespace: owned, imported (and inherited) only, or both.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default VerificationCaseDefinitionList findVerificationCaseDefs() { return findVerificationCaseDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize VerificationCases::VerificationCase; refused where the model's
     * library has no VerificationCases::VerificationCase. Over the list's elements, in order: list
     * answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findVerificationCaseDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_VERIFICATION_CASE_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize VerificationCases::VerificationCase; refused where the model's
     * library has no VerificationCases::VerificationCase. Over the list's elements, in order: list
     * answers concatenated, absent single answers dropped. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findVerificationCaseDefsSemantic(org.openmbee.sysml.Scope scope) { return findVerificationCaseDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize VerificationCases::VerificationCase; refused where the model's
     * library has no VerificationCases::VerificationCase. Over the list's elements, in order: list
     * answers concatenated, absent single answers dropped. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findVerificationCaseDefsSemantic() { return findVerificationCaseDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDef with this simple (effective) name, or none. Over the list's elements,
     * in order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default VerificationCaseDefinitionList findVerificationCaseDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new VerificationCaseDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_VERIFICATION_CASE_DEF, name, scope, libraries)); }
    /**
     * The verificationCaseDef with this simple (effective) name, or none. Over the list's elements,
     * in order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default VerificationCaseDefinitionList findVerificationCaseDef(String name, org.openmbee.sysml.Scope scope) { return findVerificationCaseDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDef with this simple (effective) name, or none. Over the list's elements,
     * in order: list answers concatenated, absent single answers dropped. Leaves scope and
     * libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default VerificationCaseDefinitionList findVerificationCaseDef(String name) { return findVerificationCaseDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewDefinitionList findViewDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ViewDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_VIEW_DEFS, scope, libraries)); }
    /**
     * The viewDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewDefinitionList findViewDefs(org.openmbee.sysml.Scope scope) { return findViewDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewDefinitionList findViewDefs() { return findViewDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::View; refused where the model's library has no Views::View.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findViewDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_VIEW_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Views::View; refused where the model's library has no Views::View.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findViewDefsSemantic(org.openmbee.sysml.Scope scope) { return findViewDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::View; refused where the model's library has no Views::View.
     * Over the list's elements, in order: list answers concatenated, absent single answers dropped.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findViewDefsSemantic() { return findViewDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewDefinitionList findViewDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ViewDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_VIEW_DEF, name, scope, libraries)); }
    /**
     * The viewDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewDefinitionList findViewDef(String name, org.openmbee.sysml.Scope scope) { return findViewDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDef with this simple (effective) name, or none. Over the list's elements, in order:
     * list answers concatenated, absent single answers dropped. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewDefinitionList findViewDef(String name) { return findViewDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewpointDefinitionList findViewpointDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ViewpointDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_VIEWPOINT_DEFS, scope, libraries)); }
    /**
     * The viewpointDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewpointDefinitionList findViewpointDefs(org.openmbee.sysml.Scope scope) { return findViewpointDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDefs of this namespace: owned, imported (and inherited) only, or both. Over the
     * list's elements, in order: list answers concatenated, absent single answers dropped. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewpointDefinitionList findViewpointDefs() { return findViewpointDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::ViewpointCheck; refused where the model's library has no
     * Views::ViewpointCheck. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findViewpointDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_VIEWPOINT_DEFS_SEMANTIC, scope, libraries)); }
    /**
     * The types that specialize Views::ViewpointCheck; refused where the model's library has no
     * Views::ViewpointCheck. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findViewpointDefsSemantic(org.openmbee.sysml.Scope scope) { return findViewpointDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::ViewpointCheck; refused where the model's library has no
     * Views::ViewpointCheck. Over the list's elements, in order: list answers concatenated, absent
     * single answers dropped. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default TypeList findViewpointDefsSemantic() { return findViewpointDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewpointDefinitionList findViewpointDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ViewpointDefinitionList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_VIEWPOINT_DEF, name, scope, libraries)); }
    /**
     * The viewpointDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewpointDefinitionList findViewpointDef(String name, org.openmbee.sysml.Scope scope) { return findViewpointDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDef with this simple (effective) name, or none. Over the list's elements, in
     * order: list answers concatenated, absent single answers dropped. Leaves scope and libraries
     * at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default ViewpointDefinitionList findViewpointDef(String name) { return findViewpointDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The packages this namespace owns. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PackageList findPackages() { return new PackageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PACKAGES)); }
    /**
     * The owned package with this simple name, or none. Over the list's elements, in order: list
     * answers concatenated, absent single answers dropped.
     *
     * @param name The simple name to look for.
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default PackageList findPackage(String name) { return new PackageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PACKAGE, name)); }
    /**
     * The metadata usages this namespace owns, whatever they annotate (metadata M about other;
     * included). Owned only: metadata is about the element that owns it, so it is never read
     * through inheritance or imports. Over the list's elements, in order: list answers
     * concatenated, absent single answers dropped.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default MetadataUsageList findMemberMetadata() { return new MetadataUsageList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_MEMBER_METADATA)); }
}
