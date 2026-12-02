// Generated — do not edit. Source: metamodel.json and edit-metamodel.json via tools/gen_classes_cpp.py.
// Included by sdk.hpp inside class Element: the members of the metaclass Element, which
// every element has. Defined in classes.g.hpp.
std::vector<std::string> getAliasIds() const;
std::optional<std::string> getDeclaredName() const;
std::optional<std::string> getDeclaredShortName() const;
std::vector<Documentation> getDocumentation() const;
std::optional<std::string> getElementId() const;
std::optional<bool> getIsImpliedIncluded() const;
std::optional<bool> getIsLibraryElement() const;
std::optional<std::string> getName() const;
std::vector<Annotation> getOwnedAnnotation() const;
std::vector<Element> getOwnedElement() const;
std::vector<Relationship> getOwnedRelationship() const;
std::optional<Element> getOwner() const;
std::optional<OwningMembership> getOwningMembership() const;
std::optional<Namespace> getOwningNamespace() const;
std::optional<Relationship> getOwningRelationship() const;
std::optional<std::string> getQualifiedName() const;
std::optional<std::string> getShortName() const;
std::vector<TextualRepresentation> getTextualRepresentation() const;
std::optional<std::string> effectiveName() const;
std::optional<std::string> effectiveShortName() const;
std::optional<std::string> escapedName() const;
std::optional<Namespace> libraryNamespace() const;
std::optional<std::string> path() const;
/// Sets aliasIds, within the model's open edit (Edit::set); no_open_edit when none is open.
void setAliasIds(const std::vector<std::string>& value) const;
/// Sets declaredName, within the model's open edit (Edit::set); no_open_edit when none is open.
void setDeclaredName(const std::string& value) const;
/// Sets declaredShortName, within the model's open edit (Edit::set); no_open_edit when none is
/// open.
void setDeclaredShortName(const std::string& value) const;
/// Which kind of library package this element is in: none (the model's own), a user's library
/// package, or the standard library. The kind the lists' and the edit's `libraries` setting
/// tell apart.
/// @return The enumeration literal's name, a string.
/// @throws not_answered Where the backend cannot answer a property or operation this member
///     reads; the message names it.
std::string find_library_kind() const;
/// Metadata applied to an element by an owned annotation, or as an owned member annotating it
/// (#M part p;, part p { @M; }). Metadata placed elsewhere (metadata M about p;) is not found.
/// @return The elements, in order; an empty list where there are none.
/// @throws not_answered Where the backend cannot answer a property or operation this member
///     reads; the message names it.
ElementList<MetadataFeature> find_applied_metadata() const;
/// The bodies of the element's documentation comments, in order.
/// @return The texts, in order; an empty list where there are none.
/// @throws not_answered Where the backend cannot answer a property or operation this member
///     reads; the message names it.
std::vector<std::string> find_doc_text() const;
