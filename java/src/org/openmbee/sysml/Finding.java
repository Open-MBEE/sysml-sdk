package org.openmbee.sysml;

/**
 * A validation rule the changed model breaks that it did not break before. The commit went through.
 *
 * @param rule the rule, by its specification name where it has one ({@code validateFeatureValueOverriding})
 * @param element the element it concerns, or null where the backend names none
 * @param message the backend's message
 */
public record Finding(String rule, Element element, String message) {
}
