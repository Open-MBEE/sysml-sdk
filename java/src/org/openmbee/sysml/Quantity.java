package org.openmbee.sysml;

/**
 * A number with a unit. {@link Edit#createValue} writes it: the unit an element of the library
 * ({@code SI::kilogram}), or a unit as {@code findQuantity} reads it, written by the backend in its notation
 * ({@code 1500 [kg]}); without a unit, the number alone. {@code findQuantity} reads it: the number and the
 * unit as written, the expression {@code kg} (a reference whose referent is SI::kilogram) or {@code m/s};
 * null for a number without a unit.
 *
 * @param number an integer ({@code Integer}, {@code Long}, {@code BigInteger}, ...) or a real ({@code Double},
 *     {@code Float}, {@code BigDecimal}); read, a {@code Long} or a {@code Double}
 * @param unit the unit, or null where the number has none
 */
public record Quantity(Number number, Element unit) {
}
