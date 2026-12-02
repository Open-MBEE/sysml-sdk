// The edit contract (edit.json) through C#, on the SysML Toolkit, as python/tests/test_edit_examples.py,
// test_edit_scripts.py and test_edit_create.py check it in Python:
//
//   - every example: one change on its model, committed; the report's text edits, applied to the model's
//     text as an editor applies them, add the lines the example expects and remove the ones it lists (by
//     default one for each line added); check reports what commit does; the findings are the example's;
//     no element held before the commit comes to denote another one. An example the contract refuses is
//     refused; one with a `note` is one the SysML Toolkit does not make yet (NotAnsweredException). The
//     handles of an example's `survive` elements read the same elements after the commit.
//   - every script: several changes in one edit, among them creating elements, and the reads after it.
//   - the edit API's own behaviors: the protocol (one edit per model, all or none, the scoped form), the
//     elements an edit creates (their classes, their reads pending until the commit, gone after an abort),
//     the setters, the changes called on elements, values, and payload models that do not edit.
//
// Skips itself when the binding library or the release library is not at hand; SYSML_REQUIRE_TOOLKIT=1
// makes that a failure.
using System.Collections;
using System.Globalization;
using System.Reflection;
using System.Text;
using System.Text.Json;
using OpenMBEE.SysML;
using SpecType = OpenMBEE.SysML.Type; // the metaclass Type shadows System.Type

namespace OpenMBEE.SysML.Checks;

public static class EditChecks
{
    private static ToolkitBackend.Library? _lib;
    private static string _libraryDir = "";
    private static JsonElement _models;

    public static void RunIfAvailable(string root)
    {
        if (ToolkitAtHand(root) is not { } toolkit) return;
        using var doc = JsonDocument.Parse(File.ReadAllText(Path.Combine(root, "edit.json")));
        var table = doc.RootElement;
        _lib = new ToolkitBackend.Library(toolkit.Library);
        _libraryDir = toolkit.LibraryDir;
        _models = table.GetProperty("models");
        var failures = new List<string>();

        var counts = Counts("made", "refused", "not answered", "failed");
        foreach (var ex in table.GetProperty("examples").EnumerateArray())
        {
            var (kind, detail) = Run(() => Example(ex));
            counts[kind]++;
            if (kind == "failed") failures.Add($"example {Label(ex)}: {detail}");
        }
        var survivors = 0;
        foreach (var ex in table.GetProperty("examples").EnumerateArray())
        {
            if (!ex.TryGetProperty("survive", out _)) continue;
            var (kind, detail) = Run(() => Survivors(ex));
            if (kind == "failed") failures.Add($"survivors of {Label(ex)}: {detail}");
            else survivors++;
        }
        Console.WriteLine($"edit examples on the SysML Toolkit (C#): {Format(counts)}; survivors kept in {survivors} examples");

        counts = Counts("made", "refused", "not answered", "failed");
        foreach (var sc in table.GetProperty("scripts").EnumerateArray())
        {
            var (kind, detail) = Run(() => Script(sc));
            counts[kind]++;
            if (kind == "failed") failures.Add($"script {sc.GetProperty("name").GetString()}: {detail}");
        }
        Console.WriteLine($"edit scripts on the SysML Toolkit (C#): {Format(counts)}");

        counts = Counts("passed", "failed");
        foreach (var (name, body) in Behaviors())
        {
            var (kind, detail) = Run(() => { body(); return ("passed", ""); });
            counts[kind]++;
            if (kind == "failed") failures.Add($"{name}: {detail}");
        }
        Console.WriteLine($"edit behaviors on the SysML Toolkit (C#): {Format(counts)}");

        if (failures.Count > 0) throw new Exception("FAILED:\n" + string.Join("\n", failures));
        Console.WriteLine("ALL C# EDIT CHECKS PASSED");
    }

    // ---------------------------------------------------------------- helpers

    private static Dictionary<string, int> Counts(params string[] kinds) => kinds.ToDictionary(k => k, _ => 0);

    private static string Format(Dictionary<string, int> counts) => string.Join(", ", counts.Select(kv => $"{kv.Key}={kv.Value}"));

    /// <summary>An outcome, or "failed" with the exception that stopped it.</summary>
    private static (string, string) Run(Func<(string, string)> body)
    {
        try { return body(); }
        catch (Exception x) { return ("failed", $"{x.GetType().Name}: {x.Message}"); }
    }

    private static void Check(bool cond, string what)
    {
        if (!cond) throw new Exception(what);
    }

    /// <summary>That <paramref name="body"/> throws <typeparamref name="T"/>, its message containing
    /// <paramref name="contains"/> when given.</summary>
    private static T Expect<T>(string what, Action body, string? contains = null) where T : Exception
    {
        try
        {
            body();
        }
        catch (T e) when (contains is null || e.Message.Contains(contains, StringComparison.Ordinal))
        {
            return e;
        }
        catch (Exception e)
        {
            throw new Exception($"{what}: expected {typeof(T).Name}{(contains is null ? "" : $" ({contains})")}, got {e.GetType().Name}: {e.Message}");
        }
        throw new Exception($"{what}: expected {typeof(T).Name}{(contains is null ? "" : $" ({contains})")}, nothing was thrown");
    }

    private sealed record Opened(Model Model, string Text, ToolkitBackend Backend) : IDisposable
    {
        public void Dispose() => Backend.Dispose();
    }

    /// <summary>A model of edit.json, as written, over the release library.</summary>
    private static Opened Open(string name)
    {
        var m = _models.GetProperty(name);
        var text = m.GetProperty("text").GetString()!;
        var file = m.TryGetProperty("file", out var f) ? f.GetString()! : name + ".sysml";
        var be = ToolkitBackend.Open(_lib!, Array.Empty<string>(), new Dictionary<string, string> { [file] = text }, _libraryDir);
        return new Opened(new Model(be), text, be);
    }

    private static IElement Find(Model model, string qn) => model.Find(qn) ?? throw new Exception($"{qn} is not in the model");

    /// <summary>The text with the edits applied, as an editor applies them: from the last to the first,
    /// offsets in UTF-8 bytes.</summary>
    private static string Apply(string text, IEnumerable<TextEdit> edits)
    {
        var data = Encoding.UTF8.GetBytes(text);
        foreach (var e in edits.OrderByDescending(e => e.Start))
            data = data[..e.Start].Concat(Encoding.UTF8.GetBytes(e.Text)).Concat(data[e.End..]).ToArray();
        return Encoding.UTF8.GetString(data);
    }

    /// <summary>The lines of a text, as Python's splitlines gives them.</summary>
    private static List<string> Lines(string text)
    {
        var lines = new List<string>();
        var start = 0;
        for (var i = 0; i < text.Length; i++)
        {
            if (text[i] != '\n' && text[i] != '\r') continue;
            lines.Add(text[start..i]);
            if (text[i] == '\r' && i + 1 < text.Length && text[i + 1] == '\n') i++;
            start = i + 1;
        }
        if (start < text.Length) lines.Add(text[start..]);
        return lines;
    }

    /// <summary>The lines of <paramref name="a"/> that <paramref name="b"/> does not have, as multisets.</summary>
    private static List<string> Minus(List<string> a, List<string> b)
    {
        var left = new Dictionary<string, int>(StringComparer.Ordinal);
        foreach (var x in b) left[x] = left.GetValueOrDefault(x) + 1;
        var outp = new List<string>();
        foreach (var x in a)
        {
            if (left.TryGetValue(x, out var n) && n > 0) left[x] = n - 1;
            else outp.Add(x);
        }
        return outp;
    }

    private static List<string> Sorted(IEnumerable<string> xs) => xs.OrderBy(x => x, StringComparer.Ordinal).ToList();

    private static string Show(IEnumerable<string> xs) => "[" + string.Join(" | ", xs) + "]";

    /// <summary>The lines the report adds to the text and those it removes, trimmed and sorted.</summary>
    private static (List<string> Added, List<string> Gone) Diff(string text, EditReport report)
    {
        var before = Lines(text);
        var after = Lines(Apply(text, report.TextEdits));
        return (Sorted(Minus(after, before).Select(l => l.Trim())), Sorted(Minus(before, after).Select(l => l.Trim())));
    }

    private static List<string> Strings(JsonElement array) => array.EnumerateArray().Select(x => x.GetString()!).ToList();

    /// <summary>The text lines an example or script documents (<c>after</c>, <c>removed</c>) against the text
    /// the backend wrote: a mismatch means the documentation is out of date, not that the change is wrong (the
    /// reads decide that).</summary>
    private static void Documentation(string text, EditReport report, JsonElement expected)
    {
        if (!expected.TryGetProperty("after", out var after)) return;
        var (added, gone) = Diff(text, report);
        var want = Sorted(Strings(after));
        Check(added.SequenceEqual(want), $"the documentation is out of date: lines added {Show(added)}, documented {Show(want)}");
        if (expected.TryGetProperty("removed", out var removed))
        {
            var wantGone = Sorted(Strings(removed));
            Check(gone.SequenceEqual(wantGone), $"the documentation is out of date: lines gone {Show(gone)}, documented {Show(wantGone)}");
        }
        else
        {
            Check(gone.Count == added.Count, $"the documentation is out of date: lines gone {Show(gone)}");
        }
    }

    // ---------------------------------------------------------------- what a change makes true, read from the model

    private static bool Kind(object? x, string metaclass) =>
        x is not null && ClassMap.TypeMap.TryGetValue(metaclass, out var t) && t.IsInstanceOfType(x);

    private static List<IElement> Elements(object? v) =>
        v is IEnumerable e and not string ? e.Cast<object?>().OfType<IElement>().ToList() : new List<IElement>();

    /// <summary>The feature and every feature it redefines, transitively (KerML: allRedefinedFeatures).</summary>
    private static List<IElement> AllRedefined(IElement f)
    {
        var out_ = new List<IElement> { f };
        for (var i = 0; i < out_.Count; i++)
            foreach (var r in Elements(Property(out_[i], "ownedRedefinition")))
                if (Property(r, "redefinedFeature") is IElement x && !out_.Contains(x)) out_.Add(x);
        return out_;
    }

    /// <summary>featureIn: the feature of the place, owned or inherited, that is the feature or redefines it.</summary>
    private static IElement? FeatureIn(IElement feature, IElement place)
    {
        var seen = Elements(Property(place, "feature")).Where(x => AllRedefined(x).Contains(feature)).ToList();
        return seen.FirstOrDefault(x => Equals(Property(x, "owningType"), place)) ?? seen.FirstOrDefault();
    }

    /// <summary>valueHolder: the feature when the place owns it; else the member of the place that is or redefines it.</summary>
    private static IElement? ValueHolder(IElement feature, IElement place)
    {
        if (Equals(place, feature.owningNamespace)) return feature;
        return Elements(Property(place, "ownedMember")).FirstOrDefault(x => Kind(x, "Feature") && AllRedefined(x).Contains(feature));
    }

    /// <summary>featureValue: the feature's own value relationship.</summary>
    private static IElement? FeatureValueOf(IElement? g) =>
        g is null ? null : Elements(Property(g, "ownedRelationship")).FirstOrDefault(r => Kind(r, "FeatureValue"));

    /// <summary>The literal value the feature has in the place, read from the model (null: no value).</summary>
    private static Literal? ValueIn(IElement feature, IElement place)
    {
        var fv = FeatureValueOf(ValueHolder(feature, place));
        if (fv is null) return null;
        return Property(fv, "value") is Expression e && e.FindIsLiteral() ? e.FindLiteral() : throw new Exception("the value is not a literal");
    }

    /// <summary>That the value the feature has in the place reads <paramref name="want"/> (null: no value), and,
    /// when given, that its isDefault reads <paramref name="isDefault"/>.</summary>
    private static void ValueReads(IElement feature, IElement place, Literal? want, bool? isDefault = null)
    {
        var got = ValueIn(feature, place);
        Check(Equals(got, want), $"{feature.declaredName} in {place.declaredName} reads {Lit(got)}, not {Lit(want)}");
        if (isDefault is { } d)
        {
            var flag = Property(FeatureValueOf(ValueHolder(feature, place))!, "isDefault");
            Check(Equals(flag, true) == d, $"the value of {feature.declaredName} in {place.declaredName}: isDefault reads {flag}, not {d}");
        }
    }

    private static string Lit(Literal? x) => x switch
    {
        null => "no value",
        Literal.IntegerValue(var n) => $"the integer {n}",
        Literal.RealValue(var r) => $"the real {r.ToString("R", CultureInfo.InvariantCulture)}",
        _ => x.ToString(),
    };

    private static Literal Int(long n) => new Literal.IntegerValue(n);

    private static Literal Real(double x) => new Literal.RealValue(x);

    /// <summary>The members of the place that are or redefine the feature.</summary>
    private static List<IElement> Holders(IElement feature, IElement place) =>
        Elements(Property(place, "ownedMember")).Where(x => Kind(x, "Feature") && AllRedefined(x).Contains(feature)).ToList();

    /// <summary>The members a namespace owns now that it did not own in <paramref name="before"/>.</summary>
    private static List<IElement> NewMembers(IElement ns, List<IElement> before) =>
        Elements(Property(ns, "ownedMember")).Where(x => !before.Contains(x)).ToList();

    private static List<IElement> Members(IElement ns) => Elements(Property(ns, "ownedMember"));

    private static string Names(IEnumerable<IElement> xs) => Show(xs.Select(x => $"{x.MetaclassName} {x.declaredName}"));

    private static (IElement At, IElement Place) PlaceOf(Model model, JsonElement ex)
    {
        var at = Find(model, ex.GetProperty("at").GetString()!);
        var args = ex.TryGetProperty("args", out var a) ? a : default;
        IElement place = args.ValueKind == JsonValueKind.Object && args.TryGetProperty("ctx", out var c) ? Find(model, c.GetString()!) : at.owningNamespace!;
        return (at, place);
    }

    private sealed record Pre(IElement At, IElement? Holder, bool? IsDefault, bool? IsInitial, IElement? Overridden, string? OverriddenMetaclass);

    /// <summary>What the postcondition compares with, read before the edit.</summary>
    private static Pre Before(Model model, JsonElement ex)
    {
        var (at, place) = PlaceOf(model, ex);
        var change = ex.GetProperty("change").GetString();
        if (change != "createValue" && change != "clearValue") return new Pre(at, null, null, null, null, null);
        var g = ValueHolder(at, place);
        var fv = FeatureValueOf(g);
        var over = Equals(place, at.owningNamespace) ? null : FeatureIn(at, place);
        return new Pre(at, g, fv is null ? null : Equals(Property(fv, "isDefault"), true), fv is null ? null : Equals(Property(fv, "isInitial"), true),
            over, over?.MetaclassName);
    }

    /// <summary>The value kinds' denotes (edit.toml [values]).</summary>
    private static bool Denotes(Model model, JsonElement v, object? eo)
    {
        var p = v.EnumerateObject().Single();
        var x = p.Value;
        var e = eo as IElement;
        switch (p.Name)
        {
            case "integer": case "real": case "boolean": case "string":
            {
                if (e is not Expression ex || !ex.FindIsLiteral()) return false;
                var lit = ex.FindLiteral();
                return p.Name switch
                {
                    "integer" => lit.IsInteger && lit.AsLong() == x.GetInt64(),
                    "real" => (lit.IsReal || lit.IsInteger)
                        && decimal.Parse(lit.AsDouble().ToString("R", CultureInfo.InvariantCulture), NumberStyles.Float, CultureInfo.InvariantCulture)
                           == decimal.Parse(x.ValueKind == JsonValueKind.String ? x.GetString()! : x.GetRawText(), NumberStyles.Float, CultureInfo.InvariantCulture),
                    "boolean" => lit.IsBoolean && lit.AsBoolean() == x.GetBoolean(),
                    _ => lit.IsString && lit.AsString() == x.GetString(),
                };
            }
            case "null": return Kind(e, "NullExpression");
            case "reference": return Kind(e, "FeatureReferenceExpression") && Equals(Property(e!, "referent"), Find(model, x.GetString()!));
            case "quantity":
            {
                if (e is not Expression ex) return false;
                var q = ex.FindQuantity();
                if (q is null) return false;
                var n = x.GetProperty("number");
                var want = decimal.Parse(n.ValueKind == JsonValueKind.String ? n.GetString()! : n.GetRawText(), NumberStyles.Float, CultureInfo.InvariantCulture);
                if (Convert.ToDecimal(q.Number, CultureInfo.InvariantCulture) != want) return false;
                var unit = Find(model, x.GetProperty("unit").GetString()!);
                return Equals(q.Unit, unit) || (Kind(q.Unit, "FeatureReferenceExpression") && Equals(Property(q.Unit!, "referent"), unit));
            }
            default: throw new Exception($"not a value: {v}");
        }
    }

    /// <summary>The postcondition of the example's change, read from the model after the commit.</summary>
    private static void Postcondition(Model model, JsonElement ex, Pre pre)
    {
        var args = ex.TryGetProperty("args", out var a) ? a : default;
        var change = ex.GetProperty("change").GetString();
        if (change == "setDeclaredName")
        {
            Check(pre.At.declaredName == args.GetProperty("value").GetString(), $"declaredName reads {pre.At.declaredName}");
            return;
        }
        var (at, place) = PlaceOf(model, ex);
        var g = ValueHolder(at, place);
        var fv = FeatureValueOf(g);
        if (change == "clearValue")
        {
            Check(g is null || fv is null, "the feature still has a value");
            return;
        }
        Check(g is not null, "no feature of the context holds the value");
        Check(fv is not null, "the feature has no value");
        Check(Denotes(model, args.GetProperty("value"), Property(fv!, "value")), $"the value does not denote {args.GetProperty("value")}");
        foreach (var (flag, was) in new[] { ("isDefault", pre.IsDefault), ("isInitial", pre.IsInitial) })
        {
            var want = Flag(args, flag) ?? was ?? false;
            Check(Equals(Property(fv!, flag), true) == want, $"{flag} reads {Property(fv!, flag)}, the contract says {want}");
        }
        if (pre.Holder is null)
        {
            Check(Equals(Property(g!, "owningType"), place), "the new member is not owned by the context");
            Check(g!.MetaclassName == pre.OverriddenMetaclass, $"the new member is a {g.MetaclassName}");
            Check(Elements(Property(g, "ownedRedefinition")).Any(r => Equals(Property(r, "redefinedFeature"), pre.Overridden)), "the new member does not redefine the feature");
        }
    }

    /// <summary>edit.toml removedWith: the element, what it owns at any depth (not the relationships the backend
    /// implies), and its owning relationship when that owns nothing else.</summary>
    private static List<IElement> RemovedWith(IElement e)
    {
        var out_ = new List<IElement> { e };
        for (var i = 0; i < out_.Count; i++)
        {
            var x = out_[i];
            foreach (var r in Elements(Property(x, "ownedRelationship")))
                if (!Equals(Property(r, "isImplied"), true) && !out_.Contains(r)) out_.Add(r);
            if (Kind(x, "Relationship"))
                foreach (var c in Elements(Property(x, "ownedRelatedElement")))
                    if (!out_.Contains(c)) out_.Add(c);
        }
        if (Property(e, "owningRelationship") is IElement owning && Elements(Property(owning, "ownedRelatedElement")).Count == 1)
            out_.Insert(0, owning);
        return out_;
    }

    /// <summary>The abstract syntax's multiplicity over the whole model after a commit: every owning membership
    /// owns exactly one element. A removal that takes a member and leaves its membership breaks it.</summary>
    private static void Memberships(Model model)
    {
        foreach (var e in model.All())
            if (Kind(e, "OwningMembership"))
            {
                var n = Elements(Property(e, "ownedRelatedElement")).Count;
                Check(n == 1, $"an owning membership owns {n} elements");
            }
    }

    /// <summary>One of a script's reads: { of, property, is | metaclass } or { valueOf, in, is, isDefault, isInitial }.</summary>
    private static void Read(Model model, Dictionary<string, IElement> made, JsonElement r)
    {
        if (r.TryGetProperty("valueOf", out var vo))
        {
            var feature = Element(model, made, vo);
            var place = r.TryGetProperty("in", out var inn) ? Element(model, made, inn) : feature.owningNamespace!;
            var fv = FeatureValueOf(ValueHolder(feature, place));
            Check(fv is not null, $"{r}: no value");
            Check(Denotes(model, r.GetProperty("is"), Property(fv!, "value")), $"{r}: the value does not denote it");
            foreach (var flag in new[] { "isDefault", "isInitial" })
                if (r.TryGetProperty(flag, out var f)) Check(Equals(Property(fv!, flag), true) == f.GetBoolean(), $"{r}: {flag}");
            return;
        }
        var prop = r.GetProperty("property").GetString()!;
        var got = Property(Element(model, made, r.GetProperty("of")), prop);
        if (r.TryGetProperty("metaclass", out var mc))
        {
            Check(got is IElement g && g.MetaclassName == mc.GetString(), $"{prop} reads a {(got as IElement)?.MetaclassName}, not a {mc}");
            return;
        }
        var want = r.GetProperty("is");
        if (want.ValueKind == JsonValueKind.Array)
        {
            var items = ((IEnumerable)got!).Cast<object?>().ToList();
            var wants = want.EnumerateArray().Select(w => Data(model, made, w)).ToList();
            Check(items.Count == wants.Count && items.Zip(wants).All(p => Same(p.Second, p.First)),
                $"{prop} reads [{string.Join(", ", items)}], not {want}");
        }
        else
        {
            Check(Same(Data(model, made, want), got), $"{prop} reads {got}, not {want}");
        }
    }

    private static void CompareFindings(EditReport report, JsonElement expected)
    {
        var rules = Sorted(report.Findings.Select(f => f.Rule));
        var want = Sorted(expected.TryGetProperty("findings", out var fs) ? Strings(fs) : new List<string>());
        Check(rules.SequenceEqual(want), $"findings: {Show(rules)}, expected {Show(want)} ({string.Join("; ", report.Findings.Select(f => f.Message))})");
    }

    private static bool? Flag(JsonElement args, string name) =>
        args.ValueKind == JsonValueKind.Object && args.TryGetProperty(name, out var v) && v.ValueKind != JsonValueKind.Null ? v.GetBoolean() : null;

    /// <summary>A value as the examples and scripts give it (a one-key object), as C# passes it.</summary>
    private static object? Value(Model model, JsonElement v)
    {
        var p = v.EnumerateObject().Single();
        var x = p.Value;
        switch (p.Name)
        {
            case "integer": return x.GetInt64();
            case "real": return decimal.Parse(x.GetString()!, NumberStyles.Float, CultureInfo.InvariantCulture);
            case "boolean": return x.GetBoolean();
            case "string": return x.GetString();
            case "null": return null;
            case "reference": return Find(model, x.GetString()!);
            case "quantity":
            {
                var unit = Find(model, x.GetProperty("unit").GetString()!);
                var n = x.GetProperty("number");
                if (n.ValueKind == JsonValueKind.String)
                    return new Quantity(decimal.Parse(n.GetString()!, NumberStyles.Float, CultureInfo.InvariantCulture), unit);
                return n.TryGetInt64(out var l) ? new Quantity(l, unit) : new Quantity(n.GetDouble(), unit);
            }
            default: throw new Exception($"not a value: {v}");
        }
    }

    private static System.Type Metaclass(string name) =>
        ClassMap.TypeMap.TryGetValue(name, out var t) ? t : throw new Exception($"no metaclass {name}");

    private static System.Type Iface(IElement el) =>
        ClassMap.TypeMap.TryGetValue(el.MetaclassName, out var t) ? t : typeof(IElement);

    /// <summary>A property of an element by its specification name, through its interface.</summary>
    private static object? Property(IElement el, string prop)
    {
        var p = Iface(el).GetProperty(prop) ?? typeof(IElement).GetProperty(prop)
            ?? throw new MissingMemberException(el.MetaclassName, prop);
        try { return p.GetValue(el); }
        catch (TargetInvocationException x) when (x.InnerException is not null) { throw x.InnerException; }
    }

    /// <summary>Whether a value read is the value expected: elements by identity, numbers by value.</summary>
    private static bool Same(object? want, object? got)
    {
        if (want is long or double && got is long or double) return Convert.ToDouble(want) == Convert.ToDouble(got);
        return Equals(want, got);
    }

    private static string Label(JsonElement ex) =>
        $"{ex.GetProperty("change").GetString()} {ex.GetProperty("at").GetString()} {(ex.TryGetProperty("args", out var a) ? a.ToString() : "{}")}";

    // ---------------------------------------------------------------- the examples

    private static void Stage(Edit edit, Model model, JsonElement ex)
    {
        var at = Find(model, ex.GetProperty("at").GetString()!);
        var args = ex.TryGetProperty("args", out var a) ? a : default;
        var ctx = at.owningNamespace!;
        if (args.ValueKind == JsonValueKind.Object && args.TryGetProperty("ctx", out var c))
            ctx = (Namespace)Find(model, c.GetString()!);
        switch (ex.GetProperty("change").GetString())
        {
            case "createValue":
                edit.CreateValue(ctx, (Feature)at, Value(model, args.GetProperty("value")), Flag(args, "isDefault"), Flag(args, "isInitial"));
                break;
            case "clearValue":
                edit.ClearValue(ctx, (Feature)at);
                break;
            case "setDeclaredName":
                edit.Set(at, "declaredName", args.GetProperty("value").GetString());
                break;
            default:
                throw new Exception($"no change {ex.GetProperty("change")}");
        }
    }

    private static (string, string) Example(JsonElement ex)
    {
        using var opened = Open(ex.GetProperty("model").GetString()!);
        var (model, text) = (opened.Model, opened.Text);
        var held = model.All().Select(e => (Element: e, e.MetaclassName, Name: e.declaredName)).ToList();
        var edit = model.Edit();
        if (ex.TryGetProperty("refused", out var refused) && refused.GetBoolean())
        {
            try
            {
                Stage(edit, model, ex);
                edit.Commit();
            }
            catch (RefusedException)
            {
                edit.Abort();
                return ("refused", "");
            }
            return ("failed", "the contract refuses the change; it was made");
        }
        if (ex.TryGetProperty("note", out _))
        {
            try
            {
                Stage(edit, model, ex);
                edit.Commit();
            }
            catch (RefusedException r)
            {
                return ("failed", $"refused ({r.Message}); the contract allows the change, the backend cannot make it");
            }
            catch (NotAnsweredException)
            {
                edit.Abort();
                return ("not answered", "");
            }
            return ("failed", "made; the example notes that the SysML Toolkit does not make it (remove the note)");
        }
        var pre = Before(model, ex);
        Stage(edit, model, ex);
        var dry = edit.Check();
        var report = edit.Commit();
        Check(dry.Removed.OrderBy(x => x).SequenceEqual(report.Removed.OrderBy(x => x)), "check reports what commit removes");
        Postcondition(model, ex, pre);
        CompareFindings(report, ex);
        if (ex.TryGetProperty("same", out var same) && same.GetBoolean())
            Check(Apply(text, report.TextEdits) == text, "the documentation is out of date: the text changed");
        else
            Documentation(text, report, ex);
        var renamed = ex.GetProperty("change").GetString() == "setDeclaredName";
        foreach (var (e, mc, name) in held)
        {
            string nowMc;
            string? nowName;
            try
            {
                nowMc = e.MetaclassName;
                nowName = e.declaredName;
            }
            catch (GoneException)
            {
                continue; // removed by the commit
            }
            Check(nowMc == mc, $"a handle now denotes a {nowMc}, before a {mc}");
            if (name is not null && !renamed)
                Check(nowName == name, $"{name} is now {nowName}");
        }
        return ("made", "");
    }

    private static (string, string) Survivors(JsonElement ex)
    {
        using var opened = Open(ex.GetProperty("model").GetString()!);
        var model = opened.Model;
        var kept = Strings(ex.GetProperty("survive")).ToDictionary(qn => qn, qn => Find(model, qn));
        var before = kept.ToDictionary(kv => kv.Key, kv => (kv.Value.MetaclassName, kv.Value.declaredName));
        model.Edit(edit => Stage(edit, model, ex));
        var rename = ex.GetProperty("change").GetString() == "setDeclaredName";
        foreach (var (qn, e) in kept)
        {
            var (mc, name) = before[qn];
            Check(e.MetaclassName == mc, $"{qn} is now a {e.MetaclassName}");
            var expected = rename && qn == ex.GetProperty("at").GetString() ? ex.GetProperty("args").GetProperty("value").GetString() : name;
            Check(e.declaredName == expected, $"{qn} reads {e.declaredName}, not {expected}");
        }
        return ("kept", "");
    }

    // ---------------------------------------------------------------- the scripts

    private static IElement Element(Model model, Dictionary<string, IElement> made, JsonElement r)
    {
        var e = r.TryGetProperty("find", out var f) ? Find(model, f.GetString()!) : made[r.GetProperty("new").GetString()!];
        if (r.TryGetProperty("first", out var first))
        {
            // a property, or a path of them: each step its first value (a single value as it is)
            var steps = first.ValueKind == JsonValueKind.Array
                ? first.EnumerateArray().Select(x => x.GetString()!).ToList()
                : new List<string> { first.GetString()! };
            foreach (var p in steps)
            {
                var v = Property(e, p);
                e = v is IElement one ? one : ((IEnumerable)v!).Cast<IElement>().First();
            }
        }
        return e;
    }

    /// <summary>A property value as a script gives it: an element, a string, a Boolean, a number.</summary>
    private static object? Data(Model model, Dictionary<string, IElement> made, JsonElement v) => v.ValueKind switch
    {
        JsonValueKind.Object => Element(model, made, v),
        JsonValueKind.String => v.GetString(),
        JsonValueKind.True => true,
        JsonValueKind.False => false,
        JsonValueKind.Number => v.TryGetInt64(out var l) ? l : v.GetDouble(),
        JsonValueKind.Null => null,
        JsonValueKind.Array => v.EnumerateArray().Select(x => x.GetString()!).ToList(),
        _ => throw new Exception($"not a property value: {v}"),
    };

    private static IElement? Step(Edit edit, Model model, Dictionary<string, IElement> made, JsonElement s)
    {
        var props = new Dictionary<string, object?>();
        if (s.TryGetProperty("props", out var ps))
            foreach (var p in ps.EnumerateObject())
                props[p.Name] = Data(model, made, p.Value);
        string? Text(string name) => s.TryGetProperty(name, out var v) && v.ValueKind == JsonValueKind.String ? v.GetString() : null;
        switch (s.GetProperty("do").GetString())
        {
            case "createMember":
                var membership = Text("membership");
                return edit.CreateMember((Namespace)Element(model, made, s.GetProperty("on")), Metaclass(Text("metaclass")!),
                    membership is null ? null : Metaclass(membership), Text("visibility"), props);
            case "newOwnedRelationship":
                return edit.NewOwnedRelationship(Element(model, made, s.GetProperty("on")), Metaclass(Text("metaclass")!), props);
            case "newOwnedRelatedElement":
                return edit.NewOwnedRelatedElement((Relationship)Element(model, made, s.GetProperty("on")), Metaclass(Text("metaclass")!), props);
            case "set":
                edit.Set(Element(model, made, s.GetProperty("on")), Text("property")!, Data(model, made, s.GetProperty("value")));
                return null;
            case "createValue":
                edit.CreateValue((Namespace)Element(model, made, s.GetProperty("ctx")), (Feature)Element(model, made, s.GetProperty("feature")),
                    Value(model, s.GetProperty("value")), Flag(s, "isDefault"), Flag(s, "isInitial"));
                return null;
            case "remove":
                Cleanup? cleanup = Text("cleanup") switch
                {
                    null => null,
                    "removeReferrer" => Cleanups.RemoveReferrer,
                    "removeReferringMember" => Cleanups.RemoveReferringMember,
                    var other => throw new Exception($"no cleanup {other}"),
                };
                edit.Remove(Element(model, made, s.GetProperty("on")), cleanup);
                return null;
            default:
                throw new Exception($"no step {s.GetProperty("do")}");
        }
    }

    private static (string, string) Script(JsonElement sc)
    {
        var name = sc.GetProperty("model").GetString()!;
        using var opened = Open(name);
        var (model, text) = (opened.Model, opened.Text);
        var gone = sc.TryGetProperty("gone", out var gs)
            ? gs.EnumerateArray().Select(g => Element(model, new Dictionary<string, IElement>(), g)).ToList()
            : new List<IElement>();
        // What each removal removes (edit.toml removedWith), read before the edit: gone after the commit too.
        foreach (var s in sc.GetProperty("steps").EnumerateArray())
            if (s.GetProperty("do").GetString() == "remove" && !s.TryGetProperty("refused", out _) && s.GetProperty("on").TryGetProperty("find", out _))
                foreach (var x in RemovedWith(Element(model, new Dictionary<string, IElement>(), s.GetProperty("on"))))
                    if (!gone.Contains(x)) gone.Add(x);
        var goneIds = gone.Select(g => g.elementId!).ToList();
        // Which libraries the script's edit may change: its `libraries`, else none.
        var libraries = sc.TryGetProperty("libraries", out var lib) ? Enum.Parse<Libraries>(lib.GetString()!, ignoreCase: true) : Libraries.None;
        var edit = model.Edit(libraries);
        Check(edit.Libraries == libraries, $"the edit's libraries: {edit.Libraries}, not {libraries}");
        var made = new Dictionary<string, IElement>();
        foreach (var s in sc.GetProperty("steps").EnumerateArray())
        {
            if (s.TryGetProperty("refused", out var stepRefused))
            {
                var why = stepRefused.GetString()!;
                Expect<RefusedException>("the step", () => Step(edit, model, made, s), why);
                edit.Abort();
                return ("refused", "");
            }
            IElement? e;
            try
            {
                e = Step(edit, model, made, s);
            }
            catch (NotAnsweredException x)
            {
                // A backend may answer NotAnswered when the change is staged, not only at the commit.
                Check((sc.TryGetProperty("notAnswered", out var expected) && expected.GetBoolean()) || sc.TryGetProperty("note", out _),
                    $"the backend does not make a step: {x.Message}");
                Check(x is not RefusedException, $"refused ({x.Message}); the contract allows this, the backend cannot make it");
                edit.Abort();
                return ("not answered", "");
            }
            if (s.TryGetProperty("as", out var alias))
                made[alias.GetString()!] = e ?? throw new Exception("the step creates no element");
        }
        if (sc.TryGetProperty("refused", out var refused))
        {
            Expect<RefusedException>("the commit", () => edit.Commit(), refused.GetString()!);
            Check(edit.IsOpen, "a refused commit leaves the edit open");
            edit.Abort();
            Check(model.Find(name) is not null, "the model is unchanged");
            return ("refused", "");
        }
        if ((sc.TryGetProperty("notAnswered", out var na) && na.GetBoolean()) || sc.TryGetProperty("note", out _))
        {
            var x = Expect<NotAnsweredException>("the commit", () => edit.Commit());
            Check(x is not RefusedException, $"refused ({x.Message}); the contract allows this, the backend cannot make it");
            edit.Abort();
            return ("not answered", "");
        }
        var dry = edit.Check();
        var report = edit.Commit();
        Check(dry.Removed.OrderBy(x => x).SequenceEqual(report.Removed.OrderBy(x => x)), "check reports what commit removes");
        Check(goneIds.All(report.Removed.Contains), $"removed {string.Join(", ", report.Removed)}");
        foreach (var g in gone) Expect<GoneException>("a removed element", () => _ = g.declaredName);
        Memberships(model);
        CompareFindings(report, sc);
        foreach (var e in made.Values)
            Check(report.Created.Contains(e), $"{e.MetaclassName} is not among the elements the commit created");
        if (sc.TryGetProperty("reads", out var reads))
            foreach (var r in reads.EnumerateArray()) Read(model, made, r);
        Documentation(text, report, sc);
        return ("made", "");
    }

    // ---------------------------------------------------------------- the behaviors

    private static Dictionary<string, object?> Props(params (string Name, object? Value)[] props) =>
        props.ToDictionary(p => p.Name, p => p.Value);

    private static IEnumerable<(string, Action)> Behaviors()
    {
        // ---- removing elements

        yield return ("a cleanup of one's own: called with the edit, the referrer, the property and the removed element", () =>
        {
            using var o = Open("Removing");
            var model = o.Model;
            var engine = Find(model, "Removing::Engine");
            var unused = Find(model, "Removing::Unused");
            var usage = (Feature)Find(model, "Removing::Vehicle::engine");
            var calls = new List<string>();
            model.Edit(e => e.Remove(engine, (edit, referrer, property, removed) =>
            {
                calls.Add($"{referrer.MetaclassName} {property} {removed.Equals(engine)}");
                edit.Set(referrer, property, unused);
            }));
            Check(calls.SequenceEqual(new[] { "FeatureTyping type True" }), $"calls {string.Join("; ", calls)}");
            Check(usage.type.Count == 1 && usage.type[0].Equals(unused), "retyped");
        });

        yield return ("removal: both call forms, check changes nothing, the removed elements are gone", () =>
        {
            using var o = Open("Removing");
            var model = o.Model;
            var unused = Find(model, "Removing::Unused");
            var mass = Find(model, "Removing::Vehicle::mass");
            var ids = new[] { unused.elementId!, mass.elementId! };
            var edit = model.Edit();
            mass.Remove(Cleanups.RemoveReferringMember);
            edit.Remove(unused);
            var dry = edit.Check();
            Check(unused.declaredName == "Unused", "check leaves the model as it was");
            var report = edit.Commit();
            Check(dry.Removed.OrderBy(x => x).SequenceEqual(report.Removed.OrderBy(x => x)), "check reports what commit removes");
            Check(ids.All(report.Removed.Contains), $"removed {string.Join(", ", report.Removed)}");
            Expect<GoneException>("a removed element", () => _ = unused.declaredName);
            Expect<GoneException>("a removed element", () => _ = mass.declaredName);
        });

        yield return ("a removal of an element still referred to is refused at the commit, the edit left open", () =>
        {
            using var o = Open("Removing");
            var model = o.Model;
            var engine = Find(model, "Removing::Engine");
            var edit = model.Edit();
            engine.Remove();
            Expect<RefusedException>("the commit", () => edit.Commit(), "still referred to");
            Check(edit.IsOpen, "the edit stays open");
            edit.Abort();
            Check(engine.declaredName == "Engine", "the model is unchanged");
        });

        yield return ("an element the edit creates is taken back with discard, not removed", () =>
        {
            using var o = Open("Removing");
            var model = o.Model;
            var pkg = (Namespace)Find(model, "Removing");
            var edit = model.Edit();
            var fresh = edit.CreateMember<PartDefinition>(pkg, properties: Props(("declaredName", "Fresh")));
            Expect<RefusedException>("the removal", () => fresh.Remove(), "discard");
            edit.Abort();
        });

        // ---- the protocol

        yield return ("an edit is all or nothing; a closed edit takes no changes", () =>
        {
            using var o = Open("Edits");
            var model = o.Model;
            var vehicle = (Namespace)Find(model, "Edits::Vehicle");
            var mass = (Feature)Find(model, "Edits::Vehicle::mass");
            var ratio = Find(model, "Edits::Vehicle::ratio");
            var edit = model.Edit();
            edit.CreateValue(vehicle, mass, 7);
            Expect<RefusedException>("a name another member has", () => edit.Set(ratio, "declaredName", "label"));
            var report = edit.Commit();
            ValueReads(mass, vehicle, Int(7));
            Check(ratio.declaredName == "ratio", $"the refused change is not made: ratio reads {ratio.declaredName}");
            Check(!edit.IsOpen && edit.Report == report, "the commit closes the edit and keeps its report");
            Expect<SdkException>("a change into a closed edit", () => edit.CreateValue(vehicle, mass, 8), "closed");
            var kg = (Feature)Find(model, "SI::kilogram");
            Expect<RefusedException>("a library element", () => model.Edit().CreateValue(kg.owningNamespace!, kg, 1));
        });

        yield return ("one edit is open per model at a time", () =>
        {
            using var o = Open("Edits");
            var edit = o.Model.Edit();
            Expect<RefusedException>("a second edit", () => o.Model.Edit());
            edit.Abort();
            Check(!edit.IsOpen, "abort closes the edit");
            edit.Abort(); // nothing, on a closed edit
            o.Model.Edit().Abort();
        });

        yield return ("a later change replaces an earlier one", () =>
        {
            using var o = Open("Edits");
            var model = o.Model;
            var vehicle = (PartDefinition)Find(model, "Edits::Vehicle");
            var mass = (Feature)Find(model, "Edits::Vehicle::mass");
            var ratio = (Feature)Find(model, "Edits::Vehicle::ratio");
            model.Edit(edit =>
            {
                edit.CreateValue(vehicle, mass, 1);
                edit.CreateValue(vehicle, mass, 2);
                edit.CreateValue(vehicle, ratio, 3);
                edit.ClearValue(vehicle, ratio);
                edit.Set(vehicle, "declaredName", "Car");
                vehicle.declaredName = "Truck";
            });
            ValueReads(mass, vehicle, Int(2));
            ValueReads(ratio, vehicle, null);
            Check(vehicle.declaredName == "Truck", $"the name: {vehicle.declaredName}");
            var car = (Feature)Find(model, "Edits::car");
            Check(car.type.SequenceEqual(new SpecType[] { vehicle }), $"car's typing follows the rename: {Names(car.type)}");
        });

        yield return ("values in one place go in together", () =>
        {
            using var o = Open("Overrides");
            var model = o.Model;
            var car = (Namespace)Find(model, "Overrides::car");
            var mass = (Feature)Find(model, "Overrides::Vehicle::mass");
            var count = (Feature)Find(model, "Overrides::Vehicle::wheelCount");
            model.Edit(edit =>
            {
                edit.CreateValue(car, mass, 1);
                edit.CreateValue(car, count, 6);
                edit.CreateValue(car, mass, 1800);
            });
            var holders = Holders(mass, car).Concat(Holders(count, car)).ToList();
            Check(Holders(mass, car).Count == 1 && Holders(count, car).Count == 1, $"one new member each: {Names(Members(car))}");
            Check(holders.All(h => h.MetaclassName == "AttributeUsage"), $"attribute usages: {Names(holders)}");
            ValueReads(mass, car, Int(1800));
            ValueReads(count, car, Int(6));
        });

        yield return ("changes called on elements: into the open edit, a given one, or NoOpenEditException", () =>
        {
            using var o = Open("Overrides");
            var model = o.Model;
            var car = (Namespace)Find(model, "Overrides::car");
            var van = (Namespace)Find(model, "Overrides::van");
            var truckDef = (PartDefinition)Find(model, "Overrides::Truck");
            var mass = (Feature)Find(model, "Overrides::Vehicle::mass");
            var count = (Feature)Find(model, "Overrides::Vehicle::wheelCount");
            var label = (Feature)Find(model, "Overrides::Vehicle::label");
            Expect<NoOpenEditException>("a change without an edit", () => car.CreateValue(mass, 1800));
            model.Edit(_ =>
            {
                car.CreateValue(mass, 1800);
                count.CreateValueIn(car, 6);
                mass.ClearValueIn(van);
                truckDef.declaredName = "Lorry";
            });
            Check(Holders(mass, car).Count == 1 && Holders(count, car).Count == 1, $"one new member each in car: {Names(Members(car))}");
            ValueReads(mass, car, Int(1800));
            ValueReads(count, car, Int(6));
            Check(Holders(mass, van).Count == 1, $"van's member stays: {Names(Members(van))}");
            ValueReads(mass, van, null);
            Check(truckDef.declaredName == "Lorry", $"the name: {truckDef.declaredName}");
            var truck = (Feature)Find(model, "Overrides::truck");
            Check(truck.type.SequenceEqual(new SpecType[] { truckDef }), $"truck's typing follows the rename: {Names(truck.type)}");
            Expect<NoOpenEditException>("a change after the edit", () => van.ClearValue(mass));
            using var other = Open("Overrides");
            var explicitEdit = model.Edit();
            Expect<ArgumentException>("an edit of another model", () => car.CreateValue(mass, 1, edit: other.Model.Edit()));
            car.CreateValue(label, "racer", edit: explicitEdit);
            var rules = explicitEdit.Commit().Findings.Select(f => f.Rule).ToList();
            Check(rules.SequenceEqual(new[] { "validateFeatureValueOverriding" }), $"findings: {Show(rules)}");
        });

        yield return ("the scoped form aborts when its commit is refused, and the next edit opens", () =>
        {
            using var o = Open("Engines");
            var model = o.Model;
            var torque = (Feature)Find(model, "Engines::Engine::maxTorque");
            var engine = (Namespace)Find(model, "Engines::Car::engine");
            Expect<NotAnsweredException>("a change the backend does not make", () => model.Edit(e => e.CreateValue(engine, torque, 300)));
            Check(Holders(torque, engine).Count == 0, $"the refused change is not made: {Names(Members(engine))}");
            var engineDef = (Namespace)Find(model, "Engines::Engine");
            model.Edit(e => e.CreateValue(engineDef, torque, 250));
            ValueReads(torque, engineDef, Int(250));
        });

        yield return ("the scoped form aborts when its changes throw", () =>
        {
            using var o = Open("Edits");
            var model = o.Model;
            var vehicle = (Namespace)Find(model, "Edits::Vehicle");
            var mass = (Feature)Find(model, "Edits::Vehicle::mass");
            Expect<InvalidOperationException>("the changes' exception", () => model.Edit(e =>
            {
                e.CreateValue(vehicle, mass, 1);
                throw new InvalidOperationException("stop");
            }), "stop");
            Check(mass.FindValue() is null, "nothing is applied");
            var aborted = model.Edit(e =>
            {
                e.CreateValue(vehicle, mass, 1);
                e.Abort();
            });
            Check(aborted.Created.Count == 0 && aborted.Removed.Count == 0 && aborted.Findings.Count == 0, "changes that abort their edit report nothing");
            Check(mass.FindValue() is null, "nothing is applied");
            model.Edit().Abort();
        });

        yield return ("a setter within an edit; outside one NoOpenEditException; reads see the model before the edit", () =>
        {
            using var o = Open("Edits");
            var model = o.Model;
            var vehicle = (PartDefinition)Find(model, "Edits::Vehicle");
            var mass = Find(model, "Edits::Vehicle::mass");
            Expect<NoOpenEditException>("a setter without an edit", () => vehicle.declaredName = "Truck");
            Check(typeof(IElement).GetProperty("declaredName")!.CanWrite && typeof(PartDefinition).GetProperty("isAbstract")!.CanWrite,
                "the settable properties have setters");
            Check(!typeof(PartDefinition).GetProperty("qualifiedName")!.CanWrite && !typeof(IElement).GetProperty("elementId")!.CanWrite,
                "a derived property, and one the backend manages, have no setter");
            var held = new HashSet<IElement> { vehicle, mass };
            var hash = mass.GetHashCode();
            model.Edit(edit =>
            {
                vehicle.declaredName = "Truck";
                Check(vehicle.declaredName == "Vehicle", "reads during the edit see the model before it");
                Expect<NotAnsweredException>("isAbstract on an existing declaration", () => vehicle.isAbstract = true, "existing element");
                Expect<ArgumentException>("a derived property by name", () => edit.Set(vehicle, "qualifiedName", "Edits::Truck"), "not set through an edit");
            });
            Check(vehicle.declaredName == "Truck", $"the name after the commit: {vehicle.declaredName}");
            Check(vehicle.isAbstract != true, "the isAbstract not answered is not set");
            Check(Equals(model.Find("Edits::Truck"), vehicle) && model.Find("Edits::Vehicle") is null, "found by its new name only");
            var car = (Feature)Find(model, "Edits::car");
            Check(car.type.SequenceEqual(new SpecType[] { vehicle }), $"car's typing follows the rename: {Names(car.type)}");
            Check(held.Contains(vehicle) && held.Contains(mass) && mass.GetHashCode() == hash,
                "elements keep their identity across a rename (their elementIds change)");
        });

        yield return ("a value given and cleared in one edit leaves nothing", () =>
        {
            using var o = Open("Overrides");
            var car = (Namespace)Find(o.Model, "Overrides::car");
            var mass = (Feature)Find(o.Model, "Overrides::Vehicle::mass");
            var report = o.Model.Edit(edit =>
            {
                edit.CreateValue(car, mass, 1);
                edit.ClearValue(car, mass);
            });
            Check(Holders(mass, car).Count == 0, $"no member of car redefines mass: {Names(Members(car))}");
            Check(report.Created.Count == 0 && report.Removed.Count == 0, $"nothing created or removed: {Names(report.Created)}, {Show(report.Removed)}");
        });

        yield return ("a member added for a value is reported and reads back", () =>
        {
            using var o = Open("Overrides");
            var car = (Namespace)Find(o.Model, "Overrides::car");
            var mass = (Feature)Find(o.Model, "Overrides::Vehicle::mass");
            var report = o.Model.Edit(edit => edit.CreateValue(car, mass, 1800));
            var created = report.Created.OfType<AttributeUsage>().ToList();
            Check(created.Count == 1, $"created: {string.Join(", ", report.Created.Select(e => e.MetaclassName))}");
            var m = created[0];
            Check(Equals(m.owningType, car), "owned by the usage");
            Check(m.ownedRedefinition.Select(r => r.redefinedFeature).SequenceEqual(new[] { mass }), "redefines the feature");
            Check(m.FindValue()!.FindLiteral().AsLong() == 1800, "with the value");
            Check(mass.FindValue() is null, "the feature keeps having no value");
        });

        yield return ("reads during an edit see the model before it", () =>
        {
            using var o = Open("Edits");
            var count = (Feature)Find(o.Model, "Edits::Vehicle::wheelCount");
            o.Model.Edit(edit =>
            {
                edit.CreateValue((Namespace)Find(o.Model, "Edits::Vehicle"), count, 6);
                Check(count.FindValue()!.FindLiteral().AsLong() == 4, "the value before the commit");
            });
            Check(count.FindValue()!.FindLiteral().AsLong() == 6, "the value after the commit");
        });

        yield return ("values: integers of any width, reals as their shortest or exact text, and no non-number", () =>
        {
            using var o = Open("Edits");
            var model = o.Model;
            var vehicle = (Namespace)Find(model, "Edits::Vehicle");
            Feature F(string n) => (Feature)Find(model, "Edits::Vehicle::" + n);
            model.Edit(edit =>
            {
                edit.CreateValue(vehicle, F("ratio"), 2.0);
                edit.CreateValue(vehicle, F("mass"), 0.1f);
                edit.CreateValue(vehicle, F("active"), 1500m);
                edit.CreateValue(vehicle, F("wheelCount"), (short)6);
                Expect<ArgumentException>("NaN", () => edit.CreateValue(vehicle, F("ratio"), double.NaN), "has no literal");
                Expect<ArgumentException>("a date", () => edit.CreateValue(vehicle, F("ratio"), DateTime.UnixEpoch), "not a value");
            });
            // A real reads as a real, not an integer; a float as its shortest decimal (0.1, not the float's
            // 0.100000001490116...); a decimal as the real it is; a short as an integer, the default kept.
            ValueReads(F("ratio"), vehicle, Real(2.0), isDefault: false);
            ValueReads(F("mass"), vehicle, Real(0.1), isDefault: false);
            ValueReads(F("active"), vehicle, Real(1500.0), isDefault: false);
            ValueReads(F("wheelCount"), vehicle, Int(6), isDefault: true);
        });

        yield return ("a payload model does not edit", () =>
        {
            using var o = Open("Edits");
            var payload = Model.FromFullJson(o.Backend.FullJson());
            Expect<ReadOnlyException>("an edit", () => payload.Edit());
            var vehicle = (PartDefinition)Find(payload, "Edits::Vehicle");
            Expect<ReadOnlyException>("a setter", () => vehicle.declaredName = "Truck");
            Expect<ReadOnlyException>("a change on an element", () => vehicle.CreateMember<PartUsage>());
        });

        // ---- creating elements

        yield return ("a pending element: its class is its metaclass, its reads throw Pending, then it is the element created", () =>
        {
            using var o = Open("Creating");
            var model = o.Model;
            var pkg = (Package)Find(model, "Creating");
            var members = Members(pkg);
            PartDefinition engine = null!;
            var report = model.Edit(edit =>
            {
                engine = pkg.CreateMember<PartDefinition>(properties: Props(("declaredName", "Engine"), ("isAbstract", true)));
                Check(engine.MetaclassName == "PartDefinition", $"the metaclass: {engine.MetaclassName}");
                Expect<PendingException>("a read of a pending element", () => _ = engine.declaredName);
                Check($"{engine}".Contains("pending", StringComparison.Ordinal), $"a pending element shows as one: {engine}");
            });
            Check(NewMembers(pkg, members).SequenceEqual(new IElement[] { engine }), $"the package's new members: {Names(NewMembers(pkg, members))}");
            Check(Equals(engine.owningNamespace, pkg) && engine.MetaclassName == "PartDefinition", "a part definition in the package");
            Check(report.Created.Contains(engine), "among the elements created");
            Check(engine.declaredName == "Engine" && engine.isAbstract == true && engine.qualifiedName == "Creating::Engine", "reads after the commit");
            Check(engine.owningMembership?.MetaclassName == "OwningMembership", $"its membership: {engine.owningMembership?.MetaclassName}");
            Check(ReferenceEquals(model.Find("Creating::Engine"), engine), "found by name: the same element");
        });

        yield return ("a typed feature refers to a new definition", () =>
        {
            using var o = Open("Creating");
            var model = o.Model;
            var pkg = (Package)Find(model, "Creating");
            var vehicle = (PartDefinition)Find(model, "Creating::Vehicle");
            var (inPkg, inVehicle) = (Members(pkg), Members(vehicle));
            PartDefinition engine = null!;
            PartUsage part = null!;
            FeatureTyping typing = null!;
            var report = model.Edit(_ =>
            {
                engine = pkg.CreateMember<PartDefinition>(properties: Props(("declaredName", "Engine")));
                part = vehicle.CreateMember<PartUsage>(properties: Props(("declaredName", "engine")));
                typing = part.NewOwnedRelationship<FeatureTyping>(Props(("type", engine)));
            });
            Check(NewMembers(pkg, inPkg).SequenceEqual(new IElement[] { engine }) && NewMembers(vehicle, inVehicle).SequenceEqual(new IElement[] { part }),
                $"new members: {Names(NewMembers(pkg, inPkg))}, {Names(NewMembers(vehicle, inVehicle))}");
            Check(engine.declaredName == "Engine" && engine.isAbstract != true, $"the definition: {engine.declaredName}, isAbstract {engine.isAbstract}");
            Check(part.declaredName == "engine" && Equals(part.owningType, vehicle), $"the part: {part.declaredName}");
            Check(report.Created.Contains(engine) && report.Created.Contains(part) && report.Created.Contains(typing), $"created: {Names(report.Created)}");
            Check(part.owningMembership?.MetaclassName == "FeatureMembership", "a feature in a type has a FeatureMembership");
            Check(part.type.SequenceEqual(new SpecType[] { engine }) && Equals(typing.type, engine) && Equals(typing.typedFeature, part), "the typing");
            var rules = report.Findings.Select(f => f.Rule).ToList();
            Check(rules.SequenceEqual(new[] { "validateNamespaceDistinguishibility" }), $"findings: {Show(rules)}");
        });

        yield return ("values of new features", () =>
        {
            using var o = Open("Creating");
            var vehicle = (PartDefinition)Find(o.Model, "Creating::Vehicle");
            var members = Members(vehicle);
            AttributeUsage wheels = null!, doors = null!;
            o.Model.Edit(_ =>
            {
                wheels = vehicle.CreateMember<AttributeUsage>(properties: Props(("declaredName", "wheels")));
                wheels.CreateValueIn(vehicle, 4);
                doors = vehicle.CreateMember<AttributeUsage>(properties: Props(("declaredName", "doors")));
                var value = doors.NewOwnedRelationship<FeatureValue>(Props(("isDefault", true)));
                value.NewOwnedRelatedElement<LiteralInteger>(Props(("value", 5)));
            });
            Check(Sorted(NewMembers(vehicle, members).Select(m => $"{m.MetaclassName} {m.declaredName}")).SequenceEqual(new[] { "AttributeUsage doors", "AttributeUsage wheels" }),
                $"the new members: {Names(NewMembers(vehicle, members))}");
            ValueReads(wheels, vehicle, Int(4), isDefault: false);
            ValueReads(doors, vehicle, Int(5), isDefault: true);
            Check((wheels.FindValue() as LiteralInteger)?.value == 4 && (doors.FindValue() as LiteralInteger)?.value == 5, "the values");
            Check(doors.ownedRelationship.OfType<FeatureValue>().Select(r => r.isDefault).SequenceEqual(new bool?[] { true }), "a default");
        });

        yield return ("a setter on an existing relationship's end, and on the end it redefines", () =>
        {
            using var o = Open("Creating");
            var model = o.Model;
            var engine = (Feature)Find(model, "Creating::car::engine");
            var typing = engine.ownedTyping[0];
            var motor = (SpecType)Find(model, "Creating::Motor");
            model.Edit(_ => typing.type = motor);
            Check(engine.type.SequenceEqual(new[] { motor }) && Equals(typing.type, motor), "the new type");
            Check(engine.ownedTyping.SequenceEqual(new[] { typing }), $"the same typing, the only one: {Names(engine.ownedTyping)}");
            var old = (SpecType)Find(model, "Creating::OldEngine");
            model.Edit(_ => typing.general = old);
            Check(Equals(typing.type, old), "general is the typing's type");
        });

        yield return ("an end retargeted to a new element", () =>
        {
            using var o = Open("Creating");
            var pkg = (Package)Find(o.Model, "Creating");
            var engine = (Feature)Find(o.Model, "Creating::car::engine");
            var typing = engine.ownedTyping[0];
            var members = Members(pkg);
            PartDefinition created = null!;
            var report = o.Model.Edit(_ =>
            {
                created = pkg.CreateMember<PartDefinition>(properties: Props(("declaredName", "NewEngine")));
                engine.ownedTyping[0].type = created;
            });
            Check(NewMembers(pkg, members).SequenceEqual(new IElement[] { created }), $"the package's new members: {Names(NewMembers(pkg, members))}");
            Check(created.declaredName == "NewEngine" && created.isAbstract != true && report.Created.Contains(created), $"the new definition: {created.declaredName}");
            Check(engine.type.SequenceEqual(new SpecType[] { created }), "the new type");
            Check(engine.ownedTyping.SequenceEqual(new[] { typing }) && Equals(typing.type, created), $"the same typing, retargeted: {Names(engine.ownedTyping)}");
        });

        yield return ("documentation created, and a body set", () =>
        {
            using var o = Open("Creating");
            var model = o.Model;
            var motor = (PartDefinition)Find(model, "Creating::Motor");
            Documentation made = null!;
            var report = model.Edit(_ => made = motor.CreateMember<Documentation>(properties: Props(("body", "Turns energy into motion."))));
            Check(motor.documentation.SequenceEqual(new[] { made }) && report.Created.Contains(made), $"Motor's documentation: {Names(motor.documentation)}");
            Check(Equals(made.owningNamespace, motor) && Equals(made.documentedElement, motor), "documents Motor");
            Check(made.body == "Turns energy into motion.", $"the body reads back: {made.body}");
            var doc = Find(model, "Creating::Vehicle").documentation[0];
            var edit = model.Edit();
            doc.body = "A thing that moves.";
            Expect<NotAnsweredException>("a body that does not read back", () => edit.Commit(), "reads back");
            edit.Abort();
        });

        yield return ("aliases and imports", () =>
        {
            using var o = Open("Creating");
            var model = o.Model;
            var pkg = (Package)Find(model, "Creating");
            var motor = Find(model, "Creating::Motor");
            Membership alias = null!;
            Package users = null!;
            Relationship import = null!;
            model.Edit(_ =>
            {
                alias = pkg.NewOwnedRelationship<Membership>(Props(("memberName", "Drive"), ("memberElement", motor)));
                users = pkg.CreateMember<Package>(properties: Props(("declaredName", "Users")));
                import = users.NewOwnedRelationship(typeof(NamespaceImport), Props(("importedNamespace", pkg), ("visibility", "private")));
            });
            Check(Equals(model.Find("Creating::Drive"), motor), "the alias names the element");
            Check(alias.MetaclassName == "Membership" && alias.memberName == "Drive" && Equals(alias.memberElement, motor) && pkg.ownedRelationship.Contains(alias),
                $"the alias: a {alias.MetaclassName} {alias.memberName} of the package");
            Check(Equals(model.Find("Creating::Users"), users) && users.MetaclassName == "Package" && Equals(users.owningNamespace, pkg), "the new package");
            Check(users.ownedImport.Cast<IElement>().SequenceEqual(new IElement[] { import }) && import is NamespaceImport ni && Equals(ni.importedNamespace, pkg)
                && ni.visibility == "private" && ni.isRecursive != true, $"its import: {Names(users.ownedImport)}");
        });

        yield return ("an abort leaves the new elements gone", () =>
        {
            using var o = Open("Creating");
            var pkg = (Package)Find(o.Model, "Creating");
            var edit = o.Model.Edit();
            var nope = pkg.CreateMember<PartDefinition>(properties: Props(("declaredName", "Nope")));
            edit.Abort();
            Expect<GoneException>("a read of an aborted element", () => _ = nope.declaredName);
            Check(o.Model.Find("Creating::Nope") is null, "not in the model");
        });

        yield return ("check reports and leaves the new elements pending", () =>
        {
            using var o = Open("Creating");
            var pkg = (Package)Find(o.Model, "Creating");
            PartDefinition engine = null!;
            EditReport dry = null!;
            var report = o.Model.Edit(edit =>
            {
                engine = pkg.CreateMember<PartDefinition>(properties: Props(("declaredName", "Engine")));
                dry = edit.Check();
                Check(dry.Created.Count == 0 && dry.Removed.Count == 0, $"the check's report: created {Names(dry.Created)}, removed {Show(dry.Removed)}");
                Check(o.Model.Find("Creating::Engine") is null, "the check changes nothing");
                Expect<PendingException>("a read after the check", () => _ = engine.declaredName);
            });
            Check(Sorted(dry.Findings.Select(f => f.Rule)).SequenceEqual(Sorted(report.Findings.Select(f => f.Rule))), "the check reports the commit's findings");
            Check(engine.declaredName == "Engine", "the element after the commit");
            Check(Equals(o.Model.Find("Creating::Engine"), engine) && report.Created.Contains(engine), "the element the commit created");
        });

        yield return ("an incomplete structure is refused at the commit, and the edit stays open", () =>
        {
            using var o = Open("Creating");
            var model = o.Model;
            var pkg = (Package)Find(model, "Creating");
            var edit = model.Edit();
            pkg.NewOwnedRelationship<OwningMembership>();
            Expect<RefusedException>("a membership without its member", () => edit.Commit(), "ownedMemberElement");
            Check(edit.IsOpen, "the edit stays open");
            edit.Abort();
            var vehicle = (PartDefinition)Find(model, "Creating::Vehicle");
            edit = model.Edit();
            var part = vehicle.CreateMember<PartUsage>(properties: Props(("declaredName", "p")));
            part.NewOwnedRelationship<FeatureTyping>();
            Expect<RefusedException>("a typing without its type", () => edit.Commit(), "FeatureTyping::type [1]");
            Expect<PendingException>("a read after a refused commit", () => _ = part.declaredName);
            edit.Abort();
        });

        yield return ("what the contract refuses when collected; a refused member leaves nothing behind", () =>
        {
            using var o = Open("Creating");
            var model = o.Model;
            var pkg = (Package)Find(model, "Creating");
            var vehicle = (PartDefinition)Find(model, "Creating::Vehicle");
            var extensions = typeof(ElementEdits).GetMethods(BindingFlags.Public | BindingFlags.Static);
            Check(extensions.Where(m => m.Name == "NewOwnedRelatedElement").All(m => m.GetParameters()[0].ParameterType == typeof(Relationship)),
                "only a relationship owns related elements");
            Check(extensions.Where(m => m.Name == "CreateMember").All(m => m.GetParameters()[0].ParameterType == typeof(Namespace)),
                "only a namespace has members to create");
            var (relationships, members, id) = (pkg.ownedRelationship.Cast<IElement>().ToList(), Members(vehicle), vehicle.elementId);
            // Committed: what is left in the edit is made. A membership left without its member would refuse
            // the commit; a member left would be created.
            var refused = model.Edit(edit =>
            {
                Expect<ArgumentException>("a definition as a relationship", () => pkg.NewOwnedRelationship(typeof(PartDefinition)), "concrete relationship");
                Expect<ArgumentException>("a property not set through an edit", () => edit.Set(vehicle, "elementId", "x"), "not set through an edit");
                Expect<ArgumentException>("a property of the wrong type",
                    () => pkg.CreateMember<PartDefinition>(properties: Props(("declaredName", "Bad"), ("isAbstract", "yes"))), "isAbstract is a Boolean");
            });
            Check(refused.Created.Count == 0 && refused.Removed.Count == 0, $"the refused member and its membership are gone from the edit: created {Names(refused.Created)}");
            Check(model.Find("Creating::Bad") is null && pkg.ownedRelationship.Cast<IElement>().SequenceEqual(relationships), "the package is as it was");
            Check(vehicle.elementId == id, $"the refused elementId is not set: {vehicle.elementId}");
            var report = model.Edit(edit =>
            {
                var part = vehicle.CreateMember<PartUsage>(properties: Props(("declaredName", "p")));
                Expect<RefusedException>("an end of the wrong type", () => part.NewOwnedRelationship<FeatureTyping>(Props(("type", pkg))), "Type, not a Package");
                edit.Abort();
            });
            Check(report.Created.Count == 0 && report.Removed.Count == 0 && report.Findings.Count == 0, "an aborted edit reports nothing");
            Check(model.Find("Creating::Vehicle::p") is null && Members(vehicle).SequenceEqual(members), $"Vehicle is as it was: {Names(Members(vehicle))}");
        });
    }

    // ---------------------------------------------------------------- availability

    /// <summary>The binding library and the release library; null, noted, when one is missing.</summary>
    private static (string Library, string LibraryDir)? ToolkitAtHand(string root)
    {
        var libraryDir = Path.Combine(Path.GetDirectoryName(root)!, "sysml-toolkit", "spec-refs", "SysML-v2-Release", "sysml.library");
        string libPath;
        try
        {
            libPath = ToolkitBackend.Library.DefaultPath();
        }
        catch (SdkException e)
        {
            SkipOrFail("the binding library: " + e.Message);
            return null;
        }
        if (!File.Exists(libPath)) { SkipOrFail($"the binding library at {libPath}"); return null; }
        if (!Directory.Exists(libraryDir)) { SkipOrFail($"the release library at {libraryDir}"); return null; }
        return (libPath, libraryDir);
    }

    private static void SkipOrFail(string what)
    {
        if (Environment.GetEnvironmentVariable("SYSML_REQUIRE_TOOLKIT") == "1")
            throw new Exception($"SYSML_REQUIRE_TOOLKIT=1 but {what} is missing");
        Console.WriteLine($"edit checks on the SysML Toolkit skipped: {what} is missing");
    }
}
