// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py.
package org.openmbee.sysml.classes;

/** concrete — KerML 20250201. */
public interface Namespace extends org.openmbee.sysml.Element, org.openmbee.sysml.NamespaceEdits {
    default java.util.List<String> getAliasIds() { return $list($model().read(this, "aliasIds")); }
    default String getDeclaredName() { return $string($model().read(this, "declaredName")); }
    default String getDeclaredShortName() { return $string($model().read(this, "declaredShortName")); }
    default java.util.List<Documentation> getDocumentation() { return $list($model().read(this, "documentation", Documentation.class)); }
    default String getElementId() { return $string($model().read(this, "elementId")); }
    default java.util.List<Membership> getImportedMembership() { return $list($model().read(this, "importedMembership", Membership.class)); }
    default Boolean getIsImpliedIncluded() { return $bool($model().read(this, "isImpliedIncluded")); }
    default Boolean getIsLibraryElement() { return $bool($model().read(this, "isLibraryElement")); }
    default java.util.List<org.openmbee.sysml.Element> getMember() { return $list($model().read(this, "member")); }
    default java.util.List<Membership> getMembership() { return $list($model().read(this, "membership", Membership.class)); }
    default String getName() { return $string($model().read(this, "name")); }
    default java.util.List<Annotation> getOwnedAnnotation() { return $list($model().read(this, "ownedAnnotation", Annotation.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedElement() { return $list($model().read(this, "ownedElement")); }
    default java.util.List<Import> getOwnedImport() { return $list($model().read(this, "ownedImport", Import.class)); }
    default java.util.List<org.openmbee.sysml.Element> getOwnedMember() { return $list($model().read(this, "ownedMember")); }
    default java.util.List<Membership> getOwnedMembership() { return $list($model().read(this, "ownedMembership", Membership.class)); }
    default java.util.List<Relationship> getOwnedRelationship() { return $list($model().read(this, "ownedRelationship", Relationship.class)); }
    default org.openmbee.sysml.Element getOwner() { return $ref($model().read(this, "owner")); }
    default OwningMembership getOwningMembership() { return $ref($model().read(this, "owningMembership", OwningMembership.class)); }
    default Namespace getOwningNamespace() { return $ref($model().read(this, "owningNamespace", Namespace.class)); }
    default Relationship getOwningRelationship() { return $ref($model().read(this, "owningRelationship", Relationship.class)); }
    default String getQualifiedName() { return $string($model().read(this, "qualifiedName")); }
    default String getShortName() { return $string($model().read(this, "shortName")); }
    default java.util.List<TextualRepresentation> getTextualRepresentation() { return $list($model().read(this, "textualRepresentation", TextualRepresentation.class)); }
    default String effectiveName() { return $string($model().call(this, "effectiveName", new Object[] {})); }
    default String effectiveShortName() { return $string($model().call(this, "effectiveShortName", new Object[] {})); }
    default String escapedName() { return $string($model().call(this, "escapedName", new Object[] {})); }
    default java.util.List<Membership> importedMemberships(java.util.List<Namespace> excluded) { return $list($model().call(this, "importedMemberships", new Object[] {excluded})); }
    default Namespace libraryNamespace() { return $ref($model().call(this, "libraryNamespace", new Object[] {})); }
    default java.util.List<Membership> membershipsOfVisibility(String visibility, java.util.List<Namespace> excluded) { return $list($model().call(this, "membershipsOfVisibility", new Object[] {visibility, excluded})); }
    default java.util.List<String> namesOf(org.openmbee.sysml.Element element) { return $list($model().call(this, "namesOf", new Object[] {element})); }
    default String path() { return $string($model().call(this, "path", new Object[] {})); }
    default String qualificationOf(String qualifiedName) { return $string($model().call(this, "qualificationOf", new Object[] {qualifiedName})); }
    default Membership resolve(String qualifiedName) { return $ref($model().call(this, "resolve", new Object[] {qualifiedName})); }
    default Membership resolveGlobal(String qualifiedName) { return $ref($model().call(this, "resolveGlobal", new Object[] {qualifiedName})); }
    default Membership resolveLocal(String name) { return $ref($model().call(this, "resolveLocal", new Object[] {name})); }
    default Membership resolveVisible(String name) { return $ref($model().call(this, "resolveVisible", new Object[] {name})); }
    default String unqualifiedNameOf(String qualifiedName) { return $string($model().call(this, "unqualifiedNameOf", new Object[] {qualifiedName})); }
    default String visibilityOf(Membership mem) { return $string($model().call(this, "visibilityOf", new Object[] {mem})); }
    default java.util.List<Membership> visibleMemberships(java.util.List<Namespace> excluded, Boolean isRecursive, Boolean includeAll) { return $list($model().call(this, "visibleMemberships", new Object[] {excluded, isRecursive, includeAll})); }
    /**
     * The features that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default FeatureList findMemberFeatures(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new FeatureList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_FEATURES, scope, visibility, libraries))); }
    /**
     * The features that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default FeatureList findMemberFeatures(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberFeatures(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The features that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FeatureList findMemberFeatures(org.openmbee.sysml.Scope scope) { return findMemberFeatures(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The features that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FeatureList findMemberFeatures() { return findMemberFeatures(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The feature that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Feature findMemberFeature(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_FEATURE, name, scope, visibility, libraries)); }
    /**
     * The feature that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Feature findMemberFeature(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberFeature(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The feature that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Feature findMemberFeature(String name, org.openmbee.sysml.Scope scope) { return findMemberFeature(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The feature that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Feature findMemberFeature(String name) { return findMemberFeature(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usages that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default UsageList findMemberUsages(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new UsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_USAGES, scope, visibility, libraries))); }
    /**
     * The usages that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default UsageList findMemberUsages(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberUsages(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usages that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UsageList findMemberUsages(org.openmbee.sysml.Scope scope) { return findMemberUsages(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usages that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UsageList findMemberUsages() { return findMemberUsages(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usage that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Usage findMemberUsage(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_USAGE, name, scope, visibility, libraries)); }
    /**
     * The usage that is a member under this simple name (an alias's name included), or none. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Usage findMemberUsage(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberUsage(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usage that is a member under this simple name (an alias's name included), or none. Leaves
     * visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Usage findMemberUsage(String name, org.openmbee.sysml.Scope scope) { return findMemberUsage(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The usage that is a member under this simple name (an alias's name included), or none. Leaves
     * scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Usage findMemberUsage(String name) { return findMemberUsage(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default ActionUsageList findMemberActions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ActionUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ACTIONS, scope, visibility, libraries))); }
    /**
     * The actions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default ActionUsageList findMemberActions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberActions(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionUsageList findMemberActions(org.openmbee.sysml.Scope scope) { return findMemberActions(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionUsageList findMemberActions() { return findMemberActions(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The action that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionUsage findMemberAction(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ACTION, name, scope, visibility, libraries)); }
    /**
     * The action that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionUsage findMemberAction(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAction(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The action that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionUsage findMemberAction(String name, org.openmbee.sysml.Scope scope) { return findMemberAction(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The action that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionUsage findMemberAction(String name) { return findMemberAction(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default AllocationUsageList findMemberAllocations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new AllocationUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ALLOCATIONS, scope, visibility, libraries))); }
    /**
     * The allocations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default AllocationUsageList findMemberAllocations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAllocations(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationUsageList findMemberAllocations(org.openmbee.sysml.Scope scope) { return findMemberAllocations(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationUsageList findMemberAllocations() { return findMemberAllocations(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocation that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationUsage findMemberAllocation(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ALLOCATION, name, scope, visibility, libraries)); }
    /**
     * The allocation that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationUsage findMemberAllocation(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAllocation(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocation that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationUsage findMemberAllocation(String name, org.openmbee.sysml.Scope scope) { return findMemberAllocation(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocation that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationUsage findMemberAllocation(String name) { return findMemberAllocation(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default AnalysisCaseUsageList findMemberAnalysisCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new AnalysisCaseUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ANALYSIS_CASES, scope, visibility, libraries))); }
    /**
     * The analysisCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default AnalysisCaseUsageList findMemberAnalysisCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAnalysisCases(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseUsageList findMemberAnalysisCases(org.openmbee.sysml.Scope scope) { return findMemberAnalysisCases(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseUsageList findMemberAnalysisCases() { return findMemberAnalysisCases(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCase that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseUsage findMemberAnalysisCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ANALYSIS_CASE, name, scope, visibility, libraries)); }
    /**
     * The analysisCase that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseUsage findMemberAnalysisCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAnalysisCase(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCase that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseUsage findMemberAnalysisCase(String name, org.openmbee.sysml.Scope scope) { return findMemberAnalysisCase(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCase that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseUsage findMemberAnalysisCase(String name) { return findMemberAnalysisCase(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributes that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default AttributeUsageList findMemberAttributes(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new AttributeUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ATTRIBUTES, scope, visibility, libraries))); }
    /**
     * The attributes that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default AttributeUsageList findMemberAttributes(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAttributes(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributes that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeUsageList findMemberAttributes(org.openmbee.sysml.Scope scope) { return findMemberAttributes(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributes that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeUsageList findMemberAttributes() { return findMemberAttributes(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attribute that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeUsage findMemberAttribute(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ATTRIBUTE, name, scope, visibility, libraries)); }
    /**
     * The attribute that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeUsage findMemberAttribute(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberAttribute(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attribute that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeUsage findMemberAttribute(String name, org.openmbee.sysml.Scope scope) { return findMemberAttribute(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attribute that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeUsage findMemberAttribute(String name) { return findMemberAttribute(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default CalculationUsageList findMemberCalculations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new CalculationUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CALCULATIONS, scope, visibility, libraries))); }
    /**
     * The calculations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default CalculationUsageList findMemberCalculations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberCalculations(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationUsageList findMemberCalculations(org.openmbee.sysml.Scope scope) { return findMemberCalculations(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationUsageList findMemberCalculations() { return findMemberCalculations(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculation that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationUsage findMemberCalculation(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CALCULATION, name, scope, visibility, libraries)); }
    /**
     * The calculation that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationUsage findMemberCalculation(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberCalculation(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculation that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationUsage findMemberCalculation(String name, org.openmbee.sysml.Scope scope) { return findMemberCalculation(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculation that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationUsage findMemberCalculation(String name) { return findMemberCalculation(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The cases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default CaseUsageList findMemberCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new CaseUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CASES, scope, visibility, libraries))); }
    /**
     * The cases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default CaseUsageList findMemberCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberCases(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The cases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseUsageList findMemberCases(org.openmbee.sysml.Scope scope) { return findMemberCases(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The cases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseUsageList findMemberCases() { return findMemberCases(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The case that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseUsage findMemberCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CASE, name, scope, visibility, libraries)); }
    /**
     * The case that is a member under this simple name (an alias's name included), or none. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseUsage findMemberCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberCase(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The case that is a member under this simple name (an alias's name included), or none. Leaves
     * visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseUsage findMemberCase(String name, org.openmbee.sysml.Scope scope) { return findMemberCase(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The case that is a member under this simple name (an alias's name included), or none. Leaves
     * scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseUsage findMemberCase(String name) { return findMemberCase(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concerns that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default ConcernUsageList findMemberConcerns(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ConcernUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CONCERNS, scope, visibility, libraries))); }
    /**
     * The concerns that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default ConcernUsageList findMemberConcerns(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConcerns(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concerns that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernUsageList findMemberConcerns(org.openmbee.sysml.Scope scope) { return findMemberConcerns(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concerns that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernUsageList findMemberConcerns() { return findMemberConcerns(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concern that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernUsage findMemberConcern(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CONCERN, name, scope, visibility, libraries)); }
    /**
     * The concern that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernUsage findMemberConcern(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConcern(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concern that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernUsage findMemberConcern(String name, org.openmbee.sysml.Scope scope) { return findMemberConcern(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concern that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernUsage findMemberConcern(String name) { return findMemberConcern(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connections that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default ConnectorAsUsageList findMemberConnections(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ConnectorAsUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CONNECTIONS, scope, visibility, libraries))); }
    /**
     * The connections that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default ConnectorAsUsageList findMemberConnections(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConnections(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connections that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectorAsUsageList findMemberConnections(org.openmbee.sysml.Scope scope) { return findMemberConnections(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connections that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectorAsUsageList findMemberConnections() { return findMemberConnections(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connection that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectorAsUsage findMemberConnection(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CONNECTION, name, scope, visibility, libraries)); }
    /**
     * The connection that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectorAsUsage findMemberConnection(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConnection(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connection that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectorAsUsage findMemberConnection(String name, org.openmbee.sysml.Scope scope) { return findMemberConnection(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connection that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectorAsUsage findMemberConnection(String name) { return findMemberConnection(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default ConstraintUsageList findMemberConstraints(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ConstraintUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CONSTRAINTS, scope, visibility, libraries))); }
    /**
     * The constraints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default ConstraintUsageList findMemberConstraints(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConstraints(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintUsageList findMemberConstraints(org.openmbee.sysml.Scope scope) { return findMemberConstraints(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintUsageList findMemberConstraints() { return findMemberConstraints(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraint that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintUsage findMemberConstraint(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_CONSTRAINT, name, scope, visibility, libraries)); }
    /**
     * The constraint that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintUsage findMemberConstraint(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberConstraint(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraint that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintUsage findMemberConstraint(String name, org.openmbee.sysml.Scope scope) { return findMemberConstraint(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraint that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintUsage findMemberConstraint(String name) { return findMemberConstraint(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default EnumerationUsageList findMemberEnumerations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new EnumerationUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ENUMERATIONS, scope, visibility, libraries))); }
    /**
     * The enumerations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default EnumerationUsageList findMemberEnumerations(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberEnumerations(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationUsageList findMemberEnumerations(org.openmbee.sysml.Scope scope) { return findMemberEnumerations(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerations that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationUsageList findMemberEnumerations() { return findMemberEnumerations(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumeration that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationUsage findMemberEnumeration(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ENUMERATION, name, scope, visibility, libraries)); }
    /**
     * The enumeration that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationUsage findMemberEnumeration(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberEnumeration(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumeration that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationUsage findMemberEnumeration(String name, org.openmbee.sysml.Scope scope) { return findMemberEnumeration(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumeration that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationUsage findMemberEnumeration(String name) { return findMemberEnumeration(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flows that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default FlowUsageList findMemberFlows(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new FlowUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_FLOWS, scope, visibility, libraries))); }
    /**
     * The flows that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default FlowUsageList findMemberFlows(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberFlows(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flows that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowUsageList findMemberFlows(org.openmbee.sysml.Scope scope) { return findMemberFlows(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flows that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowUsageList findMemberFlows() { return findMemberFlows(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flow that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowUsage findMemberFlow(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_FLOW, name, scope, visibility, libraries)); }
    /**
     * The flow that is a member under this simple name (an alias's name included), or none. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowUsage findMemberFlow(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberFlow(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flow that is a member under this simple name (an alias's name included), or none. Leaves
     * visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowUsage findMemberFlow(String name, org.openmbee.sysml.Scope scope) { return findMemberFlow(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flow that is a member under this simple name (an alias's name included), or none. Leaves
     * scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowUsage findMemberFlow(String name) { return findMemberFlow(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaces that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default InterfaceUsageList findMemberInterfaces(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new InterfaceUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_INTERFACES, scope, visibility, libraries))); }
    /**
     * The interfaces that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default InterfaceUsageList findMemberInterfaces(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberInterfaces(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaces that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceUsageList findMemberInterfaces(org.openmbee.sysml.Scope scope) { return findMemberInterfaces(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaces that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceUsageList findMemberInterfaces() { return findMemberInterfaces(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interface that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceUsage findMemberInterface(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_INTERFACE, name, scope, visibility, libraries)); }
    /**
     * The interface that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceUsage findMemberInterface(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberInterface(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interface that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceUsage findMemberInterface(String name, org.openmbee.sysml.Scope scope) { return findMemberInterface(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interface that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceUsage findMemberInterface(String name) { return findMemberInterface(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The items that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default ItemUsageList findMemberItems(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ItemUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ITEMS, scope, visibility, libraries))); }
    /**
     * The items that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default ItemUsageList findMemberItems(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberItems(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The items that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemUsageList findMemberItems(org.openmbee.sysml.Scope scope) { return findMemberItems(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The items that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemUsageList findMemberItems() { return findMemberItems(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The item that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemUsage findMemberItem(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_ITEM, name, scope, visibility, libraries)); }
    /**
     * The item that is a member under this simple name (an alias's name included), or none. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemUsage findMemberItem(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberItem(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The item that is a member under this simple name (an alias's name included), or none. Leaves
     * visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemUsage findMemberItem(String name, org.openmbee.sysml.Scope scope) { return findMemberItem(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The item that is a member under this simple name (an alias's name included), or none. Leaves
     * scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemUsage findMemberItem(String name) { return findMemberItem(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrences that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default OccurrenceUsageList findMemberOccurrences(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new OccurrenceUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_OCCURRENCES, scope, visibility, libraries))); }
    /**
     * The occurrences that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default OccurrenceUsageList findMemberOccurrences(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberOccurrences(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrences that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceUsageList findMemberOccurrences(org.openmbee.sysml.Scope scope) { return findMemberOccurrences(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrences that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceUsageList findMemberOccurrences() { return findMemberOccurrences(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrence that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceUsage findMemberOccurrence(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_OCCURRENCE, name, scope, visibility, libraries)); }
    /**
     * The occurrence that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceUsage findMemberOccurrence(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberOccurrence(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrence that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceUsage findMemberOccurrence(String name, org.openmbee.sysml.Scope scope) { return findMemberOccurrence(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrence that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceUsage findMemberOccurrence(String name) { return findMemberOccurrence(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The parts that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default PartUsageList findMemberParts(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PartUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_PARTS, scope, visibility, libraries))); }
    /**
     * The parts that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default PartUsageList findMemberParts(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberParts(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The parts that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findMemberParts(org.openmbee.sysml.Scope scope) { return findMemberParts(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The parts that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsageList findMemberParts() { return findMemberParts(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The part that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsage findMemberPart(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_PART, name, scope, visibility, libraries)); }
    /**
     * The part that is a member under this simple name (an alias's name included), or none. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsage findMemberPart(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberPart(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The part that is a member under this simple name (an alias's name included), or none. Leaves
     * visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsage findMemberPart(String name, org.openmbee.sysml.Scope scope) { return findMemberPart(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The part that is a member under this simple name (an alias's name included), or none. Leaves
     * scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartUsage findMemberPart(String name) { return findMemberPart(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The ports that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default PortUsageList findMemberPorts(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new PortUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_PORTS, scope, visibility, libraries))); }
    /**
     * The ports that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default PortUsageList findMemberPorts(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberPorts(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The ports that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortUsageList findMemberPorts(org.openmbee.sysml.Scope scope) { return findMemberPorts(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The ports that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortUsageList findMemberPorts() { return findMemberPorts(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The port that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortUsage findMemberPort(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_PORT, name, scope, visibility, libraries)); }
    /**
     * The port that is a member under this simple name (an alias's name included), or none. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortUsage findMemberPort(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberPort(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The port that is a member under this simple name (an alias's name included), or none. Leaves
     * visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortUsage findMemberPort(String name, org.openmbee.sysml.Scope scope) { return findMemberPort(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The port that is a member under this simple name (an alias's name included), or none. Leaves
     * scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortUsage findMemberPort(String name) { return findMemberPort(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The references that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default ReferenceUsageList findMemberReferences(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ReferenceUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_REFERENCES, scope, visibility, libraries))); }
    /**
     * The references that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default ReferenceUsageList findMemberReferences(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberReferences(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The references that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ReferenceUsageList findMemberReferences(org.openmbee.sysml.Scope scope) { return findMemberReferences(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The references that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ReferenceUsageList findMemberReferences() { return findMemberReferences(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The reference that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ReferenceUsage findMemberReference(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_REFERENCE, name, scope, visibility, libraries)); }
    /**
     * The reference that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ReferenceUsage findMemberReference(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberReference(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The reference that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ReferenceUsage findMemberReference(String name, org.openmbee.sysml.Scope scope) { return findMemberReference(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The reference that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ReferenceUsage findMemberReference(String name) { return findMemberReference(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderings that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default RenderingUsageList findMemberRenderings(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new RenderingUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_RENDERINGS, scope, visibility, libraries))); }
    /**
     * The renderings that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default RenderingUsageList findMemberRenderings(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberRenderings(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderings that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingUsageList findMemberRenderings(org.openmbee.sysml.Scope scope) { return findMemberRenderings(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderings that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingUsageList findMemberRenderings() { return findMemberRenderings(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The rendering that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingUsage findMemberRendering(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_RENDERING, name, scope, visibility, libraries)); }
    /**
     * The rendering that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingUsage findMemberRendering(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberRendering(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The rendering that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingUsage findMemberRendering(String name, org.openmbee.sysml.Scope scope) { return findMemberRendering(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The rendering that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingUsage findMemberRendering(String name) { return findMemberRendering(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirements that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default RequirementUsageList findMemberRequirements(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new RequirementUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_REQUIREMENTS, scope, visibility, libraries))); }
    /**
     * The requirements that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default RequirementUsageList findMemberRequirements(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberRequirements(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirements that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementUsageList findMemberRequirements(org.openmbee.sysml.Scope scope) { return findMemberRequirements(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirements that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementUsageList findMemberRequirements() { return findMemberRequirements(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirement that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementUsage findMemberRequirement(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_REQUIREMENT, name, scope, visibility, libraries)); }
    /**
     * The requirement that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementUsage findMemberRequirement(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberRequirement(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirement that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementUsage findMemberRequirement(String name, org.openmbee.sysml.Scope scope) { return findMemberRequirement(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirement that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementUsage findMemberRequirement(String name) { return findMemberRequirement(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The states that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default StateUsageList findMemberStates(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new StateUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_STATES, scope, visibility, libraries))); }
    /**
     * The states that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default StateUsageList findMemberStates(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberStates(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The states that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateUsageList findMemberStates(org.openmbee.sysml.Scope scope) { return findMemberStates(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The states that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateUsageList findMemberStates() { return findMemberStates(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The state that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateUsage findMemberState(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_STATE, name, scope, visibility, libraries)); }
    /**
     * The state that is a member under this simple name (an alias's name included), or none. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateUsage findMemberState(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberState(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The state that is a member under this simple name (an alias's name included), or none. Leaves
     * visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateUsage findMemberState(String name, org.openmbee.sysml.Scope scope) { return findMemberState(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The state that is a member under this simple name (an alias's name included), or none. Leaves
     * scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateUsage findMemberState(String name) { return findMemberState(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transitions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default TransitionUsageList findMemberTransitions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new TransitionUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_TRANSITIONS, scope, visibility, libraries))); }
    /**
     * The transitions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default TransitionUsageList findMemberTransitions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberTransitions(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transitions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TransitionUsageList findMemberTransitions(org.openmbee.sysml.Scope scope) { return findMemberTransitions(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transitions that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TransitionUsageList findMemberTransitions() { return findMemberTransitions(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transition that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TransitionUsage findMemberTransition(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_TRANSITION, name, scope, visibility, libraries)); }
    /**
     * The transition that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TransitionUsage findMemberTransition(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberTransition(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transition that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TransitionUsage findMemberTransition(String name, org.openmbee.sysml.Scope scope) { return findMemberTransition(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The transition that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TransitionUsage findMemberTransition(String name) { return findMemberTransition(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default UseCaseUsageList findMemberUseCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new UseCaseUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_USE_CASES, scope, visibility, libraries))); }
    /**
     * The useCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default UseCaseUsageList findMemberUseCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberUseCases(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseUsageList findMemberUseCases(org.openmbee.sysml.Scope scope) { return findMemberUseCases(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCases that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseUsageList findMemberUseCases() { return findMemberUseCases(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCase that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseUsage findMemberUseCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_USE_CASE, name, scope, visibility, libraries)); }
    /**
     * The useCase that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseUsage findMemberUseCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberUseCase(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCase that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseUsage findMemberUseCase(String name, org.openmbee.sysml.Scope scope) { return findMemberUseCase(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCase that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseUsage findMemberUseCase(String name) { return findMemberUseCase(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCases that are members of this namespace through any membership (owned,
     * aliased, imported, inherited), each once.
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
    default VerificationCaseUsageList findMemberVerificationCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new VerificationCaseUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_VERIFICATION_CASES, scope, visibility, libraries))); }
    /**
     * The verificationCases that are members of this namespace through any membership (owned,
     * aliased, imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default VerificationCaseUsageList findMemberVerificationCases(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberVerificationCases(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCases that are members of this namespace through any membership (owned,
     * aliased, imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseUsageList findMemberVerificationCases(org.openmbee.sysml.Scope scope) { return findMemberVerificationCases(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCases that are members of this namespace through any membership (owned,
     * aliased, imported, inherited), each once. Leaves scope, visibility and libraries at their
     * defaults: Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseUsageList findMemberVerificationCases() { return findMemberVerificationCases(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCase that is a member under this simple name (an alias's name included), or
     * none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseUsage findMemberVerificationCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_VERIFICATION_CASE, name, scope, visibility, libraries)); }
    /**
     * The verificationCase that is a member under this simple name (an alias's name included), or
     * none. Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseUsage findMemberVerificationCase(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberVerificationCase(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCase that is a member under this simple name (an alias's name included), or
     * none. Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseUsage findMemberVerificationCase(String name, org.openmbee.sysml.Scope scope) { return findMemberVerificationCase(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCase that is a member under this simple name (an alias's name included), or
     * none. Leaves scope, visibility and libraries at their defaults: Scope.OWNED,
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseUsage findMemberVerificationCase(String name) { return findMemberVerificationCase(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The views that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default ViewUsageList findMemberViews(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ViewUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_VIEWS, scope, visibility, libraries))); }
    /**
     * The views that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default ViewUsageList findMemberViews(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberViews(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The views that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewUsageList findMemberViews(org.openmbee.sysml.Scope scope) { return findMemberViews(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The views that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewUsageList findMemberViews() { return findMemberViews(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The view that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewUsage findMemberView(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_VIEW, name, scope, visibility, libraries)); }
    /**
     * The view that is a member under this simple name (an alias's name included), or none. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewUsage findMemberView(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberView(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The view that is a member under this simple name (an alias's name included), or none. Leaves
     * visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewUsage findMemberView(String name, org.openmbee.sysml.Scope scope) { return findMemberView(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The view that is a member under this simple name (an alias's name included), or none. Leaves
     * scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY and
     * Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewUsage findMemberView(String name) { return findMemberView(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once.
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
    default ViewpointUsageList findMemberViewpoints(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return new ViewpointUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_VIEWPOINTS, scope, visibility, libraries))); }
    /**
     * The viewpoints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves libraries at its default, Libraries.USER.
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
    default ViewpointUsageList findMemberViewpoints(org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberViewpoints(scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves visibility and libraries at their defaults:
     * VisibilityFilter.ANY and Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointUsageList findMemberViewpoints(org.openmbee.sysml.Scope scope) { return findMemberViewpoints(scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoints that are members of this namespace through any membership (owned, aliased,
     * imported, inherited), each once. Leaves scope, visibility and libraries at their defaults:
     * Scope.OWNED, VisibilityFilter.ANY and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointUsageList findMemberViewpoints() { return findMemberViewpoints(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoint that is a member under this simple name (an alias's name included), or none.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointUsage findMemberViewpoint(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_VIEWPOINT, name, scope, visibility, libraries)); }
    /**
     * The viewpoint that is a member under this simple name (an alias's name included), or none.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param visibility Which visibilities a list keeps: every one, public and protected, or public
     *     only.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointUsage findMemberViewpoint(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.VisibilityFilter visibility) { return findMemberViewpoint(name, scope, visibility, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoint that is a member under this simple name (an alias's name included), or none.
     * Leaves visibility and libraries at their defaults: VisibilityFilter.ANY and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointUsage findMemberViewpoint(String name, org.openmbee.sysml.Scope scope) { return findMemberViewpoint(name, scope, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpoint that is a member under this simple name (an alias's name included), or none.
     * Leaves scope, visibility and libraries at their defaults: Scope.OWNED, VisibilityFilter.ANY
     * and Libraries.USER.
     *
     * @param name The member name to look for, an alias's name included.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointUsage findMemberViewpoint(String name) { return findMemberViewpoint(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.VisibilityFilter.ANY, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definitions of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default DefinitionList findDefinitions(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new DefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_DEFINITIONS, scope, libraries))); }
    /**
     * The definitions of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default DefinitionList findDefinitions(org.openmbee.sysml.Scope scope) { return findDefinitions(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definitions of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default DefinitionList findDefinitions() { return findDefinitions(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definition with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Definition findDefinition(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_DEFINITION, name, scope, libraries)); }
    /**
     * The definition with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Definition findDefinition(String name, org.openmbee.sysml.Scope scope) { return findDefinition(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definition with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Definition findDefinition(String name) { return findDefinition(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definitions of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different definitions,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, Definition> findDefinitionsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_DEFINITIONS_BY_NAME, scope, libraries)); }
    /**
     * The definitions of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different definitions,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, Definition> findDefinitionsByName(org.openmbee.sysml.Scope scope) { return findDefinitionsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The definitions of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different definitions,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, Definition> findDefinitionsByName() { return findDefinitionsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionDefinitionList findActionDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ActionDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ACTION_DEFS, scope, libraries))); }
    /**
     * The actionDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionDefinitionList findActionDefs(org.openmbee.sysml.Scope scope) { return findActionDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs of this namespace: owned, imported (and inherited) only, or both. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionDefinitionList findActionDefs() { return findActionDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs whose metaclass is exactly ActionDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionDefinitionList findActionDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ActionDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ACTION_DEFS_EXACT, scope, libraries))); }
    /**
     * The actionDefs whose metaclass is exactly ActionDefinition, its subkinds left out. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionDefinitionList findActionDefsExact(org.openmbee.sysml.Scope scope) { return findActionDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs whose metaclass is exactly ActionDefinition, its subkinds left out. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionDefinitionList findActionDefsExact() { return findActionDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Actions::Action; refused where the model's library has no
     * Actions::Action.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findActionDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ACTION_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Actions::Action; refused where the model's library has no
     * Actions::Action. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findActionDefsSemantic(org.openmbee.sysml.Scope scope) { return findActionDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Actions::Action; refused where the model's library has no
     * Actions::Action. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findActionDefsSemantic() { return findActionDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionDefinition findActionDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ACTION_DEF, name, scope, libraries)); }
    /**
     * The actionDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionDefinition findActionDef(String name, org.openmbee.sysml.Scope scope) { return findActionDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDef with this simple (effective) name, or none. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ActionDefinition findActionDef(String name) { return findActionDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different actionDefs, naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ActionDefinition> findActionDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ACTION_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The actionDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different actionDefs, naming both.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ActionDefinition> findActionDefsByName(org.openmbee.sysml.Scope scope) { return findActionDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The actionDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different actionDefs, naming both.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ActionDefinition> findActionDefsByName() { return findActionDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationDefinitionList findAllocationDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AllocationDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ALLOCATION_DEFS, scope, libraries))); }
    /**
     * The allocationDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationDefinitionList findAllocationDefs(org.openmbee.sysml.Scope scope) { return findAllocationDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationDefinitionList findAllocationDefs() { return findAllocationDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Allocations::Allocation; refused where the model's library has no
     * Allocations::Allocation.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findAllocationDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ALLOCATION_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Allocations::Allocation; refused where the model's library has no
     * Allocations::Allocation. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findAllocationDefsSemantic(org.openmbee.sysml.Scope scope) { return findAllocationDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Allocations::Allocation; refused where the model's library has no
     * Allocations::Allocation. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findAllocationDefsSemantic() { return findAllocationDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationDefinition findAllocationDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ALLOCATION_DEF, name, scope, libraries)); }
    /**
     * The allocationDef with this simple (effective) name, or none. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationDefinition findAllocationDef(String name, org.openmbee.sysml.Scope scope) { return findAllocationDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AllocationDefinition findAllocationDef(String name) { return findAllocationDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different allocationDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, AllocationDefinition> findAllocationDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ALLOCATION_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The allocationDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different allocationDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, AllocationDefinition> findAllocationDefsByName(org.openmbee.sysml.Scope scope) { return findAllocationDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The allocationDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different allocationDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, AllocationDefinition> findAllocationDefsByName() { return findAllocationDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseDefinitionList findAnalysisCaseDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AnalysisCaseDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ANALYSIS_CASE_DEFS, scope, libraries))); }
    /**
     * The analysisCaseDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseDefinitionList findAnalysisCaseDefs(org.openmbee.sysml.Scope scope) { return findAnalysisCaseDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseDefinitionList findAnalysisCaseDefs() { return findAnalysisCaseDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize AnalysisCases::AnalysisCase; refused where the model's library has
     * no AnalysisCases::AnalysisCase.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findAnalysisCaseDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ANALYSIS_CASE_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize AnalysisCases::AnalysisCase; refused where the model's library has
     * no AnalysisCases::AnalysisCase. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findAnalysisCaseDefsSemantic(org.openmbee.sysml.Scope scope) { return findAnalysisCaseDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize AnalysisCases::AnalysisCase; refused where the model's library has
     * no AnalysisCases::AnalysisCase. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findAnalysisCaseDefsSemantic() { return findAnalysisCaseDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseDefinition findAnalysisCaseDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ANALYSIS_CASE_DEF, name, scope, libraries)); }
    /**
     * The analysisCaseDef with this simple (effective) name, or none. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseDefinition findAnalysisCaseDef(String name, org.openmbee.sysml.Scope scope) { return findAnalysisCaseDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AnalysisCaseDefinition findAnalysisCaseDef(String name) { return findAnalysisCaseDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different analysisCaseDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, AnalysisCaseDefinition> findAnalysisCaseDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ANALYSIS_CASE_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The analysisCaseDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different analysisCaseDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, AnalysisCaseDefinition> findAnalysisCaseDefsByName(org.openmbee.sysml.Scope scope) { return findAnalysisCaseDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The analysisCaseDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different analysisCaseDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, AnalysisCaseDefinition> findAnalysisCaseDefsByName() { return findAnalysisCaseDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeDefinitionList findAttributeDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AttributeDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ATTRIBUTE_DEFS, scope, libraries))); }
    /**
     * The attributeDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeDefinitionList findAttributeDefs(org.openmbee.sysml.Scope scope) { return findAttributeDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeDefinitionList findAttributeDefs() { return findAttributeDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs whose metaclass is exactly AttributeDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeDefinitionList findAttributeDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new AttributeDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ATTRIBUTE_DEFS_EXACT, scope, libraries))); }
    /**
     * The attributeDefs whose metaclass is exactly AttributeDefinition, its subkinds left out.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeDefinitionList findAttributeDefsExact(org.openmbee.sysml.Scope scope) { return findAttributeDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs whose metaclass is exactly AttributeDefinition, its subkinds left out.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeDefinitionList findAttributeDefsExact() { return findAttributeDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Base::DataValue; refused where the model's library has no
     * Base::DataValue.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findAttributeDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ATTRIBUTE_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Base::DataValue; refused where the model's library has no
     * Base::DataValue. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findAttributeDefsSemantic(org.openmbee.sysml.Scope scope) { return findAttributeDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Base::DataValue; refused where the model's library has no
     * Base::DataValue. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findAttributeDefsSemantic() { return findAttributeDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeDefinition findAttributeDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ATTRIBUTE_DEF, name, scope, libraries)); }
    /**
     * The attributeDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeDefinition findAttributeDef(String name, org.openmbee.sysml.Scope scope) { return findAttributeDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default AttributeDefinition findAttributeDef(String name) { return findAttributeDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different attributeDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, AttributeDefinition> findAttributeDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ATTRIBUTE_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The attributeDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different attributeDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, AttributeDefinition> findAttributeDefsByName(org.openmbee.sysml.Scope scope) { return findAttributeDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The attributeDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different attributeDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, AttributeDefinition> findAttributeDefsByName() { return findAttributeDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationDefinitionList findCalculationDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CalculationDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CALCULATION_DEFS, scope, libraries))); }
    /**
     * The calculationDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationDefinitionList findCalculationDefs(org.openmbee.sysml.Scope scope) { return findCalculationDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationDefinitionList findCalculationDefs() { return findCalculationDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs whose metaclass is exactly CalculationDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationDefinitionList findCalculationDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CalculationDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CALCULATION_DEFS_EXACT, scope, libraries))); }
    /**
     * The calculationDefs whose metaclass is exactly CalculationDefinition, its subkinds left out.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationDefinitionList findCalculationDefsExact(org.openmbee.sysml.Scope scope) { return findCalculationDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs whose metaclass is exactly CalculationDefinition, its subkinds left out.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationDefinitionList findCalculationDefsExact() { return findCalculationDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Calculations::Calculation; refused where the model's library has no
     * Calculations::Calculation.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findCalculationDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CALCULATION_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Calculations::Calculation; refused where the model's library has no
     * Calculations::Calculation. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findCalculationDefsSemantic(org.openmbee.sysml.Scope scope) { return findCalculationDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Calculations::Calculation; refused where the model's library has no
     * Calculations::Calculation. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findCalculationDefsSemantic() { return findCalculationDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationDefinition findCalculationDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CALCULATION_DEF, name, scope, libraries)); }
    /**
     * The calculationDef with this simple (effective) name, or none. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationDefinition findCalculationDef(String name, org.openmbee.sysml.Scope scope) { return findCalculationDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CalculationDefinition findCalculationDef(String name) { return findCalculationDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different calculationDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, CalculationDefinition> findCalculationDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CALCULATION_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The calculationDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different calculationDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, CalculationDefinition> findCalculationDefsByName(org.openmbee.sysml.Scope scope) { return findCalculationDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The calculationDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different calculationDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, CalculationDefinition> findCalculationDefsByName() { return findCalculationDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseDefinitionList findCaseDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CaseDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CASE_DEFS, scope, libraries))); }
    /**
     * The caseDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseDefinitionList findCaseDefs(org.openmbee.sysml.Scope scope) { return findCaseDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs of this namespace: owned, imported (and inherited) only, or both. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseDefinitionList findCaseDefs() { return findCaseDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs whose metaclass is exactly CaseDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseDefinitionList findCaseDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new CaseDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CASE_DEFS_EXACT, scope, libraries))); }
    /**
     * The caseDefs whose metaclass is exactly CaseDefinition, its subkinds left out. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseDefinitionList findCaseDefsExact(org.openmbee.sysml.Scope scope) { return findCaseDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs whose metaclass is exactly CaseDefinition, its subkinds left out. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseDefinitionList findCaseDefsExact() { return findCaseDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Cases::Case; refused where the model's library has no Cases::Case.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findCaseDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CASE_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Cases::Case; refused where the model's library has no Cases::Case.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findCaseDefsSemantic(org.openmbee.sysml.Scope scope) { return findCaseDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Cases::Case; refused where the model's library has no Cases::Case.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findCaseDefsSemantic() { return findCaseDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseDefinition findCaseDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CASE_DEF, name, scope, libraries)); }
    /**
     * The caseDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseDefinition findCaseDef(String name, org.openmbee.sysml.Scope scope) { return findCaseDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDef with this simple (effective) name, or none. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default CaseDefinition findCaseDef(String name) { return findCaseDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different caseDefs, naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, CaseDefinition> findCaseDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CASE_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The caseDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different caseDefs, naming both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, CaseDefinition> findCaseDefsByName(org.openmbee.sysml.Scope scope) { return findCaseDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The caseDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different caseDefs, naming both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, CaseDefinition> findCaseDefsByName() { return findCaseDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernDefinitionList findConcernDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConcernDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONCERN_DEFS, scope, libraries))); }
    /**
     * The concernDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernDefinitionList findConcernDefs(org.openmbee.sysml.Scope scope) { return findConcernDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernDefinitionList findConcernDefs() { return findConcernDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Requirements::ConcernCheck; refused where the model's library has
     * no Requirements::ConcernCheck.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findConcernDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONCERN_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Requirements::ConcernCheck; refused where the model's library has
     * no Requirements::ConcernCheck. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findConcernDefsSemantic(org.openmbee.sysml.Scope scope) { return findConcernDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Requirements::ConcernCheck; refused where the model's library has
     * no Requirements::ConcernCheck. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findConcernDefsSemantic() { return findConcernDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernDefinition findConcernDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONCERN_DEF, name, scope, libraries)); }
    /**
     * The concernDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernDefinition findConcernDef(String name, org.openmbee.sysml.Scope scope) { return findConcernDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConcernDefinition findConcernDef(String name) { return findConcernDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different concernDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ConcernDefinition> findConcernDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONCERN_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The concernDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different concernDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ConcernDefinition> findConcernDefsByName(org.openmbee.sysml.Scope scope) { return findConcernDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The concernDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different concernDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ConcernDefinition> findConcernDefsByName() { return findConcernDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectionDefinitionList findConnectionDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConnectionDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONNECTION_DEFS, scope, libraries))); }
    /**
     * The connectionDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectionDefinitionList findConnectionDefs(org.openmbee.sysml.Scope scope) { return findConnectionDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectionDefinitionList findConnectionDefs() { return findConnectionDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs whose metaclass is exactly ConnectionDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectionDefinitionList findConnectionDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConnectionDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONNECTION_DEFS_EXACT, scope, libraries))); }
    /**
     * The connectionDefs whose metaclass is exactly ConnectionDefinition, its subkinds left out.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectionDefinitionList findConnectionDefsExact(org.openmbee.sysml.Scope scope) { return findConnectionDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs whose metaclass is exactly ConnectionDefinition, its subkinds left out.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectionDefinitionList findConnectionDefsExact() { return findConnectionDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Connections::Connection; refused where the model's library has no
     * Connections::Connection.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findConnectionDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONNECTION_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Connections::Connection; refused where the model's library has no
     * Connections::Connection. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findConnectionDefsSemantic(org.openmbee.sysml.Scope scope) { return findConnectionDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Connections::Connection; refused where the model's library has no
     * Connections::Connection. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findConnectionDefsSemantic() { return findConnectionDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectionDefinition findConnectionDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONNECTION_DEF, name, scope, libraries)); }
    /**
     * The connectionDef with this simple (effective) name, or none. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectionDefinition findConnectionDef(String name, org.openmbee.sysml.Scope scope) { return findConnectionDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConnectionDefinition findConnectionDef(String name) { return findConnectionDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different connectionDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ConnectionDefinition> findConnectionDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONNECTION_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The connectionDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different connectionDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ConnectionDefinition> findConnectionDefsByName(org.openmbee.sysml.Scope scope) { return findConnectionDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The connectionDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different connectionDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ConnectionDefinition> findConnectionDefsByName() { return findConnectionDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintDefinitionList findConstraintDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConstraintDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONSTRAINT_DEFS, scope, libraries))); }
    /**
     * The constraintDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintDefinitionList findConstraintDefs(org.openmbee.sysml.Scope scope) { return findConstraintDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintDefinitionList findConstraintDefs() { return findConstraintDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs whose metaclass is exactly ConstraintDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintDefinitionList findConstraintDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ConstraintDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONSTRAINT_DEFS_EXACT, scope, libraries))); }
    /**
     * The constraintDefs whose metaclass is exactly ConstraintDefinition, its subkinds left out.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintDefinitionList findConstraintDefsExact(org.openmbee.sysml.Scope scope) { return findConstraintDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs whose metaclass is exactly ConstraintDefinition, its subkinds left out.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintDefinitionList findConstraintDefsExact() { return findConstraintDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Constraints::ConstraintCheck; refused where the model's library has
     * no Constraints::ConstraintCheck.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findConstraintDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONSTRAINT_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Constraints::ConstraintCheck; refused where the model's library has
     * no Constraints::ConstraintCheck. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findConstraintDefsSemantic(org.openmbee.sysml.Scope scope) { return findConstraintDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Constraints::ConstraintCheck; refused where the model's library has
     * no Constraints::ConstraintCheck. Leaves scope and libraries at their defaults: Scope.OWNED
     * and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findConstraintDefsSemantic() { return findConstraintDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintDefinition findConstraintDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONSTRAINT_DEF, name, scope, libraries)); }
    /**
     * The constraintDef with this simple (effective) name, or none. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintDefinition findConstraintDef(String name, org.openmbee.sysml.Scope scope) { return findConstraintDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ConstraintDefinition findConstraintDef(String name) { return findConstraintDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different constraintDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ConstraintDefinition> findConstraintDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_CONSTRAINT_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The constraintDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different constraintDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ConstraintDefinition> findConstraintDefsByName(org.openmbee.sysml.Scope scope) { return findConstraintDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The constraintDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different constraintDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ConstraintDefinition> findConstraintDefsByName() { return findConstraintDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationDefinitionList findEnumerationDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new EnumerationDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ENUMERATION_DEFS, scope, libraries))); }
    /**
     * The enumerationDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationDefinitionList findEnumerationDefs(org.openmbee.sysml.Scope scope) { return findEnumerationDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationDefinitionList findEnumerationDefs() { return findEnumerationDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationDefinition findEnumerationDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ENUMERATION_DEF, name, scope, libraries)); }
    /**
     * The enumerationDef with this simple (effective) name, or none. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationDefinition findEnumerationDef(String name, org.openmbee.sysml.Scope scope) { return findEnumerationDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default EnumerationDefinition findEnumerationDef(String name) { return findEnumerationDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different enumerationDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, EnumerationDefinition> findEnumerationDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ENUMERATION_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The enumerationDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different enumerationDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, EnumerationDefinition> findEnumerationDefsByName(org.openmbee.sysml.Scope scope) { return findEnumerationDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The enumerationDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different enumerationDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, EnumerationDefinition> findEnumerationDefsByName() { return findEnumerationDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowDefinitionList findFlowDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new FlowDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_FLOW_DEFS, scope, libraries))); }
    /**
     * The flowDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowDefinitionList findFlowDefs(org.openmbee.sysml.Scope scope) { return findFlowDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDefs of this namespace: owned, imported (and inherited) only, or both. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowDefinitionList findFlowDefs() { return findFlowDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Flows::MessageAction; refused where the model's library has no
     * Flows::MessageAction.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findFlowDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_FLOW_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Flows::MessageAction; refused where the model's library has no
     * Flows::MessageAction. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findFlowDefsSemantic(org.openmbee.sysml.Scope scope) { return findFlowDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Flows::MessageAction; refused where the model's library has no
     * Flows::MessageAction. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findFlowDefsSemantic() { return findFlowDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowDefinition findFlowDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_FLOW_DEF, name, scope, libraries)); }
    /**
     * The flowDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowDefinition findFlowDef(String name, org.openmbee.sysml.Scope scope) { return findFlowDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDef with this simple (effective) name, or none. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default FlowDefinition findFlowDef(String name) { return findFlowDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different flowDefs, naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, FlowDefinition> findFlowDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_FLOW_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The flowDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different flowDefs, naming both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, FlowDefinition> findFlowDefsByName(org.openmbee.sysml.Scope scope) { return findFlowDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The flowDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different flowDefs, naming both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, FlowDefinition> findFlowDefsByName() { return findFlowDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceDefinitionList findInterfaceDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new InterfaceDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_INTERFACE_DEFS, scope, libraries))); }
    /**
     * The interfaceDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceDefinitionList findInterfaceDefs(org.openmbee.sysml.Scope scope) { return findInterfaceDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceDefinitionList findInterfaceDefs() { return findInterfaceDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Interfaces::Interface; refused where the model's library has no
     * Interfaces::Interface.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findInterfaceDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_INTERFACE_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Interfaces::Interface; refused where the model's library has no
     * Interfaces::Interface. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findInterfaceDefsSemantic(org.openmbee.sysml.Scope scope) { return findInterfaceDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Interfaces::Interface; refused where the model's library has no
     * Interfaces::Interface. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findInterfaceDefsSemantic() { return findInterfaceDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceDefinition findInterfaceDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_INTERFACE_DEF, name, scope, libraries)); }
    /**
     * The interfaceDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceDefinition findInterfaceDef(String name, org.openmbee.sysml.Scope scope) { return findInterfaceDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default InterfaceDefinition findInterfaceDef(String name) { return findInterfaceDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different interfaceDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, InterfaceDefinition> findInterfaceDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_INTERFACE_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The interfaceDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different interfaceDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, InterfaceDefinition> findInterfaceDefsByName(org.openmbee.sysml.Scope scope) { return findInterfaceDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The interfaceDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different interfaceDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, InterfaceDefinition> findInterfaceDefsByName() { return findInterfaceDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemDefinitionList findItemDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ItemDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ITEM_DEFS, scope, libraries))); }
    /**
     * The itemDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemDefinitionList findItemDefs(org.openmbee.sysml.Scope scope) { return findItemDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs of this namespace: owned, imported (and inherited) only, or both. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemDefinitionList findItemDefs() { return findItemDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs whose metaclass is exactly ItemDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemDefinitionList findItemDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ItemDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ITEM_DEFS_EXACT, scope, libraries))); }
    /**
     * The itemDefs whose metaclass is exactly ItemDefinition, its subkinds left out. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemDefinitionList findItemDefsExact(org.openmbee.sysml.Scope scope) { return findItemDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs whose metaclass is exactly ItemDefinition, its subkinds left out. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemDefinitionList findItemDefsExact() { return findItemDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Items::Item; refused where the model's library has no Items::Item.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findItemDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ITEM_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Items::Item; refused where the model's library has no Items::Item.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findItemDefsSemantic(org.openmbee.sysml.Scope scope) { return findItemDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Items::Item; refused where the model's library has no Items::Item.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findItemDefsSemantic() { return findItemDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemDefinition findItemDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ITEM_DEF, name, scope, libraries)); }
    /**
     * The itemDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemDefinition findItemDef(String name, org.openmbee.sysml.Scope scope) { return findItemDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDef with this simple (effective) name, or none. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ItemDefinition findItemDef(String name) { return findItemDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different itemDefs, naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ItemDefinition> findItemDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_ITEM_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The itemDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different itemDefs, naming both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ItemDefinition> findItemDefsByName(org.openmbee.sysml.Scope scope) { return findItemDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The itemDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different itemDefs, naming both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ItemDefinition> findItemDefsByName() { return findItemDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default MetadataDefinitionList findMetadataDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new MetadataDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_METADATA_DEFS, scope, libraries))); }
    /**
     * The metadataDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default MetadataDefinitionList findMetadataDefs(org.openmbee.sysml.Scope scope) { return findMetadataDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default MetadataDefinitionList findMetadataDefs() { return findMetadataDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default MetadataDefinition findMetadataDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_METADATA_DEF, name, scope, libraries)); }
    /**
     * The metadataDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default MetadataDefinition findMetadataDef(String name, org.openmbee.sysml.Scope scope) { return findMetadataDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default MetadataDefinition findMetadataDef(String name) { return findMetadataDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different metadataDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, MetadataDefinition> findMetadataDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_METADATA_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The metadataDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different metadataDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, MetadataDefinition> findMetadataDefsByName(org.openmbee.sysml.Scope scope) { return findMetadataDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The metadataDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different metadataDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, MetadataDefinition> findMetadataDefsByName() { return findMetadataDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceDefinitionList findOccurrenceDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new OccurrenceDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_OCCURRENCE_DEFS, scope, libraries))); }
    /**
     * The occurrenceDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceDefinitionList findOccurrenceDefs(org.openmbee.sysml.Scope scope) { return findOccurrenceDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceDefinitionList findOccurrenceDefs() { return findOccurrenceDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs whose metaclass is exactly OccurrenceDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceDefinitionList findOccurrenceDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new OccurrenceDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_OCCURRENCE_DEFS_EXACT, scope, libraries))); }
    /**
     * The occurrenceDefs whose metaclass is exactly OccurrenceDefinition, its subkinds left out.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceDefinitionList findOccurrenceDefsExact(org.openmbee.sysml.Scope scope) { return findOccurrenceDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs whose metaclass is exactly OccurrenceDefinition, its subkinds left out.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceDefinitionList findOccurrenceDefsExact() { return findOccurrenceDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Occurrences::Occurrence; refused where the model's library has no
     * Occurrences::Occurrence.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findOccurrenceDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_OCCURRENCE_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Occurrences::Occurrence; refused where the model's library has no
     * Occurrences::Occurrence. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findOccurrenceDefsSemantic(org.openmbee.sysml.Scope scope) { return findOccurrenceDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Occurrences::Occurrence; refused where the model's library has no
     * Occurrences::Occurrence. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findOccurrenceDefsSemantic() { return findOccurrenceDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceDefinition findOccurrenceDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_OCCURRENCE_DEF, name, scope, libraries)); }
    /**
     * The occurrenceDef with this simple (effective) name, or none. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceDefinition findOccurrenceDef(String name, org.openmbee.sysml.Scope scope) { return findOccurrenceDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default OccurrenceDefinition findOccurrenceDef(String name) { return findOccurrenceDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different occurrenceDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, OccurrenceDefinition> findOccurrenceDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_OCCURRENCE_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The occurrenceDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different occurrenceDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, OccurrenceDefinition> findOccurrenceDefsByName(org.openmbee.sysml.Scope scope) { return findOccurrenceDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The occurrenceDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different occurrenceDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, OccurrenceDefinition> findOccurrenceDefsByName() { return findOccurrenceDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartDefinitionList findPartDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PartDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PART_DEFS, scope, libraries))); }
    /**
     * The partDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartDefinitionList findPartDefs(org.openmbee.sysml.Scope scope) { return findPartDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs of this namespace: owned, imported (and inherited) only, or both. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartDefinitionList findPartDefs() { return findPartDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs whose metaclass is exactly PartDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartDefinitionList findPartDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PartDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PART_DEFS_EXACT, scope, libraries))); }
    /**
     * The partDefs whose metaclass is exactly PartDefinition, its subkinds left out. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartDefinitionList findPartDefsExact(org.openmbee.sysml.Scope scope) { return findPartDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs whose metaclass is exactly PartDefinition, its subkinds left out. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartDefinitionList findPartDefsExact() { return findPartDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Parts::Part; refused where the model's library has no Parts::Part.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findPartDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PART_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Parts::Part; refused where the model's library has no Parts::Part.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findPartDefsSemantic(org.openmbee.sysml.Scope scope) { return findPartDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Parts::Part; refused where the model's library has no Parts::Part.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findPartDefsSemantic() { return findPartDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartDefinition findPartDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PART_DEF, name, scope, libraries)); }
    /**
     * The partDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartDefinition findPartDef(String name, org.openmbee.sysml.Scope scope) { return findPartDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDef with this simple (effective) name, or none. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PartDefinition findPartDef(String name) { return findPartDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different partDefs, naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, PartDefinition> findPartDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PART_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The partDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different partDefs, naming both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, PartDefinition> findPartDefsByName(org.openmbee.sysml.Scope scope) { return findPartDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The partDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different partDefs, naming both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, PartDefinition> findPartDefsByName() { return findPartDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortDefinitionList findPortDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PortDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PORT_DEFS, scope, libraries))); }
    /**
     * The portDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortDefinitionList findPortDefs(org.openmbee.sysml.Scope scope) { return findPortDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs of this namespace: owned, imported (and inherited) only, or both. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortDefinitionList findPortDefs() { return findPortDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs whose metaclass is exactly PortDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortDefinitionList findPortDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new PortDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PORT_DEFS_EXACT, scope, libraries))); }
    /**
     * The portDefs whose metaclass is exactly PortDefinition, its subkinds left out. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortDefinitionList findPortDefsExact(org.openmbee.sysml.Scope scope) { return findPortDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs whose metaclass is exactly PortDefinition, its subkinds left out. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortDefinitionList findPortDefsExact() { return findPortDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Ports::Port; refused where the model's library has no Ports::Port.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findPortDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PORT_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Ports::Port; refused where the model's library has no Ports::Port.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findPortDefsSemantic(org.openmbee.sysml.Scope scope) { return findPortDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Ports::Port; refused where the model's library has no Ports::Port.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findPortDefsSemantic() { return findPortDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortDefinition findPortDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PORT_DEF, name, scope, libraries)); }
    /**
     * The portDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortDefinition findPortDef(String name, org.openmbee.sysml.Scope scope) { return findPortDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDef with this simple (effective) name, or none. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PortDefinition findPortDef(String name) { return findPortDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different portDefs, naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, PortDefinition> findPortDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PORT_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The portDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different portDefs, naming both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, PortDefinition> findPortDefsByName(org.openmbee.sysml.Scope scope) { return findPortDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The portDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different portDefs, naming both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, PortDefinition> findPortDefsByName() { return findPortDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingDefinitionList findRenderingDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new RenderingDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_RENDERING_DEFS, scope, libraries))); }
    /**
     * The renderingDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingDefinitionList findRenderingDefs(org.openmbee.sysml.Scope scope) { return findRenderingDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingDefinitionList findRenderingDefs() { return findRenderingDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::Rendering; refused where the model's library has no
     * Views::Rendering.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findRenderingDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_RENDERING_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Views::Rendering; refused where the model's library has no
     * Views::Rendering. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findRenderingDefsSemantic(org.openmbee.sysml.Scope scope) { return findRenderingDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::Rendering; refused where the model's library has no
     * Views::Rendering. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findRenderingDefsSemantic() { return findRenderingDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingDefinition findRenderingDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_RENDERING_DEF, name, scope, libraries)); }
    /**
     * The renderingDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingDefinition findRenderingDef(String name, org.openmbee.sysml.Scope scope) { return findRenderingDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RenderingDefinition findRenderingDef(String name) { return findRenderingDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different renderingDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, RenderingDefinition> findRenderingDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_RENDERING_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The renderingDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different renderingDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, RenderingDefinition> findRenderingDefsByName(org.openmbee.sysml.Scope scope) { return findRenderingDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The renderingDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different renderingDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, RenderingDefinition> findRenderingDefsByName() { return findRenderingDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementDefinitionList findRequirementDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new RequirementDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_REQUIREMENT_DEFS, scope, libraries))); }
    /**
     * The requirementDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementDefinitionList findRequirementDefs(org.openmbee.sysml.Scope scope) { return findRequirementDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementDefinitionList findRequirementDefs() { return findRequirementDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs whose metaclass is exactly RequirementDefinition, its subkinds left out.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementDefinitionList findRequirementDefsExact(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new RequirementDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_REQUIREMENT_DEFS_EXACT, scope, libraries))); }
    /**
     * The requirementDefs whose metaclass is exactly RequirementDefinition, its subkinds left out.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementDefinitionList findRequirementDefsExact(org.openmbee.sysml.Scope scope) { return findRequirementDefsExact(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs whose metaclass is exactly RequirementDefinition, its subkinds left out.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementDefinitionList findRequirementDefsExact() { return findRequirementDefsExact(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Requirements::RequirementCheck; refused where the model's library
     * has no Requirements::RequirementCheck.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findRequirementDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_REQUIREMENT_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Requirements::RequirementCheck; refused where the model's library
     * has no Requirements::RequirementCheck. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findRequirementDefsSemantic(org.openmbee.sysml.Scope scope) { return findRequirementDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Requirements::RequirementCheck; refused where the model's library
     * has no Requirements::RequirementCheck. Leaves scope and libraries at their defaults:
     * Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findRequirementDefsSemantic() { return findRequirementDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementDefinition findRequirementDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_REQUIREMENT_DEF, name, scope, libraries)); }
    /**
     * The requirementDef with this simple (effective) name, or none. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementDefinition findRequirementDef(String name, org.openmbee.sysml.Scope scope) { return findRequirementDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default RequirementDefinition findRequirementDef(String name) { return findRequirementDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different requirementDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, RequirementDefinition> findRequirementDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_REQUIREMENT_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The requirementDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different requirementDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, RequirementDefinition> findRequirementDefsByName(org.openmbee.sysml.Scope scope) { return findRequirementDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The requirementDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different requirementDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, RequirementDefinition> findRequirementDefsByName() { return findRequirementDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateDefinitionList findStateDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new StateDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_STATE_DEFS, scope, libraries))); }
    /**
     * The stateDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateDefinitionList findStateDefs(org.openmbee.sysml.Scope scope) { return findStateDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDefs of this namespace: owned, imported (and inherited) only, or both. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateDefinitionList findStateDefs() { return findStateDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize States::StateAction; refused where the model's library has no
     * States::StateAction.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findStateDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_STATE_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize States::StateAction; refused where the model's library has no
     * States::StateAction. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findStateDefsSemantic(org.openmbee.sysml.Scope scope) { return findStateDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize States::StateAction; refused where the model's library has no
     * States::StateAction. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findStateDefsSemantic() { return findStateDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateDefinition findStateDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_STATE_DEF, name, scope, libraries)); }
    /**
     * The stateDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateDefinition findStateDef(String name, org.openmbee.sysml.Scope scope) { return findStateDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDef with this simple (effective) name, or none. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default StateDefinition findStateDef(String name) { return findStateDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different stateDefs, naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, StateDefinition> findStateDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_STATE_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The stateDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different stateDefs, naming both.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, StateDefinition> findStateDefsByName(org.openmbee.sysml.Scope scope) { return findStateDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The stateDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different stateDefs, naming both.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, StateDefinition> findStateDefsByName() { return findStateDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseDefinitionList findUseCaseDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new UseCaseDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_USE_CASE_DEFS, scope, libraries))); }
    /**
     * The useCaseDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseDefinitionList findUseCaseDefs(org.openmbee.sysml.Scope scope) { return findUseCaseDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseDefinitionList findUseCaseDefs() { return findUseCaseDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize UseCases::UseCase; refused where the model's library has no
     * UseCases::UseCase.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findUseCaseDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_USE_CASE_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize UseCases::UseCase; refused where the model's library has no
     * UseCases::UseCase. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findUseCaseDefsSemantic(org.openmbee.sysml.Scope scope) { return findUseCaseDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize UseCases::UseCase; refused where the model's library has no
     * UseCases::UseCase. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findUseCaseDefsSemantic() { return findUseCaseDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseDefinition findUseCaseDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_USE_CASE_DEF, name, scope, libraries)); }
    /**
     * The useCaseDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseDefinition findUseCaseDef(String name, org.openmbee.sysml.Scope scope) { return findUseCaseDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default UseCaseDefinition findUseCaseDef(String name) { return findUseCaseDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different useCaseDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, UseCaseDefinition> findUseCaseDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_USE_CASE_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The useCaseDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different useCaseDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, UseCaseDefinition> findUseCaseDefsByName(org.openmbee.sysml.Scope scope) { return findUseCaseDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The useCaseDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different useCaseDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, UseCaseDefinition> findUseCaseDefsByName() { return findUseCaseDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseDefinitionList findVerificationCaseDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new VerificationCaseDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VERIFICATION_CASE_DEFS, scope, libraries))); }
    /**
     * The verificationCaseDefs of this namespace: owned, imported (and inherited) only, or both.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseDefinitionList findVerificationCaseDefs(org.openmbee.sysml.Scope scope) { return findVerificationCaseDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDefs of this namespace: owned, imported (and inherited) only, or both.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseDefinitionList findVerificationCaseDefs() { return findVerificationCaseDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize VerificationCases::VerificationCase; refused where the model's
     * library has no VerificationCases::VerificationCase.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findVerificationCaseDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VERIFICATION_CASE_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize VerificationCases::VerificationCase; refused where the model's
     * library has no VerificationCases::VerificationCase. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findVerificationCaseDefsSemantic(org.openmbee.sysml.Scope scope) { return findVerificationCaseDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize VerificationCases::VerificationCase; refused where the model's
     * library has no VerificationCases::VerificationCase. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findVerificationCaseDefsSemantic() { return findVerificationCaseDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseDefinition findVerificationCaseDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VERIFICATION_CASE_DEF, name, scope, libraries)); }
    /**
     * The verificationCaseDef with this simple (effective) name, or none. Leaves libraries at its
     * default, Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseDefinition findVerificationCaseDef(String name, org.openmbee.sysml.Scope scope) { return findVerificationCaseDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDef with this simple (effective) name, or none. Leaves scope and
     * libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default VerificationCaseDefinition findVerificationCaseDef(String name) { return findVerificationCaseDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDefs of this namespace by name: each under every name and short name it
     * is a member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different
     * verificationCaseDefs, naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, VerificationCaseDefinition> findVerificationCaseDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VERIFICATION_CASE_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The verificationCaseDefs of this namespace by name: each under every name and short name it
     * is a member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different
     * verificationCaseDefs, naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, VerificationCaseDefinition> findVerificationCaseDefsByName(org.openmbee.sysml.Scope scope) { return findVerificationCaseDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The verificationCaseDefs of this namespace by name: each under every name and short name it
     * is a member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different
     * verificationCaseDefs, naming both. Leaves scope and libraries at their defaults: Scope.OWNED
     * and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, VerificationCaseDefinition> findVerificationCaseDefsByName() { return findVerificationCaseDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewDefinitionList findViewDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ViewDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VIEW_DEFS, scope, libraries))); }
    /**
     * The viewDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewDefinitionList findViewDefs(org.openmbee.sysml.Scope scope) { return findViewDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDefs of this namespace: owned, imported (and inherited) only, or both. Leaves scope
     * and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewDefinitionList findViewDefs() { return findViewDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::View; refused where the model's library has no Views::View.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findViewDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VIEW_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Views::View; refused where the model's library has no Views::View.
     * Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findViewDefsSemantic(org.openmbee.sysml.Scope scope) { return findViewDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::View; refused where the model's library has no Views::View.
     * Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findViewDefsSemantic() { return findViewDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewDefinition findViewDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VIEW_DEF, name, scope, libraries)); }
    /**
     * The viewDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewDefinition findViewDef(String name, org.openmbee.sysml.Scope scope) { return findViewDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDef with this simple (effective) name, or none. Leaves scope and libraries at their
     * defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewDefinition findViewDef(String name) { return findViewDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different viewDefs, naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ViewDefinition> findViewDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VIEW_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The viewDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different viewDefs, naming both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ViewDefinition> findViewDefsByName(org.openmbee.sysml.Scope scope) { return findViewDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewDefs of this namespace by name: each under every name and short name it is a member
     * by (an alias's included). The order is the backend's: the specification does not define the
     * order of membership. Refused where one name names two different viewDefs, naming both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ViewDefinition> findViewDefsByName() { return findViewDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDefs of this namespace: owned, imported (and inherited) only, or both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointDefinitionList findViewpointDefs(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new ViewpointDefinitionList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VIEWPOINT_DEFS, scope, libraries))); }
    /**
     * The viewpointDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointDefinitionList findViewpointDefs(org.openmbee.sysml.Scope scope) { return findViewpointDefs(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDefs of this namespace: owned, imported (and inherited) only, or both. Leaves
     * scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointDefinitionList findViewpointDefs() { return findViewpointDefs(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::ViewpointCheck; refused where the model's library has no
     * Views::ViewpointCheck.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findViewpointDefsSemantic(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return new TypeList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VIEWPOINT_DEFS_SEMANTIC, scope, libraries))); }
    /**
     * The types that specialize Views::ViewpointCheck; refused where the model's library has no
     * Views::ViewpointCheck. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findViewpointDefsSemantic(org.openmbee.sysml.Scope scope) { return findViewpointDefsSemantic(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The types that specialize Views::ViewpointCheck; refused where the model's library has no
     * Views::ViewpointCheck. Leaves scope and libraries at their defaults: Scope.OWNED and
     * Libraries.USER.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default TypeList findViewpointDefsSemantic() { return findViewpointDefsSemantic(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDef with this simple (effective) name, or none.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointDefinition findViewpointDef(String name, org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VIEWPOINT_DEF, name, scope, libraries)); }
    /**
     * The viewpointDef with this simple (effective) name, or none. Leaves libraries at its default,
     * Libraries.USER.
     *
     * @param name The simple name to look for.
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointDefinition findViewpointDef(String name, org.openmbee.sysml.Scope scope) { return findViewpointDef(name, scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDef with this simple (effective) name, or none. Leaves scope and libraries at
     * their defaults: Scope.OWNED and Libraries.USER.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default ViewpointDefinition findViewpointDef(String name) { return findViewpointDef(name, org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different viewpointDefs,
     * naming both.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @param libraries Which libraries' contributions are kept: none, the user's library packages,
     *     or all (the standard library's types and packages too).
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ViewpointDefinition> findViewpointDefsByName(org.openmbee.sysml.Scope scope, org.openmbee.sysml.Libraries libraries) { return $map($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_VIEWPOINT_DEFS_BY_NAME, scope, libraries)); }
    /**
     * The viewpointDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different viewpointDefs,
     * naming both. Leaves libraries at its default, Libraries.USER.
     *
     * @param scope Which members a list reads: the type's own, those it inherits, or both. A list
     *     of features gives its own first; a list of members or definitions, outside the owned
     *     scope, is in the backend's order. For a namespace's members, inherited includes imported.
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ViewpointDefinition> findViewpointDefsByName(org.openmbee.sysml.Scope scope) { return findViewpointDefsByName(scope, org.openmbee.sysml.Libraries.USER); }
    /**
     * The viewpointDefs of this namespace by name: each under every name and short name it is a
     * member by (an alias's included). The order is the backend's: the specification does not
     * define the order of membership. Refused where one name names two different viewpointDefs,
     * naming both. Leaves scope and libraries at their defaults: Scope.OWNED and Libraries.USER.
     *
     * @return The names and the element each names, in membership order; an empty map where there
     *     are none.
     * @throws org.openmbee.sysml.RefusedException Where the definition gives no answer for this
     *     element, as described above.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default java.util.Map<String, ViewpointDefinition> findViewpointDefsByName() { return findViewpointDefsByName(org.openmbee.sysml.Scope.OWNED, org.openmbee.sysml.Libraries.USER); }
    /**
     * The packages this namespace owns.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default PackageList findPackages() { return new PackageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PACKAGES))); }
    /**
     * The owned package with this simple name, or none.
     *
     * @param name The simple name to look for.
     * @return The element, or null where there is none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default Package findPackage(String name) { return $ref($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_PACKAGE, name)); }
    /**
     * The metadata usages this namespace owns, whatever they annotate (metadata M about other;
     * included). Owned only: metadata is about the element that owns it, so it is never read
     * through inheritance or imports.
     *
     * @return The elements, in order; an empty list where there are none.
     * @throws org.openmbee.sysml.NotAnsweredException Where the backend cannot answer a property or
     *     operation this member reads; the message names it.
     */
    default MetadataUsageList findMemberMetadata() { return new MetadataUsageList($list($model().findMember(this, org.openmbee.sysml.classes.Finds.FIND_MEMBER_METADATA))); }
    /** Sets {@code aliasIds} in the model's open edit (NoOpenEditException without one). */
    default void setAliasIds(java.util.List<String> value) { $set("aliasIds", value); }
    /** Sets {@code declaredName} in the model's open edit (NoOpenEditException without one). */
    default void setDeclaredName(String value) { $set("declaredName", value); }
    /**
     * Sets {@code declaredShortName} in the model's open edit (NoOpenEditException without one).
     */
    default void setDeclaredShortName(String value) { $set("declaredShortName", value); }
}
