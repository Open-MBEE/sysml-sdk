package org.openmbee.sysml;

import java.util.List;

/**
 * What a commit did, or, from {@link Edit#check()}, would do. The lists are immutable.
 *
 * @param textEdits the changes to the model's text, file by file, as an editor applies them: offsets into
 *     each file's text before the commit
 * @param created the elements the commit created, among them those the edit's factories returned (from
 *     {@code check}: empty, since the elements do not exist yet)
 * @param removed the element ids of the elements the commit removed; their handles are gone
 * @param findings the validation rules the changed model breaks that it did not break before
 * @param moved the references the commit moved to another element (a redefinition that comes to redefine the
 *     feature a created redefinition puts in its place)
 */
public record EditReport(List<TextEdit> textEdits, List<Element> created, List<String> removed, List<Finding> findings,
                         List<MovedReference> moved) {
    public EditReport {
        textEdits = List.copyOf(textEdits);
        created = List.copyOf(created);
        removed = List.copyOf(removed);
        findings = List.copyOf(findings);
        moved = List.copyOf(moved);
    }

    /** A report that moved no reference. */
    public EditReport(List<TextEdit> textEdits, List<Element> created, List<String> removed, List<Finding> findings) {
        this(textEdits, created, removed, findings, List.of());
    }
}
