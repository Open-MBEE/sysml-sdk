package org.openmbee.sysml;

/**
 * A backend that edits its model: the calls an {@link Edit} makes. Values, properties and reports cross as
 * JSON text, elements by their handles. A backend that does not implement this interface is read-only
 * ({@link ReadOnlyException}).
 *
 * <p>Every change call may throw {@link RefusedException} (the contract refuses the change),
 * {@link NotAnsweredException} (the backend cannot make it), {@link GoneException} (an element given is not
 * in the model any more) or {@link IllegalArgumentException} (an argument of the wrong kind).
 */
public interface EditBackend extends Backend {
    /** Open an edit on the model that may change the libraries {@code libraries} says (none: the model's own
     *  elements only); refused while another one is open. */
    void editBegin(Libraries libraries);

    /** Open an edit on the model that changes the model's own elements only; refused while another one is open. */
    default void editBegin() {
        editBegin(Libraries.NONE);
    }

    /** Drop the open edit's changes and close it; the elements it was creating are gone. */
    void editAbort();

    /**
     * Collect a value for {@code feature} in the namespace {@code place}: {@code value} as JSON
     * ({@code {"integer": "-5"}}, {@code {"real": "0.5"}}, {@code {"boolean": true}}, {@code {"string": "s"}},
     * {@code {"null": true}}, {@code {"quantity": {"number": {...}, "unit": handle}}}, {@code {"reference": handle}});
     * {@code isDefault} and {@code isInitial} null to keep the replaced value's kind.
     */
    void editCreateValue(String feature, String valueJson, Boolean isDefault, Boolean isInitial, String place);

    /** Collect the removal of {@code feature}'s value in the namespace {@code place}. */
    void editClearValue(String feature, String place);

    /** Collect the setting of a property or an end, the value as JSON (an element as {@code {"@id": handle}}). */
    void editSet(String handle, String property, String valueJson);

    /**
     * Create an element of {@code metaclass} owned by {@code owner} through {@code containment}
     * ({@code ownedRelationship} or {@code ownedRelatedElement}), with the properties of the JSON object
     * {@code propertiesJson}; returns its handle, pending until the commit.
     */
    String editNewOwned(String owner, String containment, String metaclass, String propertiesJson);

    /** Take back the element the open edit created last, when nothing in the edit names it. */
    void editDiscard(String handle);

    /** Collect the removal of an element of the model, with what it owns and the membership that declares it;
     *  a reference left to it from an element that stays refuses the commit. */
    void editRemove(String handle);

    /** The references to an element in the model as it is (the open edit's changes not applied), as JSON:
     *  {@code [{"referrer": handle, "property": name}, ...]}, the element carrying each and the property. */
    String referencesTo(String handle);

    /** What committing would do, as the report's JSON; nothing changes and the edit stays open. */
    String editCheck();

    /** Commit the open edit, all or nothing; the report's JSON. On a refusal the edit stays open. */
    String editCommit();
}
