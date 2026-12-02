package org.openmbee.sysml;

/** A read of an element that the open edit creates: it is read after the edit commits. Within the edit,
 * changes may name it: set its properties, create elements in it, refer to it. */
public final class PendingException extends SdkException {
    public PendingException(String message) {
        super(message);
    }
}
