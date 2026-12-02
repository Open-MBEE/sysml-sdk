package org.openmbee.sysml;

/** The model breaks the metamodel where a value is read: a reference to an element of the wrong
 * metaclass, such as a specialization whose general type is a package. The message names the
 * property and the reason. Every backend throws it alike: the SysML Toolkit refuses such a
 * reference, and a typed read checks that a reference is to an element of the property's type. */
public final class InvalidModelException extends SdkException {
    public InvalidModelException(String message) {
        super(message);
    }
}
