package org.openmbee.sysml;

/** An edit on a model whose backend does not edit: a payload model, a Pilot Implementation model, an
 * engine's. Only the SysML Toolkit backend edits. */
public final class ReadOnlyException extends SdkException {
    public ReadOnlyException(String message) {
        super(message);
    }
}
