//! Edits: the SDK's edit contract (`edit.toml`) over the SysML Toolkit.
//!
//! An edit collects changes on a session; `check` reports what committing them would do, `commit`
//! applies them all or none, `abort` drops them. Reads during an edit see the model before it.
//!
//! The seam. Two things the contract needs from the SysML Toolkit are written here as the SDK has asked
//! for them: a feature's value set from data with its kind (`create_value`), and a complete change map for
//! a commit, from the elements before it to those after it, with the ones it created and removed
//! (`commit_batch`). Until the toolkit offers them, they are made with what it has: a value is built as
//! the toolkit's own expression node, its references spelled by `minimal_spelling`, printed by the
//! toolkit's printer and set with `set_feature_value`; the change map is a correspondence anchored in
//! the text (`correspond`), between the model before the commit and the model after it, built in a copy
//! of the session.
//!
//! A value for an inherited feature (`create_value` with a place) is given to the member of the place that
//! redefines the feature, or to a new one. The SDK has asked the toolkit for members added from data;
//! until then the new member is built as the toolkit's own syntax nodes (its kind's keyword, the
//! redefinition, the value), printed by the toolkit's printer and inserted with `insert_member`.
//!
//! Setting properties and creating elements (the metamodel layer) is in `create.rs`; its records are
//! written, committed and paired with the elements created here, in the same batch.

use std::collections::{BTreeMap, HashMap, HashSet};

use serde_json::{json, Value as Json};
use sysmlv2_model::json::{ClosurePolicy, Derived, ElementRef, ResolvedModel};
use sysmlv2_syntax::ast::{
    BinaryOp, Dialect, Expr, ExprKind, FeatureDeclaration, FeatureSpecialization, FeatureValue as ValueClause, Literal, Member, MemberKind,
    Name, QualifiedName, SourceUnit, TargetRef, UnaryOp, Usage, UsageDetail, UsageKind, UsagePrefix, ValueKind,
};
use sysmlv2_syntax::print::{print_expr_source, print_source};
use sysmlv2_transform::{AppliedSplice, CheckFinding, Session as ToolkitSession, Span, TransformError};

use crate::create::{counterpart, match_created, qname_text, Creation, Fold, Target, Write};
use crate::{read_str, str_of, Handle, Session, Slot, Status, Str};

// ---------------------------------------------------------------- the collected changes

#[derive(Clone, Debug)]
pub(crate) enum Number {
    Integer(String),
    Real(String),
}

#[derive(Clone, Debug)]
pub(crate) enum Value {
    Integer(String),
    Real(String),
    Boolean(bool),
    String(String),
    Quantity { number: Number, unit: ElementRef },
    Reference(ElementRef),
    Null,
}

#[derive(Clone, Debug)]
pub(crate) enum Change {
    CreateValue { feature: ElementRef, value: Value },
    ClearValue { feature: ElementRef },
    Rename { element: ElementRef, name: String },
    /// A value for `feature` in `place`, which has no member of its own redefining it: a new member of
    /// `place` redefines `redefined` (the feature as `place` sees it: `feature`, or a redefinition of it
    /// from a supertype) with the value. `qualified`: the member names `redefined` as `minimal_spelling`
    /// spells it, not by its name.
    Override { place: ElementRef, feature: ElementRef, redefined: ElementRef, value: Value, kind: (bool, bool), qualified: bool },
    /// A comment's or documentation's body.
    CommentBody { element: ElementRef, body: String },
    /// An existing relationship relates `to` at `end`: its reference `site` (unit, span, kind), respelled.
    /// `via`: for an element the edit creates, the feature whose one written type or redefined feature is
    /// written with its name.
    Retarget { relationship: ElementRef, end: String, site: (usize, Span, String), to: Target, via: Option<(ElementRef, &'static str)> },
    /// The element goes, with everything it owns and the membership that declares it: its declaration's
    /// text is removed. The cleanup's changes come before it in the batch.
    Remove { element: ElementRef },
}

/// The changes an open edit has collected. A later change of the same feature's value, or of the same
/// element's name, replaces the earlier one.
#[derive(Default)]
pub struct Edit {
    pub(crate) changes: Vec<Change>,
    /// The elements the edit creates, by the index their pending handles carry.
    pub(crate) creations: Vec<Creation>,
    /// Which libraries the edit may change: 0 none (the model's own elements only), 1 user (a user's library
    /// packages too), 2 all (the standard library too).
    pub(crate) libraries: u32,
}

impl Edit {
    fn drop_value_changes(&mut self, f: ElementRef) {
        self.changes.retain(|c| !matches!(c, Change::CreateValue { feature, .. } | Change::ClearValue { feature } if *feature == f));
    }

    fn drop_override(&mut self, p: ElementRef, f: ElementRef) {
        self.changes.retain(|c| !matches!(c, Change::Override { place, feature, .. } if *place == p && *feature == f));
    }

    fn drop_renames(&mut self, e: ElementRef) {
        self.changes.retain(|c| !matches!(c, Change::Rename { element, .. } if *element == e));
    }
}

// ---------------------------------------------------------------- reading the session before an edit

fn is_library(r: &mut ResolvedModel, e: ElementRef) -> bool {
    !r.user_elements().any(|u| u == e)
}

/// The feature's own FeatureValue, if any.
pub(crate) fn feature_value(r: &mut ResolvedModel, f: ElementRef) -> Option<ElementRef> {
    r.owned_relationships(f).into_iter().find(|&m| r.element_type(m) == "FeatureValue")
}

pub(crate) fn flag(r: &mut ResolvedModel, e: ElementRef, name: &str) -> bool {
    r.property(e, name).ok().and_then(|v| v.as_bool()).unwrap_or(false)
}

fn conforms(r: &mut ResolvedModel, e: ElementRef, class: &str) -> bool {
    sysmlv2_model::json::metaclass_conforms(r.element_type(e), class)
}

/// The elements a property value names: one (`{"@id": …}`) or a list of them.
pub(crate) fn elements(r: &mut ResolvedModel, v: &Json) -> Vec<ElementRef> {
    let one = |r: &mut ResolvedModel, x: &Json| x.get("@id").and_then(|i| i.as_str()).and_then(|id| r.element_by_id(id));
    match v {
        Json::Array(xs) => xs.iter().filter_map(|x| one(r, x)).collect(),
        x => one(r, x).into_iter().collect(),
    }
}

/// The feature and every feature it redefines, directly or indirectly (KerML `allRedefinedFeatures()`).
fn all_redefined(r: &mut ResolvedModel, x: ElementRef) -> Vec<ElementRef> {
    let mut out = vec![x];
    let mut i = 0;
    while i < out.len() {
        let y = out[i];
        i += 1;
        let rels = match r.property(y, "ownedRedefinition") {
            Ok(v) => elements(r, &v),
            Err(_) => r.owned_relationships(y).into_iter().filter(|&m| r.element_type(m) == "Redefinition").collect(),
        };
        for rd in rels {
            if let Ok(v) = r.property(rd, "redefinedFeature") {
                for z in elements(r, &v) {
                    if !out.contains(&z) {
                        out.push(z);
                    }
                }
            }
        }
    }
    out
}

/// The feature of `place` (owned or inherited) that is `f` or redefines it: the one `place` sees.
/// `place`'s own member comes first. `Err` when the toolkit does not answer `place`'s features.
fn feature_in(r: &mut ResolvedModel, place: ElementRef, f: ElementRef) -> Result<Option<ElementRef>, String> {
    let feats = r.property(place, "feature").map_err(|e| e.to_string())?;
    let mut found: Vec<ElementRef> = Vec::new();
    for x in elements(r, &feats) {
        if all_redefined(r, x).contains(&f) {
            found.push(x);
        }
    }
    Ok(found.iter().copied().find(|&x| r.owner(x) == Some(place)).or_else(|| found.first().copied()))
}

/// The keyword of a new member that redefines a feature of this metaclass.
fn usage_kind(metaclass: &str) -> Option<UsageKind> {
    Some(match metaclass {
        "AttributeUsage" => UsageKind::Attribute,
        "EnumerationUsage" => UsageKind::Enum,
        "OccurrenceUsage" => UsageKind::Occurrence,
        "ItemUsage" => UsageKind::Item,
        "PartUsage" => UsageKind::Part,
        "PortUsage" => UsageKind::Port,
        "ReferenceUsage" => UsageKind::Ref,
        "ConnectionUsage" => UsageKind::Connection,
        "InterfaceUsage" => UsageKind::Interface,
        "AllocationUsage" => UsageKind::Allocation,
        "ActionUsage" => UsageKind::Action,
        "StateUsage" => UsageKind::State,
        "CalculationUsage" => UsageKind::Calc,
        "ConstraintUsage" => UsageKind::Constraint,
        "RequirementUsage" => UsageKind::Requirement,
        "Feature" => UsageKind::Feature,
        _ => return None,
    })
}

fn name_of(r: &mut ResolvedModel, e: ElementRef) -> Option<String> {
    r.property(e, "name").ok().and_then(|v| v.as_str().map(str::to_string))
}

// ---------------------------------------------------------------- staging (preconditions)

impl Session {
    pub(crate) fn open_edit(&mut self) -> Result<&mut Edit, Status> {
        if self.edit.is_none() {
            return Err(self.fail(Status::InvalidArg, "no edit is open: begin one first"));
        }
        Ok(self.edit.as_mut().unwrap())
    }

    /// The contract's `editable()`: the model's own elements always; a user's library package's where the
    /// edit's `libraries` is user or all; the standard library's (the library the session loaded) where it is all.
    pub(crate) fn editable(&mut self, e: ElementRef, change: &str) -> Result<(), Status> {
        let libraries = self.edit.as_ref().map(|x| x.libraries).unwrap_or(0);
        let r = self.model();
        let (kind, allowed, needs) = if is_library(r, e) {
            ("the standard library", libraries >= 2, "all")
        } else if flag(r, e, "isLibraryElement") {
            ("a user's library package", libraries >= 1, "user or all")
        } else {
            return Ok(());
        };
        if !allowed {
            return Err(self.fail(Status::Refused, format!("{change}: an element of {kind} is not edited (the edit's libraries: {needs} edits it)")));
        }
        Ok(())
    }

    /// The place a value change applies to, when it is not the feature's own value: a type other than the
    /// feature's owner. Its feature that is, or redefines, `f` (the one it sees), and whether the place
    /// owns it.
    fn place_of(&mut self, f: ElementRef, place: Option<ElementRef>, change: &str) -> Result<Option<(ElementRef, ElementRef, bool)>, Status> {
        if !conforms(self.model(), f, "Feature") {
            let mc = self.model().element_type(f).to_string();
            return Err(self.fail(Status::NotApplicable, format!("{change} applies to a Feature, not a {mc}")));
        }
        let Some(p) = place else { return Ok(None) };
        if self.model().owner(f) == Some(p) {
            return Ok(None);
        }
        if !conforms(self.model(), p, "Type") {
            let mc = self.model().element_type(p).to_string();
            return Err(self.fail(Status::NotApplicable, format!("{change}: a value applies in a definition or usage (a Type), not a {mc}")));
        }
        self.editable(p, change)?;
        match feature_in(self.model(), p, f) {
            Err(e) => Err(self.fail(Status::NotImplemented, format!("{change}: the SysML Toolkit does not answer the features of the place: {e}"))),
            Ok(None) => Err(self.fail(Status::Refused, format!("{change}: the place has no feature that is, or redefines, the feature"))),
            Ok(Some(x)) => {
                let owned = self.model().owner(x) == Some(p);
                Ok(Some((p, x, owned)))
            }
        }
    }

    fn stage_create_value(&mut self, f: ElementRef, value: Value, is_default: Option<bool>, is_initial: Option<bool>, place: Option<ElementRef>) -> Result<(), Status> {
        match self.place_of(f, place, "createValue")? {
            None => self.stage_own_value(f, value, is_default, is_initial),
            Some((p, x, true)) => {
                // The place's own member: its value, as any feature's.
                self.open_edit()?.drop_override(p, f);
                self.stage_own_value(x, value, is_default, is_initial)
            }
            Some((p, x, false)) => {
                self.value_targets(&value)?;
                let mc = self.model().element_type(x).to_string();
                if usage_kind(&mc).is_none() {
                    return Err(self.fail(Status::NotImplemented, format!("createValue: a member redefining a {mc} is not written yet")));
                }
                // A new member: every kind can be written; omitted, bound.
                let kind = (is_default.unwrap_or(false), is_initial.unwrap_or(false));
                let edit = self.open_edit()?;
                edit.drop_override(p, f);
                edit.changes.push(Change::Override { place: p, feature: f, redefined: x, value, kind, qualified: false });
                Ok(())
            }
        }
    }

    /// A reference or a unit in a value must be a Feature (a FeatureReferenceExpression's referent).
    pub(crate) fn value_targets(&mut self, value: &Value) -> Result<(), Status> {
        for target in match value {
            Value::Quantity { unit, .. } => vec![*unit],
            Value::Reference(t) => vec![*t],
            _ => vec![],
        } {
            if !conforms(self.model(), target, "Feature") {
                let mc = self.model().element_type(target).to_string();
                return Err(self.fail(Status::Refused, format!("createValue: a value refers to a feature (a FeatureReferenceExpression's referent), not a {mc}")));
            }
        }
        Ok(())
    }

    fn stage_own_value(&mut self, f: ElementRef, value: Value, is_default: Option<bool>, is_initial: Option<bool>) -> Result<(), Status> {
        self.editable(f, "createValue")?;
        self.value_targets(&value)?;
        // The kind: as asked, else as the value replaced, else bound. The SysML Toolkit writes a value
        // replaced with the kind it had, and a new value bound; another kind it does not write yet.
        let r = self.model();
        let old = feature_value(r, f);
        let (old_default, old_initial) = match old {
            Some(fv) => (flag(r, fv, "isDefault"), flag(r, fv, "isInitial")),
            None => (false, false),
        };
        let want = (is_default.unwrap_or(old_default), is_initial.unwrap_or(old_initial));
        if want != (old_default, old_initial) {
            let kind = |d: bool, i: bool| match (d, i) {
                (false, false) => "bound (=)",
                (true, false) => "default (default =)",
                (false, true) => "initial (:=)",
                (true, true) => "default initial (default :=)",
            };
            let msg = match old {
                Some(_) => format!("createValue: the SysML Toolkit keeps the kind of the value it replaces, {}; it does not write it {} yet", kind(old_default, old_initial), kind(want.0, want.1)),
                None => format!("createValue: the SysML Toolkit writes a new value bound; it does not write one {} yet", kind(want.0, want.1)),
            };
            return Err(self.fail(Status::NotImplemented, msg));
        }
        let edit = self.open_edit()?;
        edit.drop_value_changes(f);
        edit.changes.push(Change::CreateValue { feature: f, value });
        Ok(())
    }

    fn stage_clear_value(&mut self, f: ElementRef, place: Option<ElementRef>) -> Result<(), Status> {
        let f = match self.place_of(f, place, "clearValue")? {
            None => f,
            Some((p, x, true)) => {
                self.open_edit()?.drop_override(p, f);
                x
            }
            Some((p, _, false)) => {
                // The place has no value of its own for the feature: nothing to clear, but a value
                // given to it earlier in this edit is dropped.
                self.open_edit()?.drop_override(p, f);
                return Ok(());
            }
        };
        self.editable(f, "clearValue")?;
        // A feature without a value of its own is left as it is: an earlier change of its value in this
        // edit is dropped, and nothing else is to do.
        let has_value = feature_value(self.model(), f).is_some();
        let edit = self.open_edit()?;
        edit.drop_value_changes(f);
        if has_value {
            edit.changes.push(Change::ClearValue { feature: f });
        }
        Ok(())
    }

    /// Remove an element of the model (an element the edit creates is taken back with discard).
    pub(crate) fn stage_remove(&mut self, h: Handle) -> Result<(), Status> {
        self.open_edit()?;
        let e = match self.target(h)? {
            Target::Pending(_) => {
                return Err(self.fail(Status::Refused, "remove: the element is one the edit creates; take it back with discard"))
            }
            Target::Live(e) => e,
        };
        self.editable(e, "remove")?;
        let edit = self.open_edit()?;
        if !edit.changes.iter().any(|c| matches!(c, Change::Remove { element } if *element == e)) {
            edit.changes.push(Change::Remove { element: e });
        }
        Ok(())
    }

    /// The references to an element written in the model: for each, the element that carries it (the
    /// relationship, or the membership of a feature reference) and the property it feeds, as JSON.
    pub(crate) fn references(&mut self, h: Handle) -> Result<String, Status> {
        let e = self.elem(h)?;
        let sites = self.model().references_to(e);
        let mut seen: HashSet<(ElementRef, String)> = HashSet::new();
        let mut out = Vec::new();
        for s in sites {
            if seen.insert((s.owner, s.kind.clone())) {
                let r = self.mint(s.owner);
                out.push(json!({"referrer": r, "property": s.kind}));
            }
        }
        Ok(Json::Array(out).to_string())
    }

    pub(crate) fn stage_rename(&mut self, e: ElementRef, name: String) -> Result<(), Status> {
        self.editable(e, "setDeclaredName")?;
        // An empty name is a name (KerML 8.2.2.3: `''`; declaredName : String [0..1] has no constraint against it);
        // the SysML Toolkit does not write one.
        if name.is_empty() {
            return Err(self.fail(Status::NotImplemented, "setDeclaredName: the SysML Toolkit does not write an empty name ('')"));
        }
        let r = self.model();
        if let Some(ns) = r.owner(e) {
            for m in r.owned_relationships(ns) {
                if !conforms(r, m, "Membership") {
                    continue;
                }
                let member = r.property(m, "memberElement").ok().and_then(|v| v["@id"].as_str().map(str::to_string));
                if member.as_deref() == Some(r.element_id(e).to_string().as_str()) {
                    continue;
                }
                for p in ["memberName", "memberShortName"] {
                    if r.property(m, p).ok().and_then(|v| v.as_str().map(str::to_string)).as_deref() == Some(name.as_str()) {
                        return Err(self.fail(Status::Refused, format!("setDeclaredName: another member of the owning namespace is named {name}")));
                    }
                }
            }
        }
        let edit = self.open_edit()?;
        edit.drop_renames(e);
        edit.changes.push(Change::Rename { element: e, name });
        Ok(())
    }
}

// ---------------------------------------------------------------- values as the toolkit's expressions

pub(crate) fn expr(kind: ExprKind) -> Expr {
    Expr { kind, span: Span::default() }
}

fn negated(neg: bool, e: Expr) -> Expr {
    if neg { expr(ExprKind::Unary { op: UnaryOp::Minus, operand: Box::new(e) }) } else { e }
}

pub(crate) fn number(n: &Number) -> Expr {
    match n {
        Number::Integer(t) => negated(t.starts_with('-'), expr(ExprKind::Literal(Literal::Integer(t.trim_start_matches('-').to_string())))),
        Number::Real(t) => negated(t.starts_with('-'), expr(ExprKind::Literal(Literal::Real(t.trim_start_matches('-').to_string())))),
    }
}

fn name_ref(spelling: &str) -> Expr {
    let segments = spelling
        .split("::")
        .map(|s| Name { value: s.trim_matches('\'').to_string(), span: Span::default() })
        .collect();
    expr(ExprKind::Ref(QualifiedName { is_global: false, segments, span: Span::default() }))
}

/// The value's text, as the SysML Toolkit's printer writes the expression for it, references spelled
/// from the feature by `minimal_spelling`.
fn value_text(t: &mut ToolkitSession, feature: ElementRef, v: &Value) -> Result<String, String> {
    Ok(print_expr_source(&value_expr(t, feature, v)?, Dialect::Sysml))
}

/// The value as the toolkit's expression node, references spelled from `from` by `minimal_spelling`.
pub(crate) fn value_expr(t: &mut ToolkitSession, from: ElementRef, v: &Value) -> Result<Expr, String> {
    let spell = |t: &mut ToolkitSession, target: ElementRef| {
        t.minimal_spelling(from, target).ok_or_else(|| "no spelling resolves to the element from where the value is written".to_string())
    };
    let e = match v {
        Value::Integer(n) => number(&Number::Integer(n.clone())),
        Value::Real(n) => number(&Number::Real(n.clone())),
        Value::Boolean(b) => expr(ExprKind::Literal(Literal::Bool(*b))),
        Value::String(s) => expr(ExprKind::Literal(Literal::String(s.clone()))),
        Value::Null => expr(ExprKind::Null),
        Value::Quantity { number: n, unit } => {
            let is_expression = {
                let r = t.resolved();
                let mc = r.element_type(*unit).to_string();
                sysmlv2_model::json::metaclass_conforms(&mc, "Expression")
            };
            let u = if is_expression { unit_expr(t, from, *unit)? } else { name_ref(&spell(t, *unit)?) };
            expr(ExprKind::Bracket { target: Box::new(number(n)), arg: Box::new(u) })
        }
        Value::Reference(target) => name_ref(&spell(t, *target)?),
    };
    Ok(e)
}

/// A unit written as an expression of units (`m / s`, `m / s ^ 2`), as findQuantity reads it: the same
/// expression in the toolkit's syntax, each unit spelled from `from` by `minimal_spelling`.
fn unit_expr(t: &mut ToolkitSession, from: ElementRef, e: ElementRef) -> Result<Expr, String> {
    let (mc, operator, parts, value) = {
        let r = t.resolved();
        let mc = r.element_type(e).to_string();
        let props = r.element_properties(e);
        let operator = props.get("operator").and_then(|o| o.as_str()).map(str::to_string);
        let value = props.get("value").cloned();
        let prop = if mc == "FeatureReferenceExpression" { "referent" } else { "argument" };
        let parts = match r.property(e, prop) {
            Ok(v) => elements(r, &v),
            Err(_) => Vec::new(),
        };
        (mc, operator, parts, value)
    };
    match mc.as_str() {
        "FeatureReferenceExpression" => {
            let x = *parts.first().ok_or_else(|| "a unit's reference has no referent".to_string())?;
            let s = t
                .minimal_spelling(from, x)
                .ok_or_else(|| "no spelling resolves to the unit from where the value is written".to_string())?;
            Ok(name_ref(&s))
        }
        "LiteralInteger" | "LiteralRational" => {
            let v = value.unwrap_or(Json::Null);
            let text = v.as_str().map(str::to_string).unwrap_or_else(|| v.to_string());
            Ok(number(&if mc == "LiteralInteger" { Number::Integer(text) } else { Number::Real(text) }))
        }
        "OperatorExpression" => {
            let op = operator.unwrap_or_default();
            match (parts.as_slice(), op.as_str()) {
                ([a], "-" | "+") => {
                    let operand = unit_expr(t, from, *a)?;
                    let op = if op == "-" { UnaryOp::Minus } else { UnaryOp::Plus };
                    Ok(expr(ExprKind::Unary { op, operand: Box::new(operand) }))
                }
                ([a, b], "*" | "/" | "^" | "**") => {
                    let op = match op.as_str() {
                        "*" => BinaryOp::Mul,
                        "/" => BinaryOp::Div,
                        "^" => BinaryOp::Caret,
                        _ => BinaryOp::Pow,
                    };
                    let lhs = unit_expr(t, from, *a)?;
                    let rhs = unit_expr(t, from, *b)?;
                    Ok(expr(ExprKind::Binary { op, lhs: Box::new(lhs), rhs: Box::new(rhs) }))
                }
                _ => Err(format!("a unit written with the operator '{op}' is not written")),
            }
        }
        _ => Err(format!("a unit written as a {mc} is not written")),
    }
}

/// How a new member of `place` names the feature it redefines: by its name when that name picks it out
/// among `place`'s features (a redefined feature's name resolves in the general types), else as
/// `minimal_spelling` spells it. `qualified`: by its full qualified name, which no lookup can take
/// elsewhere (the fallback when the toolkit resolved the shorter spelling to another feature).
fn redefined_spelling(t: &mut ToolkitSession, place: ElementRef, x: ElementRef, qualified: bool) -> Result<Vec<String>, String> {
    let r = t.resolved();
    if qualified {
        let q = r.element_qualified_name(x).ok_or_else(|| "the redefined feature has no qualified name".to_string())?;
        return Ok(q.split("::").map(|seg| seg.trim_matches('\'').to_string()).collect());
    }
    if let Some(n) = name_of(r, x) {
        let feats = r.property(place, "feature").map(|v| elements(r, &v)).unwrap_or_default();
        let same: Vec<ElementRef> = feats.into_iter().filter(|&y| name_of(r, y).as_deref() == Some(n.as_str())).collect();
        if same == [x] {
            return Ok(vec![n]);
        }
    }
    let s = t.minimal_spelling(place, x).ok_or_else(|| "no spelling resolves to the redefined feature from the place".to_string())?;
    Ok(s.split("::").map(|seg| seg.trim_matches('\'').to_string()).collect())
}

/// The notation of the file `e` is written in: KerML for a `.kerml` file, else SysML.
pub(crate) fn dialect_of(t: &mut ToolkitSession, e: ElementRef) -> Dialect {
    let u = t.resolved().unit_of(e);
    let name = t.units().find(|(i, _, _)| *i == u).map(|(_, n, _)| n.to_string()).unwrap_or_default();
    if name.ends_with(".kerml") { Dialect::Kerml } else { Dialect::Sysml }
}

/// A new member of `place` that redefines `x` with the value, as the toolkit's printer writes it.
fn override_text(t: &mut ToolkitSession, place: ElementRef, x: ElementRef, v: &Value, kind: (bool, bool), qualified: bool) -> Result<String, String> {
    let mc = t.resolved().element_type(x);
    let keyword = usage_kind(mc).ok_or_else(|| format!("a member redefining a {mc} is not written yet"))?;
    let segments = redefined_spelling(t, place, x, qualified)?;
    let value = value_expr(t, place, v)?;
    let dialect = dialect_of(t, place);
    let target = TargetRef::Name(QualifiedName {
        is_global: false,
        segments: segments.into_iter().map(|s| Name { value: s, span: Span::default() }).collect(),
        span: Span::default(),
    });
    let usage = Usage {
        prefix: UsagePrefix::default(),
        kind: keyword,
        declaration: FeatureDeclaration { specializations: vec![FeatureSpecialization::Redefines(vec![target])], ..Default::default() },
        detail: UsageDetail::default(),
        value: Some(Box::new(ValueClause {
            kind: match kind {
                (false, false) => ValueKind::Bound,
                (true, false) => ValueKind::Default,
                (false, true) => ValueKind::Initial,
                (true, true) => ValueKind::DefaultInitial,
            },
            expr: value,
        })),
        is_parallel: false,
        body: None,
    };
    let unit = SourceUnit {
        dialect,
        members: vec![Member { visibility: None, leading_then: false, leading_then_multiplicity: None, kind: MemberKind::Usage(usage), span: Span::default() }],
    };
    Ok(print_source(&unit).trim_end().to_string())
}

// ---------------------------------------------------------------- the change map (stand-in)

/// A span carried through a unit's edits: `None` when an edit rewrites part of it, or all of it; the
/// flag says whether an edit falls inside it. With `whole`, an edit that replaces exactly the span
/// carries it to the replacement: a reference site whose text is rewritten (a rename of what it
/// names) is still the same site. A declaration replaced whole is not the same declaration.
fn map_span(span: Span, edits: &[&AppliedSplice], whole: bool) -> Option<(Span, bool)> {
    let (s, e) = (span.start, span.end);
    let (mut ds, mut de, mut touched) = (0i64, 0i64, false);
    for sp in edits {
        let (a, b) = (sp.start, sp.end);
        let d = sp.text.len() as i64 - (b - a) as i64;
        if a == b {
            if a <= s {
                ds += d;
                de += d;
            } else if a < e {
                de += d;
                touched = true;
            }
            continue;
        }
        if b <= s {
            ds += d;
            de += d;
        } else if a >= e {
        } else if a >= s && b <= e && !(a == s && b == e) {
            de += d;
            touched = true;
        } else if whole && a == s && b == e {
            de += d;
            touched = true;
        } else {
            return None;
        }
    }
    Some((Span { start: (s as i64 + ds) as u32, end: (e as i64 + de) as u32 }, touched))
}

fn children(r: &mut ResolvedModel, e: ElementRef) -> Vec<ElementRef> {
    let mut out = r.owned_relationships(e);
    if let Ok(Json::Array(a)) = r.property(e, "ownedRelatedElement") {
        for x in a {
            if let Some(c) = x.get("@id").and_then(|v| v.as_str()).and_then(|id| r.element_by_id(id)) {
                out.push(c);
            }
        }
    }
    out
}

/// The element and everything it owns, at any depth.
fn subtree(r: &mut ResolvedModel, e: ElementRef) -> Vec<ElementRef> {
    let mut out = vec![e];
    let mut i = 0;
    while i < out.len() {
        let x = out[i];
        for c in children(r, x) {
            if !out.contains(&c) {
                out.push(c);
            }
        }
        i += 1;
    }
    out
}

/// What a removal of `e` removes: its subtree, and the relationship that owns it when that owns only it
/// (the membership that declares it).
fn removed_with(r: &mut ResolvedModel, e: ElementRef) -> Vec<ElementRef> {
    let mut out = subtree(r, e);
    let owning = match r.property(e, "owningRelationship") {
        Ok(v) => elements(r, &v).into_iter().next(),
        Err(_) => None,
    };
    if let Some(o) = owning {
        let owned = r.property(o, "ownedRelatedElement").map(|v| elements(r, &v)).unwrap_or_default();
        if owned.len() == 1 {
            out.push(o);
        }
    }
    out
}

fn describe(r: &mut ResolvedModel, e: ElementRef) -> String {
    r.element_qualified_name(e).unwrap_or_else(|| r.element_type(e).to_string())
}

fn owning_membership(r: &mut ResolvedModel, e: ElementRef) -> Option<ElementRef> {
    match r.derived(e, "owningMembership") {
        Derived::Value(v) => v.element(),
        _ => None,
    }
}

/// The correspondence across a change, from the model before it (`r0`) to the model after it (`r1`),
/// given the change's text edits by unit index. Anchors, in order:
/// - a declaration (an element with a member extent): its extent carried through the edits, to the new
///   element with that extent and the same metaclass;
/// - the root namespace of a unit, by unit;
/// - in a declaration whose header no edit touched (edits only in its body or its name), the header's
///   children that are not members, one to one by metaclass, in order;
/// - inside a declaration whose text no edit touched (or a kept header), the owned structure, one to
///   one in order, as long as the metaclasses agree;
/// - a relationship carrying a reference: its reference site carried through the edits, to the new
///   site of the same kind, if of the same metaclass;
/// - a membership: with its member.
/// Everything else has no counterpart: it is removed. Every pair keeps the metaclass, and no new element
/// is the counterpart of two old ones.
fn correspond(r0: &mut ResolvedModel, r1: &mut ResolvedModel, edits: &HashMap<usize, Vec<&AppliedSplice>>) -> HashMap<ElementRef, ElementRef> {
    let mut map: HashMap<ElementRef, ElementRef> = HashMap::new();
    let none: Vec<&AppliedSplice> = Vec::new();
    let olds: Vec<ElementRef> = r0.user_elements().collect();
    let news: Vec<ElementRef> = r1.user_elements().collect();
    let mut by_extent: HashMap<(usize, u32, u32, &'static str), Vec<ElementRef>> = HashMap::new();
    for &n in &news {
        if let Some((u, sp)) = r1.member_extent(n) {
            by_extent.entry((u, sp.start, sp.end, r1.element_type(n))).or_default().push(n);
        }
    }
    let mut untouched: Vec<(ElementRef, ElementRef)> = Vec::new();
    let mut declared: Vec<(ElementRef, ElementRef)> = Vec::new();
    for &o in &olds {
        let Some((u, sp)) = r0.member_extent(o) else { continue };
        if let Some((m, touched)) = map_span(sp, edits.get(&u).unwrap_or(&none), false) {
            if let Some(v) = by_extent.get(&(u, m.start, m.end, r0.element_type(o))) {
                if v.len() == 1 {
                    map.insert(o, v[0]);
                    declared.push((o, v[0]));
                    if !touched {
                        untouched.push((o, v[0]));
                    }
                }
            }
        }
    }
    let roots = |r: &mut ResolvedModel, es: &[ElementRef]| -> HashMap<usize, Vec<ElementRef>> {
        let mut m: HashMap<usize, Vec<ElementRef>> = HashMap::new();
        for &e in es {
            if r.owner(e).is_none() && r.element_type(e) == "Namespace" {
                m.entry(r.unit_of(e)).or_default().push(e);
            }
        }
        m
    };
    let (ro, rn) = (roots(r0, &olds), roots(r1, &news));
    for (u, os) in &ro {
        if let (1, Some(ns)) = (os.len(), rn.get(u)) {
            if ns.len() == 1 {
                map.insert(os[0], ns[0]);
            }
        }
    }
    // Kept headers: edits only in the body, or in the name token.
    let mut header_kept: Vec<(ElementRef, ElementRef)> = Vec::new();
    for &(o, n) in &declared {
        let Some((u, ext)) = r0.member_extent(o) else { continue };
        let members = r0.owned_members(o);
        let header_end = members.iter().filter_map(|&m| r0.member_extent(m)).filter(|(mu, _)| *mu == u).map(|(_, s)| s.start).min().unwrap_or(ext.end);
        let name = r0.declaration_site(o).map(|(_, s)| s);
        let header_edited = edits.get(&u).unwrap_or(&none).iter().any(|sp| {
            let inside = sp.start >= ext.start && sp.end <= ext.end;
            let in_name = name.is_some_and(|nm| sp.start >= nm.start && sp.end <= nm.end);
            inside && sp.start < header_end && !in_name
        });
        if !header_edited {
            header_kept.push((o, n));
        }
    }
    let mut mapped_new: HashSet<ElementRef> = map.values().copied().collect();
    for (o, n) in header_kept {
        let header_children = |r: &mut ResolvedModel, x: ElementRef, exclude: &dyn Fn(ElementRef) -> bool| -> BTreeMap<&'static str, Vec<ElementRef>> {
            let members: HashSet<ElementRef> = r.owned_members(x).into_iter().collect();
            let mut g: BTreeMap<&'static str, Vec<ElementRef>> = BTreeMap::new();
            for c in children(r, x) {
                let is_member_rel = matches!(r.derived(c, "ownedMemberElement"), Derived::Value(v) if v.element().is_some_and(|m| members.contains(&m) && r.member_extent(m).is_some()));
                if !is_member_rel && !exclude(c) {
                    g.entry(r.element_type(c)).or_default().push(c);
                }
            }
            g
        };
        let go = header_children(r0, o, &|c| map.contains_key(&c));
        let gn = header_children(r1, n, &|c| mapped_new.contains(&c));
        for (ty, os) in go {
            if let Some(ns) = gn.get(ty) {
                if ns.len() == os.len() {
                    for (a, b) in os.into_iter().zip(ns.iter().copied()) {
                        mapped_new.insert(b);
                        map.insert(a, b);
                        untouched.push((a, b));
                    }
                }
            }
        }
    }
    let mut stack = untouched;
    while let Some((o, n)) = stack.pop() {
        let (co, cn) = (children(r0, o), children(r1, n));
        if co.len() != cn.len() {
            continue;
        }
        for (a, b) in co.into_iter().zip(cn) {
            if r0.element_type(a) != r1.element_type(b) {
                continue;
            }
            if !map.contains_key(&a) && !mapped_new.contains(&b) {
                map.insert(a, b);
                mapped_new.insert(b);
            }
            stack.push((a, b));
        }
    }
    let mut sites1: HashMap<(usize, u32, u32, String), Vec<ElementRef>> = HashMap::new();
    for s in r1.reference_sites() {
        sites1.entry((s.unit, s.span.start, s.span.end, s.kind.clone())).or_default().push(s.owner);
    }
    let sites0: Vec<_> = r0.reference_sites().iter().map(|s| (s.unit, s.span, s.kind.clone(), s.owner)).collect();
    for (u, sp, k, owner) in sites0 {
        if map.contains_key(&owner) {
            continue;
        }
        if let Some((m, _)) = map_span(sp, edits.get(&u).unwrap_or(&none), true) {
            if let Some(v) = sites1.get(&(u, m.start, m.end, k)) {
                if v.len() == 1 && r0.element_type(owner) == r1.element_type(v[0]) && !mapped_new.contains(&v[0]) {
                    map.insert(owner, v[0]);
                    mapped_new.insert(v[0]);
                }
            }
        }
    }
    let pairs: Vec<(ElementRef, ElementRef)> = map.iter().map(|(o, n)| (*o, *n)).collect();
    for (o, n) in pairs {
        if let (Some(mo), Some(mn)) = (owning_membership(r0, o), owning_membership(r1, n)) {
            if !map.contains_key(&mo) && !mapped_new.contains(&mn) && r0.element_type(mo) == r1.element_type(mn) {
                map.insert(mo, mn);
                mapped_new.insert(mn);
            }
        }
    }
    map
}

// ---------------------------------------------------------------- check and commit

/// What a batch did, in a copy of the session: the copy after it, the change map from the session's
/// elements to the copy's, and the report's parts.
struct Committed {
    copy: ToolkitSession,
    map: HashMap<ElementRef, ElementRef>,
    removed: Vec<ElementRef>,
    created: Vec<ElementRef>,
    edits: Vec<Json>,
    findings: Vec<Json>,
    /// The element created for each creation record, by its index.
    pending: HashMap<usize, ElementRef>,
}

/// Where an element is found in a copy of the session: its declaration's extent and metaclass, or, for a
/// unit's root namespace, its unit.
#[derive(Clone, Copy, PartialEq, Eq, Hash)]
enum Anchor {
    Extent(usize, u32, u32, &'static str),
    Root(usize),
}

fn anchor_of(r: &mut ResolvedModel, e: ElementRef) -> Option<Anchor> {
    if let Some((u, sp)) = r.member_extent(e) {
        return Some(Anchor::Extent(u, sp.start, sp.end, r.element_type(e)));
    }
    if r.owner(e).is_none() && r.element_type(e) == "Namespace" {
        return Some(Anchor::Root(r.unit_of(e)));
    }
    None
}

fn finding_key(f: &CheckFinding) -> (String, String, String) {
    (f.code.unwrap_or("").to_string(), format!("{:?}", f.severity), f.message.clone())
}

impl Session {
    /// Apply the open edit's changes in a copy of the session, and pair the session's elements with the
    /// copy's. The session is unchanged. A refusal leaves the edit as it was.
    fn commit_batch(&mut self) -> Result<Committed, Status> {
        let changes = match &self.edit {
            Some(e) => e.changes.clone(),
            None => return Err(self.fail(Status::InvalidArg, "no edit is open: begin one first")),
        };
        self.commit_changes(changes, true, false)
    }

    /// `commit_batch` for these changes. A new member names the feature it redefines by its name; where
    /// the toolkit resolves that name to another feature, the batch is tried once more (`may_retry`)
    /// with the member naming it by its qualified name. The references written in the elements the edit
    /// creates are spelled by `minimal_spelling`; where one resolves to another element, the batch is tried
    /// once more with them qualified (`qualified_refs`).
    fn commit_changes(&mut self, changes: Vec<Change>, may_retry: bool, qualified_refs: bool) -> Result<Committed, Status> {
        // The creation records, as text: those a live element owns, each with what it owns in turn.
        let recs: Vec<Creation> = self.edit.as_ref().map(|e| e.creations.clone()).unwrap_or_default();
        let mut writes = Vec::new();
        for (i, c) in recs.iter().enumerate() {
            let Target::Live(o) = c.owner else { continue };
            let fold = Fold { recs: &recs, qualified: qualified_refs };
            match fold.root(&mut self.inner, o, i) {
                Ok(w) => writes.push(w),
                Err((st, msg)) => return Err(self.fail(st, msg)),
            }
        }
        // The values' texts, read on the session before the change.
        let mut texts: HashMap<usize, String> = HashMap::new();
        for (i, c) in changes.iter().enumerate() {
            let text = match c {
                Change::CreateValue { feature, value } => value_text(&mut self.inner, *feature, value),
                Change::Override { place, redefined, value, kind, qualified, .. } => {
                    override_text(&mut self.inner, *place, *redefined, value, *kind, *qualified)
                }
                Change::Retarget { to: to @ Target::Pending(_), via: Some((f, _)), .. } => {
                    let fold = Fold { recs: &recs, qualified: qualified_refs };
                    match fold.spelling(&mut self.inner, *f, *to) {
                        Ok(segs) => {
                            let d = dialect_of(&mut self.inner, *f);
                            texts.insert(i, qname_text(segs, d));
                            continue;
                        }
                        Err((st, msg)) => return Err(self.fail(st, format!("set: {msg}"))),
                    }
                }
                _ => continue,
            };
            match text {
                Ok(t) => {
                    texts.insert(i, t);
                }
                Err(e) => return Err(self.fail(Status::NotImplemented, format!("createValue: {e}"))),
            }
        }
        // The removals. One inside an element the edit also removes is part of that removal. Then the
        // consistency the contract asks: no reference from an element that stays to one that goes (the
        // cleanup's changes, before the removals in the batch, may have retargeted it, replaced the value
        // that held it, or removed what carried it).
        let mut changes = changes;
        let removals: Vec<ElementRef> = changes.iter().filter_map(|c| match c { Change::Remove { element } => Some(*element), _ => None }).collect();
        if !removals.is_empty() {
            let mut gone_of: HashMap<ElementRef, Vec<ElementRef>> = HashMap::new();
            for &e in &removals {
                let g = removed_with(self.model(), e);
                gone_of.insert(e, g);
            }
            let nested: HashSet<ElementRef> = removals.iter().copied().filter(|&e| removals.iter().any(|&o| o != e && gone_of[&o].contains(&e))).collect();
            changes.retain(|c| !matches!(c, Change::Remove { element } if nested.contains(element)));
            let gone: HashSet<ElementRef> = removals.iter().filter(|e| !nested.contains(e)).flat_map(|e| gone_of[e].iter().copied()).collect();
            // What the batch rewrites anyway: a value replaced or cleared, a reference retargeted.
            let mut rewritten: HashSet<ElementRef> = HashSet::new();
            let mut retargeted: HashSet<(usize, u32, u32, String)> = HashSet::new();
            for c in &changes {
                match c {
                    Change::CreateValue { feature, .. } | Change::ClearValue { feature } => {
                        if let Some(fv) = feature_value(self.model(), *feature) {
                            let s = subtree(self.model(), fv);
                            rewritten.extend(s);
                        }
                    }
                    Change::Retarget { site: (u, sp, kind), .. } => {
                        retargeted.insert((*u, sp.start, sp.end, kind.clone()));
                    }
                    _ => {}
                }
            }
            let mut left: Vec<(ElementRef, ElementRef, String)> = Vec::new();
            for &x in &gone {
                for s in self.model().references_to(x) {
                    if gone.contains(&s.owner) || rewritten.contains(&s.owner) || retargeted.contains(&(s.unit, s.span.start, s.span.end, s.kind.clone())) {
                        continue;
                    }
                    left.push((x, s.owner, s.kind.clone()));
                }
            }
            if let Some((x, by, kind)) = left.into_iter().next() {
                let r = self.model();
                let (xs, bys) = (describe(r, x), describe(r, by));
                let owner = r.owner(by).map(|o| describe(r, o)).unwrap_or_default();
                return Err(self.fail(Status::Refused, format!("remove: {xs} is still referred to, by the {kind} of a {bys} in {owner}; a cleanup removes or changes what refers to it")));
            }
            // A relationship is removed with the declaration that writes it; on its own, not yet.
            for &e in removals.iter().filter(|e| !nested.contains(e)) {
                if anchor_of(self.model(), e).is_none() {
                    let what = describe(self.model(), e);
                    return Err(self.fail(Status::NotImplemented, format!("remove: the SysML Toolkit removes a {what} only with the member declaration that writes it")));
                }
            }
        }
        // The new members of one place go in together: the toolkit takes one insertion per declaration. The
        // members written for values come first, then the new elements.
        let mut inserts: Vec<(ElementRef, Vec<String>)> = Vec::new();
        let mut skip: HashMap<ElementRef, usize> = HashMap::new();
        fn push(inserts: &mut Vec<(ElementRef, Vec<String>)>, p: ElementRef, text: String) {
            match inserts.iter_mut().find(|(q, _)| *q == p) {
                Some((_, v)) => v.push(text),
                None => inserts.push((p, vec![text])),
            }
        }
        for (i, c) in changes.iter().enumerate() {
            if let Change::Override { place, .. } = c {
                push(&mut inserts, *place, texts[&i].clone());
                *skip.entry(*place).or_default() += 1;
            }
        }
        for w in &writes {
            if let Write::Insert { owner, text } = w {
                push(&mut inserts, *owner, text.clone());
            }
        }
        // Where each element the batch writes to is found in the copy: by its declaration's extent (a unit's
        // root namespace by its unit), a library element by its id.
        let mut need: Vec<ElementRef> = Vec::new();
        for c in &changes {
            match c {
                Change::CreateValue { feature, .. } | Change::ClearValue { feature } => need.push(*feature),
                Change::Rename { element, .. } | Change::CommentBody { element, .. } | Change::Remove { element } => need.push(*element),
                Change::Override { .. } => {}
                Change::Retarget { to, via, .. } => {
                    if let Target::Live(x) = to {
                        need.push(*x);
                    }
                    if let Some((f, _)) = via {
                        need.push(*f);
                    }
                }
            }
        }
        for w in &writes {
            if let Write::SetType { feature, .. } | Write::SetValue { feature, .. } = w {
                need.push(*feature);
            }
        }
        need.extend(inserts.iter().map(|(p, _)| *p));
        let mut keys: HashMap<ElementRef, Result<Anchor, String>> = HashMap::new();
        for e in need {
            if keys.contains_key(&e) {
                continue;
            }
            let r = self.model();
            if is_library(r, e) {
                let id = r.element_id(e).to_string();
                keys.insert(e, Err(id));
                continue;
            }
            match anchor_of(r, e) {
                Some(a) => {
                    keys.insert(e, Ok(a));
                }
                None => return Err(self.fail(Status::NotImplemented, "an element without a declaration of its own in the text is not edited yet")),
            }
        }
        let units: Vec<(String, String)> = self.inner.units().map(|(_, n, t)| (n.to_string(), t.to_string())).collect();
        let before = self.inner.check_findings();
        // The copy: the same units, the same library.
        let mut copy = match ToolkitSession::from_sources_with_library(units, self.library.clone()) {
            Ok(c) => c,
            Err(e) => return Err(self.fail(Status::Internal, format!("a copy of the session for the edit: {e}"))),
        };
        copy.resolved().set_closure_policy(ClosurePolicy::Closure { include_implied: true });
        let mut by_anchor: HashMap<Anchor, Vec<ElementRef>> = HashMap::new();
        {
            let r = copy.resolved();
            let users: Vec<ElementRef> = r.user_elements().collect();
            for e in users {
                if let Some(a) = anchor_of(r, e) {
                    by_anchor.entry(a).or_default().push(e);
                }
            }
        }
        let mut cp: HashMap<ElementRef, ElementRef> = HashMap::new();
        for (e, k) in &keys {
            let found = match k {
                Ok(a) => by_anchor.get(a).filter(|v| v.len() == 1).map(|v| v[0]),
                Err(id) => copy.resolved().element_by_id(id),
            };
            match found {
                Some(x) => {
                    cp.insert(*e, x);
                }
                None => return Err(self.fail(Status::Internal, "an element of the edit has no single counterpart in the session's copy")),
            }
        }
        let mut sites = HashMap::new();
        for (i, c) in changes.iter().enumerate() {
            if let Change::Retarget { site: (u, sp, kind), to: Target::Live(_), .. } = c {
                let found = copy
                    .resolved()
                    .reference_sites()
                    .iter()
                    .find(|s| s.unit == *u && s.span.start == sp.start && s.span.end == sp.end && s.kind == *kind)
                    .cloned();
                match found {
                    Some(s) => {
                        sites.insert(i, s);
                    }
                    None => return Err(self.fail(Status::Internal, "a reference of the edit has no counterpart in the session's copy")),
                }
            }
        }
        let report = {
            let mut b = copy.edit();
            for (i, c) in changes.iter().enumerate() {
                match c {
                    Change::CreateValue { feature, .. } => {
                        b.set_feature_value(cp[feature], &texts[&i]);
                    }
                    Change::ClearValue { feature } => {
                        b.remove_feature_value(cp[feature]);
                    }
                    Change::Rename { element, name } => {
                        b.rename(cp[element], name);
                    }
                    Change::CommentBody { element, body } => {
                        b.set_comment_body(cp[element], body);
                    }
                    Change::Remove { element } => {
                        b.remove(cp[element]);
                    }
                    Change::Override { .. } => {}
                    Change::Retarget { to, via, .. } => match (to, via) {
                        (Target::Live(x), _) => {
                            b.retarget(sites[&i].clone(), cp[x]);
                        }
                        (Target::Pending(_), Some((f, "type"))) => {
                            b.set_feature_type(cp[f], &texts[&i]);
                        }
                        (Target::Pending(_), Some((f, _))) => {
                            b.set_redefined_feature(cp[f], &texts[&i]);
                        }
                        (Target::Pending(_), None) => {}
                    },
                }
            }
            for w in &writes {
                match w {
                    Write::SetType { feature, text } => {
                        b.set_feature_type(cp[feature], text);
                    }
                    Write::SetValue { feature, text } => {
                        b.set_feature_value(cp[feature], text);
                    }
                    Write::Insert { .. } => {}
                }
            }
            for (p, ts) in &inserts {
                b.insert_member(cp[p], &ts.join("\n"));
            }
            b.commit()
        };
        let report = match report {
            Ok(r) => r,
            // A new member that redefines a feature takes the feature's name in its place: a reference
            // there, or in what specializes the place, that named the feature now names the member, as
            // redefinition makes it (KerML 8.3.3.3.8). The contract allows it (no reference is left
            // unresolved); the SysML Toolkit refuses any reference that changes its target.
            Err(e @ TransformError::SemanticIdentity { .. }) if changes.iter().any(|c| matches!(c, Change::Override { .. })) => {
                return Err(self.fail(
                    Status::NotImplemented,
                    format!("createValue: references to the feature come to name the member that redefines it, and the SysML Toolkit refuses a reference that changes its target: {e}"),
                ))
            }
            // The member text is the toolkit's own printer's: where its parser does not take it back, the
            // backend cannot make the change.
            Err(e @ TransformError::InvalidMember { .. }) => {
                return Err(self.fail(Status::NotImplemented, format!("the SysML Toolkit does not parse the members written for the edit: {e}")))
            }
            // What the text cannot say, or the toolkit cannot write: a reference to an element without a
            // name, a change to an element not written so as to allow it, a body with `*/`, an empty name
            // (`''` is a valid name), text written for a value, a type or a redefined feature that does not
            // parse (the binding writes it from data), the toolkit's own output that does not parse, a
            // reference the toolkit cannot spell so that it reaches its target or that another change makes
            // name another element in the text (in the model, a change replaces one link and leaves the
            // others). The change is valid; this backend does not make it.
            Err(
                e @ (TransformError::AnonymousTarget(_)
                | TransformError::SemanticIdentity { .. }
                | TransformError::NewUnresolvedReferences { .. }
                | TransformError::InvalidName(_)
                | TransformError::InvalidExpression { .. }
                | TransformError::InvalidType { .. }
                | TransformError::InvalidRedefinitionTarget { .. }
                | TransformError::NotDeclared(_)
                | TransformError::NoExtent(_)
                | TransformError::NoEditableValue(_)
                | TransformError::NoRedefinition(_)
                | TransformError::NoCommentBody(_)
                | TransformError::AmbiguousTyping(_)
                | TransformError::InvalidCommentBody { .. }
                | TransformError::ReparseFailed { .. }
                | TransformError::OverlappingEdits { .. }),
            ) => return Err(self.fail(Status::NotImplemented, format!("the SysML Toolkit cannot write the edit: {e}"))),
            Err(e) => return Err(self.fail(Status::Refused, format!("the SysML Toolkit refuses the edit: {e}"))),
        };
        // The findings the commit introduced: those after it that were not there before.
        let mut was: HashMap<(String, String, String), usize> = HashMap::new();
        for f in &before {
            *was.entry(finding_key(f)).or_default() += 1;
        }
        let mut findings = Vec::new();
        for f in copy.check_findings() {
            let k = finding_key(&f);
            match was.get_mut(&k) {
                Some(n) if *n > 0 => *n -= 1,
                _ => findings.push(json!({"rule": k.0, "element": Json::Null, "message": f.message, "severity": k.1})),
            }
        }
        let unit_index: HashMap<String, usize> = self.inner.units().map(|(i, n, _)| (n.to_string(), i)).collect();
        let mut by_unit: HashMap<usize, Vec<&AppliedSplice>> = HashMap::new();
        let mut edits = Vec::new();
        for sp in &report.splices {
            if let Some(&u) = unit_index.get(&sp.unit) {
                by_unit.entry(u).or_default().push(sp);
            }
            edits.push(json!({"file": sp.unit, "start": sp.start, "end": sp.end, "text": sp.text}));
        }
        let map = correspond(self.inner.resolved(), copy.resolved(), &by_unit);
        let olds: Vec<ElementRef> = self.model().user_elements().collect();
        let removed = olds.into_iter().filter(|o| !map.contains_key(o)).collect();
        let images: HashSet<ElementRef> = map.values().copied().collect();
        let news: Vec<ElementRef> = copy.resolved().user_elements().collect();
        let created: Vec<ElementRef> = news.into_iter().filter(|n| !images.contains(n)).collect();
        // Each new member must redefine the feature its place saw: the spelling written resolved to it.
        let mut misses: Vec<(usize, String)> = Vec::new();
        for (i, c) in changes.iter().enumerate() {
            let Change::Override { place, redefined, .. } = c else { continue };
            let x1 = match map.get(redefined) {
                Some(&x) => Some(x),
                None if is_library(self.inner.resolved(), *redefined) => {
                    let id = self.inner.resolved().element_id(*redefined).to_string();
                    copy.resolved().element_by_id(&id)
                }
                None => None,
            };
            let (ok, written) = match (map.get(place).copied(), x1) {
                (Some(p1), Some(x1)) => {
                    let r = copy.resolved();
                    let mine: Vec<ElementRef> = created.iter().copied().filter(|&g| r.owner(g) == Some(p1) && conforms(r, g, "Feature")).collect();
                    let ok = mine.iter().any(|&g| all_redefined(r, g).contains(&x1));
                    let mut written: Vec<String> = Vec::new();
                    for g in mine {
                        for x in all_redefined(r, g).into_iter().skip(1) {
                            written.push(r.element_qualified_name(x).unwrap_or_else(|| r.element_type(x).to_string()));
                        }
                    }
                    (ok, written)
                }
                _ => (false, Vec::new()),
            };
            if !ok {
                let want = self.inner.resolved().element_qualified_name(*redefined).unwrap_or_default();
                let got = if written.is_empty() { "nothing".to_string() } else { written.join(", ") };
                misses.push((i, format!("createValue: the SysML Toolkit lists {want} among the place's features, but the member written for it redefines {got}")));
            }
        }
        if !misses.is_empty() {
            // The toolkit lists the feature among the place's features but resolves its name to something
            // else (as a variant's name lookup, which does not follow the variant's implied
            // specialization). Once more with the qualified spelling; failing that, the contract allows
            // the value and this backend cannot write it.
            let unqualified: Vec<usize> = misses.iter().map(|(i, _)| *i).filter(|&i| matches!(changes[i], Change::Override { qualified: false, .. })).collect();
            if may_retry && !unqualified.is_empty() {
                let mut again = changes.clone();
                for i in unqualified {
                    if let Change::Override { qualified, .. } = &mut again[i] {
                        *qualified = true;
                    }
                }
                return self.commit_changes(again, false, qualified_refs);
            }
            return Err(self.fail(Status::NotImplemented, misses.swap_remove(0).1));
        }
        // Each record's element, and what the edit gave it, read back.
        let mut pending: HashMap<usize, ElementRef> = HashMap::new();
        if !recs.is_empty() {
            match match_created(self.inner.resolved(), copy.resolved(), &recs, &map, &created, &skip) {
                Ok(v) => pending.extend(v.into_iter().enumerate()),
                Err(m) if m.end && !qualified_refs => return self.commit_changes(changes, may_retry, true),
                Err(m) => return Err(self.fail(Status::NotImplemented, format!("new elements: {}", m.message))),
            }
        }
        // A body set reads back as the body given (KerML 8.2.3.3.2 keeps the white space before `*/`).
        for c in &changes {
            let Change::CommentBody { element, body } = c else { continue };
            let got = map.get(element).and_then(|&e1| copy.resolved().property(e1, "body").ok()).and_then(|v| v.as_str().map(str::to_string));
            if got.as_deref() != Some(body.as_str()) {
                let got = got.map_or("nothing".to_string(), |g| format!("{g:?}"));
                return Err(self.fail(
                    Status::NotImplemented,
                    format!("set: the SysML Toolkit writes the body so that it reads back as {got}, not {body:?} (KerML 8.2.3.3.2 keeps the white space before `*/` in the body)"),
                ));
            }
        }
        // A reference respelled with the name of a new element names it.
        for c in &changes {
            let Change::Retarget { end, to: Target::Pending(j), via: Some((f, _)), relationship, .. } = c else { continue };
            let mc = self.inner.resolved().element_type(*relationship);
            let (Some(&f1), Some(&w)) = (map.get(f), pending.get(j)) else {
                return Err(self.fail(Status::NotImplemented, format!("set: the respelled {end} is not found after the commit")));
            };
            let r = copy.resolved();
            let rels: Vec<ElementRef> = r.owned_relationships(f1).into_iter().filter(|&x| r.element_type(x) == mc).collect();
            let ok = rels.into_iter().any(|x| r.property(x, end).map(|v| elements(r, &v)).unwrap_or_default().contains(&w));
            if !ok {
                return Err(self.fail(Status::NotImplemented, format!("set: the {end} is written with the new element's name, which the SysML Toolkit resolves to another element")));
            }
        }
        Ok(Committed { copy, map, removed, created, edits, findings, pending })
    }

    fn report(&mut self, c: &Committed, created: Vec<Handle>) -> String {
        let r = self.model();
        let removed: Vec<String> = c.removed.iter().map(|&e| r.element_id(e).to_string()).collect();
        json!({"textEdits": c.edits, "created": created, "removed": removed, "findings": c.findings, "moved": []}).to_string()
    }

    /// Point every handle at its element in the copy, or mark it gone; a pending handle at the element
    /// created for it. The copy becomes the session.
    fn swap_in(&mut self, mut c: Committed) -> Vec<Handle> {
        let olds = std::mem::take(&mut self.handles);
        let mut handles = Vec::with_capacity(olds.len());
        for slot in olds {
            let n = match slot {
                Slot::Gone => Slot::Gone,
                Slot::Pending(i) => c.pending.get(&i).map_or(Slot::Gone, |&n| Slot::Live(n)),
                // A library element: the same library in the copy, found by its id.
                Slot::Live(o) => match counterpart(self.inner.resolved(), c.copy.resolved(), &c.map, o) {
                    Some(n) => Slot::Live(n),
                    None => Slot::Gone,
                },
            };
            handles.push(n);
        }
        self.inner = c.copy;
        self.handles = handles;
        self.index = self
            .handles
            .iter()
            .enumerate()
            .filter_map(|(i, s)| match s {
                Slot::Live(e) => Some((*e, i as Handle)),
                _ => None,
            })
            .collect();
        self.reads.clear();
        self.calls.clear();
        let created = std::mem::take(&mut c.created);
        created.into_iter().map(|e| self.mint(e)).collect()
    }
}

// ---------------------------------------------------------------- the C functions

unsafe fn session<'a>(s: *mut Session) -> Option<&'a mut Session> {
    s.as_mut()
}

/// Open an edit on the session. Refused while another one is open.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_begin(s: *mut Session) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    if s.edit.is_some() {
        return s.fail(Status::Refused, "an edit is already open on this model");
    }
    s.edit = Some(Edit::default());
    Status::Ok
}

/// Which libraries the open edit may change: 0 none (the default), 1 user, 2 all.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_set_libraries(s: *mut Session, libraries: u32) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    if libraries > 2 {
        return s.fail(Status::InvalidArg, format!("libraries {libraries}: 0 none, 1 user, 2 all"));
    }
    match s.edit.as_mut() {
        Some(e) => {
            e.libraries = libraries;
            Status::Ok
        }
        None => s.fail(Status::InvalidArg, "no edit is open: begin one first"),
    }
}

/// Drop the open edit's changes and close it. The elements it was creating are gone.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_abort(s: *mut Session) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    s.edit = None;
    for slot in s.handles.iter_mut() {
        if matches!(slot, Slot::Pending(_)) {
            *slot = Slot::Gone;
        }
    }
    Status::Ok
}

fn parse_number(v: &Json) -> Option<Number> {
    if let Some(t) = v.get("integer") {
        return Some(Number::Integer(t.as_str().map(str::to_string).unwrap_or_else(|| t.to_string())));
    }
    if let Some(t) = v.get("real") {
        return Some(Number::Real(t.as_str().map(str::to_string).unwrap_or_else(|| t.to_string())));
    }
    None
}

impl Session {
    fn parse_value(&mut self, text: &str) -> Result<Value, Status> {
        let v: Json = match serde_json::from_str(text) {
            Ok(v) => v,
            Err(e) => return Err(self.fail(Status::InvalidArg, format!("createValue: the value is not JSON: {e}"))),
        };
        let handle = |s: &mut Session, x: &Json| -> Result<ElementRef, Status> {
            match x.as_u64() {
                Some(h) => s.elem(h),
                None => Err(s.fail(Status::InvalidArg, "createValue: an element is given by its handle")),
            }
        };
        let bad = |s: &mut Session| Err(s.fail(Status::InvalidArg, format!("createValue: not a value: {text}")));
        if let Some(n) = parse_number(&v) {
            return Ok(match n {
                Number::Integer(t) => Value::Integer(t),
                Number::Real(t) => Value::Real(t),
            });
        }
        if let Some(b) = v.get("boolean") {
            return match b.as_bool() { Some(b) => Ok(Value::Boolean(b)), None => bad(self) };
        }
        if let Some(t) = v.get("string") {
            return match t.as_str() { Some(t) => Ok(Value::String(t.to_string())), None => bad(self) };
        }
        if v.get("null").is_some() {
            return Ok(Value::Null);
        }
        if let Some(q) = v.get("quantity") {
            let Some(number) = q.get("number").and_then(parse_number) else { return bad(self) };
            let Some(u) = q.get("unit") else { return bad(self) };
            let mut unit = handle(self, u)?;
            // A unit as findQuantity reads it, the unit as written: a reference to a unit writes the unit it
            // refers to; an expression of units (m / s) is written again (value_expr, unit_expr).
            if self.model().element_type(unit) == "FeatureReferenceExpression" {
                unit = match crate::read::answer(self, unit, "referent")? {
                    crate::read::Answer::Element(x) => x,
                    _ => return Err(self.fail(Status::InvalidArg, "createValue: the unit's reference has no referent")),
                };
            }
            return Ok(Value::Quantity { number, unit });
        }
        if let Some(t) = v.get("reference") {
            return Ok(Value::Reference(handle(self, t)?));
        }
        bad(self)
    }
}

/// Collect a change of the feature's value. `value` is JSON: `{"integer": "-5"}`, `{"real": "0.5"}`,
/// `{"boolean": true}`, `{"string": "s"}`, `{"null": true}`, `{"quantity": {"number": {"integer": "1500"},
/// "unit": <handle>}}`, `{"reference": <handle>}`. `is_default` and `is_initial`: absent to keep the
/// replaced value's kind (bound for a new value). `place`: absent for the feature's own value; a
/// definition or usage that has the feature (owned or inherited) for the value there.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_create_value(s: *mut Session, h: Handle, value: *const Str, is_default: crate::Bool, is_initial: crate::Bool, place: crate::Ref) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    if value.is_null() {
        return Status::InvalidArg;
    }
    if let Err(st) = s.open_edit() {
        return st;
    }
    let opt = |b: crate::Bool| if b.present { Some(b.value) } else { None };
    // A feature the edit creates: its value goes into its record.
    if let Some(Slot::Pending(i)) = s.handles.get(h as usize).copied() {
        let text = match read_str(&*value) { Ok(t) => t, Err(st) => return s.fail(st, "createValue: the value is not UTF-8") };
        let v = match s.parse_value(&text) { Ok(v) => v, Err(st) => return st };
        let kind = (opt(is_default).unwrap_or(false), opt(is_initial).unwrap_or(false));
        let p = if place.present { Some(place.value) } else { None };
        return match s.stage_pending_value(i, p, Some((v, kind))) {
            Ok(()) => Status::Ok,
            Err(st) => st,
        };
    }
    let f = match s.elem(h) { Ok(e) => e, Err(st) => return st };
    let p = match place_arg(s, place, "createValue") { Ok(p) => p, Err(st) => return st };
    let text = match read_str(&*value) { Ok(t) => t, Err(st) => return s.fail(st, "createValue: the value is not UTF-8") };
    let v = match s.parse_value(&text) { Ok(v) => v, Err(st) => return st };
    match s.stage_create_value(f, v, opt(is_default), opt(is_initial), p) {
        Ok(()) => Status::Ok,
        Err(st) => st,
    }
}

fn place_arg(s: &mut Session, place: crate::Ref, change: &str) -> Result<Option<ElementRef>, Status> {
    if !place.present {
        return Ok(None);
    }
    if let Some(Slot::Pending(_)) = s.handles.get(place.value as usize) {
        return Err(s.fail(Status::NotImplemented, format!("{change}: a value in a definition or usage the edit creates is not written yet")));
    }
    s.elem(place.value).map(Some)
}

/// Collect the removal of the feature's own value, or of its value in `place` (nothing, where it has
/// none).
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_clear_value(s: *mut Session, h: Handle, place: crate::Ref) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    if let Err(st) = s.open_edit() {
        return st;
    }
    if let Some(Slot::Pending(i)) = s.handles.get(h as usize).copied() {
        let p = if place.present { Some(place.value) } else { None };
        return match s.stage_pending_value(i, p, None) {
            Ok(()) => Status::Ok,
            Err(st) => st,
        };
    }
    let f = match s.elem(h) { Ok(e) => e, Err(st) => return st };
    let p = match place_arg(s, place, "clearValue") { Ok(p) => p, Err(st) => return st };
    match s.stage_clear_value(f, p) {
        Ok(()) => Status::Ok,
        Err(st) => st,
    }
}

/// Collect the setting of a property or an end of the element (`set`): `property` by its specification
/// name, `value` as JSON (a string, a Boolean, a number, an enumeration literal's name, null; an element
/// as `{"@id": handle}`). The element may be one the edit creates; for one of the model, the SysML
/// Toolkit sets `declaredName`, a comment's `body` and a relationship's end written as a name.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_set(s: *mut Session, h: Handle, property: *const Str, value: *const Str) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    if property.is_null() || value.is_null() {
        return Status::InvalidArg;
    }
    let prop = match read_str(&*property) { Ok(t) => t, Err(st) => return s.fail(st, "set: the property name is not UTF-8") };
    let text = match read_str(&*value) { Ok(t) => t, Err(st) => return s.fail(st, "set: the value is not UTF-8") };
    let v: Json = match serde_json::from_str(&text) {
        Ok(v) => v,
        Err(e) => return s.fail(Status::InvalidArg, format!("set: the value is not JSON: {e}")),
    };
    match s.stage_set(h, &prop, v) {
        Ok(()) => Status::Ok,
        Err(st) => st,
    }
}

/// Create an element of `metaclass` owned by `owner` through `containment`: `ownedRelationship` (a
/// relationship the element owns, its last) or `ownedRelatedElement` (an element the relationship owns, its
/// last). `properties`: a JSON object of property names and values, set as `sysmlv2_edit_set` sets them;
/// null or absent for none. `*out` is the new element's handle, pending until the commit.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_new_owned(
    s: *mut Session,
    owner: Handle,
    containment: *const Str,
    metaclass: *const Str,
    properties: *const Str,
    out: *mut Handle,
) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    if containment.is_null() || metaclass.is_null() || out.is_null() {
        return Status::InvalidArg;
    }
    let containment = match read_str(&*containment) { Ok(t) => t, Err(st) => return s.fail(st, "new: the containment is not UTF-8") };
    let metaclass = match read_str(&*metaclass) { Ok(t) => t, Err(st) => return s.fail(st, "new: the metaclass is not UTF-8") };
    let props = if properties.is_null() || !(*properties).present {
        serde_json::Map::new()
    } else {
        let text = match read_str(&*properties) { Ok(t) => t, Err(st) => return s.fail(st, "new: the properties are not UTF-8") };
        match serde_json::from_str::<Json>(if text.trim().is_empty() { "{}" } else { &text }) {
            Ok(Json::Object(m)) => m,
            Ok(Json::Null) => serde_json::Map::new(),
            _ => return s.fail(Status::InvalidArg, "new: the properties are a JSON object of property names and values"),
        }
    };
    match s.stage_new(owner, &containment, &metaclass, props) {
        Ok(h) => {
            *out = h;
            Status::Ok
        }
        Err(st) => st,
    }
}

/// Take back the element the open edit created last, when nothing in the edit names it (its handle is
/// gone): for a factory of two steps whose second is refused.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_discard(s: *mut Session, h: Handle) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    match s.discard(h) {
        Ok(()) => Status::Ok,
        Err(st) => st,
    }
}

/// Remove an element in the open edit: with everything it owns and the membership that declares it. At
/// the commit, a reference left from an element that stays refuses it. A relationship on its own answers
/// NotImplemented: the SysML Toolkit removes it only with the declaration that writes it.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_remove(s: *mut Session, h: Handle) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    match s.stage_remove(h) {
        Ok(()) => Status::Ok,
        Err(st) => st,
    }
}

/// The references to an element written in the model, as JSON: `[{"referrer": handle, "property":
/// name}]`, the element that carries each (a relationship, or the membership of a feature reference)
/// and the property it feeds. Read on the model as it is (before an open edit's changes).
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_references_to(s: *mut Session, h: Handle, out: *mut Str) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    if out.is_null() {
        return Status::InvalidArg;
    }
    match s.references(h) {
        Ok(j) => {
            *out = str_of(j);
            Status::Ok
        }
        Err(st) => st,
    }
}

/// What committing the open edit would do, as the commit's report (JSON); nothing changes, and the
/// edit stays open. `created` is empty: the elements do not exist yet.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_check(s: *mut Session, out: *mut Str) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    if out.is_null() {
        return Status::InvalidArg;
    }
    match s.commit_batch() {
        Ok(c) => {
            *out = str_of(s.report(&c, Vec::new()));
            Status::Ok
        }
        Err(st) => st,
    }
}

/// Commit the open edit: every change or none. On success the edit closes, every handle denotes the
/// same element as before or is gone, and the report (JSON) says what changed. On a refusal nothing
/// changes and the edit stays open.
#[no_mangle]
pub unsafe extern "C" fn sysmlv2_edit_commit(s: *mut Session, out: *mut Str) -> Status {
    let Some(s) = session(s) else { return Status::InvalidArg };
    if out.is_null() {
        return Status::InvalidArg;
    }
    let c = match s.commit_batch() {
        Ok(c) => c,
        Err(st) => return st,
    };
    let removed: Vec<String> = {
        let r = s.model();
        c.removed.iter().map(|&e| r.element_id(e).to_string()).collect()
    };
    let (edits, findings) = (c.edits.clone(), c.findings.clone());
    let created = s.swap_in(c);
    s.edit = None;
    // "moved" stays empty: the SysML Toolkit refuses a reference that would come to name a new redefining member
    // (the case answers NotAnswered), so no commit through it moves one.
    *out = str_of(json!({"textEdits": edits, "created": created, "removed": removed, "findings": findings, "moved": []}).to_string());
    Status::Ok
}
