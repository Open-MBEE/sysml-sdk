package org.openmbee.sysml;

import java.util.Map;

/**
 * The changes of the edit contract on a relationship, as methods of the generated {@code Relationship}
 * interface and its subinterfaces: into the edit given last, else the model's open edit
 * ({@link NoOpenEditException} when there is none).
 */
public interface RelationshipEdits extends Element {
    /** Create an element this relationship owns, without properties: {@link Edit#newOwnedRelatedElement(Element,
     *  java.lang.Class) edit.newOwnedRelatedElement(this, metaclass)}. */
    default <T extends Element> T newOwnedRelatedElement(java.lang.Class<T> metaclass) {
        return newOwnedRelatedElement(metaclass, Map.of(), null);
    }

    /** Create an element this relationship owns (its new last ownedRelatedElement), with these properties:
     *  {@link Edit#newOwnedRelatedElement(Element, java.lang.Class, Map) edit.newOwnedRelatedElement(this,
     *  metaclass, properties)}. The new element is pending until the commit. */
    default <T extends Element> T newOwnedRelatedElement(java.lang.Class<T> metaclass, Map<String, ?> properties) {
        return newOwnedRelatedElement(metaclass, properties, null);
    }

    /** Create an element this relationship owns, with these properties: {@code edit.newOwnedRelatedElement(this,
     *  metaclass, properties)}; {@code edit} null for the model's open edit. */
    default <T extends Element> T newOwnedRelatedElement(java.lang.Class<T> metaclass, Map<String, ?> properties, Edit edit) {
        return Edit.of(this, edit, "newOwnedRelatedElement").newOwnedRelatedElement(this, metaclass, properties);
    }
}
