package org.openmbee.sysml;

/** An edit on a model whose backend does not edit: a payload model, or an engine's that answers no edit
 * requests. The SysML Toolkit and the Pilot Implementation backends edit. */
public final class ReadOnlyException extends SdkException {
    public ReadOnlyException(String message) {
        super(message);
    }
}
