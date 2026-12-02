package org.openmbee.sysml;

/** A change called on an element without an explicit {@link Edit}, while the element's model has no edit
 * open ({@link Model#edit()}). Nothing is collected. */
public final class NoOpenEditException extends SdkException {
    public NoOpenEditException(String message) {
        super(message);
    }
}
