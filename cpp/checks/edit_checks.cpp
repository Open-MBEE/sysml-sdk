// The edit contract through C++, on the SysML Toolkit (through the binding library): every example and
// every script of edit.json (edit-examples.toml), and what the edit API does in C++: the scoped form,
// changes called on elements and into a given edit, setters, pending elements, and the errors. Build and
// run from the repository root (add -static on MinGW):
//     g++ -std=c++17 -Wall -Werror -I cpp/include -I vendor cpp/checks/edit_checks.cpp -o cpp/out/edit_checks
//     cpp/out/edit_checks
// Skipped with a note when the binding library or the release's standard library (a sysml-toolkit
// checkout beside this repository) is not at hand; SYSML_REQUIRE_TOOLKIT=1 makes that a failure.
// Exits non-zero on any failure.
//
// An example starts from its model as written; its change is collected in an edit and committed. What the
// contract says the change makes true is read back from the model (the value the feature has in its
// context, its kind, the new name); the commit reports the rules the example lists, and no others. The
// text lines an example documents are checked separately: a mismatch there means the documentation is out
// of date, not that the change is wrong. The behaviours below read the model too. Every element held before the
// commit is the same element after it (the same metaclass, and the same declared name unless the example
// renames it), or is gone. An example or a script with a note is one the SysML Toolkit does not make
// yet: it answers not_answered, and the model is unchanged.
#include <algorithm>
#include <cmath>
#include <cstdint>
#include <cstdlib>
#include <filesystem>
#include <fstream>
#include <functional>
#include <iostream>
#include <map>
#include <sstream>
#include <stdexcept>
#include <string>
#include <tuple>
#include <type_traits>
#include <unordered_set>
#include <utility>
#include <vector>

#include <sysml/sdk.hpp>
#include <sysml/classes.g.hpp>
#include <sysml/toolkit.hpp>

using namespace sysml;
namespace fs = std::filesystem;
using json = nlohmann::json;

// --- what is checked at compile time: which elements have which edit members -------------------

template <class T, class = void>
struct has_new_owned_related_element : std::false_type {};
template <class T>
struct has_new_owned_related_element<T, std::void_t<decltype(std::declval<const T&>().newOwnedRelatedElement(std::string()))>>
    : std::true_type {};
template <class T, class = void>
struct has_create_member : std::false_type {};
template <class T>
struct has_create_member<T, std::void_t<decltype(std::declval<const T&>().create_member(std::string()))>> : std::true_type {};
template <class T, class = void>
struct has_set_declared_name : std::false_type {};
template <class T>
struct has_set_declared_name<T, std::void_t<decltype(std::declval<const T&>().setDeclaredName(std::string()))>> : std::true_type {};
template <class T, class = void>
struct has_set_qualified_name : std::false_type {};
template <class T>
struct has_set_qualified_name<T, std::void_t<decltype(std::declval<const T&>().setQualifiedName(std::string()))>> : std::true_type {};
template <class T, class = void>
struct has_set_element_id : std::false_type {};
template <class T>
struct has_set_element_id<T, std::void_t<decltype(std::declval<const T&>().setElementId(std::string()))>> : std::true_type {};
template <class T, class V, class = void>
struct sets_type_to : std::false_type {};
template <class T, class V>
struct sets_type_to<T, V, std::void_t<decltype(std::declval<const T&>().setType(std::declval<const V&>()))>> : std::true_type {};

static_assert(has_new_owned_related_element<FeatureTyping>::value, "a relationship owns related elements");
static_assert(has_new_owned_related_element<ConnectionUsage>::value, "a connection usage is a relationship");
static_assert(!has_new_owned_related_element<PartDefinition>::value, "only a relationship owns related elements");
static_assert(!has_new_owned_related_element<Element>::value, "only a relationship owns related elements");
static_assert(has_create_member<Package>::value && has_create_member<PartDefinition>::value, "a namespace creates members");
static_assert(has_create_member<ConnectionUsage>::value, "a connection usage is a namespace");
static_assert(!has_create_member<FeatureTyping>::value && !has_create_member<Element>::value, "only a namespace creates members");
static_assert(has_set_declared_name<Element>::value && has_set_declared_name<PartDefinition>::value, "declaredName has a setter");
static_assert(!has_set_qualified_name<PartDefinition>::value, "a derived property has no setter");
static_assert(!has_set_element_id<PartDefinition>::value, "a property the backend manages has no setter");
static_assert(sets_type_to<FeatureTyping, PartDefinition>::value, "a typing's type is set to a type");
static_assert(!sets_type_to<FeatureTyping, Package>::value, "a typing's type is a type, not a package");

// --- the examples' data ------------------------------------------------------------------------

static json g_table;      // edit.json
static fs::path g_library;  // the release's standard library

static void check(bool cond, const std::string& what) {
    if (!cond) throw std::runtime_error("FAILED: " + what);
}

static std::string join(const std::vector<std::string>& xs) {
    std::string out = "[";
    for (std::size_t i = 0; i < xs.size(); ++i) out += (i ? ", \"" : "\"") + xs[i] + "\"";
    return out + "]";
}

/// The error a call throws, of type E: its message. Fails when it throws nothing, or another error.
template <class E, class F>
static std::string expect_error(F&& f, const std::string& what) {
    try {
        f();
    } catch (const E& e) {
        return e.what();
    } catch (const std::exception& e) {
        throw std::runtime_error("FAILED: " + what + ": another error: " + e.what());
    }
    throw std::runtime_error("FAILED: " + what + ": nothing thrown");
}

/// A model of edit.json, opened on the SysML Toolkit with the release's library, and its text.
struct Opened {
    Model model;
    std::string text;
};

static Opened open_model(const std::string& name) {
    const json& m = g_table.at("models").at(name);
    const std::string text = m.at("text").get<std::string>();
    const std::string file = m.value("file", name + ".sysml");
    return {Model::from_backend(ToolkitBackend::open({}, {{file, text}}, g_library.string())), text};
}

static Element at(const Model& m, const std::string& qn) {
    std::optional<Element> e = m.find(qn);
    check(e.has_value(), qn + " is in the model");
    return *e;
}

/// The text after the edits, applied as an editor applies them (the last offset first).
static std::string apply(std::string text, std::vector<TextEdit> edits) {
    std::stable_sort(edits.begin(), edits.end(), [](const TextEdit& a, const TextEdit& b) { return a.start > b.start; });
    for (const TextEdit& e : edits) {
        check(e.start <= e.end && e.end <= text.size(), "a text edit within the text");
        text = text.substr(0, e.start) + e.text + text.substr(e.end);
    }
    return text;
}

static std::vector<std::string> lines_of(const std::string& text) {
    std::vector<std::string> out;
    std::size_t from = 0;
    while (from < text.size()) {
        std::size_t to = text.find('\n', from);
        if (to == std::string::npos) to = text.size();
        std::string line = text.substr(from, to - from);
        if (!line.empty() && line.back() == '\r') line.pop_back();
        out.push_back(line);
        from = to + 1;
    }
    return out;
}

static std::string trim(const std::string& s) {
    const char* ws = " \t\r\n\f\v";
    const std::size_t a = s.find_first_not_of(ws);
    if (a == std::string::npos) return "";
    return s.substr(a, s.find_last_not_of(ws) + 1 - a);
}

/// The lines of `a` beyond those of `b`, as multisets of lines: trimmed, sorted.
static std::vector<std::string> beyond(const std::string& a, const std::string& b) {
    std::map<std::string, int> count;
    for (const std::string& l : lines_of(b)) ++count[l];
    std::vector<std::string> out;
    for (const std::string& l : lines_of(a)) {
        if (count[l] > 0)
            --count[l];
        else
            out.push_back(trim(l));
    }
    std::sort(out.begin(), out.end());
    return out;
}

static std::vector<std::string> sorted_strings(const json& list) {
    std::vector<std::string> out;
    for (const json& s : list) out.push_back(s.get<std::string>());
    std::sort(out.begin(), out.end());
    return out;
}

static std::vector<std::string> rules(const EditReport& r) {
    std::vector<std::string> out;
    for (const Finding& f : r.findings) out.push_back(f.rule);
    std::sort(out.begin(), out.end());
    return out;
}

static std::string messages(const EditReport& r) {
    std::string out;
    for (const Finding& f : r.findings) out += " | " + f.message;
    return out;
}

static std::optional<bool> optional_bool(const json& j, const char* key) {
    if (!j.contains(key) || j[key].is_null()) return std::nullopt;
    return j[key].get<bool>();
}

static std::optional<std::string> optional_string(const json& j, const char* key) {
    if (!j.contains(key) || j[key].is_null()) return std::nullopt;
    return j[key].get<std::string>();
}

/// An element of a script: {find = qualified name} or {new = a step's name}, with `first`, the first
/// element that property reads.
static Element element_of(const Model& m, const std::map<std::string, Element>& made, const json& ref) {
    std::optional<Element> e;
    if (ref.contains("find")) {
        e = m.find(ref["find"].get<std::string>());
    } else {
        auto it = made.find(ref.at("new").get<std::string>());
        if (it != made.end()) e = it->second;
    }
    check(e.has_value(), "an element " + ref.dump());
    if (ref.contains("first")) {  // a property, or a path of them: each step its first value (a single value as it is)
        std::vector<std::string> steps;
        if (ref["first"].is_array())
            for (const auto& p : ref["first"]) steps.push_back(p.get<std::string>());
        else
            steps.push_back(ref["first"].get<std::string>());
        for (const std::string& p : steps) {
            const Value v = e->get_raw(p);
            if (v.is_element()) {
                e = v.as_element();
                continue;
            }
            check(v.is_list() && !v.as_list().empty() && v.as_list()[0].is_element(), ref.dump() + " reads an element first");
            e = v.as_list()[0].as_element();
        }
    }
    return *e;
}

/// A value of createValue, as the examples write it: a one-key object.
static EditValue edit_value(const Model& m, const json& v) {
    check(v.is_object() && v.size() == 1, "a value is a one-key object: " + v.dump());
    const std::string kind = v.begin().key();
    const json& x = v.begin().value();
    if (kind == "integer") return x.get<std::int64_t>();
    if (kind == "real") return Decimal(x.get<std::string>());
    if (kind == "boolean") return x.get<bool>();
    if (kind == "string") return x.get<std::string>();
    if (kind == "null") return nullptr;
    if (kind == "reference") return at(m, x.get<std::string>());
    if (kind == "quantity") {
        const json& n = x.at("number");
        const Element unit = at(m, x.at("unit").get<std::string>());
        if (n.is_string()) return Quantity(Decimal(n.get<std::string>()), unit);
        if (n.is_number_integer()) return Quantity(n.get<std::int64_t>(), unit);
        return Quantity(n.get<double>(), unit);
    }
    throw std::runtime_error("FAILED: a value of kind " + kind);
}

/// A property value of a script (props, set): a string, a Boolean, a number, or an element.
static PropertyValue property_value(const Model& m, const std::map<std::string, Element>& made, const json& v) {
    if (v.is_object()) return element_of(m, made, v);
    if (v.is_boolean()) return v.get<bool>();
    if (v.is_number_integer()) return v.get<std::int64_t>();
    if (v.is_number_float()) return v.get<double>();
    if (v.is_string()) return v.get<std::string>();
    if (v.is_null()) return nullptr;
    if (v.is_array()) return v.get<std::vector<std::string>>();
    throw std::runtime_error("FAILED: a property value " + v.dump());
}

// --- the examples --------------------------------------------------------------------------------

enum class Outcome { passed, not_answered };

static std::string label(const json& ex) {
    return ex.at("change").get<std::string>() + " " + ex.at("at").get<std::string>() + " " +
           ex.value("args", json::object()).dump();
}

static void stage(Edit& edit, const Model& m, const json& ex) {
    const Element feature = at(m, ex.at("at").get<std::string>());
    const json args = ex.value("args", json::object());
    Element ctx = feature.getOwningNamespace().value();
    if (args.contains("ctx")) ctx = at(m, args["ctx"].get<std::string>());
    const std::string change = ex.at("change").get<std::string>();
    if (change == "createValue")
        edit.create_value(ctx, feature, edit_value(m, args.at("value")), optional_bool(args, "isDefault"),
                          optional_bool(args, "isInitial"));
    else if (change == "clearValue")
        edit.clear_value(ctx, feature);
    else if (change == "setDeclaredName")
        edit.set(feature, "declaredName",
                 args.at("value").is_null() ? PropertyValue(nullptr) : PropertyValue(args.at("value").get<std::string>()));
    else
        throw std::runtime_error("FAILED: a change " + change);
}


// --- what a change makes true, read from the model (edit.toml's postconditions) -------------------

static std::vector<Element> elements_in(const Value& v) {
    std::vector<Element> out;
    if (v.is_list())
        for (const Value& x : v.as_list())
            if (x.is_element()) out.push_back(x.as_element());
    return out;
}

static std::optional<Element> one_element(const Value& v) {
    if (v.is_element()) return v.as_element();
    return std::nullopt;
}

/// The feature and every feature it redefines, transitively (KerML: allRedefinedFeatures).
static std::vector<Element> all_redefined(const Element& f) {
    std::vector<Element> out{f};
    for (std::size_t i = 0; i < out.size(); ++i)
        for (const Element& r : elements_in(out[i].get_raw("ownedRedefinition"))) {
            const std::optional<Element> x = one_element(r.get_raw("redefinedFeature"));
            if (x && std::find(out.begin(), out.end(), *x) == out.end()) out.push_back(*x);
        }
    return out;
}

static bool is_or_redefines(const Element& x, const Element& f) {
    const std::vector<Element> all = all_redefined(x);
    return std::find(all.begin(), all.end(), f) != all.end();
}

/// featureIn: the feature of `place`, owned or inherited, that is `feature` or redefines it; an owned one first.
static std::optional<Element> feature_in(const Element& feature, const Element& place) {
    std::optional<Element> first;
    for (const Element& x : elements_in(place.get_raw("feature"))) {
        if (!is_or_redefines(x, feature)) continue;
        if (one_element(x.get_raw("owningType")) == place) return x;
        if (!first) first = x;
    }
    return first;
}

/// valueHolder: `feature` when `place` owns it; else the member `place` owns that is or redefines it.
static std::optional<Element> value_holder(const Element& feature, const Element& place) {
    if (one_element(feature.get_raw("owningNamespace")) == place) return feature;
    for (const Element& x : elements_in(place.get_raw("ownedMember")))
        if (x.is_kind("Feature") && is_or_redefines(x, feature)) return x;
    return std::nullopt;
}

/// featureValue: the feature's own value relationship.
static std::optional<Element> feature_value_of(const std::optional<Element>& g) {
    if (!g) return std::nullopt;
    for (const Element& r : elements_in(g->get_raw("ownedRelationship")))
        if (r.is_kind("FeatureValue")) return r;
    return std::nullopt;
}

static std::pair<Element, Element> place_of(const Model& m, const json& ex) {
    const Element a = at(m, ex.at("at").get<std::string>());
    const json args = ex.value("args", json::object());
    if (args.contains("ctx")) return {a, at(m, args["ctx"].get<std::string>())};
    return {a, *one_element(a.get_raw("owningNamespace"))};
}

struct Pre {
    Element at;
    std::optional<Element> holder;
    std::optional<bool> is_default, is_initial;
    std::optional<Element> overridden;
    std::string overridden_metaclass;
};

static bool flag_of(const Element& e, const char* name) {
    const Value v = e.get_raw(name);
    return v.is_bool() && v.as_bool();
}

/// What the postcondition compares with, read before the edit.
static Pre before_change(const Model& m, const json& ex) {
    const auto [a, place] = place_of(m, ex);
    Pre pre{a, std::nullopt, std::nullopt, std::nullopt, std::nullopt, ""};
    const std::string change = ex.at("change").get<std::string>();
    if (change != "createValue" && change != "clearValue") return pre;
    pre.holder = value_holder(a, place);
    const std::optional<Element> fv = feature_value_of(pre.holder);
    if (fv) {
        pre.is_default = flag_of(*fv, "isDefault");
        pre.is_initial = flag_of(*fv, "isInitial");
    }
    if (one_element(a.get_raw("owningNamespace")) != place) {
        pre.overridden = feature_in(a, place);
        if (pre.overridden) pre.overridden_metaclass = pre.overridden->metaclass_name();
    }
    return pre;
}

static double number_in(const json& x) { return x.is_string() ? std::stod(x.get<std::string>()) : x.get<double>(); }

/// The value kinds' denotes (edit.toml [values]).
static bool denotes(const Model& m, const json& v, const Value& ev) {
    const std::string kind = v.begin().key();
    const json& x = v.begin().value();
    const std::optional<Element> e = one_element(ev);
    if (kind == "integer" || kind == "real" || kind == "boolean" || kind == "string") {
        if (!e || !e->is_kind("Expression")) return false;
        const Expression ex = e->as<Expression>();
        if (!ex.find_is_literal()) return false;
        const Literal lit = ex.find_literal();
        if (kind == "integer") return std::holds_alternative<std::int64_t>(lit) && std::get<std::int64_t>(lit) == x.get<std::int64_t>();
        if (kind == "real") {
            const double d = std::holds_alternative<double>(lit) ? std::get<double>(lit)
                             : std::holds_alternative<std::int64_t>(lit) ? static_cast<double>(std::get<std::int64_t>(lit)) : NAN;
            return d == number_in(x);
        }
        if (kind == "boolean") return std::holds_alternative<bool>(lit) && std::get<bool>(lit) == x.get<bool>();
        return std::holds_alternative<std::string>(lit) && std::get<std::string>(lit) == x.get<std::string>();
    }
    if (kind == "null") return e && e->is_kind("NullExpression");
    if (kind == "reference") return e && e->is_kind("FeatureReferenceExpression") && one_element(e->get_raw("referent")) == at(m, x.get<std::string>());
    if (kind == "quantity") {
        if (!e || !e->is_kind("Expression")) return false;
        const Quantity q = e->as<Expression>().find_quantity();
        const Literal n = q.number();
        const double d = std::holds_alternative<double>(n) ? std::get<double>(n) : static_cast<double>(std::get<std::int64_t>(n));
        if (d != number_in(x.at("number"))) return false;
        const Element unit = at(m, x.at("unit").get<std::string>());
        const std::optional<Element>& u = q.unit();
        return u == unit || (u && u->is_kind("FeatureReferenceExpression") && one_element(u->get_raw("referent")) == unit);
    }
    throw std::runtime_error("FAILED: a value of kind " + kind);
}

/// The postcondition of the example's change, read from the model after the commit.
static void postcondition(const Model& m, const json& ex, const Pre& pre) {
    const json args = ex.value("args", json::object());
    const std::string change = ex.at("change").get<std::string>();
    if (change == "setDeclaredName") {
        const Value name = pre.at.get_raw("declaredName");
        if (args.at("value").is_null())
            check(name.is_null(), "declaredName reads back none");
        else
            check(name.is_string() && name.as_string() == args.at("value").get<std::string>(), "declaredName reads back");
        return;
    }
    const auto [a, place] = place_of(m, ex);
    const std::optional<Element> g = value_holder(a, place);
    const std::optional<Element> fv = feature_value_of(g);
    if (change == "clearValue") {
        check(!g || !fv, "the feature still has a value");
        return;
    }
    check(g.has_value(), "no feature of the context holds the value");
    check(fv.has_value(), "the feature has no value");
    check(denotes(m, args.at("value"), fv->get_raw("value")), "the value does not denote " + args.at("value").dump());
    for (const auto& [flag, was] : {std::pair<const char*, std::optional<bool>>{"isDefault", pre.is_default}, {"isInitial", pre.is_initial}}) {
        const bool want = args.contains(flag) && !args[flag].is_null() ? args[flag].get<bool>() : was.value_or(false);
        check(flag_of(*fv, flag) == want, std::string(flag) + " is as the contract says");
    }
    if (!pre.holder) {
        check(one_element(g->get_raw("owningType")) == place, "the new member is owned by the context");
        check(g->metaclass_name() == pre.overridden_metaclass, "the new member is a " + g->metaclass_name());
        bool redefines = false;
        for (const Element& r : elements_in(g->get_raw("ownedRedefinition")))
            redefines = redefines || one_element(r.get_raw("redefinedFeature")) == pre.overridden;
        check(redefines, "the new member redefines the feature");
    }
}

/// The text lines an example or script documents (`after`, `removed`) against the text the backend wrote: a
/// mismatch means the documentation is out of date, not that the change is wrong (the reads decide that).
static void documentation(const std::string& text, const EditReport& report, const json& c) {
    const std::string after = apply(text, report.text_edits);
    if (c.value("same", false)) {
        check(after == text, "the documentation is out of date: the text changed");
        return;
    }
    if (!c.contains("after")) return;
    const std::vector<std::string> added = beyond(after, text), gone_lines = beyond(text, after);
    check(added == sorted_strings(c.at("after")), "the documentation is out of date: lines added " + join(added));
    if (c.contains("removed"))
        check(gone_lines == sorted_strings(c["removed"]), "the documentation is out of date: lines gone " + join(gone_lines));
    else
        check(gone_lines.size() == added.size(), "the documentation is out of date: lines gone " + join(gone_lines));
}

/// edit.toml removedWith: the element, what it owns at any depth (not the relationships the backend implies),
/// and its owning relationship when that owns nothing else.
static std::vector<Element> removed_with(const Element& e) {
    std::vector<Element> out{e};
    auto add = [&](const Element& x) {
        if (std::find(out.begin(), out.end(), x) == out.end()) out.push_back(x);
    };
    for (std::size_t i = 0; i < out.size(); ++i) {
        const Element x = out[i];
        for (const Element& r : elements_in(x.get_raw("ownedRelationship")))
            if (!flag_of(r, "isImplied")) add(r);
        if (x.is_kind("Relationship"))
            for (const Element& c : elements_in(x.get_raw("ownedRelatedElement"))) add(c);
    }
    const std::optional<Element> owning = one_element(e.get_raw("owningRelationship"));
    if (owning && elements_in(owning->get_raw("ownedRelatedElement")).size() == 1) out.insert(out.begin(), *owning);
    return out;
}

/// The abstract syntax's multiplicity over the whole model after a commit: every owning membership owns exactly
/// one element. A removal that takes a member and leaves its membership breaks it.
static void memberships(const Model& m) {
    for (const Element& e : m.all())
        if (e.is_kind("OwningMembership")) {
            const std::size_t n = elements_in(e.get_raw("ownedRelatedElement")).size();
            check(n == 1, "an owning membership owns " + std::to_string(n) + " elements");
        }
}

static Outcome run_example(const json& ex) {
    Opened o = open_model(ex.at("model").get<std::string>());
    Model& model = o.model;
    std::vector<std::tuple<Element, std::string, Value>> held;
    for (const Element& e : model.all()) held.emplace_back(e, e.metaclass_name(), e.get_raw("declaredName"));
    Edit edit = model.edit();
    if (ex.value("refused", false)) {
        expect_error<refused>([&] {
            stage(edit, model, ex);
            edit.commit();
        }, "the contract refuses the change");
        edit.abort();
        return Outcome::passed;
    }
    if (ex.contains("note")) {
        try {
            stage(edit, model, ex);
            edit.commit();
        } catch (const refused& e) {
            throw std::runtime_error(std::string("FAILED: refused, though the contract allows the change: ") + e.what());
        } catch (const not_answered&) {
            edit.abort();
            return Outcome::not_answered;
        }
        throw std::runtime_error("FAILED: the SysML Toolkit makes the change now; remove the example's note");
    }
    const Pre pre = before_change(model, ex);
    stage(edit, model, ex);
    const EditReport dry = edit.check();
    const EditReport report = edit.commit();
    {
        std::vector<std::string> a = dry.removed, b = report.removed;
        std::sort(a.begin(), a.end());
        std::sort(b.begin(), b.end());
        check(a == b, "check reports what commit removes");
    }
    postcondition(model, ex, pre);
    documentation(o.text, report, ex);
    check(rules(report) == sorted_strings(ex.value("findings", json::array())), "findings:" + messages(report));
    const bool renames = ex.at("change") == "setDeclaredName";
    for (const auto& [e, mc, name] : held) {
        std::string now_mc;
        Value now_name;
        try {
            now_mc = e.metaclass_name();
            now_name = e.get_raw("declaredName");
        } catch (const gone&) {
            continue;  // removed by the commit
        }
        check(now_mc == mc, "a handle now denotes a " + now_mc + ", before a " + mc);
        if (!name.is_null() && !renames) check(now_name == name, name.as_string() + " keeps its name");
    }
    return Outcome::passed;
}

/// The handles of an example's `survive` elements, taken before the commit, read the same element after
/// it: its metaclass, and its name (the new one for the renamed element).
static void run_survivors(const json& ex) {
    Opened o = open_model(ex.at("model").get<std::string>());
    Model& model = o.model;
    std::vector<std::tuple<std::string, Element, std::string, std::optional<std::string>>> kept;
    for (const json& q : ex.at("survive")) {
        const Element e = at(model, q.get<std::string>());
        kept.emplace_back(q.get<std::string>(), e, e.metaclass_name(), e.getDeclaredName());
    }
    model.edit([&](Edit& edit) { stage(edit, model, ex); });
    for (const auto& [qn, e, mc, name] : kept) {
        check(e.metaclass_name() == mc, qn + " keeps its metaclass");
        const bool renamed = ex.at("change") == "setDeclaredName" && qn == ex.at("at").get<std::string>();
        const std::optional<std::string> expected = renamed ? std::optional<std::string>(ex["args"]["value"].get<std::string>()) : name;
        check(e.getDeclaredName() == expected, qn + " reads " + e.getDeclaredName().value_or("<none>"));
    }
}

// --- the scripts ---------------------------------------------------------------------------------

static std::optional<Element> step(Edit& edit, const Model& m, const std::map<std::string, Element>& made, const json& s) {
    Properties props;
    if (s.contains("props"))
        for (auto it = s["props"].begin(); it != s["props"].end(); ++it) props.emplace(it.key(), property_value(m, made, it.value()));
    const std::string what = s.at("do").get<std::string>();
    if (what == "createMember")
        return edit.create_member(element_of(m, made, s.at("on")), s.at("metaclass").get<std::string>(),
                                  optional_string(s, "membership"), optional_string(s, "visibility"), props);
    if (what == "newOwnedRelationship")
        return edit.newOwnedRelationship(element_of(m, made, s.at("on")), s.at("metaclass").get<std::string>(), props);
    if (what == "newOwnedRelatedElement")
        return edit.newOwnedRelatedElement(element_of(m, made, s.at("on")), s.at("metaclass").get<std::string>(), props);
    if (what == "set") {
        edit.set(element_of(m, made, s.at("on")), s.at("property").get<std::string>(), property_value(m, made, s.at("value")));
        return std::nullopt;
    }
    if (what == "createValue") {
        edit.create_value(element_of(m, made, s.at("ctx")), element_of(m, made, s.at("feature")), edit_value(m, s.at("value")),
                          optional_bool(s, "isDefault"), optional_bool(s, "isInitial"));
        return std::nullopt;
    }
    if (what == "remove") {
        Cleanup cleanup;
        if (s.contains("cleanup")) {
            const std::string c = s["cleanup"].get<std::string>();
            if (c == "removeReferrer") cleanup = remove_referrer;
            else if (c == "removeReferringMember") cleanup = remove_referring_member;
            else throw std::runtime_error("FAILED: a cleanup " + c);
        }
        edit.remove(element_of(m, made, s.at("on")), cleanup);
        return std::nullopt;
    }
    throw std::runtime_error("FAILED: a step " + what);
}

/// What a read gives against what the script says it gives: a string, a Boolean, an element, or a list
/// of elements.
static bool reads_as(const Model& m, const std::map<std::string, Element>& made, const Value& got, const json& want) {
    if (want.is_array()) {
        if (!got.is_list() || got.as_list().size() != want.size()) return false;
        for (std::size_t i = 0; i < want.size(); ++i)
            if (!reads_as(m, made, got.as_list()[i], want[i])) return false;
        return true;
    }
    if (want.is_object()) return got.is_element() && got.as_element() == element_of(m, made, want);
    if (want.is_string()) return got.is_string() && got.as_string() == want.get<std::string>();
    if (want.is_boolean()) return got.is_bool() && got.as_bool() == want.get<bool>();
    if (want.is_number_integer()) return got.is_int() && got.as_int() == want.get<std::int64_t>();
    if (want.is_null()) return got.is_null();
    return false;
}

/// Which libraries a script's edit may change: its `libraries` (none, user, all), none where it has none.
static Libraries libraries_of(const json& sc) {
    const std::string l = sc.value("libraries", std::string("none"));
    if (l == "none") return Libraries::None;
    if (l == "user") return Libraries::User;
    if (l == "all") return Libraries::All;
    throw std::runtime_error("FAILED: a script's libraries " + l);
}

static Outcome run_script(const json& sc) {
    Opened o = open_model(sc.at("model").get<std::string>());
    Model& model = o.model;
    std::vector<Element> gone;
    std::vector<std::string> gone_ids;
    for (const json& g : sc.value("gone", json::array())) {
        gone.push_back(element_of(model, {}, g));
        gone_ids.push_back(gone.back().element_id());
    }
    // What each removal removes (edit.toml removedWith), read before the edit: gone after the commit too.
    for (const json& s : sc.at("steps"))
        if (s.at("do") == "remove" && !s.contains("refused") && s.at("on").contains("find"))
            for (const Element& x : removed_with(element_of(model, {}, s.at("on"))))
                if (std::find(gone.begin(), gone.end(), x) == gone.end()) {
                    gone.push_back(x);
                    gone_ids.push_back(x.element_id());
                }
    Edit edit = model.edit(libraries_of(sc));
    check(edit.libraries() == libraries_of(sc), "the edit has the script's libraries setting");
    std::map<std::string, Element> made;
    for (const json& s : sc.at("steps")) {
        if (s.contains("refused")) {
            const std::string why = expect_error<refused>([&] { step(edit, model, made, s); }, "the step is refused");
            check(why.find(s["refused"].get<std::string>()) != std::string::npos, "the refusal says why: " + why);
            edit.abort();
            return Outcome::passed;
        }
        std::optional<Element> e;
        try {
            e = step(edit, model, made, s);
        } catch (const refused&) {
            throw;
        } catch (const not_answered& x) {
            // A backend may answer NotAnswered when the change is staged, not only at the commit.
            check(sc.value("notAnswered", false) || sc.contains("note"), std::string("the backend does not make a step: ") + x.what());
            edit.abort();
            return Outcome::not_answered;
        }
        if (s.contains("as")) {
            check(e.has_value(), "the step creates an element");
            made.insert_or_assign(s["as"].get<std::string>(), *e);
        }
    }
    if (sc.contains("refused")) {
        const std::string why = expect_error<refused>([&] { edit.commit(); }, "the commit is refused");
        check(why.find(sc["refused"].get<std::string>()) != std::string::npos, "the refusal says why: " + why);
        check(edit.is_open(), "a refused commit leaves the edit open");
        edit.abort();
        check(model.find(sc.at("model").get<std::string>()).has_value(), "the model is unchanged");
        return Outcome::passed;
    }
    if (sc.value("notAnswered", false) || sc.contains("note")) {
        try {
            edit.commit();
        } catch (const refused& e) {
            throw std::runtime_error(std::string("FAILED: refused, though the contract allows this: ") + e.what());
        } catch (const not_answered&) {
            edit.abort();
            return Outcome::not_answered;
        }
        throw std::runtime_error("FAILED: the SysML Toolkit makes this now; remove the script's note");
    }
    const EditReport dry = edit.check();
    const EditReport report = edit.commit();
    {
        std::vector<std::string> a = dry.removed, b = report.removed;
        std::sort(a.begin(), a.end());
        std::sort(b.begin(), b.end());
        check(a == b, "check reports what commit removes");
        for (const std::string& id : gone_ids)
            check(std::find(b.begin(), b.end(), id) != b.end(), "removed: " + id);
        for (const Element& g : gone) expect_error<sysml::gone>([&] { (void)g.getDeclaredName(); }, "a read of a removed element");
        memberships(model);
    }
    check(rules(report) == sorted_strings(sc.value("findings", json::array())), "findings:" + messages(report));
    for (const auto& [name, e] : made)
        check(std::find(report.created.begin(), report.created.end(), e) != report.created.end(),
              name + " (" + e.metaclass_name() + ") is among the elements the commit created");
    for (const json& r : sc.value("reads", json::array())) {
        if (r.contains("valueOf")) {
            const Element feature = element_of(model, made, r["valueOf"]);
            const Element place = r.contains("in") ? element_of(model, made, r["in"]) : *one_element(feature.get_raw("owningNamespace"));
            const std::optional<Element> fv = feature_value_of(value_holder(feature, place));
            check(fv.has_value(), r.dump() + ": no value");
            check(denotes(model, r.at("is"), fv->get_raw("value")), r.dump() + ": the value does not denote it");
            for (const char* flag : {"isDefault", "isInitial"})
                if (r.contains(flag)) check(flag_of(*fv, flag) == r[flag].get<bool>(), r.dump() + ": " + flag);
            continue;
        }
        const Element of = element_of(model, made, r.at("of"));
        const std::string property = r.at("property").get<std::string>();
        const Value got = of.get_raw(property);
        if (r.contains("metaclass"))
            check(got.is_element() && got.as_element().metaclass_name() == r["metaclass"].get<std::string>(), r.dump());
        else
            check(reads_as(model, made, got, r.at("is")), r.dump());
    }
    documentation(o.text, report, sc);
    return Outcome::passed;
}

// --- what the edit API does in C++ ---------------------------------------------------------------

/// The literal value `feature` has in `place`, read from the model (nullopt: no value).
static std::optional<Literal> value_in(const Element& feature, const Element& place) {
    const std::optional<Element> fv = feature_value_of(value_holder(feature, place));
    if (!fv) return std::nullopt;
    const std::optional<Element> v = one_element(fv->get_raw("value"));
    check(v.has_value() && v->is_kind("Expression"), "a feature value's value is an expression");
    return v->as<Expression>().find_literal();
}

static std::optional<Literal> integer(std::int64_t n) { return Literal{n}; }

/// The members of `place` that are or redefine `feature`.
static std::vector<Element> holders(const Element& feature, const Element& place) {
    std::vector<Element> out;
    for (const Element& x : elements_in(place.get_raw("ownedMember")))
        if (x.is_kind("Feature") && is_or_redefines(x, feature)) out.push_back(x);
    return out;
}

/// The feature is typed by `type`, and by nothing else.
static bool typed_by(const Element& feature, const Element& type) {
    const std::vector<Type> types = feature.as<Feature>().getType();
    return types.size() == 1 && types[0] == type;
}

static std::size_t owned_members(const Element& ns) { return elements_in(ns.get_raw("ownedMember")).size(); }

/// A refused commit leaves the model as it was and the edit open; abort closes it; one edit is open per
/// model at a time; a change on a closed edit throws.
static void an_edit_is_all_or_nothing() {
    Opened o = open_model("Edits");
    Model& model = o.model;
    const Element vehicle = at(model, "Edits::Vehicle"), mass = at(model, "Edits::Vehicle::mass");
    Edit edit = model.edit();
    expect_error<refused>([&] { model.edit(); }, "a second edit on the model");
    edit.create_value(vehicle, mass, 7);
    expect_error<refused>([&] { edit.set(at(model, "Edits::Vehicle::ratio"), "declaredName", "label"); }, "a name another member has");
    edit.commit();
    check(value_in(mass, vehicle) == integer(7), "the edit commits the value");
    check(at(model, "Edits::Vehicle::ratio").getDeclaredName() == std::optional<std::string>("ratio"), "the refused change is not made");
    check(!edit.is_open() && edit.report().has_value(), "a commit closes the edit");
    expect_error<sdk_error>([&] { edit.create_value(vehicle, mass, 8); }, "a change on a closed edit");
    const Element kg = at(model, "SI::kilogram");
    expect_error<refused>([&] { model.edit().create_value(kg.getOwningNamespace().value(), kg, 1); }, "a library element");
}

/// In one edit, the last change of a feature's value, or of an element's name, is the one made.
static void a_later_change_replaces_an_earlier_one() {
    Opened o = open_model("Edits");
    Model& model = o.model;
    const Element mass = at(model, "Edits::Vehicle::mass"), ratio = at(model, "Edits::Vehicle::ratio");
    const PartDefinition vehicle = at(model, "Edits::Vehicle").as<PartDefinition>();
    model.edit([&](Edit& edit) {
        edit.create_value(vehicle, mass, 1);
        edit.create_value(vehicle, mass, 2);
        edit.create_value(vehicle, ratio, 3);
        edit.clear_value(vehicle, ratio);
        edit.set(vehicle, "declaredName", "Car");
        vehicle.setDeclaredName("Truck");
    });
    check(value_in(mass, vehicle) == integer(2), "the last value of mass is the one made");
    check(!value_in(ratio, vehicle).has_value(), "a value cleared after it was given leaves none");
    check(vehicle.getDeclaredName() == std::optional<std::string>("Truck"), "the last name is the one made");
    check(typed_by(at(model, "Edits::car"), vehicle), "car's typing follows the rename");
}

/// Values for several inherited features of one usage, in one edit: one new member each, written
/// together; a later value for the same feature in the same place replaces the earlier one.
static void values_in_one_place_go_in_together() {
    Opened o = open_model("Overrides");
    Model& model = o.model;
    const Element car = at(model, "Overrides::car");
    const Element mass = at(model, "Overrides::Vehicle::mass"), count = at(model, "Overrides::Vehicle::wheelCount");
    model.edit([&](Edit& edit) {
        edit.create_value(car, mass, 1);
        edit.create_value(car, count, 6);
        edit.create_value(car, mass, 1800);
    });
    check(holders(mass, car).size() == 1 && holders(count, car).size() == 1, "one new member each");
    check(value_in(mass, car) == integer(1800), "the later value of mass is the one made");
    check(value_in(count, car) == integer(6), "wheelCount's value in car");
}

/// Each change is also a member of the element it is called on: ctx.create_value(feature, value),
/// feature.create_value_in(ctx, value), ctx.clear_value(feature), feature.clear_value_in(ctx), the
/// setters; into the given edit, or the model's open edit, or no_open_edit.
static void changes_called_on_elements() {
    Opened o = open_model("Overrides");
    Model& model = o.model;
    const Element car = at(model, "Overrides::car"), van = at(model, "Overrides::van");
    const PartDefinition truck_def = at(model, "Overrides::Truck").as<PartDefinition>();
    const Element mass = at(model, "Overrides::Vehicle::mass"), count = at(model, "Overrides::Vehicle::wheelCount");
    const Element label_ = at(model, "Overrides::Vehicle::label");
    expect_error<no_open_edit>([&] { car.create_value(mass, 1800); }, "a change without an open edit");
    model.edit([&](Edit&) {
        car.create_value(mass, 1800);
        count.create_value_in(car, 6);
        mass.clear_value_in(van);
        truck_def.setDeclaredName("Lorry");
    });
    check(value_in(mass, car) == integer(1800) && value_in(count, car) == integer(6), "car's new values");
    check(holders(mass, van).size() == 1 && !value_in(mass, van).has_value(), "van's member stays, without a value");
    check(truck_def.getDeclaredName() == std::optional<std::string>("Lorry"), "the setter renamed the definition");
    check(typed_by(at(model, "Overrides::truck"), truck_def), "truck's typing follows the rename");
    expect_error<no_open_edit>([&] { van.clear_value(mass); }, "a change after the edit");
    Opened other = open_model("Overrides");
    Edit given = model.edit();
    Edit elsewhere = other.model.edit();
    expect_error<std::invalid_argument>([&] { car.create_value(elsewhere, mass, 1); }, "an edit of another model");
    expect_error<std::invalid_argument>([&] { given.create_value(car, at(other.model, "Overrides::Vehicle::mass"), 1); },
                                        "an element of another model");
    car.create_value(given, label_, "racer");
    const EditReport findings = given.commit();
    check(rules(findings) == std::vector<std::string>{"validateFeatureValueOverriding"}, "findings:" + messages(findings));
}

/// The scoped form ends the edit whatever the commit does: a refusal propagates, the model is unchanged,
/// and the next edit opens.
static void a_scoped_edit_whose_commit_is_refused_closes_its_edit() {
    Opened o = open_model("Engines");
    Model& model = o.model;
    const Element torque = at(model, "Engines::Engine::maxTorque"), engine = at(model, "Engines::Car::engine");
    expect_error<not_answered>([&] { model.edit([&](Edit& edit) { edit.create_value(engine, torque, 300); }); },
                               "a commit the SysML Toolkit does not make");
    model.edit([&](Edit& edit) { edit.create_value(at(model, "Engines::Engine"), torque, 250); });
    check(value_in(torque, at(model, "Engines::Engine")) == integer(250), "the next edit opens and commits");
    // A body that throws aborts the edit, and the error propagates.
    expect_error<std::logic_error>([&] {
        model.edit([&](Edit& edit) {
            edit.create_value(at(model, "Engines::Engine"), torque, 1);
            throw std::logic_error("the body stops");
        });
    }, "a body that throws");
    check(at(model, "Engines::Engine::maxTorque").as<Feature>().find_value()->find_literal() == Literal{std::int64_t{250}},
          "the model is unchanged");
}

/// declaredName is set by its setter within an edit; outside one it throws no_open_edit; the properties
/// the contract has no setter for (derived, managed by the backend) have none (see the static_asserts).
/// isAbstract has a setter, which the SysML Toolkit does not make on an existing declaration yet.
static void the_declared_name_is_set_by_its_setter() {
    Opened o = open_model("Edits");
    Model& model = o.model;
    const PartDefinition vehicle = at(model, "Edits::Vehicle").as<PartDefinition>();
    expect_error<no_open_edit>([&] { vehicle.setDeclaredName("Truck"); }, "a setter outside an edit");
    model.edit([&](Edit& edit) {
        vehicle.setDeclaredName("Truck");
        check(vehicle.getDeclaredName() == std::optional<std::string>("Vehicle"), "reads see the model before the edit");
        const std::string why = expect_error<not_answered>([&] { vehicle.setIsAbstract(true); }, "isAbstract of an existing element");
        check(why.find("existing element") != std::string::npos, why);
        expect_error<std::invalid_argument>([&] { edit.set(vehicle, "qualifiedName", "Edits::Truck"); }, "a derived property");
    });
    check(vehicle.getDeclaredName() == std::optional<std::string>("Truck"), "the setter renamed the element");
    check(typed_by(at(model, "Edits::car"), vehicle), "car's typing follows the rename");
}

static void a_value_given_and_cleared_in_one_edit_leaves_nothing() {
    Opened o = open_model("Overrides");
    Model& model = o.model;
    const Element car = at(model, "Overrides::car"), mass = at(model, "Overrides::Vehicle::mass");
    const std::size_t members = owned_members(car);
    const EditReport report = model.edit([&](Edit& edit) {
        edit.create_value(car, mass, 1);
        edit.clear_value(car, mass);
    });
    check(holders(mass, car).empty() && owned_members(car) == members, "no member of car redefines mass; car's members are as before");
    check(report.created.empty() && report.removed.empty(), "nothing created or removed");
}

/// The member added for a value in a usage is among the report's created elements, owned by the usage,
/// redefining the feature, with the value.
static void a_new_member_is_reported_and_reads_back() {
    Opened o = open_model("Overrides");
    Model& model = o.model;
    const Element car = at(model, "Overrides::car");
    const Feature mass = at(model, "Overrides::Vehicle::mass").as<Feature>();
    const EditReport report = model.edit([&](Edit& edit) { edit.create_value(car, mass, 1800); });
    std::vector<AttributeUsage> made;
    for (const Element& e : report.created)
        if (e.metaclass_name() == "AttributeUsage") made.push_back(e.as<AttributeUsage>());
    check(made.size() == 1, "one new attribute");
    const AttributeUsage m = made[0];
    check(m.getOwningType().value() == car, "owned by the usage");
    const std::vector<Redefinition> redefinitions = m.getOwnedRedefinition();
    check(redefinitions.size() == 1 && redefinitions[0].getRedefinedFeature().value() == mass, "it redefines the feature");
    check(m.find_value()->find_literal() == Literal{std::int64_t{1800}}, "with the value");
    check(!mass.find_value().has_value(), "the feature keeps having no value");
}

static void reads_during_an_edit_see_the_model_before_it() {
    Opened o = open_model("Edits");
    Model& model = o.model;
    const Feature count = at(model, "Edits::Vehicle::wheelCount").as<Feature>();
    model.edit([&](Edit& edit) {
        edit.create_value(at(model, "Edits::Vehicle"), count, 6);
        check(count.find_value()->find_literal() == Literal{std::int64_t{4}}, "the value before the edit");
    });
    check(count.find_value()->find_literal() == Literal{std::int64_t{6}}, "the value after the commit");
}

static void payload_models_do_not_edit() {
    Opened o = open_model("Edits");
    const std::string payload = static_cast<const ToolkitBackend&>(o.model.backend()).full_json();
    Model m = Model::from_full_json(payload);
    expect_error<read_only>([&] { m.edit(); }, "an edit on a payload model");
    const PartDefinition vehicle = m.find("Edits::Vehicle").value().as<PartDefinition>();
    expect_error<read_only>([&] { vehicle.setDeclaredName("Truck"); }, "a setter on a payload model");
    expect_error<read_only>([&] { vehicle.create_value(m.find("Edits::Vehicle::mass").value(), 1); }, "a value on a payload model");
}

/// A pending element's class is its metaclass; its reads throw pending; after the commit it is the
/// element created, and reads back.
static void a_definition_created_in_a_package() {
    Opened o = open_model("Creating");
    Model& model = o.model;
    const Package pkg = at(model, "Creating").as<Package>();
    const std::size_t members = owned_members(pkg);
    std::optional<PartDefinition> engine;
    const EditReport report = model.edit([&](Edit&) {
        engine = pkg.create_member<PartDefinition>({}, {}, {{"declaredName", "Engine"}, {"isAbstract", true}});
        check(engine->metaclass_name() == "PartDefinition" && engine->is_a<PartDefinition>(), "a pending element's metaclass");
        expect_error<pending>([&] { (void)engine->getDeclaredName(); }, "a read of a pending element");
    });
    check(engine->metaclass_name() == "PartDefinition" && engine->getOwningNamespace().value() == pkg, "a part definition in the package");
    check(owned_members(pkg) == members + 1, "the package has one member more");
    check(std::find(report.created.begin(), report.created.end(), *engine) != report.created.end(), "among the created elements");
    check(engine->getDeclaredName() == std::optional<std::string>("Engine") && engine->getIsAbstract() == std::optional<bool>(true) &&
              engine->getQualifiedName() == std::optional<std::string>("Creating::Engine"),
          "the new definition reads back");
    check(engine->getOwningMembership().value().metaclass_name() == "OwningMembership", "in an owning membership");
    check(model.find("Creating::Engine") == std::optional<Element>(*engine), "found by its name");
}

static void a_typed_feature_refers_to_a_new_definition() {
    Opened o = open_model("Creating");
    Model& model = o.model;
    const Package pkg = at(model, "Creating").as<Package>();
    const PartDefinition vehicle = at(model, "Creating::Vehicle").as<PartDefinition>();
    const std::size_t in_pkg = owned_members(pkg), in_vehicle = owned_members(vehicle);
    std::optional<PartDefinition> engine;
    std::optional<PartUsage> part;
    std::optional<FeatureTyping> typing;
    const EditReport report = model.edit([&](Edit&) {
        engine = pkg.create_member<PartDefinition>({}, {}, {{"declaredName", "Engine"}});
        part = vehicle.create_member<PartUsage>({}, {}, {{"declaredName", "engine"}});
        typing = part->newOwnedRelationship<FeatureTyping>({{"type", *engine}});
    });
    check(engine->metaclass_name() == "PartDefinition" && engine->getDeclaredName() == std::optional<std::string>("Engine") &&
              engine->getIsAbstract() == std::optional<bool>(false) && engine->getOwningNamespace().value() == pkg,
          "the new definition reads back");
    check(part->metaclass_name() == "PartUsage" && part->getDeclaredName() == std::optional<std::string>("engine") &&
              part->getOwningType().value() == vehicle,
          "the new part reads back");
    check(owned_members(pkg) == in_pkg + 1 && owned_members(vehicle) == in_vehicle + 1, "one member more in each");
    for (const Element& e : {Element(*engine), Element(*part)})
        check(std::find(report.created.begin(), report.created.end(), e) != report.created.end(), "among the created elements");
    check(part->getOwningMembership().value().metaclass_name() == "FeatureMembership", "a feature in a type");
    const std::vector<Type> types = part->getType();
    check(types.size() == 1 && types[0] == *engine, "the part is typed by the new definition");
    check(typing->getType().value() == *engine && typing->getTypedFeature().value() == *part, "the typing reads back");
    check(rules(report) == std::vector<std::string>{"validateNamespaceDistinguishibility"}, "findings:" + messages(report));
}

static void values_of_new_features() {
    Opened o = open_model("Creating");
    Model& model = o.model;
    const PartDefinition vehicle = at(model, "Creating::Vehicle").as<PartDefinition>();
    const std::size_t members = owned_members(vehicle);
    std::optional<AttributeUsage> wheels, doors;
    model.edit([&](Edit&) {
        wheels = vehicle.create_member<AttributeUsage>({}, {}, {{"declaredName", "wheels"}});
        wheels->create_value_in(vehicle, 4);
        doors = vehicle.create_member<AttributeUsage>({}, {}, {{"declaredName", "doors"}});
        const FeatureValue value = doors->newOwnedRelationship<FeatureValue>({{"isDefault", true}});
        value.newOwnedRelatedElement<LiteralInteger>({{"value", 5}});
    });
    check(owned_members(vehicle) == members + 2, "two members more");
    const auto reads_back = [&](const AttributeUsage& a, const std::string& name) {
        check(a.metaclass_name() == "AttributeUsage" && a.getDeclaredName() == std::optional<std::string>(name) &&
                  a.getOwningType().value() == vehicle,
              name + " reads back");
    };
    reads_back(*wheels, "wheels");
    reads_back(*doors, "doors");
    check(value_in(*wheels, vehicle) == integer(4) && value_in(*doors, vehicle) == integer(5), "the values read back");
    const std::optional<Element> wv = feature_value_of(*wheels), dv = feature_value_of(*doors);
    check(wv && !flag_of(*wv, "isDefault") && !flag_of(*wv, "isInitial"), "wheels' value is bound, not a default or initial");
    check(dv && flag_of(*dv, "isDefault") && !flag_of(*dv, "isInitial"), "doors' value is a default");
    check(wheels->find_value()->as<LiteralInteger>().getValue() == std::optional<std::int64_t>(4), "wheels = 4");
    check(doors->find_value()->as<LiteralInteger>().getValue() == std::optional<std::int64_t>(5), "doors = 5");
}

/// A setter of a relationship's end respells the reference; setting the end it redefines (general, for
/// a typing's type) sets the same end.
static void an_end_of_an_existing_relationship_is_respelled() {
    Opened o = open_model("Creating");
    Model& model = o.model;
    const PartUsage engine = at(model, "Creating::car::engine").as<PartUsage>();
    const FeatureTyping typing = engine.getOwnedTyping().at(0);
    const PartDefinition motor = at(model, "Creating::Motor").as<PartDefinition>();
    model.edit([&](Edit&) { typing.setType(motor); });
    check(typing.getType().value() == motor, "the typing's type");
    check(typed_by(engine, motor) && engine.getDeclaredName() == std::optional<std::string>("engine"), "engine is typed by Motor alone");
    const PartDefinition old = at(model, "Creating::OldEngine").as<PartDefinition>();
    model.edit([&](Edit&) { typing.setGeneral(old); });
    check(typing.getType().value() == old, "general sets the type");
}

static void an_abort_leaves_new_elements_gone() {
    Opened o = open_model("Creating");
    Model& model = o.model;
    const Package pkg = at(model, "Creating").as<Package>();
    Edit edit = model.edit();
    const Element nope = pkg.create_member("PartDefinition", {}, {}, {{"declaredName", "Nope"}});
    edit.abort();
    check(!edit.is_open(), "an abort closes the edit");
    expect_error<gone>([&] { (void)nope.getDeclaredName(); }, "a read of an element the abort dropped");
    check(!model.find("Creating::Nope").has_value(), "the model is unchanged");
}

/// The last copy of an edit destroyed while the edit is open aborts it.
static void a_cleanup_of_ones_own() {
    Opened o = open_model("Removing");
    Model& model = o.model;
    const Element engine = at(model, "Removing::Engine"), unused = at(model, "Removing::Unused");
    const Element usage = at(model, "Removing::Vehicle::engine");
    std::vector<std::string> calls;
    model.edit([&](Edit& e) {
        e.remove(engine, [&](Edit& edit, const Element& referrer, const std::string& property, const Element& removed) {
            calls.push_back(referrer.metaclass_name() + " " + property + (removed == engine ? " true" : " false"));
            edit.set(referrer, property, unused);
        });
    });
    check(calls == std::vector<std::string>{"FeatureTyping type true"}, "calls: " + join(calls));
    const Value types = usage.get_raw("type");
    check(types.is_list() && types.as_list().size() == 1 && types.as_list()[0].as_element() == unused, "retyped");
}

static void removal_call_forms_and_check() {
    Opened o = open_model("Removing");
    Model& model = o.model;
    const Element unused = at(model, "Removing::Unused"), mass = at(model, "Removing::Vehicle::mass");
    const std::string unused_id = unused.element_id(), mass_id = mass.element_id();
    Edit edit = model.edit();
    mass.remove(remove_referring_member);
    edit.remove(unused);
    const EditReport dry = edit.check();
    check(unused.getDeclaredName() == std::optional<std::string>("Unused"), "check leaves the model as it was");
    const EditReport report = edit.commit();
    for (const std::string& id : {unused_id, mass_id})
        check(std::find(report.removed.begin(), report.removed.end(), id) != report.removed.end(), "removed: " + id);
    check(dry.removed.size() == report.removed.size(), "check reports what commit removes");
    expect_error<sysml::gone>([&] { (void)unused.getDeclaredName(); }, "a removed element");
    expect_error<sysml::gone>([&] { (void)mass.getDeclaredName(); }, "a removed element");
}

static void a_referenced_removal_is_refused() {
    Opened o = open_model("Removing");
    Model& model = o.model;
    const Element engine = at(model, "Removing::Engine");
    Edit edit = model.edit();
    engine.remove();
    const std::string why = expect_error<refused>([&] { edit.commit(); }, "the commit is refused");
    check(why.find("still referred to") != std::string::npos, "the refusal says why: " + why);
    check(edit.is_open(), "the edit stays open");
    edit.abort();
    check(engine.getDeclaredName() == std::optional<std::string>("Engine"), "the model is unchanged");
}

static void a_new_element_is_not_removed() {
    Opened o = open_model("Removing");
    Model& model = o.model;
    const Package pkg = at(model, "Removing").as<Package>();
    Edit edit = model.edit();
    const Element fresh = pkg.create_member("PartDefinition", {}, {}, {{"declaredName", "Fresh"}});
    const std::string why = expect_error<refused>([&] { fresh.remove(); }, "a removal of a new element is refused");
    check(why.find("discard") != std::string::npos, "the refusal says why: " + why);
    edit.abort();
}

static void a_dropped_edit_aborts() {
    Opened o = open_model("Creating");
    Model& model = o.model;
    const Package pkg = at(model, "Creating").as<Package>();
    std::optional<Element> nope;
    {
        Edit edit = model.edit();
        nope = pkg.create_member("PartDefinition", {}, {}, {{"declaredName", "Nope"}});
    }
    expect_error<no_open_edit>([&] { pkg.create_member("PartDefinition"); }, "no edit open after the last copy went");
    expect_error<gone>([&] { (void)nope->getDeclaredName(); }, "a read of an element the dropped edit created");
    model.edit([&](Edit&) {});  // the next edit opens
}

static void check_reports_and_leaves_elements_pending() {
    Opened o = open_model("Creating");
    Model& model = o.model;
    const Package pkg = at(model, "Creating").as<Package>();
    std::optional<Element> engine;
    std::optional<EditReport> dry;
    const EditReport report = model.edit([&](Edit& edit) {
        engine = pkg.create_member("PartDefinition", {}, {}, {{"declaredName", "Engine"}});
        dry = edit.check();
        check(dry->created.empty() && dry->removed.empty(), "check creates and removes nothing");
        check(!model.find("Creating::Engine").has_value(), "check leaves the model as it was");
        expect_error<pending>([&] { (void)engine->getDeclaredName(); }, "a read after check");
    });
    check(rules(*dry) == rules(report), "check reports the findings the commit reports:" + messages(*dry));
    check(engine->getDeclaredName() == std::optional<std::string>("Engine"), "the element after the commit");
    check(std::find(report.created.begin(), report.created.end(), *engine) != report.created.end(), "the commit creates it");
}

/// A structure the edit leaves incomplete is refused at the commit; the edit stays open, its elements
/// pending.
static void an_incomplete_structure_is_refused_at_the_commit() {
    Opened o = open_model("Creating");
    Model& model = o.model;
    const Package pkg = at(model, "Creating").as<Package>();
    Edit edit = model.edit();
    pkg.newOwnedRelationship("OwningMembership");
    check(expect_error<refused>([&] { edit.commit(); }, "a membership without its member").find("ownedMemberElement") != std::string::npos,
          "the refusal names ownedMemberElement");
    edit.abort();
    edit = model.edit();
    const PartUsage part = at(model, "Creating::Vehicle").as<PartDefinition>().create_member<PartUsage>({}, {}, {{"declaredName", "p"}});
    part.newOwnedRelationship("FeatureTyping");
    check(expect_error<refused>([&] { edit.commit(); }, "a typing without its type").find("FeatureTyping::type [1]") != std::string::npos,
          "the refusal names FeatureTyping::type");
    check(edit.is_open(), "a refused commit leaves the edit open");
    expect_error<pending>([&] { (void)part.getDeclaredName(); }, "its elements pending");
    edit.abort();
}

static void what_the_contract_refuses_when_collected() {
    Opened o = open_model("Creating");
    Model& model = o.model;
    const Package pkg = at(model, "Creating").as<Package>();
    const PartDefinition vehicle = at(model, "Creating::Vehicle").as<PartDefinition>();
    const std::size_t members = owned_members(pkg);
    const EditReport report = model.edit([&](Edit& edit) {
        check(expect_error<std::invalid_argument>([&] { pkg.newOwnedRelationship("PartDefinition"); }, "a definition as a relationship")
                      .find("concrete relationship") != std::string::npos,
              "a relationship metaclass");
        check(expect_error<std::invalid_argument>([&] { edit.set(vehicle, "elementId", "x"); }, "elementId")
                      .find("not set through an edit") != std::string::npos,
              "a property the backend manages");
        // A property of the wrong type takes the new member back, with its membership.
        check(expect_error<std::invalid_argument>([&] { pkg.create_member("PartDefinition", {}, {}, {{"declaredName", "Bad"}, {"isAbstract", "yes"}}); },
                                                  "a property of the wrong type")
                      .find("isAbstract is a Boolean") != std::string::npos,
              "the message says the type");
    });
    // The edit, committed, makes nothing: no member, no membership left behind.
    check(report.created.empty() && report.removed.empty(), "nothing is left behind: the commit creates and removes nothing");
    check(owned_members(pkg) == members && !model.find("Creating::Bad").has_value(), "nothing is left behind: the package is as it was");
    model.edit([&](Edit& edit) {
        const PartUsage part = vehicle.create_member<PartUsage>({}, {}, {{"declaredName", "p"}});
        check(expect_error<refused>([&] { part.newOwnedRelationship<FeatureTyping>({{"type", pkg}}); }, "a package as a type")
                      .find("Type, not a Package") != std::string::npos,
              "the end's type");
        edit.abort();
    });
}

/// A double is written as its shortest round-trip text, a whole number with ".0"; a Decimal as given.
static void reals_are_written_as_their_shortest_text() {
    const std::vector<std::pair<double, std::string>> texts{
        {0.1, "0.1"}, {2.0, "2.0"}, {-2.5, "-2.5"}, {1500.5, "1500.5"}, {0.0001, "0.0001"}, {1.5e-7, "1.5e-07"},
        {1e15, "1000000000000000.0"}, {1e16, "1e+16"}, {123456789.125, "123456789.125"}, {1.0 / 3, "0.3333333333333333"}};
    for (const auto& [x, text] : texts) check(detail::real_text(x) == text, text + " is written " + detail::real_text(x));
    check(Decimal("1.5E3").text() == "1.5E3", "a Decimal keeps its text as given");
    Opened o = open_model("Edits");
    Model& model = o.model;
    const Element vehicle = at(model, "Edits::Vehicle");
    model.edit([&](Edit& edit) {
        edit.create_value(vehicle, at(model, "Edits::Vehicle::ratio"), 0.1);
        edit.create_value(vehicle, at(model, "Edits::Vehicle::mass"), Quantity(2.0, at(model, "SI::kilogram")));
        edit.create_value(vehicle, at(model, "Edits::Vehicle::active"), Decimal("1.5E3"));
    });
    // The values read back: a double as the same number, a quantity's number and unit, a Decimal as its number.
    for (const auto& [name, v] : {std::pair<std::string, json>{"ratio", {{"real", "0.1"}}},
                                  {"mass", {{"quantity", {{"number", "2.0"}, {"unit", "SI::kilogram"}}}}},
                                  {"active", {{"real", "1500"}}}}) {
        const std::optional<Element> fv = feature_value_of(value_holder(at(model, "Edits::Vehicle::" + name), vehicle));
        check(fv && denotes(model, v, fv->get_raw("value")), name + " reads " + v.dump());
    }
    expect_error<std::invalid_argument>([] { (void)Decimal("1,5"); }, "a decimal's text");
}

/// Elements compare and hash by handle on the SysML Toolkit: one held before a rename (which gives the
/// renamed element's members new derived element ids) is the same key after it.
static void elements_keep_their_identity_across_a_commit() {
    Opened o = open_model("Edits");
    Model& model = o.model;
    const Element mass = at(model, "Edits::Vehicle::mass");
    std::unordered_set<Element> held{mass, at(model, "Edits::Vehicle")};
    model.edit([&](Edit& edit) { edit.set(at(model, "Edits::Vehicle"), "declaredName", "Truck"); });
    check(held.count(at(model, "Edits::Truck::mass")) == 1 && held.count(at(model, "Edits::Truck")) == 1, "the same keys after the commit");
    check(mass == at(model, "Edits::Truck::mass"), "the same element");
}

// --- the run -------------------------------------------------------------------------------------

/// A note that the run is skipped; false, a failure, with SYSML_REQUIRE_TOOLKIT=1.
static bool skip(const std::string& what) {
    const char* require = std::getenv("SYSML_REQUIRE_TOOLKIT");
    if (require && std::string(require) == "1") {
        std::cerr << "SYSML_REQUIRE_TOOLKIT=1 but " << what << " is missing\n";
        return false;
    }
    std::cout << "edit checks on the SysML Toolkit skipped: " << what << " is missing\n";
    return true;
}

int main() {
    fs::path root = fs::current_path();
    while (!fs::exists(root / "edit.json") && root.has_parent_path() && root != root.parent_path()) root = root.parent_path();
    std::ifstream in(root / "edit.json", std::ios::binary);
    if (!in) {
        std::cerr << "edit.json not found above " << fs::current_path().string() << "\n";
        return 1;
    }
    std::stringstream text;
    text << in.rdbuf();
    g_table = json::parse(text.str());
    g_library = root.parent_path() / "sysml-toolkit" / "spec-refs" / "SysML-v2-Release" / "sysml.library";
    std::string missing;
    try {
        (void)ToolkitBackend::Library::default_path();
    } catch (const sdk_error& e) {
        missing = std::string("the binding library (") + e.what() + ")";
    }
    if (missing.empty() && !fs::is_directory(g_library)) missing = "the release library at " + g_library.string();
    if (!missing.empty()) return skip(missing) ? 0 : 1;

    int failed = 0;
    auto run = [&](const std::string& what, const std::function<void()>& body) {
        try {
            body();
            return true;
        } catch (const std::exception& e) {
            ++failed;
            std::cout << "FAILED " << what << ": " << e.what() << "\n";
            return false;
        }
    };

    int passed = 0, noted = 0, failed_here = 0;
    for (const json& ex : g_table.at("examples")) {
        Outcome outcome = Outcome::passed;
        if (run("example " + label(ex), [&] { outcome = run_example(ex); })) {
            ++passed;
            noted += outcome == Outcome::not_answered;
        } else {
            ++failed_here;
        }
    }
    std::cout << "edit examples (C++): " << passed << " passed (" << noted << " not answered, as their notes say), " << failed_here
              << " failed\n";

    passed = failed_here = 0;
    for (const json& ex : g_table.at("examples")) {
        if (!ex.contains("survive")) continue;
        if (run("survivors of " + label(ex), [&] { run_survivors(ex); }))
            ++passed;
        else
            ++failed_here;
    }
    std::cout << "edit examples' survivors (C++): " << passed << " passed, " << failed_here << " failed\n";

    passed = noted = failed_here = 0;
    for (const json& sc : g_table.at("scripts")) {
        Outcome outcome = Outcome::passed;
        if (run("script " + sc.at("name").get<std::string>(), [&] { outcome = run_script(sc); })) {
            ++passed;
            noted += outcome == Outcome::not_answered;
        } else {
            ++failed_here;
        }
    }
    std::cout << "edit scripts (C++): " << passed << " passed (" << noted << " not answered, as their notes say), " << failed_here
              << " failed\n";

    const std::vector<std::pair<std::string, std::function<void()>>> behaviours = {
        {"an edit is all or nothing", an_edit_is_all_or_nothing},
        {"a later change replaces an earlier one", a_later_change_replaces_an_earlier_one},
        {"values in one place go in together", values_in_one_place_go_in_together},
        {"changes called on elements", changes_called_on_elements},
        {"a scoped edit whose commit is refused closes its edit", a_scoped_edit_whose_commit_is_refused_closes_its_edit},
        {"the declared name is set by its setter", the_declared_name_is_set_by_its_setter},
        {"a value given and cleared in one edit leaves nothing", a_value_given_and_cleared_in_one_edit_leaves_nothing},
        {"a new member is reported and reads back", a_new_member_is_reported_and_reads_back},
        {"reads during an edit see the model before it", reads_during_an_edit_see_the_model_before_it},
        {"payload models do not edit", payload_models_do_not_edit},
        {"a definition created in a package", a_definition_created_in_a_package},
        {"a typed feature refers to a new definition", a_typed_feature_refers_to_a_new_definition},
        {"values of new features", values_of_new_features},
        {"an end of an existing relationship is respelled", an_end_of_an_existing_relationship_is_respelled},
        {"an abort leaves new elements gone", an_abort_leaves_new_elements_gone},
        {"a dropped edit aborts", a_dropped_edit_aborts},
        {"a cleanup of one's own: called with the edit, the referrer, the property and the removed element", a_cleanup_of_ones_own},
        {"removal: both call forms, check changes nothing, the removed elements are gone", removal_call_forms_and_check},
        {"a removal of an element still referred to is refused at the commit, the edit left open", a_referenced_removal_is_refused},
        {"an element the edit creates is taken back with discard, not removed", a_new_element_is_not_removed},
        {"check reports and leaves elements pending", check_reports_and_leaves_elements_pending},
        {"an incomplete structure is refused at the commit", an_incomplete_structure_is_refused_at_the_commit},
        {"what the contract refuses when collected", what_the_contract_refuses_when_collected},
        {"reals are written as their shortest text", reals_are_written_as_their_shortest_text},
        {"elements keep their identity across a commit", elements_keep_their_identity_across_a_commit},
    };
    passed = failed_here = 0;
    for (const auto& [what, body] : behaviours) {
        if (run(what, body))
            ++passed;
        else
            ++failed_here;
    }
    std::cout << "edit behaviour (C++): " << passed << " passed, " << failed_here << " failed\n";

    if (failed) {
        std::cout << failed << " C++ EDIT CHECK(S) FAILED\n";
        return 1;
    }
    std::cout << "ALL C++ EDIT CHECKS PASSED\n";
    return 0;
}
