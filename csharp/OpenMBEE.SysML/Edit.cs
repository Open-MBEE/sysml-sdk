// Edits: changing a model, the edit contract (edit.toml) in C#. Mirrors python/sysml/edit.py.
//
//     var report = model.Edit(e =>
//     {
//         e.CreateValue(vehicle, mass, new Quantity(1500, kilogram)); // Vehicle's own mass
//         e.CreateValue(car, mass, 1800);                             // car's mass, which car inherits
//         e.Set(vehicle, "declaredName", "Truck");
//     });
//
// Each change is also an extension method of the element it is called on (ElementEdits), and a
// property setter is an assignment; without `edit:`, they go into the model's open edit:
//
//     model.Edit(_ =>
//     {
//         car.CreateValue(mass, 1800);        // or: mass.CreateValueIn(car, 1800)
//         vehicle.declaredName = "Truck";
//     });
//
// Creating elements. The metamodel layer creates what an element owns, as the specification stores
// it: NewOwnedRelationship on any element, NewOwnedRelatedElement on a relationship, each with the
// new element's properties. The convenience layer creates a member and its membership in one call:
//
//     model.Edit(_ =>
//     {
//         var engine = vehicles.CreateMember<PartDefinition>(properties: new Dictionary<string, object?> { ["declaredName"] = "Engine" });
//         var part = vehicle.CreateMember<PartUsage>(properties: new Dictionary<string, object?> { ["declaredName"] = "engine" });
//         part.NewOwnedRelationship<FeatureTyping>(new Dictionary<string, object?> { ["type"] = engine });
//     });
//
// A new element is pending until the edit commits: changes may name it (set its properties, create in
// it, refer to it), and reading it throws PendingException. After the commit it is the element
// created; after an abort, it is gone (GoneException). What each metaclass sets and creates is the
// contract's table (edit-metamodel.json; EditTable.g.cs here).
//
// An edit collects changes; Check() reports what committing them would do, Commit() applies all of
// them or none, Abort() drops them. Reads during an edit see the model as it was before it. One edit is
// open per model at a time; a change called on an element without `edit:` while none is open throws
// NoOpenEditException. After a commit every element held before it is the same element, or throws
// GoneException when the commit removed it.
//
// An edit changes the model's own elements only, unless it is opened with a wider Libraries setting:
// model.Edit(Libraries.User) may also change the elements of a user's library packages,
// model.Edit(Libraries.All) the standard library's too. A change to any other library element is
// refused (RefusedException).
//
// Values are data, never text: an integer (long, int, any integral type, BigInteger), a real (double
// or float, written as its shortest round-trip text; decimal, written exactly as its text), a bool, a
// string, null, a Quantity (a number and a unit element), or an element (a reference to a feature).

#nullable enable

using System.Collections;
using System.Globalization;
using System.Numerics;
using System.Text.Json;
using System.Text.Json.Nodes;

namespace OpenMBEE.SysML;

/// <summary>A backend that edits: the edit protocol of the binding library, which <see cref="Edit"/>
/// drives. Values and property values cross as JSON in the binding library's form, an element as its
/// handle (a JSON number); reports come back the same way. A backend without it does not edit
/// (<see cref="ReadOnlyException"/>).</summary>
internal interface IEditBackend
{
    /// <summary>Open an edit that may change the library elements <paramref name="libraries"/> covers;
    /// refused while one is open.</summary>
    void EditBegin(Libraries libraries);

    /// <summary>Drop the open edit's changes and close it; the elements it was creating are gone.</summary>
    void EditAbort();

    /// <summary>Collect a value for <paramref name="feature"/> in <paramref name="place"/>.</summary>
    void EditCreateValue(string feature, string valueJson, bool? isDefault, bool? isInitial, string? place);

    /// <summary>Collect the removal of <paramref name="feature"/>'s value in <paramref name="place"/>.</summary>
    void EditClearValue(string feature, string? place);

    /// <summary>Collect the setting of a property or an end of <paramref name="element"/>.</summary>
    void EditSet(string element, string property, string valueJson);

    /// <summary>Create an element of <paramref name="metaclass"/> that <paramref name="owner"/> owns
    /// through <paramref name="containment"/> (<c>ownedRelationship</c> or <c>ownedRelatedElement</c>),
    /// with these properties; the new element's handle, pending until the commit.</summary>
    string EditNewOwned(string owner, string containment, string metaclass, string propertiesJson);

    /// <summary>Take back the element the open edit created last, when nothing in the edit names it.</summary>
    void EditDiscard(string element);

    /// <summary>Collect the removal of an element of the model, with what it owns and the membership that
    /// declares it; a reference left to it from an element that stays refuses the commit.</summary>
    void EditRemove(string element);

    /// <summary>The references to an element in the model as it is (the open edit's changes not applied), as
    /// JSON: <c>[{"referrer": handle, "property": name}]</c>.</summary>
    string ReferencesTo(string element);

    /// <summary>The report a commit would give, as JSON; nothing changes and the edit stays open.</summary>
    string EditCheck();

    /// <summary>Commit the open edit, every change or none; the report as JSON.</summary>
    string EditCommit();
}

/// <summary>A change to a file's text, as an editor applies it: <see cref="Start"/> and
/// <see cref="End"/> are UTF-8 byte offsets into the file's text before the commit (equal for an
/// insertion).</summary>
/// <param name="File">The file (source unit) the change is in.</param>
/// <param name="Start">Where the replaced text starts, in UTF-8 bytes.</param>
/// <param name="End">Where the replaced text ends (exclusive), in UTF-8 bytes.</param>
/// <param name="Text">The text that replaces it.</param>
public sealed record TextEdit(string File, int Start, int End, string Text);

/// <summary>A validation rule the changed model breaks that it did not break before, by its
/// specification name where it has one (<c>validateFeatureValueOverriding</c>).</summary>
/// <param name="Rule">The rule.</param>
/// <param name="Element">The element it concerns, when the backend names one.</param>
/// <param name="Message">The backend's message.</param>
public sealed record Finding(string Rule, IElement? Element, string Message);

/// <summary>A reference the commit moved to another element: a redefinition that comes to redefine the feature a
/// created redefinition puts in its place (references stay on their elements; redefinition is the one
/// exception).</summary>
/// <param name="Referrer">The element that carries the reference (a Redefinition).</param>
/// <param name="Property">The property that holds it (<c>redefinedFeature</c>).</param>
/// <param name="OldTarget">The element it referred to before the commit.</param>
/// <param name="NewTarget">The element it refers to after the commit; from <see cref="Edit.Check"/>, null
/// where the commit creates it.</param>
public sealed record MovedReference(IElement Referrer, string Property, IElement OldTarget, IElement? NewTarget);

/// <summary>What a commit did (or, from <see cref="Edit.Check"/>, would do).</summary>
/// <param name="TextEdits">The changes to the model's text, file by file, with offsets into each file's
/// text before the commit.</param>
/// <param name="Created">The elements the commit created (from <see cref="Edit.Check"/>: none; they do
/// not exist yet).</param>
/// <param name="Removed">The elementIds of the elements the commit removed; their handles are
/// gone.</param>
/// <param name="Findings">The validation rules the changed model breaks that it did not break before;
/// the commit went through.</param>
public sealed record EditReport(
    IReadOnlyList<TextEdit> TextEdits,
    IReadOnlyList<IElement> Created,
    IReadOnlyList<string> Removed,
    IReadOnlyList<Finding> Findings)
{
    /// <summary>The references the commit moved to another element.</summary>
    public IReadOnlyList<MovedReference> Moved { get; init; } = Array.Empty<MovedReference>();

    /// <summary>A report of no change.</summary>
    public static EditReport Empty { get; } =
        new(Array.Empty<TextEdit>(), Array.Empty<IElement>(), Array.Empty<string>(), Array.Empty<Finding>());
}

/// <summary>An open edit on a model (<see cref="Model.Edit(Libraries)"/>): it collects changes, then
/// <see cref="Check"/> reports what committing them would do, <see cref="Commit"/> applies all of them
/// or none, and <see cref="Abort"/> drops them. A later change of the same feature's value in the same
/// place, or of the same property of the same element, replaces the earlier one.</summary>
/// <summary>What a removal does with an element that refers to a removed one: called with the edit, the
/// referrer (the relationship that carries the reference: a typing, a specialization, a redefinition, an import,
/// the membership of a feature reference), the property that holds the reference, and the removed element. It
/// makes its changes in the edit: removes the referrer, removes what holds it, or sets the property to another
/// element. A reference it leaves pointing at a removed element refuses the commit.</summary>
public delegate void Cleanup(Edit edit, IElement referrer, string property, IElement removed);

/// <summary>The cleanups that come with the SDK, for <see cref="Edit.Remove"/>.</summary>
public static class Cleanups
{
    /// <summary>Remove the referrer, with this same cleanup: the typing, the specialization, the
    /// redefinition, the import go, and the declaration around them stays.</summary>
    public static void RemoveReferrer(Edit edit, IElement referrer, string property, IElement removed) =>
        edit.Remove(referrer, RemoveReferrer);

    /// <summary>Remove the member declaration that holds the reference (<see cref="ReferringMember"/>), with
    /// this same cleanup: the feature typed by the removed element, the definition that specializes it, the
    /// member whose value refers to it, the import.</summary>
    public static void RemoveReferringMember(Edit edit, IElement referrer, string property, IElement removed) =>
        edit.Remove(ReferringMember(referrer), RemoveReferringMember);

    /// <summary>The member declaration that holds <paramref name="e"/>: from it upward, the nearest that is an
    /// import owned by a namespace, or that is not a relationship, not an expression, and not owned through a
    /// feature value or a parameter membership.</summary>
    public static IElement ReferringMember(IElement e)
    {
        IElement? x = e;
        while (x != null)
        {
            var owner = x is Relationship r ? r.owningRelatedElement : null;
            if ((x is Import || (x is Membership && x is not OwningMembership)) && owner is Namespace && owner is not Expression)
                return x;
            var rel = x.owningRelationship;
            var connectorEnd = rel is EndFeatureMembership && rel.owningRelatedElement is Connector;
            if (x is not Expression && rel is OwningMembership && rel is not FeatureValue && rel is not ParameterMembership && !connectorEnd)
                return x;
            x = owner ?? rel;
        }
        throw new SdkException($"Remove: no member declaration holds element {e.Handle}");
    }
}

public sealed class Edit
{
    private static readonly Lazy<Dictionary<System.Type, string>> Metaclasses =
        new(() => ClassMap.TypeMap.ToDictionary(kv => kv.Value, kv => kv.Key));

    private readonly Model _model;
    private readonly IEditBackend _backend;

    internal Edit(Model model, Libraries libraries = Libraries.None)
    {
        if (model.Backend is not IEditBackend backend)
            throw new ReadOnlyException($"{model.Backend.GetType().Name}: this backend does not edit");
        if (!Enum.IsDefined(libraries))
            throw new ArgumentOutOfRangeException(nameof(libraries), libraries, "not a Libraries literal");
        _model = model;
        _backend = backend;
        Libraries = libraries;
        backend.EditBegin(libraries);
        IsOpen = true;
        model.OpenEdit = this;
    }

    /// <summary>Which libraries the edit may change (<see cref="Model.Edit(Libraries)"/>): none, the
    /// model's own elements only; user, a user's library packages too; all, the standard library
    /// too.</summary>
    public Libraries Libraries { get; }

    /// <summary>Whether the edit is open: not committed, not aborted.</summary>
    public bool IsOpen { get; private set; }

    /// <summary>The report of the commit that closed the edit; null before it.</summary>
    public EditReport? Report { get; private set; }

    /// <summary>The edit a change called on <paramref name="element"/> goes into: <paramref name="edit"/>
    /// if given (an edit of the element's model), else the model's open edit.</summary>
    /// <exception cref="ArgumentException"><paramref name="edit"/> is an edit of another model.</exception>
    /// <exception cref="ReadOnlyException">The element's backend does not edit.</exception>
    /// <exception cref="NoOpenEditException">No edit is given, and none is open on the model.</exception>
    internal static Edit For(IElement element, Edit? edit, string where)
    {
        ArgumentNullException.ThrowIfNull(element);
        if (edit is not null)
        {
            if (!ReferenceEquals(edit._model, element.Model))
                throw new ArgumentException($"{where}: an edit of this element's model, not of another model", nameof(edit));
            return edit;
        }
        if (element.Model.Backend is not IEditBackend)
            throw new ReadOnlyException($"{where}: {element.Model.Backend.GetType().Name}: this backend does not edit");
        return element.Model.OpenEdit
            ?? throw new NoOpenEditException($"{where}: no edit is open on the model; open one (model.Edit(...)) or pass edit:");
    }

    /// <summary>A generated setter: <paramref name="property"/> of <paramref name="element"/> set in the
    /// model's open edit.</summary>
    internal static void SetProperty(IElement element, string property, object? value) =>
        For(element, null, property).Set(element, property, value);

    private void Close()
    {
        IsOpen = false;
        if (ReferenceEquals(_model.OpenEdit, this))
            _model.OpenEdit = null;
    }

    private void RequireOpen()
    {
        if (!IsOpen)
            throw new SdkException("the edit is closed (committed or aborted)");
    }

    private string HandleOf(IElement element, string where)
    {
        ArgumentNullException.ThrowIfNull(element);
        if (!ReferenceEquals(element.Model, _model))
            throw new ArgumentException($"{where}: an element of this model, not {element} of another model");
        return element.Handle;
    }

    // An element as the binding library takes it: its handle, a number.
    private JsonNode HandleNode(IElement element, string where) =>
        JsonValue.Create(ulong.Parse(HandleOf(element, where), CultureInfo.InvariantCulture));

    private static string RealText(string text) =>
        // A real literal: a whole number gets a fraction, so that it is written as a real.
        text.IndexOfAny(new[] { '.', 'e', 'E' }) >= 0 ? text : text + ".0";

    private static JsonObject? NumberNode(object value, string where)
    {
        switch (value)
        {
            case sbyte or byte or short or ushort or int or uint or long or ulong or BigInteger:
                return new JsonObject { ["integer"] = Convert.ToString(value, CultureInfo.InvariantCulture) };
            case double d:
                if (!double.IsFinite(d))
                    throw new ArgumentException($"{where}: {d.ToString(CultureInfo.InvariantCulture)} has no literal");
                return new JsonObject { ["real"] = RealText(d.ToString("R", CultureInfo.InvariantCulture)) };
            case float f:
                if (!float.IsFinite(f))
                    throw new ArgumentException($"{where}: {f.ToString(CultureInfo.InvariantCulture)} has no literal");
                return new JsonObject { ["real"] = RealText(f.ToString("R", CultureInfo.InvariantCulture)) };
            case decimal m:
                return new JsonObject { ["real"] = RealText(m.ToString(CultureInfo.InvariantCulture)) };
            default:
                return null;
        }
    }

    // A value as the binding library takes it.
    private JsonObject ValueNode(object? value, string where) => value switch
    {
        null => new JsonObject { ["null"] = true },
        bool b => new JsonObject { ["boolean"] = b },
        string s => new JsonObject { ["string"] = s },
        Quantity { Unit: null } q => NumberNode(q.Number, where + ": Quantity"),
        Quantity q => new JsonObject
        {
            ["quantity"] = new JsonObject
            {
                ["number"] = NumberNode(q.Number, where + ": Quantity"),
                ["unit"] = HandleNode(q.Unit!, where),
            },
        },
        IElement e => new JsonObject { ["reference"] = HandleNode(e, where) },
        _ => NumberNode(value, where) ?? throw new ArgumentException(
            $"{where}: not a value: {value} ({value.GetType().Name}); a value is a number, a bool, a string, null, a Quantity or an element"),
    };

    // A property's value as the binding library takes it: JSON, an element as {"@id": handle}.
    private JsonNode? DataNode(object? value, string where)
    {
        switch (value)
        {
            case null:
                return null;
            case IElement e:
                return new JsonObject { ["@id"] = HandleNode(e, where) };
            case string s:
                return JsonValue.Create(s);
            case bool b:
                return JsonValue.Create(b);
            case sbyte or byte or short or ushort or int or uint or long or ulong or BigInteger:
                return JsonNode.Parse(Convert.ToString(value, CultureInfo.InvariantCulture)!);
            case double d:
                return double.IsFinite(d) ? JsonValue.Create(d)
                    : throw new ArgumentException($"{where}: {d.ToString(CultureInfo.InvariantCulture)} is not a property value");
            case float f:
                return float.IsFinite(f) ? JsonValue.Create(f)
                    : throw new ArgumentException($"{where}: {f.ToString(CultureInfo.InvariantCulture)} is not a property value");
            case decimal m:
                return JsonValue.Create(m.ToString(CultureInfo.InvariantCulture));
            case IEnumerable items:
                var array = new JsonArray();
                foreach (var item in items)
                    array.Add(DataNode(item, where));
                return array;
            default:
                throw new ArgumentException($"{where}: not a property value: {value} ({value.GetType().Name})");
        }
    }

    private static string Json(JsonNode? node) => node is null ? "null" : node.ToJsonString();

    private static string MetaclassName(System.Type metaclass, string where)
    {
        ArgumentNullException.ThrowIfNull(metaclass);
        return Metaclasses.Value.TryGetValue(metaclass, out var name) ? name
            : throw new ArgumentException($"{where}: a metaclass is a generated interface (typeof(PartUsage)), not {metaclass}");
    }

    /// <summary>Give <paramref name="feature"/> its value in <paramref name="ctx"/>, replacing the one
    /// there; only the value clause changes. <paramref name="ctx"/> the feature's owner: the feature's own
    /// value. <paramref name="ctx"/> a definition or usage that has the feature (owned or inherited):
    /// <paramref name="ctx"/>'s member that redefines the feature takes the value, or a new one is added
    /// (<c>attribute :&gt;&gt; mass = 1800;</c>).</summary>
    /// <param name="ctx">The context: the feature's owner, or a definition or usage that has the feature.</param>
    /// <param name="feature">The feature.</param>
    /// <param name="value">The value: a number, a bool, a string, null, a <see cref="Quantity"/>, or an
    /// element (a reference to a feature).</param>
    /// <param name="isDefault">Whether the value is a default (<c>default =</c>); omitted, as the value
    /// replaced, or false for a new value.</param>
    /// <param name="isInitial">Whether the value is initial (<c>:=</c>); omitted, as the value replaced,
    /// or false for a new value.</param>
    /// <exception cref="RefusedException">The contract refuses the change (a library element, or a context
    /// without the feature).</exception>
    /// <exception cref="NotAnsweredException">The backend cannot make the change.</exception>
    /// <exception cref="ArgumentException">Not a value, or an element of another model.</exception>
    public void CreateValue(Namespace ctx, Feature feature, object? value, bool? isDefault = null, bool? isInitial = null)
    {
        RequireOpen();
        var c = HandleOf(ctx, "CreateValue");
        var h = HandleOf(feature, "CreateValue");
        _backend.EditCreateValue(h, Json(ValueNode(value, "CreateValue")), isDefault, isInitial, c);
    }

    /// <summary>Remove <paramref name="feature"/>'s value in <paramref name="ctx"/> (its own value when
    /// <paramref name="ctx"/> is its owner); nothing, where it has none. A member of
    /// <paramref name="ctx"/> that held it stays, as a redefinition without a value.</summary>
    /// <param name="ctx">The context: the feature's owner, or a definition or usage that has the feature.</param>
    /// <param name="feature">The feature.</param>
    /// <exception cref="RefusedException">The contract refuses the change.</exception>
    /// <exception cref="NotAnsweredException">The backend cannot make the change.</exception>
    public void ClearValue(Namespace ctx, Feature feature)
    {
        RequireOpen();
        var c = HandleOf(ctx, "ClearValue");
        _backend.EditClearValue(HandleOf(feature, "ClearValue"), c);
    }

    /// <summary>Set a property of <paramref name="element"/>: what assigning it within an edit does
    /// (<c>element.declaredName = "Truck"</c>, <c>typing.type = engine</c>). A property the element stores
    /// takes a string, a bool, a number or an enumeration literal's name (<c>"private"</c>), null where
    /// its multiplicity allows, and <c>aliasIds</c> a list of strings; a relationship end takes an element,
    /// which may be one the edit creates. An end is also set by the name of an end it redefines (a
    /// FeatureTyping's <c>general</c> is its <c>type</c>). Renaming an element of the model makes the
    /// references to it follow.</summary>
    /// <param name="element">The element.</param>
    /// <param name="property">The property, by its specification name.</param>
    /// <param name="value">The value.</param>
    /// <exception cref="ArgumentException">The element's metaclass does not set the property through an
    /// edit (it is derived, managed by the backend, a source end, or a containment), or the value is not
    /// of its type.</exception>
    /// <exception cref="RefusedException">The contract refuses the change (a library element, a name
    /// another member has, an end of the wrong metaclass).</exception>
    /// <exception cref="NotAnsweredException">The backend cannot make the change.</exception>
    public void Set(IElement element, string property, object? value)
    {
        RequireOpen();
        ArgumentNullException.ThrowIfNull(element);
        ArgumentNullException.ThrowIfNull(property);
        var mc = element.MetaclassName;
        if (!EditTable.Sets.TryGetValue(mc, out var sets) || !sets.Contains(property))
            throw new ArgumentException($"{mc}.{property} is not set through an edit (edit-metamodel.json)", nameof(property));
        _backend.EditSet(HandleOf(element, "Set"), property, Json(DataNode(value, $"Set {property}")));
    }

    private IElement New(IElement owner, string containment, string metaclass, IReadOnlyDictionary<string, object?>? properties, string where)
    {
        RequireOpen();
        var h = HandleOf(owner, where);
        var props = new JsonObject();
        if (properties is not null)
            foreach (var (name, value) in properties)
                props[name] = DataNode(value, $"{where} {name}");
        return _model.Element(_backend.EditNewOwned(h, containment, metaclass, props.ToJsonString()));
    }

    /// <summary>Create a relationship <paramref name="owner"/> owns (its new last ownedRelationship): a
    /// membership, a typing, a specialization, an import, with these properties and ends. Pending until
    /// the commit; a structure the edit leaves incomplete (a membership without its member) is refused at
    /// the commit.</summary>
    /// <param name="owner">The owner.</param>
    /// <param name="metaclass">A concrete relationship metaclass, as its interface
    /// (<c>typeof(FeatureTyping)</c>).</param>
    /// <param name="properties">The new relationship's properties and ends, by their specification names,
    /// with values as <see cref="Set"/> takes them.</param>
    /// <returns>The new relationship, pending until the commit.</returns>
    /// <exception cref="ArgumentException">Not a concrete relationship metaclass, or a property the
    /// metaclass does not set or a value not of its type.</exception>
    /// <exception cref="RefusedException">The contract refuses the change.</exception>
    public Relationship NewOwnedRelationship(IElement owner, System.Type metaclass, IReadOnlyDictionary<string, object?>? properties = null)
    {
        var mc = MetaclassName(metaclass, "NewOwnedRelationship");
        if (!EditTable.NewOwnedRelationship.Contains(mc))
            throw new ArgumentException($"NewOwnedRelationship: {mc} is not a concrete relationship metaclass", nameof(metaclass));
        return (Relationship)New(owner, "ownedRelationship", mc, properties, "NewOwnedRelationship");
    }

    /// <summary>Create a relationship <paramref name="owner"/> owns, of the metaclass
    /// <typeparamref name="T"/>: <see cref="NewOwnedRelationship(IElement, System.Type, IReadOnlyDictionary{string, object?}?)"/>.</summary>
    /// <typeparam name="T">A concrete relationship metaclass (<c>FeatureTyping</c>).</typeparam>
    /// <param name="owner">The owner.</param>
    /// <param name="properties">The new relationship's properties and ends.</param>
    /// <returns>The new relationship, pending until the commit.</returns>
    public T NewOwnedRelationship<T>(IElement owner, IReadOnlyDictionary<string, object?>? properties = null) where T : class, Relationship =>
        (T)NewOwnedRelationship(owner, typeof(T), properties);

    /// <summary>Create an element the relationship <paramref name="owner"/> owns (its new last
    /// ownedRelatedElement): the member of a membership, the value of a feature value. Pending until the
    /// commit.</summary>
    /// <param name="owner">The relationship.</param>
    /// <param name="metaclass">A concrete metaclass, as its interface (<c>typeof(LiteralInteger)</c>).</param>
    /// <param name="properties">The new element's properties and ends, by their specification names, with
    /// values as <see cref="Set"/> takes them.</param>
    /// <returns>The new element, pending until the commit.</returns>
    /// <exception cref="ArgumentException">Not a concrete metaclass, or a property the metaclass does not
    /// set or a value not of its type.</exception>
    /// <exception cref="RefusedException">The contract refuses the change.</exception>
    public IElement NewOwnedRelatedElement(Relationship owner, System.Type metaclass, IReadOnlyDictionary<string, object?>? properties = null)
    {
        var mc = MetaclassName(metaclass, "NewOwnedRelatedElement");
        if (!EditTable.NewOwnedRelatedElement.Contains(mc))
            throw new ArgumentException($"NewOwnedRelatedElement: {mc} is not a concrete metaclass", nameof(metaclass));
        return New(owner, "ownedRelatedElement", mc, properties, "NewOwnedRelatedElement");
    }

    /// <summary>Create an element the relationship <paramref name="owner"/> owns, of the metaclass
    /// <typeparamref name="T"/>: <see cref="NewOwnedRelatedElement(Relationship, System.Type, IReadOnlyDictionary{string, object?}?)"/>.</summary>
    /// <typeparam name="T">A concrete metaclass (<c>LiteralInteger</c>).</typeparam>
    /// <param name="owner">The relationship.</param>
    /// <param name="properties">The new element's properties and ends.</param>
    /// <returns>The new element, pending until the commit.</returns>
    public T NewOwnedRelatedElement<T>(Relationship owner, IReadOnlyDictionary<string, object?>? properties = null) where T : class, IElement =>
        (T)NewOwnedRelatedElement(owner, typeof(T), properties);

    /// <summary>Create a member of the namespace <paramref name="ns"/>, with these properties: a
    /// membership <paramref name="ns"/> owns and the member in it (<see cref="NewOwnedRelationship(IElement, System.Type, IReadOnlyDictionary{string, object?}?)"/>,
    /// then <see cref="NewOwnedRelatedElement(Relationship, System.Type, IReadOnlyDictionary{string, object?}?)"/>).
    /// When the member is refused, the membership is taken back.</summary>
    /// <param name="ns">The namespace.</param>
    /// <param name="metaclass">The member's concrete metaclass, as its interface
    /// (<c>typeof(PartUsage)</c>).</param>
    /// <param name="membership">The membership's concrete metaclass; omitted, the one the textual notation
    /// gives: a FeatureMembership for a feature in a type, else an OwningMembership.</param>
    /// <param name="visibility">The membership's visibility (<c>"private"</c>, <c>"protected"</c>,
    /// <c>"public"</c>); omitted, the notation's default.</param>
    /// <param name="properties">The member's properties and ends, by their specification names, with
    /// values as <see cref="Set"/> takes them.</param>
    /// <returns>The member, pending until the commit.</returns>
    /// <exception cref="ArgumentException">Not a concrete metaclass, or a property the metaclass does not
    /// set or a value not of its type.</exception>
    /// <exception cref="RefusedException">The contract refuses the change.</exception>
    public IElement CreateMember(Namespace ns, System.Type metaclass, System.Type? membership = null, string? visibility = null,
                                 IReadOnlyDictionary<string, object?>? properties = null)
    {
        ArgumentNullException.ThrowIfNull(metaclass);
        MetaclassName(metaclass, "CreateMember");
        membership ??= typeof(Feature).IsAssignableFrom(metaclass) && ns is Type ? typeof(FeatureMembership) : typeof(OwningMembership);
        var props = visibility is null ? null : new Dictionary<string, object?> { ["visibility"] = visibility };
        var m = NewOwnedRelationship(ns, membership, props);
        try
        {
            return NewOwnedRelatedElement(m, metaclass, properties);
        }
        catch
        {
            _backend.EditDiscard(m.Handle);
            throw;
        }
    }

    /// <summary>Create a member of the namespace <paramref name="ns"/>, of the metaclass
    /// <typeparamref name="T"/>: <see cref="CreateMember(Namespace, System.Type, System.Type?, string?, IReadOnlyDictionary{string, object?}?)"/>.</summary>
    /// <typeparam name="T">The member's concrete metaclass (<c>PartUsage</c>).</typeparam>
    /// <param name="ns">The namespace.</param>
    /// <param name="membership">The membership's concrete metaclass; omitted, the one the textual notation
    /// gives.</param>
    /// <param name="visibility">The membership's visibility; omitted, the notation's default.</param>
    /// <param name="properties">The member's properties and ends.</param>
    /// <returns>The member, pending until the commit.</returns>
    public T CreateMember<T>(Namespace ns, System.Type? membership = null, string? visibility = null,
                             IReadOnlyDictionary<string, object?>? properties = null) where T : class, IElement =>
        (T)CreateMember(ns, typeof(T), membership, visibility, properties);

    // The handles of the elements the edit removes (with what they own): a cleanup is not called for a
    // reference from one of them, and a removal inside one is not staged again.
    private readonly HashSet<string> _removing = new();

    /// <summary>Remove <paramref name="element"/>, with everything it owns and the membership that declares
    /// it. For each element that refers to a removed one and stays, <paramref name="cleanup"/> is called first
    /// (for the references to what the element owns, deepest first, then for those to the element); it changes
    /// the edit as it wants (<see cref="Cleanups.RemoveReferrer"/>, <see cref="Cleanups.RemoveReferringMember"/>,
    /// or code of its own). Without a cleanup, a reference left to a removed element refuses the commit. A
    /// removal inside an element the edit already removes changes nothing.</summary>
    /// <param name="element">The element to remove.</param>
    /// <param name="cleanup">What to do with each element that refers to a removed one; omitted, none.</param>
    /// <exception cref="RefusedException">A library element, or one the edit creates (take it back with
    /// discard); at the commit, a reference left to a removed element.</exception>
    public void Remove(IElement element, Cleanup? cleanup = null)
    {
        RequireOpen();
        var h = HandleOf(element, "Remove");
        if (_removing.Contains(h)) return;
        List<IElement> gone;
        try
        {
            gone = RemovedWith(element);
        }
        catch (PendingException)
        {
            _backend.EditRemove(h);  // an element the edit creates: refused (take it back with discard)
            throw;
        }
        foreach (var g in gone) _removing.Add(g.Handle);
        if (cleanup != null)
            for (var i = gone.Count - 1; i >= 0; i--)
            {
                var x = gone[i];
                using var doc = JsonDocument.Parse(_backend.ReferencesTo(x.Handle));
                foreach (var r in doc.RootElement.EnumerateArray())
                {
                    var rv = r.GetProperty("referrer");
                    var rh = rv.ValueKind == JsonValueKind.Number ? rv.GetUInt64().ToString(CultureInfo.InvariantCulture) : rv.GetString()!;
                    if (_removing.Contains(rh)) continue;
                    cleanup(this, _model.Element(rh), r.GetProperty("property").GetString()!, x);
                }
            }
        _backend.EditRemove(h);
    }

    // What removing the element removes, parents before children: the element, what it owns (not the
    // relationships the backend implies), and its owning relationship when that owns only it.
    private static List<IElement> RemovedWith(IElement element)
    {
        var output = new List<IElement> { element };
        var seen = new HashSet<string> { element.Handle };
        for (var i = 0; i < output.Count; i++)
        {
            var x = output[i];
            foreach (var r in x.ownedRelationship)
                if (r.isImplied != true && seen.Add(r.Handle)) output.Add(r);
            if (x is Relationship rel)
                foreach (var c in rel.ownedRelatedElement)
                    if (seen.Add(c.Handle)) output.Add(c);
        }
        var owning = element.owningRelationship;
        if (owning != null && owning.ownedRelatedElement.Count == 1) output.Insert(0, owning);
        return output;
    }

    private EditReport ToReport(string raw)
    {
        using var doc = JsonDocument.Parse(raw);
        var r = doc.RootElement;
        IElement Element(JsonElement h) =>
            _model.Element(h.ValueKind == JsonValueKind.Number ? h.GetUInt64().ToString(CultureInfo.InvariantCulture) : h.GetString()!);
        return new EditReport(
            r.GetProperty("textEdits").EnumerateArray()
                .Select(t => new TextEdit(t.GetProperty("file").GetString()!, t.GetProperty("start").GetInt32(),
                                          t.GetProperty("end").GetInt32(), t.GetProperty("text").GetString()!))
                .ToList(),
            r.GetProperty("created").EnumerateArray().Select(Element).ToList(),
            r.GetProperty("removed").EnumerateArray().Select(x => x.GetString()!).ToList(),
            r.GetProperty("findings").EnumerateArray()
                .Select(f => new Finding(f.GetProperty("rule").GetString()!,
                                         f.TryGetProperty("element", out var e) && e.ValueKind != JsonValueKind.Null ? Element(e) : null,
                                         f.GetProperty("message").GetString()!))
                .ToList())
        {
            Moved = r.TryGetProperty("moved", out var moved)
                ? moved.EnumerateArray()
                    .Select(x => new MovedReference(Element(x.GetProperty("referrer")), x.GetProperty("property").GetString()!,
                                                    Element(x.GetProperty("oldTarget")),
                                                    x.TryGetProperty("newTarget", out var n) && n.ValueKind != JsonValueKind.Null ? Element(n) : null))
                    .ToList()
                : Array.Empty<MovedReference>(),
        };
    }

    /// <summary>What committing would do, without changing the model: the same report, or the same
    /// refusal, as <see cref="Commit"/>, its <see cref="EditReport.Created"/> empty. The edit stays
    /// open, its new elements pending.</summary>
    /// <returns>The report.</returns>
    /// <exception cref="RefusedException">The contract refuses the commit.</exception>
    /// <exception cref="NotAnsweredException">The backend cannot make the changes.</exception>
    public EditReport Check()
    {
        RequireOpen();
        return ToReport(_backend.EditCheck());
    }

    /// <summary>Apply every collected change, or none: on a refusal the model is unchanged and the edit
    /// stays open for another try (or <see cref="Abort"/>). After a commit, elements held before it are
    /// the same elements (or gone), the elements it created are readable, and every read answers from the
    /// changed model.</summary>
    /// <returns>What the commit did; also <see cref="Report"/>.</returns>
    /// <exception cref="RefusedException">The contract refuses the commit (the message says why).</exception>
    /// <exception cref="NotAnsweredException">The backend cannot make the changes, though the contract
    /// allows them.</exception>
    public EditReport Commit()
    {
        RequireOpen();
        var report = ToReport(_backend.EditCommit());
        Report = report;
        Close();
        return report;
    }

    /// <summary>Drop the collected changes and close the edit; the model is unchanged, and the elements
    /// the edit was creating are gone. Nothing, on an edit already closed.</summary>
    public void Abort()
    {
        if (!IsOpen)
            return;
        _backend.EditAbort();
        Close();
    }
}

/// <summary>The edit contract's changes called on the elements, as extension methods: each goes into
/// <c>edit</c> when given (an edit of the element's model), else into the model's open edit
/// (<see cref="Model.Edit(Libraries)"/>); with neither, it throws <see cref="NoOpenEditException"/>, and on a model
/// whose backend does not edit, <see cref="ReadOnlyException"/>.</summary>
public static class ElementEdits
{
    /// <summary>In this namespace (the context), give <paramref name="feature"/> the value:
    /// <see cref="Edit.CreateValue"/>.</summary>
    /// <param name="ctx">The context.</param>
    /// <param name="feature">The feature.</param>
    /// <param name="value">The value.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    /// <param name="isDefault">Whether the value is a default; omitted, as the value replaced.</param>
    /// <param name="isInitial">Whether the value is initial; omitted, as the value replaced.</param>
    public static void CreateValue(this Namespace ctx, Feature feature, object? value, Edit? edit = null,
                                   bool? isDefault = null, bool? isInitial = null) =>
        Edit.For(ctx, edit, "CreateValue").CreateValue(ctx, feature, value, isDefault, isInitial);

    /// <summary>Give this feature the value in <paramref name="ctx"/>: <c>ctx.CreateValue(feature, value)</c>.</summary>
    /// <param name="feature">The feature.</param>
    /// <param name="ctx">The context.</param>
    /// <param name="value">The value.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    /// <param name="isDefault">Whether the value is a default; omitted, as the value replaced.</param>
    /// <param name="isInitial">Whether the value is initial; omitted, as the value replaced.</param>
    public static void CreateValueIn(this Feature feature, Namespace ctx, object? value, Edit? edit = null,
                                     bool? isDefault = null, bool? isInitial = null) =>
        ctx.CreateValue(feature, value, edit, isDefault, isInitial);

    /// <summary>In this namespace (the context), remove <paramref name="feature"/>'s value:
    /// <see cref="Edit.ClearValue"/>.</summary>
    /// <param name="ctx">The context.</param>
    /// <param name="feature">The feature.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    public static void ClearValue(this Namespace ctx, Feature feature, Edit? edit = null) =>
        Edit.For(ctx, edit, "ClearValue").ClearValue(ctx, feature);

    /// <summary>Remove this feature's value in <paramref name="ctx"/>: <c>ctx.ClearValue(feature)</c>.</summary>
    /// <param name="feature">The feature.</param>
    /// <param name="ctx">The context.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    public static void ClearValueIn(this Feature feature, Namespace ctx, Edit? edit = null) =>
        ctx.ClearValue(feature, edit);

    /// <summary>Remove this element, with everything it owns: <see cref="Edit.Remove"/>.</summary>
    /// <param name="element">The element.</param>
    /// <param name="cleanup">What to do with each element that refers to a removed one
    /// (<see cref="Cleanups.RemoveReferrer"/>, <see cref="Cleanups.RemoveReferringMember"/>, or code of your
    /// own); omitted, none: a removal of an element that is referred to is refused at the commit.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    public static void Remove(this IElement element, Cleanup? cleanup = null, Edit? edit = null) =>
        Edit.For(element, edit, "Remove").Remove(element, cleanup);

    /// <summary>Create a relationship this element owns (its new last ownedRelationship), with these
    /// properties: <see cref="Edit.NewOwnedRelationship(IElement, System.Type, IReadOnlyDictionary{string, object?}?)"/>.</summary>
    /// <param name="owner">The owner.</param>
    /// <param name="metaclass">A concrete relationship metaclass (<c>typeof(FeatureTyping)</c>).</param>
    /// <param name="properties">The new relationship's properties and ends.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    /// <returns>The new relationship, pending until the commit.</returns>
    public static Relationship NewOwnedRelationship(this IElement owner, System.Type metaclass,
                                                    IReadOnlyDictionary<string, object?>? properties = null, Edit? edit = null) =>
        Edit.For(owner, edit, "NewOwnedRelationship").NewOwnedRelationship(owner, metaclass, properties);

    /// <summary>Create a relationship this element owns, of the metaclass <typeparamref name="T"/>.</summary>
    /// <typeparam name="T">A concrete relationship metaclass (<c>FeatureTyping</c>).</typeparam>
    /// <param name="owner">The owner.</param>
    /// <param name="properties">The new relationship's properties and ends.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    /// <returns>The new relationship, pending until the commit.</returns>
    public static T NewOwnedRelationship<T>(this IElement owner, IReadOnlyDictionary<string, object?>? properties = null,
                                            Edit? edit = null) where T : class, Relationship =>
        Edit.For(owner, edit, "NewOwnedRelationship").NewOwnedRelationship<T>(owner, properties);

    /// <summary>Create an element this relationship owns (its new last ownedRelatedElement), with these
    /// properties: <see cref="Edit.NewOwnedRelatedElement(Relationship, System.Type, IReadOnlyDictionary{string, object?}?)"/>.</summary>
    /// <param name="owner">The relationship.</param>
    /// <param name="metaclass">A concrete metaclass (<c>typeof(LiteralInteger)</c>).</param>
    /// <param name="properties">The new element's properties and ends.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    /// <returns>The new element, pending until the commit.</returns>
    public static IElement NewOwnedRelatedElement(this Relationship owner, System.Type metaclass,
                                                  IReadOnlyDictionary<string, object?>? properties = null, Edit? edit = null) =>
        Edit.For(owner, edit, "NewOwnedRelatedElement").NewOwnedRelatedElement(owner, metaclass, properties);

    /// <summary>Create an element this relationship owns, of the metaclass <typeparamref name="T"/>.</summary>
    /// <typeparam name="T">A concrete metaclass (<c>LiteralInteger</c>).</typeparam>
    /// <param name="owner">The relationship.</param>
    /// <param name="properties">The new element's properties and ends.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    /// <returns>The new element, pending until the commit.</returns>
    public static T NewOwnedRelatedElement<T>(this Relationship owner, IReadOnlyDictionary<string, object?>? properties = null,
                                              Edit? edit = null) where T : class, IElement =>
        Edit.For(owner, edit, "NewOwnedRelatedElement").NewOwnedRelatedElement<T>(owner, properties);

    /// <summary>Create a member of this namespace, with these properties:
    /// <see cref="Edit.CreateMember(Namespace, System.Type, System.Type?, string?, IReadOnlyDictionary{string, object?}?)"/>.</summary>
    /// <param name="ns">The namespace.</param>
    /// <param name="metaclass">The member's concrete metaclass (<c>typeof(PartUsage)</c>).</param>
    /// <param name="membership">The membership's concrete metaclass; omitted, the one the textual notation
    /// gives.</param>
    /// <param name="visibility">The membership's visibility; omitted, the notation's default.</param>
    /// <param name="properties">The member's properties and ends.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    /// <returns>The member, pending until the commit.</returns>
    public static IElement CreateMember(this Namespace ns, System.Type metaclass, System.Type? membership = null,
                                        string? visibility = null, IReadOnlyDictionary<string, object?>? properties = null,
                                        Edit? edit = null) =>
        Edit.For(ns, edit, "CreateMember").CreateMember(ns, metaclass, membership, visibility, properties);

    /// <summary>Create a member of this namespace, of the metaclass <typeparamref name="T"/>.</summary>
    /// <typeparam name="T">The member's concrete metaclass (<c>PartUsage</c>).</typeparam>
    /// <param name="ns">The namespace.</param>
    /// <param name="membership">The membership's concrete metaclass; omitted, the one the textual notation
    /// gives.</param>
    /// <param name="visibility">The membership's visibility; omitted, the notation's default.</param>
    /// <param name="properties">The member's properties and ends.</param>
    /// <param name="edit">The edit; omitted, the model's open edit.</param>
    /// <returns>The member, pending until the commit.</returns>
    public static T CreateMember<T>(this Namespace ns, System.Type? membership = null, string? visibility = null,
                                    IReadOnlyDictionary<string, object?>? properties = null, Edit? edit = null)
        where T : class, IElement =>
        Edit.For(ns, edit, "CreateMember").CreateMember<T>(ns, membership, visibility, properties);
}
