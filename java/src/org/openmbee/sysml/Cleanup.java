package org.openmbee.sysml;

import org.openmbee.sysml.classes.Connector;
import org.openmbee.sysml.classes.EndFeatureMembership;
import org.openmbee.sysml.classes.Expression;
import org.openmbee.sysml.classes.FeatureValue;
import org.openmbee.sysml.classes.Import;
import org.openmbee.sysml.classes.Membership;
import org.openmbee.sysml.classes.Namespace;
import org.openmbee.sysml.classes.OwningMembership;
import org.openmbee.sysml.classes.ParameterMembership;
import org.openmbee.sysml.classes.Relationship;

/**
 * What a removal does with an element that refers to a removed one (the edit contract's {@code Cleanup}):
 * called with the edit, the referring element (the relationship that carries the reference: a typing, a
 * specialization, a redefinition, an import, the membership of a feature reference), the property of the
 * referrer that holds the reference ({@code type}, {@code general}, {@code redefinedFeature},
 * {@code importedMembership}, {@code memberElement}) and the removed element it refers to. It makes its
 * changes in the edit: remove the referrer, remove something that holds it, or set the property to another
 * element. A reference it leaves pointing at a removed element refuses the commit.
 *
 * <pre>{@code
 * model.edit(e -> engine.remove(Cleanup::removeReferringMember));
 * model.edit(e -> e.remove(old, (edit, referrer, property, removed) -> edit.set(referrer, property, replacement)));
 * }</pre>
 */
@FunctionalInterface
public interface Cleanup {
    void clean(Edit edit, Element referrer, String property, Element removed);

    /** Remove the referrer, with this same cleanup: the typing, the specialization, the redefinition, the
     *  import go, and the declaration around them stays ({@code part car : Vehicle} becomes {@code part car}). */
    static void removeReferrer(Edit edit, Element referrer, String property, Element removed) {
        edit.remove(referrer, Cleanup::removeReferrer);
    }

    /** Remove the member declaration that holds the reference ({@link #referringMember}), with this same
     *  cleanup: the feature typed by the removed element, the definition that specializes it, the member whose
     *  value refers to it, the import. */
    static void removeReferringMember(Edit edit, Element referrer, String property, Element removed) {
        edit.remove(referringMember(referrer), Cleanup::removeReferringMember);
    }

    /** The member declaration that holds {@code e}: from {@code e} upward, the nearest that is an import owned
     *  by a namespace, or that is not a relationship, not an expression, and not owned through a feature value
     *  or a parameter membership. */
    static Element referringMember(Element e) {
        Element x = e;
        while (x != null) {
            Element owner = x instanceof Relationship r ? r.getOwningRelatedElement() : null;
            if ((x instanceof Import || (x instanceof Membership && !(x instanceof OwningMembership)))
                && owner instanceof Namespace && !(owner instanceof Expression))
                return x;
            Element rel = x.getOwningRelationship();
            boolean connectorEnd = rel instanceof EndFeatureMembership m && m.getOwningRelatedElement() instanceof Connector;
            if (!(x instanceof Expression) && rel instanceof OwningMembership && !(rel instanceof FeatureValue)
                && !(rel instanceof ParameterMembership) && !connectorEnd)
                return x;
            x = owner != null ? owner : rel;
        }
        throw new SdkException("remove: no member declaration holds " + e);
    }
}
