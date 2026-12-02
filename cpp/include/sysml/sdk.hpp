// SDK runtime (C++ backend): Model, PayloadBackend, Element, Value, and
// edits (Edit). Mirrors python/sysml/base.py and python/sysml/edit.py —
// same read semantics, same identity rules, the same edits. A property
// read returns whatever the backend gave: the SysML Toolkit reports its
// own unimplemented members, so the SDK never second-guesses a result.
// Elements are safe, reference-counted value types over a shared model;
// JSON goes through the vendored nlohmann/json; as<T>() throws on the
// wrong metaclass.
//
// Edits change a model through the backend (the SysML Toolkit's does;
// a payload model's does not): Model::edit() opens one, its changes
// are collected, and check() reports or commit() applies them, all or
// none. Each change is also a member of the element it is called on,
// into the model's open edit (ctx.create_value(feature, 1800),
// part.setDeclaredName("engine")).
//
// Collision rule: runtime members are multi-word
// snake_case (element_id, backend_handle, metaclass_name, get_raw,
// is_a, as, is_kind, create_value); spec members are generated
// lowerCamelCase methods and never contain an underscore: getters and
// setters (`get`/`set` + the specification name) and the factories
// named after the containment properties (newOwnedRelationship). C++
// keywords among spec names get a trailing underscore (`operator_`),
// enforced at generation time.
//
// Include <sysml/classes.g.hpp> (which includes this header); it
// supplies the generated hierarchy and edit tables Element::is_kind and
// Edit rely on.
#pragma once

#include <cmath>
#include <cstdint>
#include <cstdio>
#include <cstdlib>
#include <functional>
#include <map>
#include <memory>
#include <optional>
#include <stdexcept>
#include <string>
#include <string_view>
#include <type_traits>
#include <unordered_map>
#include <unordered_set>
#include <utility>
#include <variant>
#include <vector>

#include <nlohmann/json.hpp>

namespace sysml {

// --- errors ----------------------------------------------------------------

class sdk_error : public std::runtime_error {
public:
    using std::runtime_error::runtime_error;
};

/// A property the backend reports it does not compute. Reserved for a
/// backend that says so itself; never inferred from an empty result.
class not_computed final : public sdk_error {
public:
    using sdk_error::sdk_error;
};

/// A specification member the backend does not answer for this element:
/// the SysML Toolkit's refusals (not_implemented_in_toolkit), and an
/// engine's.
class not_answered : public sdk_error {
public:
    using sdk_error::sdk_error;
};

/// A specification member the SysML Toolkit does not answer: thrown
/// when the SysML Toolkit reports the member as not implemented.
class not_implemented_in_toolkit final : public not_answered {
public:
    using not_answered::not_answered;
};

/// A convenience member that gives no answer for this element by its contract (`invalid` in its
/// OCL): the literal of an expression that is not a literal, a bound that is an expression. Unlike
/// the other not_answered errors, it says what the answer is, not that the backend cannot give it.
/// Also a change the edit contract refuses: a precondition does not hold (the message names it), or
/// the commit would leave a reference unresolved or text that does not parse; nothing is applied.
class refused final : public not_answered {
public:
    using not_answered::not_answered;
};

/// The element no longer exists in the backend's current state.
class gone final : public sdk_error {
public:
    using sdk_error::sdk_error;
};

/// An edit on a model whose backend does not edit (a payload model).
class read_only final : public sdk_error {
public:
    using sdk_error::sdk_error;
};

/// A change called on an element without an edit, while the element's model has no edit open.
/// Nothing is collected.
class no_open_edit final : public sdk_error {
public:
    using sdk_error::sdk_error;
};

/// A read of an element the open edit creates: it is read after the edit commits. Within the edit,
/// changes may name it: set its properties, create elements in it, refer to it.
class pending final : public sdk_error {
public:
    using sdk_error::sdk_error;
};

/// The engine behind a backend could not answer: it failed while computing a value, or it is
/// not available (not installed, not downloadable, or no suitable runtime). The message says
/// which engine and why.
class backend_error : public sdk_error {
public:
    using sdk_error::sdk_error;
};

/// as<T>() on an element whose metaclass is not (a descendant of) T.
class wrong_kind final : public sdk_error {
public:
    using sdk_error::sdk_error;
};

/// A reference that did not resolve — a SysML Toolkit @ref spelling
/// passthrough (non-standard, best-effort) or a dangling @id. Typed
/// navigation throws: the SDK requires resolved models.
/// get_raw() still exposes the reference as an Unresolved value.
class unresolved_reference final : public sdk_error {
public:
    using sdk_error::sdk_error;
};

/// The model breaks the metamodel where a value is read: a reference to an element of the wrong
/// metaclass, such as a specialization whose general type is a package. The message names the
/// property and the reason. Every backend throws it alike: the SysML Toolkit refuses such a
/// reference, and a typed read checks that a reference is to an element of the property's type.
class invalid_model final : public sdk_error {
public:
    using sdk_error::sdk_error;
};

// --- leaf value types ------------------------------------------------------

/// A reference that did not resolve: carries the source spelling.
struct Unresolved {
    std::string spelling;

    friend bool operator==(const Unresolved& a, const Unresolved& b) {
        return a.spelling == b.spelling;
    }
    friend bool operator!=(const Unresolved& a, const Unresolved& b) {
        return !(a == b);
    }
};

namespace detail {
struct ModelCore;
}  // namespace detail

class Value;

// --- convenience members ----------------------------------------------------

/// Which members a convenience list reads: the element's own, those it inherits (for a namespace's
/// members, imported ones too), or both. A list of features gives its own first; a list of members or
/// definitions, outside the owned scope, is in the backend's order.
enum class Scope { Owned, Inherited, All };

/// Which visibilities a convenience list keeps: every one, public and protected, or public only.
enum class VisibilityFilter { Any, Protected, Public };

/// Which libraries count. For a convenience list, whose contributions it keeps: None, the model's own
/// elements only; User, a user's library packages too (the default); All, the standard library too.
/// Asked of a library element itself, a list keeps its own library's contributions. For an edit
/// (Model::edit), which elements it may change: None, the model's own only (the default); User, a user's
/// library packages too; All, the standard library too.
enum class Libraries { None, User, All };

/// The contract's literal of a scope, a visibility filter, or a libraries setting ("owned", "public",
/// "user").
inline const char* literal(Scope s) {
    return s == Scope::Owned ? "owned" : s == Scope::Inherited ? "inherited" : "all";
}
inline const char* literal(VisibilityFilter v) {
    return v == VisibilityFilter::Any ? "any" : v == VisibilityFilter::Protected ? "protected" : "public";
}
inline const char* literal(Libraries l) {
    return l == Libraries::None ? "none" : l == Libraries::User ? "user" : "all";
}

/// The unbounded `*` among a literal's values.
struct Unbounded {
    friend bool operator==(Unbounded, Unbounded) { return true; }
    friend bool operator!=(Unbounded, Unbounded) { return false; }
};

/// A literal's value (find_literal, and the bounds' numbers, find_lower_bound and find_upper_bound): an
/// integer, a real, a Boolean, a string, or the unbounded `*`. Read it with std::get or std::visit:
/// `std::get<std::int64_t>(expr.find_literal())`, `std::holds_alternative<Unbounded>(*bound)`.
using Literal = std::variant<std::int64_t, double, bool, std::string, Unbounded>;

class Quantity;

/// A convenience member as the generated structs call it (tools/naming.py, convenience_runtime): its
/// name, its binding library symbol suffix, its parameters' names and kinds (scope, visibility,
/// libraries, bool, str, element), and its result (elements, element, bool, int, unlimited, real,
/// strings, literal, enum, map, quantity). The int, unlimited, and literal results answer a Literal; an
/// enum result, an enumeration literal's name as a string.
struct Find {
    const char* name;
    const char* symbol;
    std::vector<const char*> param_names;
    std::vector<const char*> param_kinds;
    const char* result;
};

// The metaclass structs, declared ahead: Element's own members name them.
#include "forward.g.hpp"

/// A list of elements carrying the convenience members of its elements (defined in classes.g.hpp):
/// `xs.find_ports()` is the elements' `find_ports()` in list order, list results concatenated
/// (duplicates kept), absent single results dropped. A std::vector of the elements.
template <class T>
class ElementList;

/// The answer of a name-keyed convenience member (find_part_defs_by_name): names to elements in
/// membership order, as (name, element) pairs; find() and contains() look a name up.
template <class T>
class NameMap : public std::vector<std::pair<std::string, T>> {
public:
    /// The element under `name`, or std::nullopt.
    std::optional<T> find(const std::string& name) const {
        for (const auto& entry : *this)
            if (entry.first == name) return entry.second;
        return std::nullopt;
    }
    /// Whether some element is under `name`.
    bool contains(const std::string& name) const { return find(name).has_value(); }
};

// --- edit values, declared ahead: Element's edit members take them ---------

class Element;
class Edit;
class EditValue;
struct EditReport;

/// What a removal does with an element that refers to a removed one: called with the edit, the referrer
/// (the relationship that carries the reference: a typing, a specialization, a redefinition, an import, the
/// membership of a feature reference), the property that holds the reference, and the removed element. It
/// makes its changes in the edit: removes the referrer, removes what holds it, or sets the property to
/// another element. A reference it leaves pointing at a removed element refuses the commit.
using Cleanup = std::function<void(Edit& edit, const Element& referrer, const std::string& property, const Element& removed)>;

/// A real given as its exact decimal text ("0.5", "-1.5E3"): an edit writes it as given (a whole
/// number with ".0", so that it is a real), where a double is written as its shortest round-trip text.
/// Throws std::invalid_argument on text that is not a decimal number (digits, with an optional minus
/// sign, fraction and exponent).
class Decimal {
public:
    /// The real whose decimal text this is; throws std::invalid_argument when the text is not one.
    explicit Decimal(std::string text) : text_(std::move(text)) {
        std::size_t i = 0;
        const std::string& t = text_;
        auto digits = [&] {
            const std::size_t from = i;
            while (i < t.size() && t[i] >= '0' && t[i] <= '9') ++i;
            return i > from;
        };
        if (i < t.size() && t[i] == '-') ++i;
        bool ok = digits();
        if (i < t.size() && t[i] == '.') {
            ++i;
            ok = digits();
        }
        if (ok && i < t.size() && (t[i] == 'e' || t[i] == 'E')) {
            ++i;
            if (i < t.size() && (t[i] == '+' || t[i] == '-')) ++i;
            ok = digits();
        }
        if (!ok || i != t.size())
            throw std::invalid_argument("Decimal: \"" + t + "\" is not a decimal number");
    }
    /// The text, as given.
    const std::string& text() const { return text_; }

private:
    std::string text_;
};

/// A property's value for an edit (Edit::set, the setters, the properties of a new element): a
/// string, a Boolean, a number, an enumeration literal's name (a string), null, an element (for a
/// relationship end), or a list of strings (aliasIds). It converts from each implicitly:
/// `edit.set(e, "isAbstract", true)`, `{{"declaredName", "Engine"}, {"type", engine}}`.
class PropertyValue {
public:
    /// Null, where the property's multiplicity allows no value.
    PropertyValue(std::nullptr_t) {}
    /// A Boolean.
    PropertyValue(bool value) : json_(value) {}
    /// An integer.
    template <class I, std::enable_if_t<std::is_integral_v<I> && !std::is_same_v<I, bool>, int> = 0>
    PropertyValue(I value) : json_(value) {}
    /// A real; throws std::invalid_argument when it is not finite.
    template <class F, std::enable_if_t<std::is_floating_point_v<F>, int> = 0>
    PropertyValue(F value) : json_(static_cast<double>(value)) {
        if (!std::isfinite(static_cast<double>(value)))
            throw std::invalid_argument("a property value: " + std::to_string(value) + " is not a number");
    }
    /// A real, as its exact decimal text.
    PropertyValue(const Decimal& value) : json_(value.text()) {}
    /// A string, or an enumeration literal's name.
    PropertyValue(const char* value)
        : json_(value ? std::string(value) : throw std::invalid_argument("a property value: a null string")) {}
    /// A string, or an enumeration literal's name.
    PropertyValue(std::string value) : json_(std::move(value)) {}
    /// A list of strings (aliasIds).
    PropertyValue(std::vector<std::string> values) : json_(std::move(values)) {}
    /// An element: the end of a relationship. It is of the edit's model; it may be one the edit creates.
    PropertyValue(const Element& element);

private:
    friend class Edit;
    nlohmann::json json_;  // the value, where it is not an element
    std::shared_ptr<const detail::ModelCore> core_;  // the element's model, where it is an element
    std::string handle_;
};

/// The properties of a new element (newOwnedRelationship, newOwnedRelatedElement, create_member): its
/// settable properties and ends by name, as Edit::set takes them.
using Properties = std::map<std::string, PropertyValue>;

namespace detail {
struct EditState;
// Generated (classes.g.hpp), from the specification's hierarchy and the edit table (edit-metamodel.json):
/// Whether the metaclass `metaclass` is `kind` or a descendant of it.
bool conforms(std::string_view metaclass, std::string_view kind);
/// Whether the metaclass sets the property through an edit: a settable property, a relationship end,
/// or the name of an end such an end redefines.
bool edit_settable(std::string_view metaclass, std::string_view property);
/// Whether the containment property ("ownedRelationship", "ownedRelatedElement") creates the metaclass.
bool edit_creates(std::string_view containment, std::string_view metaclass);
}  // namespace detail

// --- Element: the single state root ---------------------------------------
//
// All 174 generated metaclass structs virtually inherit this class and
// add methods only; every element object is {core, handle} regardless
// of its static type. Copy freely — the reference-counted core keeps
// the model alive as long as any element survives.

class Element {
public:
    Element() = default;  // detached; any access throws sdk_error

    // Copy-only, deliberately: under the virtual-inheritance diamonds a
    // defaulted MOVE assignment would move this shared base once per
    // inheritance path — the second move reads an already-moved-from
    // source and detaches the target (gcc -Wvirtual-move-assign).
    // Declaring the copy operations suppresses the implicit moves, so
    // "moves" fall back to cheap, idempotent copies.
    Element(const Element&) = default;
    Element& operator=(const Element&) = default;

    static constexpr std::string_view kind_name = "Element";

    std::string element_id() const;
    const std::string& backend_handle() const { return handle_; }
    std::string metaclass_name() const;

    /// Escape hatch: the property's backend value, wrapped but keeping
    /// unresolved references as Unresolved values. (Other backends
    /// return the unconverted raw value; here conversion is the only
    /// way to avoid vendored types in the public API.)
    Value get_raw(std::string_view prop) const;

    /// True if this element's metaclass is `kind` or a descendant of it
    /// per the spec hierarchy table (generated; never uses C++ RTTI).
    bool is_kind(std::string_view kind) const;

    template <class T>
    bool is_a() const {
        return is_kind(T::kind_name);
    }

    /// Typed view of the same element; throws wrong_kind on mismatch
    /// is_a<T>() never throws.
    template <class T>
    T as() const {
        if (!is_a<T>())
            throw wrong_kind(metaclass_name() + " is not a " +
                             std::string(T::kind_name) + " (element " +
                             element_id() + ")");
        T t;
        static_cast<Element&>(t) = *this;
        return t;
    }

    /// "<Metaclass qualifiedName-or-id>"
    std::string to_string() const;

    /// Elements are equal when they are the same element of the same model: by their backend handle
    /// where the backend gives one handle per element that edits keep (the SysML Toolkit's), else by
    /// their element id.
    friend bool operator==(const Element& a, const Element& b);
    friend bool operator!=(const Element& a, const Element& b) {
        return !(a == b);
    }
    /// The element's hash, consistent with ==: std::hash<Element> is it.
    friend std::size_t hash_value(const Element& e);

    // --- edits: the edit contract's changes, called on the element (as extension methods would be).
    // Without an edit, a change goes into the model's open edit; with none open it throws no_open_edit,
    // and on a backend that does not edit, read_only. The setters (setDeclaredName(...)) are generated
    // with the getters.

    /// In this element (the context), give `feature` the value, replacing the one there:
    /// Edit::create_value(*this, feature, value, is_default, is_initial), into the model's open edit.
    void create_value(const Element& feature, const EditValue& value, std::optional<bool> is_default = {},
                      std::optional<bool> is_initial = {}) const;
    /// The same, into `edit` (an edit of this element's model).
    void create_value(Edit& edit, const Element& feature, const EditValue& value, std::optional<bool> is_default = {},
                      std::optional<bool> is_initial = {}) const;
    /// Give this feature the value in `ctx`: ctx.create_value(*this, value, is_default, is_initial).
    void create_value_in(const Element& ctx, const EditValue& value, std::optional<bool> is_default = {},
                         std::optional<bool> is_initial = {}) const;
    /// The same, into `edit`.
    void create_value_in(Edit& edit, const Element& ctx, const EditValue& value, std::optional<bool> is_default = {},
                         std::optional<bool> is_initial = {}) const;
    /// In this element (the context), remove `feature`'s value: Edit::clear_value(*this, feature), into
    /// the model's open edit.
    void clear_value(const Element& feature) const;
    /// The same, into `edit`.
    void clear_value(Edit& edit, const Element& feature) const;
    /// Remove this feature's value in `ctx`: ctx.clear_value(*this).
    void clear_value_in(const Element& ctx) const;
    /// The same, into `edit`.
    void clear_value_in(Edit& edit, const Element& ctx) const;
    /// Remove this element, with everything it owns: Edit::remove(*this, cleanup), into the model's open
    /// edit. `cleanup` is called for each element that refers to a removed one (sysml::remove_referrer,
    /// sysml::remove_referring_member, or code of your own); without one, a removal of an element that is
    /// referred to is refused at the commit.
    void remove(const Cleanup& cleanup = {}) const;
    /// The same, into `edit`.
    void remove(Edit& edit, const Cleanup& cleanup = {}) const;
    /// Create a relationship this element owns (its new last ownedRelationship), with these properties:
    /// Edit::newOwnedRelationship(*this, metaclass, properties), into the model's open edit. The new
    /// relationship is pending until the edit commits: changes may name it, reads throw pending.
    /// @param metaclass A concrete relationship metaclass, by name ("FeatureTyping").
    /// @param properties Its settable properties and ends, as Edit::set takes them.
    Element newOwnedRelationship(const std::string& metaclass, const Properties& properties = {}) const;
    /// The same, into `edit`.
    Element newOwnedRelationship(Edit& edit, const std::string& metaclass, const Properties& properties = {}) const;
    /// The same, the metaclass given as T (newOwnedRelationship<FeatureTyping>({{"type", engine}})); returns
    /// the relationship as a T.
    template <class T>
    T newOwnedRelationship(const Properties& properties = {}) const;
    /// The same, into `edit`, the metaclass given as T.
    template <class T>
    T newOwnedRelationship(Edit& edit, const Properties& properties = {}) const;

    // The members of the metaclass Element, which every element has: getters
    // and operations, declared by the generated fragment and defined in
    // classes.g.hpp once every struct is complete.
#include "element_members.g.hpp"

protected:
    Value read_(std::string_view prop) const;

    /// Every generated operation routes through here: the backend evaluates it (the SysML Toolkit
    /// answers or refuses; a payload refuses). Arguments are made by detail::arg.
    Value call_(std::string_view op, std::vector<nlohmann::json> args) const;

    /// Every convenience member routes through here: the backend answers or refuses, and the result
    /// is wrapped (an unbounded `*` as INT64_MAX). Arguments are made by detail::arg, a scope,
    /// visibility filter, or libraries setting as its literal.
    Value find_(const Find& member, std::vector<nlohmann::json> args) const;
    /// The backend's answer unwrapped (a literal's tagged JSON).
    nlohmann::json find_raw_(const Find& member, std::vector<nlohmann::json> args) const;
    /// A literal's value from its tagged JSON.
    static Literal as_literal_(const nlohmann::json& raw);
    /// An enumeration literal's name from the backend's answer: a tagged string literal ({"string":
    /// "user"}), as an object or as its JSON text.
    static std::string as_enum_(const Value& v);
    /// A bound's number as a Literal from the backend's answer: none where it is null, unbounded where
    /// it is `*` (or, from the binding library, INT64_MAX, which only an upper bound can be).
    static std::optional<Literal> as_bound_(const nlohmann::json& raw, bool unlimited);
    /// A quantity from its JSON: {"number": a tagged literal, "unit": an element or null}.
    Quantity as_quantity_(const nlohmann::json& raw) const;

    /// A convenience member over a list of elements (the members of ElementList): list results
    /// concatenated in list order, single results with the absent ones dropped, as R; one backend call
    /// per model. If the member refuses for one element, the call refuses.
    template <class R, class T>
    static ElementList<R> find_all_(const std::vector<T>& xs, const Find& member, std::vector<nlohmann::json> args);
    /// The same for a member that answers strings.
    template <class T>
    static std::vector<std::string> find_all_strings_(const std::vector<T>& xs, const Find& member,
                                                      std::vector<nlohmann::json> args);
    /// The backend's answers for each element (one find_each per model), wrapped.
    template <class T>
    static std::vector<Value> find_each_(const std::vector<T>& xs, const Find& member, std::vector<nlohmann::json> args);

    // --- typed converters of a Value (generated operations call these) --
    template <class T>
    static std::vector<T> as_list_(const Value& v);
    template <class T>
    static std::optional<T> as_ref_(const Value& v);
    /// A name-keyed map from the backend's pairs of a name and an element, in their order.
    template <class T>
    static NameMap<T> as_map_(const Value& v);
    static std::optional<bool> as_bool_(const Value& v);
    static std::optional<std::string> as_string_(const Value& v);
    static std::optional<std::int64_t> as_int_(const Value& v);
    /// An UnlimitedNatural operation result, as the convenience members' bounds: `*` (the binding
    /// library's INT64_MAX, an engine's "*") is Unbounded.
    static std::optional<Literal> as_unlimited_(const Value& v);
    static std::optional<double> as_real_(const Value& v);
    static std::vector<std::string> as_string_list_(const Value& v);

    // --- typed-getter converters (generated members call these) ---------
    // Templates instantiate at use (after every struct is complete);
    // non-template converters are defined after Value below.

    template <class T>
    std::vector<T> read_list_(std::string_view prop) const;

    template <class T>
    std::optional<T> read_ref_(std::string_view prop) const;
    /// invalid_model unless `v`, an element, is a T: the one answer a typed read second-guesses.
    template <class T>
    void check_kind_(const Value& v, std::string_view prop) const;

    std::optional<bool> read_bool_(std::string_view prop) const;
    std::optional<std::string> read_string_(std::string_view prop) const;
    std::optional<std::int64_t> read_int_(std::string_view prop) const;
    std::optional<double> read_real_(std::string_view prop) const;
    std::vector<std::string> read_string_list_(std::string_view prop) const;

    const detail::ModelCore& core() const {
        if (!core_)
            throw sdk_error("detached element (default-constructed)");
        return *core_;
    }

    /// The edit a change called on this element goes into: `given` (it must be an edit of this
    /// element's model), else the model's open edit. Throws read_only on a backend that does not edit,
    /// no_open_edit when no edit is open; `where` names the change in the message.
    Edit edit_(Edit* given, const char* where) const;
    /// Every generated setter routes through here: Edit::set into the model's open edit.
    void set_(const char* prop, const PropertyValue& value) const;

private:
    Element(std::shared_ptr<const detail::ModelCore> core, std::string handle)
        : core_(std::move(core)), handle_(std::move(handle)) {}

    std::shared_ptr<const detail::ModelCore> core_;
    std::string handle_;

    friend struct detail::ModelCore;
    friend class Model;
    friend class Edit;
    friend class PropertyValue;
    template <class>
    friend class ElementList;
};

// --- Value: one property result -------------------------------------------

using List = std::vector<Value>;
/// Fallback for plain JSON objects that are neither @id refs nor @ref
/// spellings (rare in full-form payloads). Pair-vector rather than map
/// so the recursion stays legal with an incomplete Value.
using Object = std::vector<std::pair<std::string, Value>>;

class Value {
public:
    using Var = std::variant<std::monostate, bool, std::int64_t, double,
                             std::string, Element, Unresolved, List, Object>;

    Value() = default;
    explicit Value(Var v) : v_(std::move(v)) {}

    bool is_null() const { return std::holds_alternative<std::monostate>(v_); }
    bool is_bool() const { return std::holds_alternative<bool>(v_); }
    bool is_int() const { return std::holds_alternative<std::int64_t>(v_); }
    bool is_double() const { return std::holds_alternative<double>(v_); }
    bool is_string() const { return std::holds_alternative<std::string>(v_); }
    bool is_element() const { return std::holds_alternative<Element>(v_); }
    bool is_unresolved() const { return std::holds_alternative<Unresolved>(v_); }
    bool is_list() const { return std::holds_alternative<List>(v_); }

    bool as_bool() const { return std::get<bool>(v_); }
    std::int64_t as_int() const { return std::get<std::int64_t>(v_); }
    double as_double() const { return std::get<double>(v_); }
    const std::string& as_string() const { return std::get<std::string>(v_); }
    const Element& as_element() const { return std::get<Element>(v_); }
    const Unresolved& as_unresolved() const { return std::get<Unresolved>(v_); }
    const List& as_list() const { return std::get<List>(v_); }
    const Object& as_object() const { return std::get<Object>(v_); }

    const Var& var() const { return v_; }

    friend bool operator==(const Value& a, const Value& b) { return a.v_ == b.v_; }
    friend bool operator!=(const Value& a, const Value& b) { return !(a == b); }

private:
    Var v_;
};

// --- Backend protocol (handle-based) --------------------------------------
//
// Raw values are nlohmann::json nodes (layer 1 is allowed to see the
// vendored type; layers 2/3 and Value are not). An id-keyed backend
// uses element ids as its handles.

class Backend {
public:
    virtual ~Backend() = default;

    /// nullptr = property absent. The node must stay valid while the
    /// backend lives and its model is unchanged (until an edit commits).
    virtual const nlohmann::json* get(const std::string& handle,
                                      std::string_view prop) const = 0;
    virtual std::string metaclass(const std::string& handle) const = 0;
    virtual std::string element_id(const std::string& handle) const = 0;
    virtual std::optional<std::string> resolve(std::string_view qname) const = 0;
    virtual std::vector<std::string> all_handles() const = 0;

    /// A specification operation on the element `handle`, by its specification name, with its
    /// arguments in order (elements as {"@id": handle}). A backend that cannot evaluate it
    /// throws not_implemented_in_toolkit; a payload holds property values only.
    virtual nlohmann::json call(const std::string& handle, std::string_view op,
                                const nlohmann::json& args) const {
        (void)handle;
        (void)args;
        throw not_implemented_in_toolkit(std::string(op) + "(): operations are not available on "
                                        "payload models; load the model through the SysML Toolkit backend");
    }

    /// A convenience member on the element `handle`, with its arguments in order, defaults filled
    /// in (a scope or visibility filter as its literal, an element as {"@id": handle}). A backend that
    /// cannot answer it throws not_answered; where its contract gives no answer, refused. A payload
    /// holds property values only.
    virtual nlohmann::json find(const std::string& handle, const Find& member, const nlohmann::json& args) const {
        (void)handle;
        (void)args;
        throw not_answered(std::string(member.name) + ": the convenience members are not available on payload "
                           "models; load the model through the SysML Toolkit or the Pilot Implementation");
    }

    /// `find` on each element, an array with a result per handle in order, for the members of an
    /// ElementList. By default one `find` per element; a backend that can answer them together (in one
    /// request) overrides it.
    virtual nlohmann::json find_each(const std::vector<std::string>& handles, const Find& member,
                                     const nlohmann::json& args) const {
        nlohmann::json out = nlohmann::json::array();
        for (const auto& h : handles) out.push_back(find(h, member, args));
        return out;
    }

    // -- edits (Edit): a backend that edits overrides every one of these; by default a backend does
    // not edit, and each throws read_only. Elements are given by handle, as {"@id": handle} inside
    // values. A refusal by the contract throws refused; a change the backend cannot make,
    // not_answered; an element no longer in the model, gone; a bad argument, std::invalid_argument.

    /// Whether the backend edits.
    virtual bool can_edit() const { return false; }
    /// Whether the backend gives one handle per element that edits keep: elements then compare and
    /// hash by handle, since a commit may give an element a new element id.
    virtual bool handles_are_identity() const { return false; }
    /// Open an edit (one at a time); reads keep answering from the model as it is until the commit.
    /// `libraries`: which library elements the edit may change (None: the model's own elements only); a
    /// change to a library element it does not cover is refused.
    virtual void edit_begin(Libraries libraries) {
        (void)libraries;
        throw read_only("this model's backend does not edit");
    }
    /// Drop the open edit's changes and close it; the elements it was creating are gone.
    virtual void edit_abort() { throw read_only("this model's backend does not edit"); }
    /// Collect a change of the feature's value in `place`. `value` is tagged JSON: {"integer": "-5"},
    /// {"real": "0.5"}, {"boolean": true}, {"string": "s"}, {"null": true}, {"quantity": {"number":
    /// {"integer": "1500"}, "unit": {"@id": handle}}}, {"reference": {"@id": handle}}. `is_default` and
    /// `is_initial` absent keep the replaced value's kind.
    virtual void edit_create_value(const std::string& handle, const nlohmann::json& value, std::optional<bool> is_default,
                                   std::optional<bool> is_initial, const std::optional<std::string>& place) {
        (void)handle; (void)value; (void)is_default; (void)is_initial; (void)place;
        throw read_only("this model's backend does not edit");
    }
    /// Collect the removal of the feature's value in `place`.
    virtual void edit_clear_value(const std::string& handle, const std::optional<std::string>& place) {
        (void)handle; (void)place;
        throw read_only("this model's backend does not edit");
    }
    /// Collect the setting of a property or relationship end: `value` is JSON (a string, a Boolean, a
    /// number, a literal's name, null, a list of strings, an element as {"@id": handle}).
    virtual void edit_set(const std::string& handle, const std::string& property, const nlohmann::json& value) {
        (void)handle; (void)property; (void)value;
        throw read_only("this model's backend does not edit");
    }
    /// Create an element of `metaclass` owned by `owner` through `containment` ("ownedRelationship",
    /// "ownedRelatedElement"), with `properties` (a JSON object, as edit_set takes values): its handle,
    /// pending until the commit.
    virtual std::string edit_new_owned(const std::string& owner, const std::string& containment,
                                       const std::string& metaclass, const nlohmann::json& properties) {
        (void)owner; (void)containment; (void)metaclass; (void)properties;
        throw read_only("this model's backend does not edit");
    }
    /// Take back the element the open edit created last, when nothing in the edit names it.
    virtual void edit_discard(const std::string& handle) {
        (void)handle;
        throw read_only("this model's backend does not edit");
    }
    /// Collect the removal of an element of the model, with what it owns and the membership that declares
    /// it; a reference left to it from an element that stays refuses the commit.
    virtual void edit_remove(const std::string& handle) {
        (void)handle;
        throw read_only("this model's backend does not edit");
    }
    /// The references to an element in the model as it is (the open edit's changes not applied):
    /// [{"referrer": handle, "property": name}], the element that carries each and the property.
    virtual nlohmann::json references_to(const std::string& handle) {
        (void)handle;
        throw read_only("this model's backend does not edit");
    }
    /// What committing would do, as the commit's report; nothing changes, the edit stays open. The
    /// report is JSON: {"textEdits": [{"file", "start", "end", "text"}], "created": [handle],
    /// "removed": [elementId], "findings": [{"rule", "element": handle or null, "message"}]}.
    virtual nlohmann::json edit_check() { throw read_only("this model's backend does not edit"); }
    /// Commit the open edit: every change or none. On success the edit closes and the report says what
    /// changed; reads answer from the changed model (nodes `get` returned before are invalid). On a
    /// refusal nothing changes and the edit stays open.
    virtual nlohmann::json edit_commit() { throw read_only("this model's backend does not edit"); }
};

namespace detail {

/// Elements by id (document order, the last of a repeated id) and ids by qualified name (the
/// first). The index points into `doc`.
inline void index_payload(const nlohmann::json& doc,
                          std::unordered_map<std::string, const nlohmann::json*>& by_id,
                          std::vector<std::string>& order,
                          std::unordered_map<std::string, std::string>& by_qname) {
    for (const auto& e : doc) {
        if (!e.is_object())
            continue;
        auto id = e.find("@id");
        if (id == e.end() || !id->is_string())
            continue;
        if (by_id.insert_or_assign(id->get<std::string>(), &e).second)
            order.push_back(id->get<std::string>());
        auto qn = e.find("qualifiedName");
        if (qn != e.end() && qn->is_string() && !qn->get<std::string>().empty())
            by_qname.emplace(qn->get<std::string>(), id->get<std::string>());
    }
}

}  // namespace detail

/// A standard library read from a full-form interchange element array, such as the library
/// JSON published with the SDK. Parse it once and pass it to any number of payload models:
/// their references into the library then resolve by the library's normative ids.
/// Non-movable: the id index points into the owned document; share it through the shared_ptr
/// that parse() returns.
class PayloadLibrary {
public:
    explicit PayloadLibrary(nlohmann::json elements) : doc_(std::move(elements)) {
        std::vector<std::string> order;
        detail::index_payload(doc_, by_id_, order, by_qname_);
    }

    static std::shared_ptr<const PayloadLibrary> parse(std::string_view text) {
        return std::make_shared<const PayloadLibrary>(nlohmann::json::parse(text));
    }

    PayloadLibrary(const PayloadLibrary&) = delete;
    PayloadLibrary& operator=(const PayloadLibrary&) = delete;

    /// The number of library elements.
    std::size_t size() const { return by_id_.size(); }

private:
    friend class PayloadBackend;
    nlohmann::json doc_;
    std::unordered_map<std::string, const nlohmann::json*> by_id_;
    std::unordered_map<std::string, std::string> by_qname_;
};

/// Read-only backend over a full-form interchange element array.
/// Handles are the element ids themselves, listed in document order; an
/// id that occurs twice keeps its first position and its last element.
/// With a library, an id or qualified name the payload does not hold is
/// looked up in the library; the library's elements are not the model's, so
/// all_handles() lists the payload's only.
/// Non-movable: the id index points into the owned document.
class PayloadBackend final : public Backend {
public:
    explicit PayloadBackend(nlohmann::json elements,
                            std::shared_ptr<const PayloadLibrary> library = nullptr)
        : doc_(std::move(elements)), library_(std::move(library)) {
        detail::index_payload(doc_, by_id_, order_, by_qname_);
    }

    static std::unique_ptr<PayloadBackend> parse(
        std::string_view text, std::shared_ptr<const PayloadLibrary> library = nullptr) {
        return std::make_unique<PayloadBackend>(nlohmann::json::parse(text), std::move(library));
    }

    PayloadBackend(const PayloadBackend&) = delete;
    PayloadBackend& operator=(const PayloadBackend&) = delete;

    const nlohmann::json* get(const std::string& handle,
                              std::string_view prop) const override {
        const nlohmann::json& el = require(handle);
        auto it = el.find(prop);
        return it == el.end() ? nullptr : &*it;
    }

    std::string metaclass(const std::string& handle) const override {
        return require(handle).at("@type").get<std::string>();
    }

    std::string element_id(const std::string& handle) const override {
        require(handle);
        return handle;
    }

    std::optional<std::string> resolve(std::string_view qname) const override {
        std::string key(qname);
        auto it = by_qname_.find(key);
        if (it != by_qname_.end())
            return it->second;
        if (library_) {
            auto lib = library_->by_qname_.find(key);
            if (lib != library_->by_qname_.end())
                return lib->second;
        }
        return std::nullopt;
    }

    std::vector<std::string> all_handles() const override { return order_; }

private:
    const nlohmann::json& require(const std::string& handle) const {
        auto it = by_id_.find(handle);
        if (it != by_id_.end())
            return *it->second;
        if (library_) {
            auto lib = library_->by_id_.find(handle);
            if (lib != library_->by_id_.end())
                return *lib->second;
        }
        throw gone("no element " + handle + " in this payload");
    }

    nlohmann::json doc_;
    std::shared_ptr<const PayloadLibrary> library_;
    std::vector<std::string> order_;
    std::unordered_map<std::string, const nlohmann::json*> by_id_;
    std::unordered_map<std::string, std::string> by_qname_;
};

// --- ModelCore: the single owner ------------------------------------------

namespace detail {

struct ModelCore {
    std::unique_ptr<Backend> backend;
    /// The model's open edit, while some copy of it lives: the edit changes called on elements go into.
    mutable std::weak_ptr<EditState> open_edit;

    explicit ModelCore(std::unique_ptr<Backend> b) : backend(std::move(b)) {}

    static Element mint(std::shared_ptr<const ModelCore> self, std::string handle) {
        return Element(std::move(self), std::move(handle));
    }

    static const std::string* id_ref(const nlohmann::json& v) {
        if (!v.is_object() || v.size() != 1)
            return nullptr;
        auto it = v.find("@id");
        return it != v.end() && it->is_string()
                   ? it->get_ptr<const nlohmann::json::string_t*>()
                   : nullptr;
    }

    /// throw_unresolved: property reads refuse unresolved models; get_raw
    /// keeps Unresolved values instead.
    Value wrap(const std::shared_ptr<const ModelCore>& self,
               const nlohmann::json* raw, bool throw_unresolved = false,
               std::string_view at = "?") const {
        if (raw == nullptr || raw->is_null())
            return Value();
        const nlohmann::json& v = *raw;
        if (const std::string* id = id_ref(v)) {
            try {
                backend->metaclass(*id);  // existence check (throws gone)
                return Value(Value::Var(mint(self, *id)));
            } catch (const gone&) {
                if (throw_unresolved)
                    throw unresolved_reference(
                        "dangling reference @id='" + *id + "' at " +
                        std::string(at) + ": target is not in this model; " +
                        "the SDK requires resolved models");
                return Value(Value::Var(Unresolved{*id}));
            }
        }
        if (v.is_object()) {
            auto ref = v.find("@ref");
            if (ref != v.end() && ref->is_string()) {
                if (throw_unresolved)
                    throw unresolved_reference(
                        "unresolved reference '" + ref->get<std::string>() +
                        "' at " + std::string(at) + " (the SysML Toolkit's @ref " +
                        "passthrough is non-standard best-effort); the SDK " +
                        "requires resolved models — use get_raw() for the " +
                        "raw value");
                return Value(Value::Var(Unresolved{ref->get<std::string>()}));
            }
            Object out;
            out.reserve(v.size());
            for (auto it = v.begin(); it != v.end(); ++it)
                out.emplace_back(it.key(),
                                 wrap(self, &it.value(), throw_unresolved, at));
            return Value(Value::Var(std::move(out)));
        }
        if (v.is_array()) {
            List out;
            out.reserve(v.size());
            for (const auto& item : v)
                out.push_back(wrap(self, &item, throw_unresolved, at));
            return Value(Value::Var(std::move(out)));
        }
        if (v.is_string())
            return Value(Value::Var(v.get<std::string>()));
        if (v.is_boolean())
            return Value(Value::Var(v.get<bool>()));
        if (v.is_number_integer())
            return Value(Value::Var(v.get<std::int64_t>()));
        return Value(Value::Var(v.get<double>()));
    }

    /// An operation's result, wrapped like a property value.
    Value call(const std::shared_ptr<const ModelCore>& self, const std::string& handle,
               std::string_view op, const nlohmann::json& args) const {
        const nlohmann::json raw = backend->call(handle, op, args);
        const std::string at = std::string(op) + "() (element " + handle + ")";
        return wrap(self, &raw, true, at);
    }

    /// The backend value, wrapped (this path refuses unresolved
    /// references). Mirrors P.__get__ in base.py.
    Value read(const std::shared_ptr<const ModelCore>& self,
               const std::string& handle, std::string_view prop) const {
        const nlohmann::json* raw = backend->get(handle, prop);
        const std::string at =
            std::string(prop) + " (element " + handle + ")";
        return wrap(self, raw, true, at);
    }
};

}  // namespace detail

// --- Model -----------------------------------------------------------------

class Model {
public:
    /// A model over any backend, for example ToolkitBackend (toolkit.hpp).
    static Model from_backend(std::unique_ptr<Backend> backend) {
        return Model(std::make_shared<const detail::ModelCore>(std::move(backend)));
    }

    /// A model read from a full-form interchange element array. With `library`, references
    /// into the standard library resolve against it; its elements are not the model's.
    static Model from_full_json(std::string_view text,
                                std::shared_ptr<const PayloadLibrary> library = nullptr) {
        return Model(std::make_shared<const detail::ModelCore>(
            PayloadBackend::parse(text, std::move(library))));
    }

    Element element(std::string handle) const {
        core_->backend->metaclass(handle);  // throws gone if absent
        return detail::ModelCore::mint(core_, std::move(handle));
    }

    /// Name resolution, with visibility (KerML 8.2.3.5), from the root: the backend's resolution. A
    /// payload model resolves its elements' own qualified names; the SysML Toolkit's lookup does not
    /// consider visibility yet. Only names the model gives count: an unnamed element is not found under
    /// the name of what it references. To get an element by its qualified name whatever its visibility,
    /// use find.
    std::optional<Element> resolve(std::string_view qname) const {
        auto handle = core_->backend->resolve(qname);
        if (!handle)
            return std::nullopt;
        return element(*std::move(handle));
    }

    /// Name resolution, with visibility, from a namespace: the specification's Namespace::resolve on
    /// `context` (its member element), as the backend answers it. Throws wrong_kind when `context` is not
    /// a namespace.
    std::optional<Element> resolve(std::string_view name, const Element& context) const;

    /// The element a qualified name names, whatever its visibility, the same on every backend: the first
    /// segment is a top-level name; each next one a member of the namespace before it, through one of its
    /// owned memberships (an alias's name included) or, with `inherited`, also through its inherited
    /// memberships (its supertypes' non-private ones). Empty if a segment names nothing. Segments may be
    /// quoted, with KerML's escapes ('~Plug').
    std::optional<Element> find(std::string_view qualified_name, bool inherited = false) const;

    /// A qualified name's segments as {written, name} (KerML 8.2.3.4.1): separated by `::`; an
    /// unrestricted name in single quotes, its escape sequences resolved (KerML 8.2.2.3); a leading
    /// global scope qualifier `$` dropped. Throws sdk_error on a malformed name.
    static std::vector<std::pair<std::string, std::string>> split_qualified_name(std::string_view qualified_name);

    std::vector<Element> all() const {
        std::vector<Element> out;
        for (auto& h : core_->backend->all_handles())
            out.push_back(detail::ModelCore::mint(core_, std::move(h)));
        return out;
    }

    /// Every element whose metaclass is T or a descendant of it, typed as T.
    template <class T>
    std::vector<T> elements_of_type() const {
        std::vector<T> out;
        for (const Element& e : all())
            if (e.is_a<T>())
                out.push_back(e.as<T>());
        return out;
    }

    /// The top-level namespaces: the elements without an owner that are
    /// namespaces (a membership may have no owner either).
    std::vector<Element> roots() const {
        std::vector<Element> out;
        for (const Element& e : all())
            if (e.is_kind("Namespace") && !e.getOwner())
                out.push_back(e);
        return out;
    }

    const Backend& backend() const { return *core_->backend; }

    /// Open an edit on this model: collect changes, then check() or commit() them, all or none. One
    /// edit is open per model at a time (opening another throws refused); reads during the edit see the
    /// model as it was before it. The edit stays open until it commits or aborts, or until its last copy
    /// is destroyed, which aborts it. Changes called on elements without an edit go into it.
    /// `libraries` says which libraries the edit may change: None, the model's own elements only (the
    /// default); User, a user's library packages too; All, the standard library too. A change to any
    /// other library element is refused. Throws read_only on a backend that does not edit (a payload
    /// model).
    Edit edit(Libraries libraries = Libraries::None) const;

    /// The scoped form: open an edit, run `body` on it, and commit it when `body` returns; abort it
    /// when `body` throws, and rethrow. A refused commit aborts the edit too, and its error propagates.
    /// Returns the commit's report (empty when `body` aborted the edit itself; its own commit's when it
    /// committed it).
    EditReport edit(const std::function<void(Edit&)>& body) const;
    /// The same, the edit opened with a libraries setting: model.edit(Libraries::User, [&](Edit& e) {...}).
    EditReport edit(Libraries libraries, const std::function<void(Edit&)>& body) const;

private:
    explicit Model(std::shared_ptr<const detail::ModelCore> core)
        : core_(std::move(core)) {}

    /// The member element of the first membership with this member name or short name.
    static std::optional<Element> member_named(const Value& memberships, const std::string& name);

    std::shared_ptr<const detail::ModelCore> core_;
};

// --- Element bodies needing complete ModelCore/Value -----------------------

inline std::string Element::element_id() const {
    return core().backend->element_id(handle_);
}

inline std::string Element::metaclass_name() const {
    return core().backend->metaclass(handle_);
}

inline Value Element::get_raw(std::string_view prop) const {
    return core().wrap(core_, core().backend->get(handle_, prop));
}

inline Value Element::read_(std::string_view prop) const {
    return core().read(core_, handle_, prop);
}

inline Value Element::call_(std::string_view op, std::vector<nlohmann::json> args) const {
    return core().call(core_, handle_, op, nlohmann::json(std::move(args)));
}

inline nlohmann::json Element::find_raw_(const Find& member, std::vector<nlohmann::json> args) const {
    return core().backend->find(handle_, member, nlohmann::json(std::move(args)));
}

inline Value Element::find_(const Find& member, std::vector<nlohmann::json> args) const {
    nlohmann::json raw = find_raw_(member, std::move(args));
    if (std::string_view(member.result) == "unlimited" && raw.is_string() && raw.get<std::string>() == "*")
        raw = INT64_MAX;
    const std::string at = std::string(member.name) + "() (element " + handle_ + ")";
    return core().wrap(core_, &raw, true, at);
}

template <class T>
std::vector<Value> Element::find_each_(const std::vector<T>& xs, const Find& member, std::vector<nlohmann::json> args) {
    std::vector<Value> out;
    if (xs.empty())
        return out;
    const nlohmann::json given(std::move(args));
    const Element& first = xs.front();
    bool one_model = true;
    for (const Element& x : xs) one_model = one_model && x.core_ == first.core_;
    nlohmann::json raws = nlohmann::json::array();
    if (one_model) {
        std::vector<std::string> handles;
        for (const Element& x : xs) handles.push_back(x.handle_);
        raws = first.core().backend->find_each(handles, member, given);
    } else {
        for (const Element& x : xs) raws.push_back(x.core().backend->find(x.handle_, member, given));
    }
    for (std::size_t i = 0; i < xs.size(); ++i) {
        const Element& x = xs[i];
        const std::string at = std::string(member.name) + "() (element " + x.handle_ + ")";
        out.push_back(x.core().wrap(x.core_, &raws.at(i), true, at));
    }
    return out;
}

template <class R, class T>
ElementList<R> Element::find_all_(const std::vector<T>& xs, const Find& member, std::vector<nlohmann::json> args) {
    ElementList<R> out;
    const bool single = std::string_view(member.result) == "element";
    for (const Value& v : find_each_(xs, member, std::move(args))) {
        if (single) {
            if (!v.is_null()) out.push_back(v.as_element().template as<R>());
        } else if (!v.is_null()) {
            for (const Value& item : v.as_list()) out.push_back(item.as_element().template as<R>());
        }
    }
    return out;
}

template <class T>
std::vector<std::string> Element::find_all_strings_(const std::vector<T>& xs, const Find& member,
                                                    std::vector<nlohmann::json> args) {
    std::vector<std::string> out;
    for (const Value& v : find_each_(xs, member, std::move(args)))
        for (const std::string& s : as_string_list_(v)) out.push_back(s);
    return out;
}

inline std::vector<std::pair<std::string, std::string>> Model::split_qualified_name(std::string_view qualified_name) {
    const std::string qn(qualified_name);
    std::vector<std::pair<std::string, std::string>> out;
    std::size_t i = 0;
    while (i < qn.size()) {
        if (qn[i] == '\'') {
            std::size_t j = i + 1;
            std::string name;
            while (j < qn.size() && qn[j] != '\'') {
                if (qn[j] == '\\' && j + 1 < qn.size()) {
                    const char c = qn[j + 1];
                    name += c == 'b' ? '\b' : c == 'f' ? '\f' : c == 't' ? '\t' : c == 'n' ? '\n' : c;
                    j += 2;
                } else {
                    name += qn[j++];
                }
            }
            if (j >= qn.size())
                throw sdk_error("an unterminated quoted name in " + qn);
            out.emplace_back(qn.substr(i, j + 1 - i), name);
            i = j + 1;
        } else {
            std::size_t j = qn.find("::", i);
            if (j == std::string::npos)
                j = qn.size();
            out.emplace_back(qn.substr(i, j - i), qn.substr(i, j - i));
            i = j;
        }
        if (i < qn.size()) {
            if (qn.compare(i, 2, "::") != 0)
                throw sdk_error("a name in " + qn + " is not followed by '::'");
            i += 2;
        }
    }
    if (!out.empty() && out.front().second == "$")
        out.erase(out.begin());
    return out;
}

inline std::optional<Element> Model::member_named(const Value& memberships, const std::string& name) {
    if (!memberships.is_list())
        return std::nullopt;
    for (const Value& v : memberships.as_list()) {
        if (!v.is_element())
            continue;
        const Element& m = v.as_element();
        const Value member_name = m.read_("memberName");
        const Value short_name = m.read_("memberShortName");
        if ((member_name.is_string() && member_name.as_string() == name) ||
            (short_name.is_string() && short_name.as_string() == name)) {
            const Value e = m.read_("memberElement");
            return e.is_element() ? std::optional<Element>(e.as_element()) : std::nullopt;
        }
    }
    return std::nullopt;
}

inline std::optional<Element> Model::find(std::string_view qualified_name, bool inherited) const {
    const std::string qn(qualified_name);
    if (auto handle = core_->backend->resolve(qn)) {
        Element el = element(*handle);
        const Value own = el.read_("qualifiedName");
        if (own.is_string() && own.as_string() == qn)
            return el;
    }
    const auto segments = split_qualified_name(qn);
    if (segments.empty())
        return std::nullopt;
    std::optional<Element> current;
    if (auto handle = core_->backend->resolve(segments.front().first))
        current = element(*handle);
    if (!current)
        for (const Element& root : roots()) {
            current = member_named(root.read_("ownedMembership"), segments.front().second);
            if (current)
                break;
        }
    for (std::size_t i = 1; i < segments.size(); ++i) {
        if (!current || !current->is_kind("Namespace"))
            return std::nullopt;
        auto found = member_named(current->read_("ownedMembership"), segments[i].second);
        if (!found && inherited && current->is_kind("Type"))
            found = member_named(current->read_("inheritedMembership"), segments[i].second);
        current = found;
    }
    return current;
}

inline std::optional<Element> Model::resolve(std::string_view name, const Element& context) const {
    if (!context.is_kind("Namespace"))
        throw wrong_kind(context.metaclass_name() + " is not a Namespace: resolve needs a namespace as its context");
    const Value m = context.call_("resolve", {nlohmann::json(std::string(name))});
    if (!m.is_element())
        return std::nullopt;
    const Value e = m.as_element().read_("memberElement");
    return e.is_element() ? std::optional<Element>(e.as_element()) : std::nullopt;
}

inline std::optional<Literal> Element::as_bound_(const nlohmann::json& raw, bool unlimited) {
    if (raw.is_null())
        return std::nullopt;
    if (raw.is_string() && raw.get<std::string>() == "*")
        return Literal{Unbounded{}};
    const std::int64_t n = raw.is_number_integer() ? raw.get<std::int64_t>()
                                                   : static_cast<std::int64_t>(raw.get<double>());
    if (unlimited && n == INT64_MAX)
        return Literal{Unbounded{}};
    return Literal{n};
}

inline Literal Element::as_literal_(const nlohmann::json& raw) {
    const nlohmann::json v = raw.is_string() ? nlohmann::json::parse(raw.get<std::string>()) : raw;
    if (v.is_object() && v.size() == 1) {
        const auto& [k, x] = *v.items().begin();
        if (k == "unbounded") return Unbounded{};
        if (k == "integer") return x.get<std::int64_t>();
        if (k == "real") return x.get<double>();
        if (k == "boolean") return x.get<bool>();
        if (k == "string") return x.get<std::string>();
    }
    throw sdk_error("a literal value was expected, not " + raw.dump());
}

inline std::string Element::as_enum_(const Value& v) {
    if (v.is_string()) {  // the tagged literal as JSON text (the binding library's answer)
        const Literal l = as_literal_(nlohmann::json(v.as_string()));
        if (const std::string* name = std::get_if<std::string>(&l)) return *name;
    } else if (std::holds_alternative<Object>(v.var())) {  // the tagged literal as an object (an engine's)
        const Object& o = v.as_object();
        if (o.size() == 1 && o.front().first == "string" && o.front().second.is_string())
            return o.front().second.as_string();
    }
    throw sdk_error("an enumeration literal's name was expected");
}

namespace detail {

/// An operation argument as the backend contract carries it: an element as {"@id": handle}, a
/// list as an array, an absent value as null.
inline nlohmann::json arg(const Element& e) { return {{"@id", e.backend_handle()}}; }
inline nlohmann::json arg(Scope v) { return literal(v); }
inline nlohmann::json arg(VisibilityFilter v) { return literal(v); }
inline nlohmann::json arg(Libraries v) { return literal(v); }
inline nlohmann::json arg(bool v) { return v; }
inline nlohmann::json arg(const std::string& v) { return v; }
inline nlohmann::json arg(std::int64_t v) { return v; }
inline nlohmann::json arg(double v) { return v; }

template <class T>
nlohmann::json arg(const std::optional<T>& v) {
    return v ? arg(*v) : nlohmann::json(nullptr);
}

template <class T>
nlohmann::json arg(const std::vector<T>& v) {
    nlohmann::json out = nlohmann::json::array();
    for (const T& item : v)
        out.push_back(arg(item));
    return out;
}

}  // namespace detail

inline std::string Element::to_string() const {
    const nlohmann::json* qn = core().backend->get(handle_, "qualifiedName");
    std::string label =
        (qn != nullptr && qn->is_string() && !qn->get<std::string>().empty())
            ? qn->get<std::string>()
            : element_id();
    return "<" + metaclass_name() + " " + label + ">";
}

inline bool operator==(const Element& a, const Element& b) {
    if (a.core_ != b.core_ || a.core_ == nullptr)
        return false;
    if (a.core_->backend->handles_are_identity())
        return a.handle_ == b.handle_;
    return a.element_id() == b.element_id();
}

inline std::size_t hash_value(const Element& e) {
    const bool by_handle = e.core().backend->handles_are_identity();
    return std::hash<std::string>()(by_handle ? e.handle_ : e.element_id());
}

// --- typed-getter converter bodies -----------------------------------------

template <class T>
std::vector<T> Element::read_list_(std::string_view prop) const {
    const Value v = read_(prop);
    if (v.is_list())
        for (const Value& item : v.as_list())
            check_kind_<T>(item, prop);
    return as_list_<T>(v);
}

template <class T>
std::optional<T> Element::read_ref_(std::string_view prop) const {
    const Value v = read_(prop);
    check_kind_<T>(v, prop);
    return as_ref_<T>(v);
}

template <class T>
void Element::check_kind_(const Value& v, std::string_view prop) const {
    if (!v.is_element() || v.as_element().is_a<T>())
        return;
    const Element& e = v.as_element();
    throw invalid_model(metaclass_name() + "." + std::string(prop) + " (element " + handle_ +
                        "): the model is ill-typed: expected " + std::string(T::kind_name) + ", found " +
                        e.metaclass_name() + " (element " + e.handle_ + ")");
}

inline std::optional<bool> Element::read_bool_(std::string_view prop) const {
    return as_bool_(read_(prop));
}

inline std::optional<std::string> Element::read_string_(std::string_view prop) const {
    return as_string_(read_(prop));
}

inline std::optional<std::int64_t> Element::read_int_(std::string_view prop) const {
    return as_int_(read_(prop));
}

inline std::optional<double> Element::read_real_(std::string_view prop) const {
    return as_real_(read_(prop));
}

inline std::vector<std::string> Element::read_string_list_(std::string_view prop) const {
    return as_string_list_(read_(prop));
}

template <class T>
std::vector<T> Element::as_list_(const Value& v) {
    std::vector<T> out;
    if (v.is_null())
        return out;  // absent arrays normalize to empty
    const List& l = v.as_list();
    out.reserve(l.size());
    for (const Value& item : l)
        out.push_back(item.as_element().as<T>());
    return out;
}

template <class T>
std::optional<T> Element::as_ref_(const Value& v) {
    if (v.is_null())
        return std::nullopt;
    return v.as_element().as<T>();
}

template <class T>
NameMap<T> Element::as_map_(const Value& v) {
    NameMap<T> out;
    if (v.is_null())
        return out;
    for (const Value& pair : v.as_list()) {
        const List& p = pair.as_list();
        out.emplace_back(p.at(0).as_string(), p.at(1).as_element().as<T>());
    }
    return out;
}

inline std::optional<bool> Element::as_bool_(const Value& v) {
    if (v.is_null())
        return std::nullopt;
    return v.as_bool();
}

inline std::optional<std::string> Element::as_string_(const Value& v) {
    if (v.is_null())
        return std::nullopt;
    return v.as_string();
}

inline std::optional<std::int64_t> Element::as_int_(const Value& v) {
    if (v.is_null())
        return std::nullopt;
    return v.is_int() ? v.as_int()
                      : static_cast<std::int64_t>(v.as_double());
}

inline std::optional<Literal> Element::as_unlimited_(const Value& v) {
    if (v.is_null())
        return std::nullopt;
    if (v.is_string() && v.as_string() == "*")
        return Literal{Unbounded{}};
    const std::int64_t n = *as_int_(v);
    if (n == INT64_MAX)
        return Literal{Unbounded{}};
    return Literal{n};
}

inline std::optional<double> Element::as_real_(const Value& v) {
    if (v.is_null())
        return std::nullopt;
    return v.is_double() ? v.as_double()
                         : static_cast<double>(v.as_int());
}

inline std::vector<std::string> Element::as_string_list_(const Value& v) {
    std::vector<std::string> out;
    if (v.is_null())
        return out;
    const List& l = v.as_list();
    out.reserve(l.size());
    for (const Value& item : l)
        out.push_back(item.as_string());
    return out;
}

// --- edits ------------------------------------------------------------------
//
//     Edit edit = model.edit();
//     edit.create_value(vehicle, mass, Quantity(1500, kilogram));   // Vehicle's own mass
//     edit.create_value(car, mass, 1800);                           // car's mass, which car inherits
//     edit.set(vehicle, "declaredName", "Truck");
//     EditReport report = edit.commit();
//
// Each change is also a member of the element it is called on, into the model's open edit, and a
// property's setter sets it there; the scoped form commits when the body returns:
//
//     model.edit([&](Edit&) {
//         car.create_value(mass, 1800);        // or: mass.create_value_in(car, 1800)
//         vehicle.setDeclaredName("Truck");
//         auto engine = vehicles.create_member<PartDefinition>({}, {}, {{"declaredName", "Engine"}});
//         auto part = vehicle.create_member<PartUsage>({}, {}, {{"declaredName", "engine"}});
//         part.newOwnedRelationship<FeatureTyping>({{"type", engine}});
//     });
//
// A new element is pending until the edit commits: changes may name it, and reading it throws pending.
// After the commit it is the element created; after an abort, gone. After a commit every element held
// before it is the same element, or throws gone when the commit removed it.

namespace detail {

/// A double as the shortest decimal text that reads back as the same double, written as a real
/// literal: fixed notation for decimal exponents from -4 to 15 (a whole number with ".0"), else
/// scientific (1e+16, 1.5e-07). Throws std::invalid_argument for a value that is not finite.
inline std::string real_text(double x) {
    if (!std::isfinite(x))
        throw std::invalid_argument("a real value: " + std::to_string(x) + " has no literal");
    char buf[64];
    int n = 0;
    for (int precision = 1; precision <= 17; ++precision) {
        n = std::snprintf(buf, sizeof buf, "%.*e", precision - 1, x);
        if (n <= 0 || n >= static_cast<int>(sizeof buf))
            throw std::runtime_error("a real value: it cannot be written");
        if (std::strtod(buf, nullptr) == x)
            break;
    }
    // [-]d[.ddd]e(+|-)dd, its decimal point whatever the current locale makes it: only the digits and
    // the exponent are read.
    const std::string s(buf, static_cast<std::size_t>(n));
    const std::size_t e = s.find_first_of("eE");
    std::string digits;
    for (std::size_t i = 0; i < e; ++i)
        if (s[i] >= '0' && s[i] <= '9')
            digits += s[i];
    while (digits.size() > 1 && digits.back() == '0')
        digits.pop_back();
    const int exponent = std::atoi(s.c_str() + e + 1);
    const int count = static_cast<int>(digits.size());
    std::string out;
    if (exponent >= -4 && exponent < 16) {
        if (exponent < 0)
            out = "0." + std::string(static_cast<std::size_t>(-exponent - 1), '0') + digits;
        else if (count <= exponent + 1)
            out = digits + std::string(static_cast<std::size_t>(exponent + 1 - count), '0') + ".0";
        else
            out = digits.substr(0, static_cast<std::size_t>(exponent + 1)) + "." +
                  digits.substr(static_cast<std::size_t>(exponent + 1));
    } else {
        out = digits.substr(0, 1);
        if (count > 1)
            out += "." + digits.substr(1);
        const int magnitude = exponent < 0 ? -exponent : exponent;
        out += exponent < 0 ? "e-" : "e+";
        if (magnitude < 10)
            out += '0';
        out += std::to_string(magnitude);
    }
    return s[0] == '-' ? "-" + out : out;
}

/// A real literal's text: a whole number gets a fraction, so that it is written as a real.
inline nlohmann::json real_json(std::string text) {
    if (text.find_first_of(".eE") == std::string::npos)
        text += ".0";
    return {{"real", std::move(text)}};
}

/// A number as Backend::edit_create_value takes it: {"integer": text} or {"real": text}.
template <class N>
nlohmann::json number_json(N n) {
    if constexpr (std::is_floating_point_v<N>)
        return real_json(real_text(static_cast<double>(n)));
    else
        return {{"integer", std::to_string(n)}};
}

inline nlohmann::json number_json(const Decimal& d) { return real_json(d.text()); }

}  // namespace detail

/// A number with a unit. Edit::create_value writes it: the unit an element of the library (SI::kilogram), or a
/// unit as find_quantity reads it, written by the backend in its notation (1500 [kg]); without a unit, the
/// number alone. find_quantity reads it: the number and the unit as written, the expression `kg` (a
/// reference whose referent is SI::kilogram) or `m/s`; std::nullopt for a number without a unit.
class Quantity {
public:
    /// A number (an integer or a real, as EditValue writes them) and its unit.
    template <class N, std::enable_if_t<std::is_arithmetic_v<N> && !std::is_same_v<N, bool>, int> = 0>
    Quantity(N number, std::optional<Element> unit) : number_(detail::number_json(number)), unit_(std::move(unit)) {}
    /// A real as its exact decimal text, and its unit.
    Quantity(const Decimal& number, std::optional<Element> unit)
        : number_(detail::number_json(number)), unit_(std::move(unit)) {}
    /// A number read as a Literal (an integer or a real), and its unit.
    Quantity(const Literal& number, std::optional<Element> unit) : unit_(std::move(unit)) {
        if (std::holds_alternative<std::int64_t>(number))
            number_ = detail::number_json(std::get<std::int64_t>(number));
        else if (std::holds_alternative<double>(number))
            number_ = detail::number_json(std::get<double>(number));
        else
            throw std::invalid_argument("a quantity's number is an integer or a real");
    }

    /// The number: a std::int64_t or a double, in a Literal (a Decimal's text read as a double).
    Literal number() const {
        if (number_.contains("integer"))
            return std::stoll(number_.at("integer").get<std::string>());
        return std::stod(number_.at("real").get<std::string>());
    }
    /// The unit: an element of the library, or the unit as written, an Expression; std::nullopt where the
    /// number has none.
    const std::optional<Element>& unit() const { return unit_; }

private:
    friend class EditValue;
    nlohmann::json number_;
    std::optional<Element> unit_;
};

inline Quantity Element::as_quantity_(const nlohmann::json& raw) const {
    const std::string at = "find_quantity() (element " + handle_ + ")";
    Literal number = as_literal_(raw.at("number"));
    if (!std::holds_alternative<std::int64_t>(number) && !std::holds_alternative<double>(number))
        throw sdk_error(at + ": a quantity's number was expected, not " + raw.at("number").dump());
    const nlohmann::json& unit = raw.at("unit");
    if (unit.is_null())
        return Quantity(number, std::nullopt);
    return Quantity(number, core().wrap(core_, &unit, true, at).as_element());
}


/// A value Edit::create_value gives a feature, as data, never text: an integer; a real (a double,
/// written as its shortest round-trip text, a whole number with ".0"; or a Decimal, written as given);
/// a Boolean; a string; null (nullptr); a Quantity; or an element, a reference to a feature (an
/// enumeration literal, or any other feature). It converts from each implicitly:
/// `ctx.create_value(mass, 1800)`, `ctx.create_value(color, red)`.
class EditValue {
public:
    /// Null (a NullExpression).
    EditValue(std::nullptr_t) : json_({{"null", true}}) {}
    /// A Boolean.
    EditValue(bool value) : json_({{"boolean", value}}) {}
    /// An integer.
    template <class I, std::enable_if_t<std::is_integral_v<I> && !std::is_same_v<I, bool>, int> = 0>
    EditValue(I value) : json_(detail::number_json(value)) {}
    /// A real, as its shortest round-trip text; throws std::invalid_argument when it is not finite.
    template <class F, std::enable_if_t<std::is_floating_point_v<F>, int> = 0>
    EditValue(F value) : json_(detail::number_json(value)) {}
    /// A real, as its exact decimal text.
    EditValue(const Decimal& value) : json_(detail::number_json(value)) {}
    /// A string.
    EditValue(const char* value)
        : json_({{"string", value ? std::string(value) : throw std::invalid_argument("a value: a null string")}}) {}
    /// A string.
    EditValue(std::string value) : json_({{"string", std::move(value)}}) {}
    /// A number with its unit.
    EditValue(const Quantity& value)
        : json_(value.unit_ ? nlohmann::json{{"quantity", {{"number", value.number_}, {"unit", nullptr}}}} : value.number_),
          element_(value.unit_) {}
    /// A reference to the element, a feature.
    EditValue(const Element& element) : json_({{"reference", nullptr}}), element_(element) {}

private:
    friend class Edit;
    nlohmann::json json_;  // the tagged value; the reference or the unit is element_
    std::optional<Element> element_;
};

/// A change to a file's text, as an editor applies it.
struct TextEdit {
    /// The file (source unit) the edit is in.
    std::string file;
    /// Where the replaced text starts: an offset in UTF-8 bytes into the file's text before the commit.
    std::size_t start = 0;
    /// Where the replaced text ends (exclusive); start == end for an insertion.
    std::size_t end = 0;
    /// The text that replaces it.
    std::string text;

    /// Text edits are equal when they replace the same span of the same file with the same text.
    friend bool operator==(const TextEdit& a, const TextEdit& b) {
        return a.file == b.file && a.start == b.start && a.end == b.end && a.text == b.text;
    }
    friend bool operator!=(const TextEdit& a, const TextEdit& b) { return !(a == b); }
};

/// A validation rule the changed model breaks that it did not break before; the commit went through.
struct Finding {
    /// The rule, by its specification name where it has one (validateFeatureValueOverriding).
    std::string rule;
    /// The element it concerns, when the backend names one.
    std::optional<Element> element;
    /// The backend's message.
    std::string message;
};

/// A reference the commit moved to another element: a redefinition that comes to redefine the feature a
/// created redefinition puts in its place (references stay on their elements; redefinition is the one
/// exception).
struct MovedReference {
    /// The element that carries the reference (a Redefinition).
    Element referrer;
    /// The property that holds it (redefinedFeature).
    std::string property;
    /// The element it referred to before the commit.
    Element old_target;
    /// The element it refers to after the commit; from check, none where the commit creates it.
    std::optional<Element> new_target;
};

/// What a commit did (or, from check, would do).
struct EditReport {
    /// The changes to the model's text, file by file, as an editor applies them.
    std::vector<TextEdit> text_edits;
    /// The elements the commit created (from check: none; they do not exist yet).
    std::vector<Element> created;
    /// The element ids of the elements the commit removed; their handles are gone.
    std::vector<std::string> removed;
    /// The validation rules the changed model breaks that it did not break before.
    std::vector<Finding> findings;
    /// The references the commit moved to another element.
    std::vector<MovedReference> moved;
};

namespace detail {

/// What the copies of an Edit share: open until it commits or aborts. The last copy destroyed while
/// the edit is open aborts it.
struct EditState {
    std::shared_ptr<const ModelCore> core;
    /// Which libraries the edit may change.
    Libraries libraries = Libraries::None;
    bool open = true;
    std::optional<EditReport> report;
    /// The handles of the elements the edit removes (with what they own): a cleanup is not called for a
    /// reference from one of them, and a removal inside one is not staged again.
    std::unordered_set<std::string> removing;

    explicit EditState(std::shared_ptr<const ModelCore> c) : core(std::move(c)) {}
    EditState(const EditState&) = delete;
    EditState& operator=(const EditState&) = delete;
    ~EditState() {
        if (open) {
            try {
                core->backend->edit_abort();
            } catch (...) {
                // a destructor does not throw; the backend drops the edit with the session
            }
        }
    }
};

}  // namespace detail

/// An open edit on a model (Model::edit()): it collects changes; check() reports what committing
/// them would do, commit() applies all of them or none, abort() drops them. Reads during an edit see
/// the model as it was before it. A later change of the same feature's value in the same place, or
/// of the same property of the same element, replaces the earlier one. Copies are the same edit.
///
/// A change throws refused when the contract refuses it (a precondition does not hold), not_answered
/// when the backend cannot make it, gone for an element no longer in the model, and
/// std::invalid_argument for an argument of the wrong kind (an element of another model, a property
/// value of the wrong type); nothing is collected then. A change on a closed edit throws sdk_error.
class Edit {
public:
    /// Whether the edit is open: until it commits or aborts.
    bool is_open() const { return state_->open; }
    /// The commit's report, once the edit has committed.
    const std::optional<EditReport>& report() const { return state_->report; }
    /// Which libraries the edit may change (Model::edit's `libraries`).
    Libraries libraries() const { return state_->libraries; }

    /// In `ctx` (the context), give `feature` the value, replacing the one there; only the value clause
    /// changes. `ctx` the feature's owner: the feature's own value. `ctx` a definition or usage that has
    /// the feature (owned or inherited): `ctx`'s member that redefines the feature takes the value, or a
    /// new one is added (attribute :>> mass = 1800;). Omit `is_default` and `is_initial` to keep the
    /// kind of the value replaced (bound for a new value).
    void create_value(const Element& ctx, const Element& feature, const EditValue& value,
                      std::optional<bool> is_default = {}, std::optional<bool> is_initial = {});
    /// Remove `feature`'s value in `ctx` (its own value when `ctx` is its owner); nothing, where it has
    /// none. A member of `ctx` that held it stays, as a redefinition without a value.
    void clear_value(const Element& ctx, const Element& feature);
    /// Set a property of `element` (the setters' change): a settable property takes a string, a
    /// Boolean, a number or an enumeration literal's name; a relationship end takes an element, which may
    /// be one the edit creates (the notation respells the reference). An end is also set by the name of
    /// an end it redefines (a FeatureTyping's general is its type). Setting declaredName renames the
    /// element: the references to it follow. Throws std::invalid_argument for a property the element's
    /// metaclass does not set through an edit (a derived one, one the backend manages, a containment).
    void set(const Element& element, const std::string& property, const PropertyValue& value);
    /// Create a relationship `owner` owns (its new last ownedRelationship), with these properties: a
    /// concrete relationship metaclass by name (a membership, a typing, a specialization, an import).
    /// Pending until the commit; a structure the edit leaves incomplete (a membership without its
    /// member) is refused at the commit. Throws std::invalid_argument for a metaclass that is not a
    /// concrete relationship.
    Element newOwnedRelationship(const Element& owner, const std::string& metaclass, const Properties& properties = {});
    /// The same, the metaclass given as T; returns the relationship as a T.
    template <class T>
    T newOwnedRelationship(const Element& owner, const Properties& properties = {}) {
        return newOwnedRelationship(owner, std::string(T::kind_name), properties).template as<T>();
    }
    /// Create an element the relationship `owner` owns (its new last ownedRelatedElement), with these
    /// properties: the member of a membership, the value of a feature value. A concrete metaclass by
    /// name; pending until the commit. Throws refused when `owner` is not a relationship.
    Element newOwnedRelatedElement(const Element& owner, const std::string& metaclass, const Properties& properties = {});
    /// The same, the metaclass given as T; returns the element as a T.
    template <class T>
    T newOwnedRelatedElement(const Element& owner, const Properties& properties = {}) {
        return newOwnedRelatedElement(owner, std::string(T::kind_name), properties).template as<T>();
    }
    /// Create a member of the namespace `ns`, with these properties: a membership `ns` owns and the
    /// member in it (newOwnedRelationship, then newOwnedRelatedElement). `membership` omitted: the one
    /// the textual notation gives, a FeatureMembership for a feature in a type, else an OwningMembership.
    /// `visibility`: the membership's ("private", "protected", "public"; omitted, the notation's
    /// default). Returns the member, pending until the commit; when the member is refused, the
    /// membership is taken back.
    Element create_member(const Element& ns, const std::string& metaclass, const std::optional<std::string>& membership = {},
                          const std::optional<std::string>& visibility = {}, const Properties& properties = {});
    /// The same, the member's metaclass given as T; returns the member as a T.
    template <class T>
    T create_member(const Element& ns, const std::optional<std::string>& membership = {},
                    const std::optional<std::string>& visibility = {}, const Properties& properties = {}) {
        return create_member(ns, std::string(T::kind_name), membership, visibility, properties).template as<T>();
    }

    /// Remove `element`, with everything it owns and the membership that declares it. For each element
    /// that refers to a removed one and stays, `cleanup` is called first (for the references to what the
    /// element owns, deepest first, then for those to the element); it changes the edit as it wants
    /// (sysml::remove_referrer, sysml::remove_referring_member, or code of its own). Without a cleanup, a
    /// reference left to a removed element refuses the commit. A removal inside an element the edit already
    /// removes changes nothing. Throws refused for a library element the edit's libraries setting does not
    /// cover, or one the edit creates (take it back with discard).
    void remove(const Element& element, const Cleanup& cleanup = {});

    /// What committing would do, without changing the model: the same report, or the same refusal, as
    /// commit. The edit stays open, its new elements pending.
    EditReport check();
    /// Apply every change, or none: on success the edit closes and every read answers from the changed
    /// model; on a refusal the model is unchanged and the edit stays open for another try.
    EditReport commit();
    /// Drop the changes and close the edit; the elements it was creating are gone. Nothing, on a closed
    /// edit.
    void abort();

private:
    explicit Edit(std::shared_ptr<detail::EditState> state) : state_(std::move(state)) {}

    Backend& backend_() const { return *state_->core->backend; }
    void require_open_() const {
        if (!state_->open)
            throw sdk_error("the edit is closed (committed or aborted)");
    }
    void close_() {
        state_->open = false;
        if (state_->core->open_edit.lock() == state_)
            state_->core->open_edit.reset();
    }
    /// The handle of an element of this edit's model.
    const std::string& handle_of_(const Element& e, const std::string& where) const {
        if (e.core_ == nullptr || e.core_ != state_->core)
            throw std::invalid_argument(where + ": an element of this edit's model");
        return e.handle_;
    }
    /// A property's value as the backend takes it: JSON, an element as {"@id": handle}.
    nlohmann::json data_(const PropertyValue& v, const std::string& where) const {
        if (v.core_ == nullptr)
            return v.json_;
        if (v.core_ != state_->core)
            throw std::invalid_argument(where + ": an element of this edit's model");
        return {{"@id", v.handle_}};
    }
    Element mint_(const std::string& handle) const {
        state_->core->backend->metaclass(handle);  // throws gone if absent
        return detail::ModelCore::mint(state_->core, handle);
    }
    Element new_owned_(const Element& owner, const char* containment, const std::string& metaclass,
                       const Properties& properties, const std::string& where);
    std::vector<Element> removed_with_(const Element& element) const;
    EditReport report_(const nlohmann::json& raw) const;

    std::shared_ptr<detail::EditState> state_;

    friend class Model;
    friend class Element;
};

// --- edit bodies ------------------------------------------------------------

inline PropertyValue::PropertyValue(const Element& element) : core_(element.core_), handle_(element.handle_) {
    if (!core_)
        throw sdk_error("detached element (default-constructed)");
}

inline void Edit::create_value(const Element& ctx, const Element& feature, const EditValue& value,
                               std::optional<bool> is_default, std::optional<bool> is_initial) {
    require_open_();
    const std::string place = handle_of_(ctx, "create_value");
    const std::string handle = handle_of_(feature, "create_value");
    nlohmann::json v = value.json_;
    if (value.element_) {
        nlohmann::json ref = {{"@id", handle_of_(*value.element_, "create_value")}};
        if (v.contains("quantity"))
            v["quantity"]["unit"] = std::move(ref);
        else
            v["reference"] = std::move(ref);
    }
    backend_().edit_create_value(handle, v, is_default, is_initial, place);
}

inline void Edit::clear_value(const Element& ctx, const Element& feature) {
    require_open_();
    const std::string place = handle_of_(ctx, "clear_value");
    backend_().edit_clear_value(handle_of_(feature, "clear_value"), place);
}

inline void Edit::set(const Element& element, const std::string& property, const PropertyValue& value) {
    require_open_();
    const std::string handle = handle_of_(element, "set");
    const std::string mc = element.metaclass_name();
    if (!detail::edit_settable(mc, property))
        throw std::invalid_argument("set: " + mc + "." + property + " is not set through an edit (edit-metamodel.json)");
    backend_().edit_set(handle, property, data_(value, "set " + property));
}

inline Element Edit::new_owned_(const Element& owner, const char* containment, const std::string& metaclass,
                                const Properties& properties, const std::string& where) {
    require_open_();
    const std::string handle = handle_of_(owner, where);
    nlohmann::json props = nlohmann::json::object();
    for (const auto& [name, value] : properties)
        props[name] = data_(value, where + " " + name);
    return mint_(backend_().edit_new_owned(handle, containment, metaclass, props));
}

inline Element Edit::newOwnedRelationship(const Element& owner, const std::string& metaclass, const Properties& properties) {
    if (!detail::edit_creates("ownedRelationship", metaclass))
        throw std::invalid_argument("newOwnedRelationship: " + metaclass + " is not a concrete relationship metaclass");
    return new_owned_(owner, "ownedRelationship", metaclass, properties, "newOwnedRelationship");
}

inline Element Edit::newOwnedRelatedElement(const Element& owner, const std::string& metaclass, const Properties& properties) {
    if (!detail::edit_creates("ownedRelatedElement", metaclass))
        throw std::invalid_argument("newOwnedRelatedElement: " + metaclass + " is not a concrete metaclass");
    return new_owned_(owner, "ownedRelatedElement", metaclass, properties, "newOwnedRelatedElement");
}

inline Element Edit::create_member(const Element& ns, const std::string& metaclass, const std::optional<std::string>& membership,
                                   const std::optional<std::string>& visibility, const Properties& properties) {
    const std::string kind = membership ? *membership
                             : detail::conforms(metaclass, "Feature") && ns.is_kind("Type") ? "FeatureMembership"
                                                                                               : "OwningMembership";
    Properties of_membership;
    if (visibility)
        of_membership.emplace("visibility", *visibility);
    const Element m = newOwnedRelationship(ns, kind, of_membership);
    try {
        return newOwnedRelatedElement(m, metaclass, properties);
    } catch (...) {
        backend_().edit_discard(m.handle_);
        throw;
    }
}

inline std::vector<Element> Edit::removed_with_(const Element& element) const {
    // What removing the element removes, parents before children: the element, what it owns (not the
    // relationships the backend implies), and its owning relationship when that owns only it.
    std::vector<Element> out{element};
    std::unordered_set<std::string> seen{element.handle_};
    auto elements = [](const Value& v) {
        std::vector<Element> xs;
        if (v.is_list())
            for (const Value& x : v.as_list())
                if (x.is_element()) xs.push_back(x.as_element());
        return xs;
    };
    for (std::size_t i = 0; i < out.size(); ++i) {
        const Element x = out[i];
        for (const Element& r : elements(x.get_raw("ownedRelationship"))) {
            const Value implied = r.get_raw("isImplied");
            if (implied.is_bool() && implied.as_bool()) continue;
            if (seen.insert(r.handle_).second) out.push_back(r);
        }
        if (x.is_kind("Relationship"))
            for (const Element& c : elements(x.get_raw("ownedRelatedElement")))
                if (seen.insert(c.handle_).second) out.push_back(c);
    }
    const Value owning = element.get_raw("owningRelationship");
    if (owning.is_element() && elements(owning.as_element().get_raw("ownedRelatedElement")).size() == 1)
        out.insert(out.begin(), owning.as_element());
    return out;
}

inline void Edit::remove(const Element& element, const Cleanup& cleanup) {
    require_open_();
    const std::string h = handle_of_(element, "remove");
    if (state_->removing.count(h)) return;
    std::vector<Element> gone;
    try {
        gone = removed_with_(element);
    } catch (const pending&) {
        backend_().edit_remove(h);  // an element the edit creates: refused (take it back with discard)
        throw;
    }
    for (const Element& g : gone) state_->removing.insert(g.handle_);
    if (cleanup)
        for (std::size_t i = gone.size(); i-- > 0;) {
            const Element x = gone[i];
            for (const auto& r : backend_().references_to(x.handle_)) {
                const auto& ref = r.at("referrer");
                const std::string rh = ref.is_number() ? std::to_string(ref.get<std::uint64_t>()) : ref.get<std::string>();
                if (state_->removing.count(rh)) continue;
                Edit self(state_);
                cleanup(self, mint_(rh), r.at("property").get<std::string>(), x);
            }
        }
    backend_().edit_remove(h);
}

/// A cleanup: remove the referrer, with this same cleanup; the typing, the specialization, the
/// redefinition, the import go, and the declaration around them stays.
inline void remove_referrer(Edit& edit, const Element& referrer, const std::string& property, const Element& removed) {
    (void)property;
    (void)removed;
    edit.remove(referrer, remove_referrer);
}

/// The member declaration that holds `e`: from it upward (through the relationships that own it), the
/// nearest that is an import, or a membership that owns nothing (an alias), owned by a namespace other than an
/// expression; or that is not an expression and is owned through an owning membership other than a feature
/// value or a parameter membership (a feature, a definition, a comment, a dependency, a specialization declared
/// on its own; not a feature chain a relationship owns).
inline Element referring_member(const Element& e) {
    std::optional<Element> x = e;
    auto one = [](const Value& v) -> std::optional<Element> {
        if (v.is_element()) return v.as_element();
        return std::nullopt;
    };
    while (x) {
        const std::optional<Element> owner =
            x->is_kind("Relationship") ? one(x->get_raw("owningRelatedElement")) : std::nullopt;
        if ((x->is_kind("Import") || (x->is_kind("Membership") && !x->is_kind("OwningMembership"))) && owner &&
            owner->is_kind("Namespace") && !owner->is_kind("Expression"))
            return *x;
        const std::optional<Element> rel = one(x->get_raw("owningRelationship"));
        const std::optional<Element> rel_owner = rel ? one(rel->get_raw("owningRelatedElement")) : std::nullopt;
        const bool connector_end = rel && rel->is_kind("EndFeatureMembership") && rel_owner && rel_owner->is_kind("Connector");
        if (!x->is_kind("Expression") && rel && rel->is_kind("OwningMembership") && !rel->is_kind("FeatureValue") &&
            !rel->is_kind("ParameterMembership") && !connector_end)
            return *x;
        x = owner ? owner : rel;
    }
    throw sdk_error("remove: no member declaration holds " + e.to_string());
}

/// A cleanup: remove the member declaration that holds the reference (referring_member), with this same
/// cleanup: the feature typed by the removed element, the definition that specializes it, the member whose
/// value refers to it, the import.
inline void remove_referring_member(Edit& edit, const Element& referrer, const std::string& property, const Element& removed) {
    (void)property;
    (void)removed;
    edit.remove(referring_member(referrer), remove_referring_member);
}

inline EditReport Edit::report_(const nlohmann::json& raw) const {
    EditReport r;
    for (const auto& t : raw.at("textEdits"))
        r.text_edits.push_back(TextEdit{t.at("file").get<std::string>(), t.at("start").get<std::size_t>(),
                                        t.at("end").get<std::size_t>(), t.at("text").get<std::string>()});
    for (const auto& h : raw.at("created"))
        r.created.push_back(mint_(h.get<std::string>()));
    for (const auto& id : raw.at("removed"))
        r.removed.push_back(id.get<std::string>());
    for (const auto& f : raw.at("findings")) {
        Finding finding{f.at("rule").get<std::string>(), std::nullopt, f.at("message").get<std::string>()};
        const auto element = f.find("element");
        if (element != f.end() && !element->is_null())
            finding.element = mint_(element->get<std::string>());
        r.findings.push_back(std::move(finding));
    }
    for (const auto& m : raw.value("moved", nlohmann::json::array())) {
        const auto to = m.find("newTarget");
        r.moved.push_back(MovedReference{mint_(m.at("referrer").get<std::string>()), m.at("property").get<std::string>(),
                                         mint_(m.at("oldTarget").get<std::string>()),
                                         to != m.end() && !to->is_null() ? std::optional<Element>(mint_(to->get<std::string>()))
                                                                         : std::nullopt});
    }
    return r;
}

inline EditReport Edit::check() {
    require_open_();
    return report_(backend_().edit_check());
}

inline EditReport Edit::commit() {
    require_open_();
    const nlohmann::json raw = backend_().edit_commit();
    close_();
    state_->report = report_(raw);
    return *state_->report;
}

inline void Edit::abort() {
    if (!state_->open)
        return;
    backend_().edit_abort();
    close_();
}

inline Edit Model::edit(Libraries libraries) const {
    Backend& b = *core_->backend;
    if (!b.can_edit())
        throw read_only("edit: this model's backend does not edit (a payload model)");
    b.edit_begin(libraries);
    auto state = std::make_shared<detail::EditState>(core_);
    state->libraries = libraries;
    core_->open_edit = state;
    return Edit(std::move(state));
}

inline EditReport Model::edit(const std::function<void(Edit&)>& body) const { return edit(Libraries::None, body); }

inline EditReport Model::edit(Libraries libraries, const std::function<void(Edit&)>& body) const {
    Edit e = edit(libraries);
    try {
        body(e);
    } catch (...) {
        e.abort();
        throw;
    }
    if (!e.is_open())
        return e.report().value_or(EditReport{});
    try {
        return e.commit();
    } catch (...) {
        e.abort();
        throw;
    }
}

inline Edit Element::edit_(Edit* given, const char* where) const {
    const detail::ModelCore& c = core();
    if (given != nullptr) {
        if (given->state_->core != core_)
            throw std::invalid_argument(std::string(where) + ": an edit of this element's model");
        return *given;
    }
    if (!c.backend->can_edit())
        throw read_only(std::string(where) + ": this model's backend does not edit (a payload model)");
    std::shared_ptr<detail::EditState> open = c.open_edit.lock();
    if (!open || !open->open)
        throw no_open_edit(std::string(where) + ": no edit is open on the model; open one (Model::edit) or pass an edit");
    return Edit(std::move(open));
}

inline void Element::set_(const char* prop, const PropertyValue& value) const {
    edit_(nullptr, prop).set(*this, prop, value);
}

inline void Element::create_value(const Element& feature, const EditValue& value, std::optional<bool> is_default,
                                  std::optional<bool> is_initial) const {
    edit_(nullptr, "create_value").create_value(*this, feature, value, is_default, is_initial);
}

inline void Element::create_value(Edit& edit, const Element& feature, const EditValue& value, std::optional<bool> is_default,
                                  std::optional<bool> is_initial) const {
    edit_(&edit, "create_value").create_value(*this, feature, value, is_default, is_initial);
}

inline void Element::create_value_in(const Element& ctx, const EditValue& value, std::optional<bool> is_default,
                                     std::optional<bool> is_initial) const {
    ctx.create_value(*this, value, is_default, is_initial);
}

inline void Element::create_value_in(Edit& edit, const Element& ctx, const EditValue& value, std::optional<bool> is_default,
                                     std::optional<bool> is_initial) const {
    ctx.create_value(edit, *this, value, is_default, is_initial);
}

inline void Element::clear_value(const Element& feature) const {
    edit_(nullptr, "clear_value").clear_value(*this, feature);
}

inline void Element::clear_value(Edit& edit, const Element& feature) const {
    edit_(&edit, "clear_value").clear_value(*this, feature);
}

inline void Element::clear_value_in(const Element& ctx) const { ctx.clear_value(*this); }

inline void Element::clear_value_in(Edit& edit, const Element& ctx) const { ctx.clear_value(edit, *this); }

inline void Element::remove(const Cleanup& cleanup) const { edit_(nullptr, "remove").remove(*this, cleanup); }

inline void Element::remove(Edit& edit, const Cleanup& cleanup) const { edit_(&edit, "remove").remove(*this, cleanup); }

inline Element Element::newOwnedRelationship(const std::string& metaclass, const Properties& properties) const {
    return edit_(nullptr, "newOwnedRelationship").newOwnedRelationship(*this, metaclass, properties);
}

inline Element Element::newOwnedRelationship(Edit& edit, const std::string& metaclass, const Properties& properties) const {
    return edit_(&edit, "newOwnedRelationship").newOwnedRelationship(*this, metaclass, properties);
}

template <class T>
T Element::newOwnedRelationship(const Properties& properties) const {
    static_assert(std::is_base_of_v<Relationship, T>, "newOwnedRelationship<T>: T is a relationship metaclass");
    return newOwnedRelationship(std::string(T::kind_name), properties).template as<T>();
}

template <class T>
T Element::newOwnedRelationship(Edit& edit, const Properties& properties) const {
    static_assert(std::is_base_of_v<Relationship, T>, "newOwnedRelationship<T>: T is a relationship metaclass");
    return newOwnedRelationship(edit, std::string(T::kind_name), properties).template as<T>();
}

}  // namespace sysml

namespace std {

/// Elements hash as they compare (sysml::hash_value): an Element can key an
/// unordered container.
template <>
struct hash<sysml::Element> {
    std::size_t operator()(const sysml::Element& e) const {
        return sysml::hash_value(e);
    }
};

}  // namespace std
