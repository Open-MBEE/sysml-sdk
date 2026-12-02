package org.openmbee.sysml;

import java.util.Map;

/**
 * The changes of the edit contract on a namespace, as methods of the generated {@code Namespace} interface
 * and its subinterfaces: into the edit given last, else the model's open edit ({@link NoOpenEditException}
 * when there is none).
 */
public interface NamespaceEdits extends Element {
    /** Create a member of this namespace, with the notation's membership and visibility and no properties:
     *  {@link Edit#createMember(Element, java.lang.Class) edit.createMember(this, metaclass)}. */
    default <T extends Element> T createMember(java.lang.Class<T> metaclass) {
        return createMember(metaclass, null, null, Map.of(), null);
    }

    /** Create a member of this namespace, with these properties and the notation's membership and
     *  visibility: {@link Edit#createMember(Element, java.lang.Class, Map) edit.createMember(this, metaclass,
     *  properties)}. The member is pending until the commit. */
    default <T extends Element> T createMember(java.lang.Class<T> metaclass, Map<String, ?> properties) {
        return createMember(metaclass, null, null, properties, null);
    }

    /** Create a member of this namespace, with these properties: {@code edit.createMember(this, metaclass,
     *  properties)}; {@code edit} null for the model's open edit. */
    default <T extends Element> T createMember(java.lang.Class<T> metaclass, Map<String, ?> properties, Edit edit) {
        return createMember(metaclass, null, null, properties, edit);
    }

    /** Create a member of this namespace through the membership and with the visibility given (each null for
     *  the notation's): {@link Edit#createMember(Element, java.lang.Class, java.lang.Class, String, Map)
     *  edit.createMember(this, metaclass, membership, visibility, properties)}. */
    default <T extends Element> T createMember(java.lang.Class<T> metaclass, java.lang.Class<? extends Element> membership,
                                               String visibility, Map<String, ?> properties) {
        return createMember(metaclass, membership, visibility, properties, null);
    }

    /** Create a member of this namespace: {@code edit.createMember(this, metaclass, membership, visibility,
     *  properties)}; {@code edit} null for the model's open edit. Returns the member, pending until the commit. */
    default <T extends Element> T createMember(java.lang.Class<T> metaclass, java.lang.Class<? extends Element> membership,
                                               String visibility, Map<String, ?> properties, Edit edit) {
        return Edit.of(this, edit, "createMember").createMember(this, metaclass, membership, visibility, properties);
    }
}
