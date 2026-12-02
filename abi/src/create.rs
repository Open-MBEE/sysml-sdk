//! Setting properties and creating elements: the metamodel layer of the edit contract (`edit.toml`: `set`,
//! `newOwnedRelationship`, `newOwnedRelatedElement`) over the SysML Toolkit.
//!
//! What each metaclass sets and creates is the contract's table, `edit-metamodel.json`, compiled in.
//!
//! Pending elements. An element a factory creates is pending until the edit commits: its handle denotes a
//! creation record, which the changes staged on it fill (its properties, its ends, its value), and every
//! read of it is refused (`Pending`) but its metaclass. At the commit, each record a live element owns, with
//! the records it owns in turn, becomes text: the SysML Toolkit's own syntax nodes, references spelled by
//! `minimal_spelling` (a new element by its owner and its name), printed by its printer and inserted with
//! `insert_member` (the SDK has asked the toolkit for members added from data). After the commit each record
//! is paired with the element the toolkit created for it, and every property and end it was given is read
//! back: a difference refuses the commit, as a change this backend cannot make. An abort leaves the records'
//! handles gone; a refused commit leaves them pending.
//!
//! Setting a property of an existing element goes through the toolkit's operations: `declaredName` renames,
//! a comment's `body` is set in place, and an end of a relationship written as a name is respelled
//! (`retarget`; to a new element, the feature's one written type or redefined feature is respelled). The
//! toolkit sets no other attribute of a declaration from data yet.

use std::collections::{BTreeMap, HashMap, HashSet, VecDeque};
use std::sync::OnceLock;

use serde_json::Value as Json;
use sysmlv2_model::json::{metaclass_conforms, ElementRef, ResolvedModel};
use sysmlv2_syntax::ast::{
    Alias, Comment, DefKind, DefPrefix, Definition, Dialect, Doc, Expr, ExprKind, FeatureDeclaration, FeatureDirection,
    FeatureSpecialization, FeatureValue as ValueClause, Identification, Import, Literal, Member, MemberKind, Name,
    Package, PortionKind, QualifiedName, SourceUnit, TargetRef, TypeRef, Usage, UsageDetail, UsageKind, UsagePrefix,
    ValueKind, Visibility,
};
use sysmlv2_syntax::print::{print_expr_source, print_source};
use sysmlv2_transform::{Session as ToolkitSession, Span};

use crate::edit::{dialect_of, elements, expr, feature_value, flag, number, value_expr, Change, Number, Value};
use crate::{Handle, Session, Slot, Status};

// ---------------------------------------------------------------- the table

pub(crate) struct ClassEntry {
    pub settable: HashSet<String>,
    pub ends: HashSet<String>,
    pub types: HashMap<String, String>,
    pub aliases: HashMap<String, String>,
    /// A relationship's stored source end: its property, its type in this metaclass, and the type at which an
    /// owner becomes it (edit-metamodel.json `sourceEnd`).
    pub source_end: Option<(String, String, String)>,
}

pub(crate) struct Table {
    pub classes: HashMap<String, ClassEntry>,
    pub enums: HashMap<String, Vec<String>>,
    /// The metaclasses `newOwnedRelatedElement` creates, and those `newOwnedRelationship` creates.
    pub related: HashSet<String>,
    pub relationships: HashSet<String>,
}

pub(crate) fn table() -> &'static Table {
    static TABLE: OnceLock<Table> = OnceLock::new();
    TABLE.get_or_init(|| {
        let v: Json = serde_json::from_str(include_str!("../../edit-metamodel.json")).expect("edit-metamodel.json is JSON");
        let strings = |x: &Json| -> Vec<String> {
            x.as_array().map(|a| a.iter().filter_map(|s| s.as_str().map(str::to_string)).collect()).unwrap_or_default()
        };
        let map = |x: &Json| -> HashMap<String, String> {
            x.as_object()
                .map(|o| o.iter().filter_map(|(k, v)| v.as_str().map(|s| (k.clone(), s.to_string()))).collect())
                .unwrap_or_default()
        };
        let mut classes = HashMap::new();
        for (c, e) in v["classes"].as_object().into_iter().flatten() {
            classes.insert(
                c.clone(),
                ClassEntry {
                    settable: strings(&e["settable"]).into_iter().collect(),
                    ends: strings(&e["ends"]).into_iter().collect(),
                    types: map(&e["types"]),
                    aliases: map(&e["endAliases"]),
                    source_end: e["sourceEnd"].as_object().map(|s| {
                        let f = |k: &str| s.get(k).and_then(|v| v.as_str()).unwrap_or_default().to_string();
                        (f("property"), f("type"), f("ownerType"))
                    }),
                },
            );
        }
        let enums = v["enums"].as_object().into_iter().flatten().map(|(k, l)| (k.clone(), strings(l))).collect();
        Table {
            classes,
            enums,
            related: strings(&v["factories"]["ownedRelatedElement"]).into_iter().collect(),
            relationships: strings(&v["factories"]["ownedRelationship"]).into_iter().collect(),
        }
    })
}

// ---------------------------------------------------------------- creation records

/// An element a change names: one of the model, or one the open edit creates (its record's index).
#[derive(Clone, Copy, Debug, PartialEq, Eq, Hash)]
pub(crate) enum Target {
    Live(ElementRef),
    Pending(usize),
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub(crate) enum Containment {
    OwnedRelationship,
    OwnedRelatedElement,
}

/// An element the open edit creates: its metaclass, where it is created, and what the edit gave it.
#[derive(Clone, Debug)]
pub(crate) struct Creation {
    pub metaclass: String,
    pub owner: Target,
    pub containment: Containment,
    pub props: BTreeMap<String, Json>,
    pub ends: BTreeMap<String, Target>,
    /// A value given to the new feature (createValue), and its kind (isDefault, isInitial).
    pub value: Option<(Value, (bool, bool))>,
    pub handle: Handle,
}

/// What the creation records a live element owns come to, as the toolkit's operations take them.
pub(crate) enum Write {
    /// New members of a live namespace, as text.
    Insert { owner: ElementRef, text: String },
    /// A live feature's type, as text (it has none written).
    SetType { feature: ElementRef, text: String },
    /// A live feature's value, as text (it has none).
    SetValue { feature: ElementRef, text: String },
}

/// The relationships that put a member in a namespace: an owning membership and the member, an alias, an import.
fn member_relationship(mc: &str) -> bool {
    matches!(mc, "OwningMembership" | "FeatureMembership" | "Membership" | "NamespaceImport" | "MembershipImport")
}

fn def_kind(mc: &str, d: Dialect) -> Option<DefKind> {
    let k = match (d, mc) {
        (Dialect::Sysml, "AttributeDefinition") => DefKind::Attribute,
        (Dialect::Sysml, "EnumerationDefinition") => DefKind::Enum,
        (Dialect::Sysml, "OccurrenceDefinition") => DefKind::Occurrence,
        (Dialect::Sysml, "ItemDefinition") => DefKind::Item,
        (Dialect::Sysml, "MetadataDefinition") => DefKind::Metadata,
        (Dialect::Sysml, "PartDefinition") => DefKind::Part,
        (Dialect::Sysml, "PortDefinition") => DefKind::Port,
        (Dialect::Sysml, "ConnectionDefinition") => DefKind::Connection,
        (Dialect::Sysml, "InterfaceDefinition") => DefKind::Interface,
        (Dialect::Sysml, "AllocationDefinition") => DefKind::Allocation,
        (Dialect::Sysml, "FlowDefinition") => DefKind::Flow,
        (Dialect::Sysml, "ActionDefinition") => DefKind::Action,
        (Dialect::Sysml, "StateDefinition") => DefKind::State,
        (Dialect::Sysml, "CalculationDefinition") => DefKind::Calc,
        (Dialect::Sysml, "ConstraintDefinition") => DefKind::Constraint,
        (Dialect::Sysml, "RequirementDefinition") => DefKind::Requirement,
        (Dialect::Sysml, "ConcernDefinition") => DefKind::Concern,
        (Dialect::Sysml, "CaseDefinition") => DefKind::Case,
        (Dialect::Sysml, "AnalysisCaseDefinition") => DefKind::Analysis,
        (Dialect::Sysml, "VerificationCaseDefinition") => DefKind::Verification,
        (Dialect::Sysml, "UseCaseDefinition") => DefKind::UseCase,
        (Dialect::Sysml, "ViewDefinition") => DefKind::View,
        (Dialect::Sysml, "ViewpointDefinition") => DefKind::Viewpoint,
        (Dialect::Sysml, "RenderingDefinition") => DefKind::Rendering,
        (Dialect::Kerml, "Type") => DefKind::Type,
        (Dialect::Kerml, "Classifier") => DefKind::Classifier,
        (Dialect::Kerml, "Class") => DefKind::Class,
        (Dialect::Kerml, "Structure") => DefKind::Struct,
        (Dialect::Kerml, "DataType") => DefKind::DataType,
        (Dialect::Kerml, "Behavior") => DefKind::Behavior,
        (Dialect::Kerml, "Function") => DefKind::Function,
        (Dialect::Kerml, "Predicate") => DefKind::Predicate,
        (Dialect::Kerml, "Metaclass") => DefKind::Metaclass,
        _ => return None,
    };
    Some(k)
}

/// The keyword of a new feature of this metaclass, in this dialect.
fn usage_kind_new(mc: &str, d: Dialect) -> Option<UsageKind> {
    let k = match (d, mc) {
        (Dialect::Sysml, "AttributeUsage") => UsageKind::Attribute,
        (Dialect::Sysml, "EnumerationUsage") => UsageKind::Enum,
        (Dialect::Sysml, "OccurrenceUsage") => UsageKind::Occurrence,
        (Dialect::Sysml, "ItemUsage") => UsageKind::Item,
        (Dialect::Sysml, "PartUsage") => UsageKind::Part,
        (Dialect::Sysml, "PortUsage") => UsageKind::Port,
        (Dialect::Sysml, "ConnectionUsage") => UsageKind::Connection,
        (Dialect::Sysml, "InterfaceUsage") => UsageKind::Interface,
        (Dialect::Sysml, "AllocationUsage") => UsageKind::Allocation,
        (Dialect::Sysml, "ActionUsage") => UsageKind::Action,
        (Dialect::Sysml, "StateUsage") => UsageKind::State,
        (Dialect::Sysml, "CalculationUsage") => UsageKind::Calc,
        (Dialect::Sysml, "ConstraintUsage") => UsageKind::Constraint,
        (Dialect::Sysml, "RequirementUsage") => UsageKind::Requirement,
        (Dialect::Sysml, "ConcernUsage") => UsageKind::Concern,
        (Dialect::Sysml, "CaseUsage") => UsageKind::Case,
        (Dialect::Sysml, "AnalysisCaseUsage") => UsageKind::Analysis,
        (Dialect::Sysml, "VerificationCaseUsage") => UsageKind::Verification,
        (Dialect::Sysml, "UseCaseUsage") => UsageKind::UseCase,
        (Dialect::Sysml, "ViewUsage") => UsageKind::View,
        (Dialect::Sysml, "ViewpointUsage") => UsageKind::Viewpoint,
        (Dialect::Sysml, "RenderingUsage") => UsageKind::Rendering,
        (Dialect::Sysml, "ReferenceUsage") => UsageKind::Ref,
        (Dialect::Kerml, "Feature") => UsageKind::Feature,
        (Dialect::Kerml, "Step") => UsageKind::Step,
        (Dialect::Kerml, "Expression") => UsageKind::Expr,
        (Dialect::Kerml, "BooleanExpression") => UsageKind::BoolExpr,
        (Dialect::Kerml, "Invariant") => UsageKind::Invariant,
        _ => return None,
    };
    Some(k)
}

fn dialect_name(d: Dialect) -> &'static str {
    if d == Dialect::Kerml { "KerML" } else { "SysML" }
}

fn segments(spelling: &str) -> Vec<String> {
    spelling.split("::").map(|s| s.trim_matches('\'').to_string()).collect()
}

fn qname(segs: Vec<String>) -> QualifiedName {
    QualifiedName { is_global: false, segments: segs.into_iter().map(|s| Name { value: s, span: Span::default() }).collect(), span: Span::default() }
}

/// A name as the toolkit's printer spells it (quoted where it is not a plain identifier).
pub(crate) fn qname_text(segs: Vec<String>, d: Dialect) -> String {
    print_expr_source(&expr(ExprKind::Ref(qname(segs))), d)
}

fn print_member(m: Member, d: Dialect) -> String {
    print_source(&SourceUnit { dialect: d, members: vec![m] }).trim_end().to_string()
}

fn member(kind: MemberKind, visibility: Option<Visibility>) -> Member {
    Member { visibility, leading_then: false, leading_then_multiplicity: None, kind, span: Span::default() }
}

/// The element `x` denotes in the copy after the commit: its counterpart, or a library element by its id.
pub(crate) fn counterpart(before: &mut ResolvedModel, after: &mut ResolvedModel, map: &HashMap<ElementRef, ElementRef>, x: ElementRef) -> Option<ElementRef> {
    if let Some(&y) = map.get(&x) {
        return Some(y);
    }
    if before.user_elements().any(|u| u == x) {
        return None;
    }
    let id = before.element_id(x).to_string();
    after.element_by_id(&id)
}

// ---------------------------------------------------------------- staging

impl Session {
    /// The metaclass a pending handle's element is created as.
    pub(crate) fn pending_metaclass(&self, h: Handle) -> Option<String> {
        match self.handles.get(h as usize) {
            Some(Slot::Pending(i)) => self.edit.as_ref().and_then(|e| e.creations.get(*i)).map(|c| c.metaclass.clone()),
            _ => None,
        }
    }

    /// What a handle names for a change: an element of the model, or one the open edit creates.
    pub(crate) fn target(&mut self, h: Handle) -> Result<Target, Status> {
        match self.handles.get(h as usize) {
            Some(Slot::Pending(i)) => Ok(Target::Pending(*i)),
            _ => self.elem(h).map(Target::Live),
        }
    }

    fn metaclass_of(&mut self, t: Target) -> String {
        match t {
            Target::Live(e) => self.model().element_type(e).to_string(),
            Target::Pending(i) => self.edit.as_ref().map(|e| e.creations[i].metaclass.clone()).unwrap_or_default(),
        }
    }

    /// Create an element of `metaclass` owned by `owner` through `containment`, with the properties given
    /// (each set as `set` sets it): its handle, pending until the commit. A property refused takes the new
    /// element back.
    pub(crate) fn stage_new(&mut self, owner: Handle, containment: &str, metaclass: &str, props: serde_json::Map<String, Json>) -> Result<Handle, Status> {
        self.open_edit()?;
        let containment = match containment {
            "ownedRelationship" => Containment::OwnedRelationship,
            "ownedRelatedElement" => Containment::OwnedRelatedElement,
            other => {
                return Err(self.fail(
                    Status::InvalidArg,
                    format!("new: {other} is not a containment property an edit creates in (ownedRelationship, ownedRelatedElement)"),
                ))
            }
        };
        let (factory, creatable, what) = match containment {
            Containment::OwnedRelationship => ("newOwnedRelationship", &table().relationships, "an owned relationship is of a concrete relationship metaclass"),
            Containment::OwnedRelatedElement => ("newOwnedRelatedElement", &table().related, "an owned related element is of a concrete metaclass"),
        };
        if !creatable.contains(metaclass) {
            return Err(self.fail(Status::Refused, format!("{factory}: {metaclass} is not created here: {what}")));
        }
        let o = self.target(owner)?;
        if let Target::Live(e) = o {
            self.editable(e, factory)?;
        }
        let omc = self.metaclass_of(o);
        if containment == Containment::OwnedRelatedElement && !metaclass_conforms(&omc, "Relationship") {
            return Err(self.fail(Status::NotApplicable, format!("{factory} applies to a Relationship, not a {omc}")));
        }
        // An owner that becomes the relationship's source end is of that end's type in the metaclass (a Type that
        // owns a specialization is its specific; a subclassification's subclassifier is a Classifier).
        if containment == Containment::OwnedRelationship {
            if let Some((prop, ty, owner_ty)) = table().classes.get(metaclass).and_then(|c| c.source_end.clone()) {
                if metaclass_conforms(&omc, &owner_ty) && !metaclass_conforms(&omc, &ty) {
                    return Err(self.fail(Status::Refused, format!("{factory}: a {omc} that owns a {metaclass} is its {prop}, which is a {ty}")));
                }
            }
        }
        let handle = self.handles.len() as Handle;
        let edit = self.open_edit()?;
        let index = edit.creations.len();
        edit.creations.push(Creation {
            metaclass: metaclass.to_string(),
            owner: o,
            containment,
            props: BTreeMap::new(),
            ends: BTreeMap::new(),
            value: None,
            handle,
        });
        self.handles.push(Slot::Pending(index));
        for (k, v) in props {
            if let Err(st) = self.stage_set(handle, &k, v) {
                self.handles.pop();
                if let Some(e) = self.edit.as_mut() {
                    e.creations.pop();
                }
                self.prefix_error(factory);
                return Err(st);
            }
        }
        Ok(handle)
    }

    /// Set a property or an end of an element: of a pending one, into its record; of an existing one,
    /// through the toolkit's operations.
    pub(crate) fn stage_set(&mut self, h: Handle, prop: &str, value: Json) -> Result<(), Status> {
        self.open_edit()?;
        let t = self.target(h)?;
        if let Target::Live(e) = t {
            self.editable(e, "set")?;
        }
        let mc = self.metaclass_of(t);
        let Some(entry) = table().classes.get(&mc) else {
            return Err(self.fail(Status::Internal, format!("set: {mc} is not in the edit table")));
        };
        let prop = entry.aliases.get(prop).cloned().unwrap_or_else(|| prop.to_string());
        let ty = entry.types.get(&prop).cloned().unwrap_or_default();
        if entry.settable.contains(&prop) {
            self.check_value(&mc, &prop, &ty, &value)?;
            match t {
                Target::Pending(i) => {
                    self.open_edit()?.creations[i].props.insert(prop, value);
                    Ok(())
                }
                Target::Live(e) => self.stage_set_live(e, &mc, &prop, value),
            }
        } else if entry.ends.contains(&prop) {
            let to = match value.get("@id").and_then(Json::as_u64) {
                Some(x) => self.target(x)?,
                None => return Err(self.fail(Status::InvalidArg, format!("set: {mc}::{prop} is an element ({{\"@id\": handle}}), not {value}"))),
            };
            let tmc = self.metaclass_of(to);
            if !metaclass_conforms(&tmc, &ty) {
                return Err(self.fail(Status::Refused, format!("set: {mc}::{prop} is a {ty}, not a {tmc}")));
            }
            match t {
                Target::Pending(i) => {
                    self.open_edit()?.creations[i].ends.insert(prop, to);
                    Ok(())
                }
                Target::Live(e) => self.stage_retarget(e, &mc, &prop, to),
            }
        } else {
            Err(self.fail(
                Status::Refused,
                format!("set: {mc} sets no {prop} (derived properties, those the backend manages, a relationship's source end and the containment properties are not set)"),
            ))
        }
    }

    fn check_value(&mut self, mc: &str, prop: &str, ty: &str, v: &Json) -> Result<(), Status> {
        let lits = table().enums.get(ty);
        let ok = match ty {
            "String" if prop == "aliasIds" => v.as_array().is_some_and(|a| a.iter().all(Json::is_string)),
            "String" => v.is_string() || v.is_null(),
            "Boolean" => v.is_boolean(),
            "Integer" => v.is_i64() || v.is_u64(),
            "Real" => v.is_number() || v.as_str().is_some_and(|s| s.parse::<f64>().is_ok_and(f64::is_finite)),
            "UnlimitedNatural" => v.is_u64() || v.as_str() == Some("*"),
            _ => lits.is_some_and(|l| v.is_null() || v.as_str().is_some_and(|s| l.iter().any(|x| x == s))),
        };
        if ok {
            return Ok(());
        }
        let what = match lits {
            Some(l) => format!("a {ty} ({})", l.join(", ")),
            None if prop == "aliasIds" => "a list of strings".to_string(),
            None => format!("a {ty}"),
        };
        Err(self.fail(Status::InvalidArg, format!("set: {mc}::{prop} is {what}, not {v}")))
    }

    fn stage_set_live(&mut self, e: ElementRef, mc: &str, prop: &str, value: Json) -> Result<(), Status> {
        match (prop, &value) {
            ("declaredName", Json::String(name)) => self.stage_rename(e, name.clone()),
            // No name (declaredName is [0..1]): the contract allows it; the SysML Toolkit renames only.
            ("declaredName", Json::Null) => Err(self.fail(Status::NotImplemented, "set: the SysML Toolkit does not remove a name")),
            ("body", Json::String(body)) if metaclass_conforms(mc, "Comment") => {
                let edit = self.open_edit()?;
                edit.changes.retain(|c| !matches!(c, Change::CommentBody { element, .. } if *element == e));
                edit.changes.push(Change::CommentBody { element: e, body: body.clone() });
                Ok(())
            }
            _ => Err(self.fail(
                Status::NotImplemented,
                format!("set: the SysML Toolkit sets {mc}::{prop} of an existing element not yet (it renames, sets a comment's body and respells a relationship's end; it has no operation that sets a declaration's other attributes from data)"),
            )),
        }
    }

    /// Make the existing relationship `rel` relate `to` at `end`: its reference in the text, respelled.
    fn stage_retarget(&mut self, rel: ElementRef, mc: &str, end: &str, to: Target) -> Result<(), Status> {
        let r = self.model();
        let current: Vec<ElementRef> = r.property(rel, end).map(|v| elements(r, &v)).unwrap_or_default();
        let sites: Vec<_> = r.reference_sites().iter().filter(|s| s.owner == rel).cloned().collect();
        let site = if sites.len() == 1 { sites.first().cloned() } else { sites.iter().find(|s| current.contains(&s.target)).cloned() };
        let Some(site) = site else {
            return Err(self.fail(
                Status::NotImplemented,
                format!("set: the {mc}'s {end} is not written as a name in the text (an implied relationship, or one its declaration makes); the SysML Toolkit respells names"),
            ));
        };
        // A new element has no counterpart to retarget to yet: it is written by name, as the feature's one
        // written type or redefined feature.
        let via = match to {
            Target::Live(_) => None,
            Target::Pending(_) => {
                let r = self.model();
                let f = r.owner(rel);
                let op = match mc {
                    "FeatureTyping" => Some("type"),
                    "Redefinition" => Some("redefinedFeature"),
                    _ => None,
                };
                let written = |r: &mut ResolvedModel, f: ElementRef| {
                    let rels: HashSet<ElementRef> = r.owned_relationships(f).into_iter().filter(|&x| r.element_type(x) == mc).collect();
                    r.reference_sites().iter().filter(|s| rels.contains(&s.owner)).count()
                };
                match (f, op) {
                    (Some(f), Some(op)) if written(r, f) == 1 => Some((f, op)),
                    _ => {
                        return Err(self.fail(
                            Status::NotImplemented,
                            format!("set: the SysML Toolkit respells a reference to an element the edit creates only as a feature's one written type or redefined feature, not a {mc}'s {end}"),
                        ))
                    }
                }
            }
        };
        let edit = self.open_edit()?;
        edit.changes.retain(|c| !matches!(c, Change::Retarget { relationship, end: e, .. } if *relationship == rel && e == end));
        edit.changes.push(Change::Retarget { relationship: rel, end: end.to_string(), site: (site.unit, site.span, site.kind.clone()), to, via });
        Ok(())
    }

    /// Take back the element the open edit created last, when nothing in the edit names it: the first step
    /// of a factory whose second step is refused (createMember: the membership, when its member is refused).
    pub(crate) fn discard(&mut self, h: Handle) -> Result<(), Status> {
        self.open_edit()?;
        let ok = {
            let edit = self.edit.as_ref().unwrap();
            let named = |i: usize| {
                edit.creations.iter().any(|c| c.owner == Target::Pending(i) || c.ends.values().any(|t| *t == Target::Pending(i)))
                    || edit.changes.iter().any(|c| matches!(c, Change::Retarget { to, .. } if *to == Target::Pending(i)))
            };
            match (edit.creations.len().checked_sub(1), self.handles.get(h as usize)) {
                (Some(i), Some(Slot::Pending(j))) => i == *j && edit.creations[i].handle == h && !named(i),
                _ => false,
            }
        };
        if !ok {
            return Err(self.fail(Status::Refused, "discard: only the element the edit created last, which nothing in the edit names, is taken back"));
        }
        self.open_edit()?.creations.pop();
        self.handles[h as usize] = Slot::Gone;
        Ok(())
    }

    /// A value for a feature the open edit creates (createValue on it, in its namespace): kept in its record.
    pub(crate) fn stage_pending_value(&mut self, i: usize, place: Option<Handle>, value: Option<(Value, (bool, bool))>) -> Result<(), Status> {
        let edit = self.open_edit()?;
        let c = &edit.creations[i];
        let mc = c.metaclass.clone();
        // Its namespace: the owner of its owning membership.
        let ns = match c.owner {
            Target::Pending(m) => Some(edit.creations[m].owner),
            Target::Live(_) => None,
        };
        if !metaclass_conforms(&mc, "Feature") {
            return Err(self.fail(Status::NotApplicable, format!("createValue applies to a Feature, not a {mc}")));
        }
        if let Some(p) = place {
            let p = self.target(p)?;
            if Some(p) != ns {
                return Err(self.fail(
                    Status::NotImplemented,
                    "createValue: a feature the edit creates takes its own value (in its namespace); a value for it elsewhere is not written yet",
                ));
            }
        }
        if let Some((v, _)) = &value {
            self.value_targets(v)?;
        }
        self.open_edit()?.creations[i].value = value;
        Ok(())
    }
}

// ---------------------------------------------------------------- folding the records into text

type Folded<T> = Result<T, (Status, String)>;

fn refused<T>(m: String) -> Folded<T> {
    Err((Status::Refused, m))
}

fn not_yet<T>(m: String) -> Folded<T> {
    Err((Status::NotImplemented, m))
}

/// The open edit's creation records, written as the toolkit's syntax. `qualified`: references spelled by
/// full qualified names (the second try, when a shorter spelling resolved elsewhere).
pub(crate) struct Fold<'a> {
    pub recs: &'a [Creation],
    pub qualified: bool,
}

impl Fold<'_> {
    fn children(&self, i: usize) -> Vec<usize> {
        (0..self.recs.len()).filter(|&j| self.recs[j].owner == Target::Pending(i)).collect()
    }

    /// Refuses the record's properties other than these: the notation writes no others for it.
    fn only(&self, i: usize, allowed: &[&str]) -> Folded<()> {
        let c = &self.recs[i];
        match c.props.keys().find(|p| !allowed.contains(&p.as_str())) {
            Some(p) => not_yet(format!("the textual notation writes no {p} for a new {} (as this backend writes it)", c.metaclass)),
            None => Ok(()),
        }
    }

    fn string(&self, i: usize, p: &str) -> Option<String> {
        self.recs[i].props.get(p).and_then(Json::as_str).map(str::to_string)
    }

    fn boolean(&self, i: usize, p: &str) -> Option<bool> {
        self.recs[i].props.get(p).and_then(Json::as_bool)
    }

    fn end(&self, i: usize, end: &str) -> Folded<Target> {
        let c = &self.recs[i];
        match c.ends.get(end) {
            Some(t) => Ok(*t),
            None => refused(format!("{}::{end} [1]: the new {} has none", c.metaclass, c.metaclass)),
        }
    }

    fn identification(&self, i: usize) -> Identification {
        let name = |p: &str| self.string(i, p).map(|value| Name { value, span: Span::default() });
        Identification { short_name: name("declaredShortName"), name: name("declaredName") }
    }

    /// The names that reach `to` from where `ctx` (an element of the model) writes it.
    pub(crate) fn spelling(&self, t: &mut ToolkitSession, ctx: ElementRef, to: Target) -> Folded<Vec<String>> {
        match to {
            Target::Live(x) => {
                if self.qualified {
                    if let Some(q) = t.resolved().element_qualified_name(x) {
                        return Ok(segments(&q));
                    }
                }
                match t.minimal_spelling(ctx, x) {
                    Some(s) => Ok(segments(&s)),
                    None => not_yet("no name reaches the element from where the edit writes it".to_string()),
                }
            }
            Target::Pending(j) => {
                // A new element is named through its namespaces, up to one of the model.
                let mut names = Vec::new();
                let mut cur = Target::Pending(j);
                let live = loop {
                    match cur {
                        Target::Live(l) => break l,
                        Target::Pending(k) => {
                            let r = &self.recs[k];
                            let Some(n) = self.string(k, "declaredName") else {
                                return not_yet(format!("a reference to a new {} without a declaredName: the textual notation names what it refers to", r.metaclass));
                            };
                            names.push(n);
                            match r.owner {
                                Target::Pending(m) if metaclass_conforms(&self.recs[m].metaclass, "OwningMembership") => cur = self.recs[m].owner,
                                _ => return not_yet(format!("a reference to a new {} that is not a member of a namespace: the textual notation names what it refers to", r.metaclass)),
                            }
                        }
                    }
                };
                names.reverse();
                let r = t.resolved();
                let mut up = Some(ctx);
                let mut encloses = false;
                while let Some(e) = up {
                    if e == live {
                        encloses = true;
                        break;
                    }
                    up = r.owner(e);
                }
                if r.owner(live).is_none() || (encloses && !self.qualified) {
                    return Ok(names);
                }
                let mut path = if self.qualified {
                    r.element_qualified_name(live).map(|q| segments(&q))
                } else {
                    t.minimal_spelling(ctx, live).map(|s| segments(&s))
                }
                .unwrap_or_default();
                path.extend(names);
                Ok(path)
            }
        }
    }

    fn target_ref(&self, t: &mut ToolkitSession, ctx: ElementRef, to: Target) -> Folded<TargetRef> {
        Ok(TargetRef::Name(qname(self.spelling(t, ctx, to)?)))
    }

    /// The text a record owned by an element of the model comes to.
    pub(crate) fn root(&self, t: &mut ToolkitSession, o: ElementRef, i: usize) -> Folded<Write> {
        let c = &self.recs[i];
        let mc = c.metaclass.as_str();
        let omc = t.resolved().element_type(o);
        if c.containment == Containment::OwnedRelatedElement {
            if metaclass_conforms(omc, "OwningMembership") || omc == "FeatureValue" {
                return refused(format!("newOwnedRelatedElement: the {omc} owns its one related element already"));
            }
            return not_yet(format!("newOwnedRelatedElement: a new {mc} in an existing {omc} is not written yet"));
        }
        if member_relationship(mc) {
            if !metaclass_conforms(omc, "Namespace") {
                return refused(format!("a {mc} is owned by a Namespace, not a {omc}"));
            }
            let d = dialect_of(t, o);
            let m = self.member(t, o, metaclass_conforms(omc, "Type"), i, d)?;
            return Ok(Write::Insert { owner: o, text: print_member(m, d) });
        }
        if mc == "FeatureTyping" && metaclass_conforms(omc, "Feature") {
            self.only(i, &[])?;
            if !self.children(i).is_empty() {
                return not_yet("a new FeatureTyping owns nothing (as this backend writes it)".to_string());
            }
            let r = t.resolved();
            if r.owned_relationships(o).into_iter().any(|x| r.element_type(x) == "FeatureTyping" && !flag(r, x, "isImplied")) {
                return not_yet("newOwnedRelationship: the SysML Toolkit writes a feature's type where none is written; a second one is not written yet".to_string());
            }
            let ty = self.end(i, "type")?;
            let text = qname_text(self.spelling(t, o, ty)?, dialect_of(t, o));
            return Ok(Write::SetType { feature: o, text });
        }
        if mc == "FeatureValue" && metaclass_conforms(omc, "Feature") {
            if feature_value(t.resolved(), o).is_some() {
                return refused("newOwnedRelationship: a Feature has at most one FeatureValue (KerML 8.3.4.10.2), and this one has one".to_string());
            }
            let v = self.feature_value(i)?;
            if v.kind != ValueKind::Bound {
                return not_yet("newOwnedRelationship: the SysML Toolkit writes a new value bound; a default or initial one is not written yet".to_string());
            }
            let text = print_expr_source(&v.expr, dialect_of(t, o));
            return Ok(Write::SetValue { feature: o, text });
        }
        not_yet(format!("newOwnedRelationship: a new {mc} in an existing {omc} is not written yet"))
    }

    /// A membership record `i` of a namespace (in a Type when `in_type`), as a member: `ctx` is the
    /// nearest element of the model, where references are spelled from.
    fn member(&self, t: &mut ToolkitSession, ctx: ElementRef, in_type: bool, i: usize, d: Dialect) -> Folded<Member> {
        let c = &self.recs[i];
        let mc = c.metaclass.as_str();
        let visibility = match c.props.get("visibility").and_then(Json::as_str) {
            Some("public") => Some(Visibility::Public),
            Some("private") => Some(Visibility::Private),
            Some("protected") => Some(Visibility::Protected),
            _ => None,
        };
        let kids = self.children(i);
        let kind = match mc {
            "Membership" => {
                self.only(i, &["memberName", "memberShortName", "visibility"])?;
                if !kids.is_empty() {
                    return not_yet("a new alias membership owns nothing (as this backend writes it)".to_string());
                }
                let target = self.end(i, "memberElement")?;
                let name = |p: &str| self.string(i, p).map(|value| Name { value, span: Span::default() });
                MemberKind::Alias(Alias {
                    id: Identification { short_name: name("memberShortName"), name: name("memberName") },
                    target: qname(self.spelling(t, ctx, target)?),
                })
            }
            "NamespaceImport" | "MembershipImport" => {
                self.only(i, &["isImportAll", "isRecursive", "visibility"])?;
                if !kids.is_empty() {
                    return not_yet("a new import owns nothing (as this backend writes it)".to_string());
                }
                let namespace = mc == "NamespaceImport";
                let target = self.end(i, if namespace { "importedNamespace" } else { "importedMembership" })?;
                // A membership import is written with the name of the membership's member.
                let named = match (namespace, target) {
                    (true, x) => x,
                    (false, Target::Live(m)) => {
                        let r = t.resolved();
                        match r.property(m, "memberElement").ok().map(|v| elements(r, &v)).and_then(|v| v.first().copied()) {
                            Some(x) => Target::Live(x),
                            None => return refused("MembershipImport::importedMembership: the membership has no member element".to_string()),
                        }
                    }
                    (false, Target::Pending(_)) => return not_yet("an import of a membership the edit creates is not written yet".to_string()),
                };
                MemberKind::Import(Import {
                    is_import_all: self.boolean(i, "isImportAll").unwrap_or(false),
                    target: qname(self.spelling(t, ctx, named)?),
                    is_namespace: namespace,
                    is_recursive: self.boolean(i, "isRecursive").unwrap_or(false),
                    filters: Vec::new(),
                })
            }
            "OwningMembership" | "FeatureMembership" => {
                self.only(i, &["visibility"])?;
                let (rels, related): (Vec<usize>, Vec<usize>) = kids.iter().partition(|&&j| self.recs[j].containment == Containment::OwnedRelationship);
                if !rels.is_empty() {
                    return not_yet(format!("a new {mc} owns no relationship (as this backend writes it)"));
                }
                if related.len() != 1 {
                    return refused(format!("{mc}::ownedMemberElement [1]: the new {mc} has {} owned related elements", related.len()));
                }
                let m = related[0];
                let mmc = self.recs[m].metaclass.as_str();
                let is_feature = metaclass_conforms(mmc, "Feature");
                if mc == "FeatureMembership" {
                    if !is_feature {
                        return refused(format!("FeatureMembership::ownedMemberFeature: a Feature, not a {mmc}"));
                    }
                    if !in_type {
                        return refused("FeatureMembership::owningType: a feature membership is owned by a Type".to_string());
                    }
                }
                let type_member = mc == "OwningMembership" && is_feature && in_type;
                if type_member && d == Dialect::Sysml {
                    return not_yet("the SysML notation writes a feature of a definition or usage with a FeatureMembership; an OwningMembership there is not written".to_string());
                }
                self.element(t, ctx, m, d, type_member)?
            }
            _ => return not_yet(format!("a new {mc} is not written yet")),
        };
        Ok(member(kind, visibility))
    }

    /// The members of new element `m`: its membership and import records, written as members.
    fn body(&self, t: &mut ToolkitSession, ctx: ElementRef, m: usize, d: Dialect, kids: &[usize]) -> Folded<Option<Vec<Member>>> {
        let in_type = metaclass_conforms(&self.recs[m].metaclass, "Type");
        let mut out = Vec::new();
        for &j in kids {
            if member_relationship(&self.recs[j].metaclass) {
                out.push(self.member(t, ctx, in_type, j, d)?);
            }
        }
        Ok(if out.is_empty() { None } else { Some(out) })
    }

    /// A new element (the member of a new membership), as the member's syntax.
    fn element(&self, t: &mut ToolkitSession, ctx: ElementRef, m: usize, d: Dialect, type_member: bool) -> Folded<MemberKind> {
        let c = &self.recs[m];
        let mc = c.metaclass.as_str();
        let id = self.identification(m);
        let kids = self.children(m);
        if let Some(&j) = kids.iter().find(|&&j| self.recs[j].containment == Containment::OwnedRelatedElement) {
            return refused(format!("a {mc} is not a relationship: it owns no {}", self.recs[j].metaclass));
        }
        // The records the member's syntax takes; any other is not written.
        let takes = |allowed: &[&str]| -> Folded<()> {
            match kids.iter().map(|&j| self.recs[j].metaclass.as_str()).find(|k| !member_relationship(k) && !allowed.contains(k)) {
                Some(k) => not_yet(format!("a new {k} in a new {mc} is not written yet")),
                None => Ok(()),
            }
        };
        if mc == "Comment" || mc == "Documentation" {
            self.only(m, &["declaredName", "declaredShortName", "body", "locale"])?;
            if !kids.is_empty() {
                return not_yet(format!("a new {mc} owns nothing (as this backend writes it)"));
            }
            let Some(body) = self.string(m, "body") else {
                return refused(format!("{mc}::body [1]: the new {mc} has none"));
            };
            if body.contains("*/") {
                return not_yet(format!("{mc}::body: a body with `*/` cannot be written between the comment's delimiters"));
            }
            // KerML 8.2.3.3.2 removes the white space after `/*` from the body and keeps the white space
            // before `*/`: one line is written `/* body*/`, which reads back as the body.
            let body = if body.contains('\n') { body } else { format!(" {body}") };
            let locale = self.string(m, "locale");
            return Ok(if mc == "Comment" {
                MemberKind::Comment(Comment { id, about: Vec::new(), locale, body })
            } else {
                MemberKind::Doc(Doc { id, locale, body })
            });
        }
        if mc == "Package" || mc == "LibraryPackage" || (mc == "Namespace" && d == Dialect::Kerml) {
            self.only(m, &["declaredName", "declaredShortName", "isStandard"])?;
            takes(&[])?;
            return Ok(MemberKind::Package(Package {
                is_library: mc == "LibraryPackage",
                is_standard: self.boolean(m, "isStandard").unwrap_or(false),
                is_namespace: mc == "Namespace",
                metadata: Vec::new(),
                id,
                body: self.body(t, ctx, m, d, &kids)?,
            }));
        }
        if let Some(kind) = def_kind(mc, d) {
            self.only(m, &["declaredName", "declaredShortName", "isAbstract", "isVariation", "isIndividual", "isSufficient"])?;
            let general = if mc == "Type" { "Specialization" } else { "Subclassification" };
            takes(&[general])?;
            let mut specializes = Vec::new();
            for &j in &kids {
                if self.recs[j].metaclass == general {
                    self.only(j, &[])?;
                    if !self.children(j).is_empty() {
                        return not_yet(format!("a new {general} owns nothing (as this backend writes it)"));
                    }
                    let end = if general == "Specialization" { "general" } else { "superclassifier" };
                    specializes.push(self.target_ref(t, ctx, self.end(j, end)?)?);
                }
            }
            if type_member {
                return not_yet(format!("a {mc} in a type through an OwningMembership is not written yet"));
            }
            return Ok(MemberKind::Definition(Definition {
                prefix: DefPrefix {
                    is_abstract: self.boolean(m, "isAbstract").unwrap_or(false),
                    is_variation: self.boolean(m, "isVariation").unwrap_or(false),
                    is_individual: self.boolean(m, "isIndividual").unwrap_or(false),
                    metadata: Vec::new(),
                },
                kind,
                id,
                specializes,
                is_parallel: false,
                is_sufficient: self.boolean(m, "isSufficient").unwrap_or(false),
                multiplicity: None,
                conjugates: Vec::new(),
                disjoint_from: Vec::new(),
                unions: Vec::new(),
                intersects: Vec::new(),
                differences: Vec::new(),
                body: self.body(t, ctx, m, d, &kids)?,
            }));
        }
        if let Some(kind) = usage_kind_new(mc, d) {
            self.only(
                m,
                &[
                    "declaredName", "declaredShortName", "direction", "isAbstract", "isComposite", "isConstant", "isDerived", "isEnd",
                    "isIndividual", "isOrdered", "isPortion", "isSufficient", "isUnique", "isVariation", "isVariable", "portionKind",
                ],
            )?;
            takes(&["FeatureTyping", "Subsetting", "Redefinition", "ReferenceSubsetting", "FeatureValue"])?;
            let sysml = d == Dialect::Sysml;
            let portion = match self.string(m, "portionKind").as_deref() {
                Some("snapshot") => Some(PortionKind::Snapshot),
                Some("timeslice") => Some(PortionKind::Timeslice),
                _ => None,
            };
            if !sysml && portion.is_some() {
                return not_yet("the KerML notation writes no portionKind".to_string());
            }
            if sysml && self.boolean(m, "isPortion") == Some(true) && portion.is_none() {
                return not_yet("the SysML notation writes a portion with its kind (snapshot, timeslice): set portionKind".to_string());
            }
            if sysml && self.boolean(m, "isVariable") == Some(true) {
                return not_yet("the SysML notation writes no isVariable on a usage".to_string());
            }
            let composite = self.boolean(m, "isComposite");
            let prefix = UsagePrefix {
                direction: match self.string(m, "direction").as_deref() {
                    Some("in") => Some(FeatureDirection::In),
                    Some("out") => Some(FeatureDirection::Out),
                    Some("inout") => Some(FeatureDirection::InOut),
                    _ => None,
                },
                is_derived: self.boolean(m, "isDerived").unwrap_or(false),
                is_abstract: self.boolean(m, "isAbstract").unwrap_or(false),
                is_variation: self.boolean(m, "isVariation").unwrap_or(false),
                is_constant: self.boolean(m, "isConstant").unwrap_or(false),
                is_ref: sysml && composite == Some(false),
                is_end: self.boolean(m, "isEnd").unwrap_or(false),
                is_individual: self.boolean(m, "isIndividual").unwrap_or(false),
                portion,
                is_composite: !sysml && composite == Some(true),
                is_portion: !sysml && self.boolean(m, "isPortion") == Some(true),
                is_variable: !sysml && self.boolean(m, "isVariable") == Some(true),
                is_type_member: type_member,
                ..Default::default()
            };
            let (mut typed, mut subsets, mut redefines, mut references) = (Vec::new(), Vec::new(), Vec::new(), Vec::new());
            let mut value: Option<ValueClause> = None;
            for &j in &kids {
                let k = self.recs[j].metaclass.as_str();
                if member_relationship(k) {
                    continue;
                }
                if k == "FeatureValue" {
                    if value.is_some() {
                        return refused("a Feature has at most one FeatureValue (KerML 8.3.4.10.2)".to_string());
                    }
                    value = Some(self.feature_value(j)?);
                    continue;
                }
                self.only(j, &[])?;
                if !self.children(j).is_empty() {
                    return not_yet(format!("a new {k} owns nothing (as this backend writes it)"));
                }
                match k {
                    "FeatureTyping" => typed.push(TypeRef { is_conjugated: false, target: self.target_ref(t, ctx, self.end(j, "type")?)? }),
                    "Subsetting" => subsets.push(self.target_ref(t, ctx, self.end(j, "subsettedFeature")?)?),
                    "Redefinition" => redefines.push(self.target_ref(t, ctx, self.end(j, "redefinedFeature")?)?),
                    _ => references.push(self.target_ref(t, ctx, self.end(j, "referencedFeature")?)?),
                }
            }
            if references.len() > 1 {
                return refused("Feature::ownedReferenceSubsetting [0..1]: a feature has at most one ReferenceSubsetting".to_string());
            }
            if let Some((v, (is_default, is_initial))) = &c.value {
                if value.is_some() {
                    return refused("a Feature has at most one FeatureValue (KerML 8.3.4.10.2): the new feature has a FeatureValue and a value".to_string());
                }
                let expr = value_expr(t, ctx, v).map_err(|e| (Status::NotImplemented, format!("createValue: {e}")))?;
                value = Some(ValueClause { kind: value_kind(*is_default, *is_initial), expr });
            }
            let mut specializations = Vec::new();
            if !typed.is_empty() {
                specializations.push(FeatureSpecialization::TypedBy(typed));
            }
            if !subsets.is_empty() {
                specializations.push(FeatureSpecialization::Subsets(subsets));
            }
            if !redefines.is_empty() {
                specializations.push(FeatureSpecialization::Redefines(redefines));
            }
            if let Some(r) = references.pop() {
                specializations.push(FeatureSpecialization::References(r));
            }
            let declaration = FeatureDeclaration {
                id,
                specializations,
                is_ordered: self.boolean(m, "isOrdered").unwrap_or(false),
                is_nonunique: self.boolean(m, "isUnique") == Some(false),
                is_sufficient: self.boolean(m, "isSufficient").unwrap_or(false),
                ..Default::default()
            };
            return Ok(MemberKind::Usage(Usage {
                prefix,
                kind,
                declaration,
                detail: UsageDetail::default(),
                value: value.map(Box::new),
                is_parallel: false,
                body: self.body(t, ctx, m, d, &kids)?,
            }));
        }
        let other = if d == Dialect::Kerml { Dialect::Sysml } else { Dialect::Kerml };
        if def_kind(mc, other).is_some() || usage_kind_new(mc, other).is_some() {
            return not_yet(format!("the {} notation writes no {mc}: it is written in a {} file", dialect_name(d), dialect_name(other)));
        }
        not_yet(format!("a new {mc} is not written yet"))
    }

    /// A new FeatureValue record and its value, a literal.
    fn feature_value(&self, j: usize) -> Folded<ValueClause> {
        self.only(j, &["isDefault", "isInitial"])?;
        let kids = self.children(j);
        if kids.iter().any(|&k| self.recs[k].containment == Containment::OwnedRelationship) {
            return not_yet("a new FeatureValue owns no other relationship (as this backend writes it)".to_string());
        }
        if kids.len() != 1 {
            return refused(format!("FeatureValue::value [1]: the new FeatureValue has {} owned related elements", kids.len()));
        }
        let expr = self.literal(kids[0])?;
        Ok(ValueClause { kind: value_kind(self.boolean(j, "isDefault").unwrap_or(false), self.boolean(j, "isInitial").unwrap_or(false)), expr })
    }

    fn literal(&self, k: usize) -> Folded<Expr> {
        let c = &self.recs[k];
        let mc = c.metaclass.as_str();
        if !self.children(k).is_empty() {
            return not_yet(format!("a new {mc} owns nothing (as this backend writes it)"));
        }
        if mc == "NullExpression" {
            self.only(k, &[])?;
            return Ok(expr(ExprKind::Null));
        }
        self.only(k, &["value"])?;
        let v = c.props.get("value").filter(|v| !v.is_null());
        let Some(v) = v else {
            return refused(format!("{mc}::value [1]: the new {mc} has none"));
        };
        let unsigned = |text: String| -> Folded<String> {
            if text.starts_with('-') {
                not_yet(format!("the textual notation writes a {mc}'s value without a sign: a negative number is the operator '-' on a literal (createValue writes it)"))
            } else {
                Ok(text)
            }
        };
        Ok(match mc {
            "LiteralInteger" => number(&Number::Integer(unsigned(v.to_string())?)),
            "LiteralRational" => {
                let text = unsigned(v.as_str().map(str::to_string).unwrap_or_else(|| v.to_string()))?;
                let text = if text.contains(['.', 'e', 'E']) { text } else { text + ".0" };
                number(&Number::Real(text))
            }
            "LiteralBoolean" => expr(ExprKind::Literal(Literal::Bool(v.as_bool().unwrap_or(false)))),
            "LiteralString" => expr(ExprKind::Literal(Literal::String(v.as_str().unwrap_or_default().to_string()))),
            _ => return not_yet(format!("a new {mc} as a value is not written yet (literals and null are)")),
        })
    }
}

fn value_kind(is_default: bool, is_initial: bool) -> ValueKind {
    match (is_default, is_initial) {
        (false, false) => ValueKind::Bound,
        (true, false) => ValueKind::Default,
        (false, true) => ValueKind::Initial,
        (true, true) => ValueKind::DefaultInitial,
    }
}

// ---------------------------------------------------------------- after the commit: the records' elements

/// What reading back a commit found wrong: `end` when a reference resolved to another element (a spelling
/// a second try qualifies), else something the notation wrote otherwise.
pub(crate) struct Mismatch {
    pub end: bool,
    pub message: String,
}

fn same_value(actual: &Json, wanted: &Json) -> bool {
    match (actual, wanted) {
        (Json::Null, Json::Null) => true,
        (a, w) if a == w => true,
        (a, w) => {
            let num = |x: &Json| x.as_f64().or_else(|| x.as_str().and_then(|s| s.parse::<f64>().ok()));
            matches!((num(a), num(w)), (Some(x), Some(y)) if x == y && (a.is_number() || w.is_number()))
        }
    }
}

/// The created element for record `j` among `cands` (the created elements of its metaclass where it is
/// created, in order): the first, or for a membership, the first whose member is of the metaclass of the
/// record's member (a new usage also owns the membership of its default multiplicity).
fn take(after: &mut ResolvedModel, cands: Option<&mut VecDeque<ElementRef>>, recs: &[Creation], j: usize) -> Option<ElementRef> {
    let cands = cands?;
    let member = recs
        .iter()
        .find(|c| c.owner == Target::Pending(j) && c.containment == Containment::OwnedRelatedElement)
        .map(|c| c.metaclass.clone());
    match member {
        Some(mc) if metaclass_conforms(&recs[j].metaclass, "Membership") => {
            let pos = (0..cands.len()).find(|&p| {
                let held = after.property(cands[p], "ownedRelatedElement").map(|v| elements(after, &v)).unwrap_or_default();
                held.iter().any(|&m| after.element_type(m) == mc)
            })?;
            cands.remove(pos)
        }
        _ => cands.pop_front(),
    }
}

/// Pair each creation record with the element the commit created for it, in the copy after the commit, and
/// read back what the edit gave it. `skip`: per live namespace, the new members written for values given
/// there (createValue in a definition or usage), which precede the records' members.
pub(crate) fn match_created(
    before: &mut ResolvedModel,
    after: &mut ResolvedModel,
    recs: &[Creation],
    map: &HashMap<ElementRef, ElementRef>,
    created: &[ElementRef],
    skip: &HashMap<ElementRef, usize>,
) -> Result<Vec<ElementRef>, Mismatch> {
    let new: HashSet<ElementRef> = created.iter().copied().collect();
    let mut out: Vec<Option<ElementRef>> = vec![None; recs.len()];
    let miss = |m: String| Mismatch { end: false, message: m };
    // The created elements an element owns, by metaclass, in order.
    let owned = |r: &mut ResolvedModel, e: ElementRef, c: Containment| -> HashMap<&'static str, VecDeque<ElementRef>> {
        let xs: Vec<ElementRef> = match c {
            Containment::OwnedRelationship => r.owned_relationships(e),
            Containment::OwnedRelatedElement => r.property(e, "ownedRelatedElement").map(|v| elements(r, &v)).unwrap_or_default(),
        };
        let mut g: HashMap<&'static str, VecDeque<ElementRef>> = HashMap::new();
        for x in xs {
            if new.contains(&x) && !flag(r, x, "isImplied") {
                g.entry(r.element_type(x)).or_default().push_back(x);
            }
        }
        g
    };
    let mut owners: Vec<ElementRef> = Vec::new();
    for c in recs {
        if let Target::Live(o) = c.owner {
            if !owners.contains(&o) {
                owners.push(o);
            }
        }
    }
    let mut queue: VecDeque<usize> = VecDeque::new();
    for o in owners {
        let Some(o1) = counterpart(before, after, map, o) else {
            return Err(miss("the element the edit creates in is not found after the commit".to_string()));
        };
        let mut avail = [Containment::OwnedRelationship, Containment::OwnedRelatedElement].map(|c| owned(after, o1, c));
        for _ in 0..skip.get(&o).copied().unwrap_or(0) {
            avail[0].get_mut("FeatureMembership").and_then(VecDeque::pop_front);
        }
        for (i, c) in recs.iter().enumerate().filter(|(_, c)| c.owner == Target::Live(o)) {
            let k = if c.containment == Containment::OwnedRelationship { 0 } else { 1 };
            match take(after, avail[k].get_mut(c.metaclass.as_str()), recs, i) {
                Some(x) => {
                    out[i] = Some(x);
                    queue.push_back(i);
                }
                None => return Err(miss(format!("the SysML Toolkit created no {} where the edit creates one", c.metaclass))),
            }
        }
    }
    while let Some(i) = queue.pop_front() {
        let e1 = out[i].unwrap();
        let mut avail = [Containment::OwnedRelationship, Containment::OwnedRelatedElement].map(|c| owned(after, e1, c));
        for (j, c) in recs.iter().enumerate().filter(|(_, c)| c.owner == Target::Pending(i)) {
            let k = if c.containment == Containment::OwnedRelationship { 0 } else { 1 };
            match take(after, avail[k].get_mut(c.metaclass.as_str()), recs, j) {
                Some(x) => {
                    out[j] = Some(x);
                    queue.push_back(j);
                }
                None => return Err(miss(format!("the SysML Toolkit created no {} in the new {} where the edit creates one", c.metaclass, recs[i].metaclass))),
            }
        }
    }
    let out: Vec<ElementRef> = match out.into_iter().collect::<Option<Vec<_>>>() {
        Some(v) => v,
        None => return Err(miss("an element the edit creates is not created in what the edit creates it in".to_string())),
    };
    for (i, c) in recs.iter().enumerate() {
        let e1 = out[i];
        for (p, v) in &c.props {
            let Ok(actual) = after.property(e1, p) else { continue };
            if !same_value(&actual, v) {
                return Err(miss(format!("the SysML Toolkit wrote the new {}'s {p} as {actual}, not {v}", c.metaclass)));
            }
        }
        for (end, to) in &c.ends {
            let want = match *to {
                Target::Live(x) => counterpart(before, after, map, x),
                Target::Pending(j) => Some(out[j]),
            };
            let got: Vec<ElementRef> = after.property(e1, end).map(|v| elements(after, &v)).unwrap_or_default();
            if want.map_or(true, |w| !got.contains(&w)) {
                let name = |r: &mut ResolvedModel, x: ElementRef| r.element_qualified_name(x).unwrap_or_else(|| r.element_type(x).to_string());
                let got = got.first().map(|&g| name(after, g)).unwrap_or_else(|| "nothing".to_string());
                return Err(Mismatch { end: true, message: format!("the new {}'s {end} is written with a name that the SysML Toolkit resolves to {got}", c.metaclass) });
            }
        }
    }
    Ok(out)
}

#[cfg(test)]
mod tests {
    use super::*;

    /// The compiled-in table reads: every metaclass's settable properties and ends have a type, and an end
    /// another end redefines is that end.
    #[test]
    fn the_table_reads() {
        let t = table();
        assert!(t.relationships.contains("FeatureTyping") && t.related.contains("PartUsage"));
        assert_eq!(t.classes["FeatureTyping"].aliases.get("general").map(String::as_str), Some("type"));
        for (c, e) in &t.classes {
            for p in e.settable.iter().chain(e.ends.iter()) {
                assert!(e.types.contains_key(p), "{c}::{p} has no type");
            }
        }
        assert_eq!(t.enums["VisibilityKind"], ["private", "protected", "public"]);
    }
}
