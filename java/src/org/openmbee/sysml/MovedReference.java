package org.openmbee.sysml;

/**
 * A reference a commit moved to another element: a redefinition that comes to redefine the feature a created
 * redefinition puts in its place. References stay on their elements; redefinition is the one exception.
 *
 * @param referrer the element that carries the reference (a Redefinition)
 * @param property the property that holds it ({@code redefinedFeature})
 * @param oldTarget the element it referred to before the commit
 * @param newTarget the element it refers to after the commit; from {@code check}, null where the commit creates it
 */
public record MovedReference(Element referrer, String property, Element oldTarget, Element newTarget) {
}
