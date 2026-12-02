// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** The convenience members of Behavior over a list of Behavior elements (see org.openmbee.sysml.ElementList). */
public interface BehaviorListOps {
    /** The list's elements. */
    java.util.List<? extends org.openmbee.sysml.Element> $elements();

    /**
     * The directed features, scoped like the kind lists: those whose direction relative to this
     * behaviour or step, directionOf, is not null. With scope all and libraries all, the
     * specification's parameter. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped.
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
    default FeatureList findParameters(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new FeatureList(org.openmbee.sysml.Model.findAll($elements(), Finds.FIND_PARAMETERS, scope, visibility, libraries)); }
    /**
     * The directed features, scoped like the kind lists: those whose direction relative to this
     * behaviour or step, directionOf, is not null. With scope all and libraries all, the
     * specification's parameter. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves libraries at its default, Libraries.USER.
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
    default FeatureList findParameters(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findParameters(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The directed features, scoped like the kind lists: those whose direction relative to this
     * behaviour or step, directionOf, is not null. With scope all and libraries all, the
     * specification's parameter. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves visibility and libraries at their defaults:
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
    default FeatureList findParameters(org.openmbee.sysml.Scope scope) { return findParameters(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The directed features, scoped like the kind lists: those whose direction relative to this
     * behaviour or step, directionOf, is not null. With scope all and libraries all, the
     * specification's parameter. Over the list's elements, in order: list answers concatenated,
     * absent single answers dropped. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it. If the member refuses for one element,
     *     the call refuses.
     */
    default FeatureList findParameters() { return findParameters(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
}
