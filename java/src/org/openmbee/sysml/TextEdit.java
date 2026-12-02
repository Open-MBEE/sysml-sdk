package org.openmbee.sysml;

/**
 * A change to a file's text, as an editor applies it: the bytes from {@code start} to {@code end} are
 * replaced by {@code text}.
 *
 * @param file the file (source unit) the change is in
 * @param start where the replaced text starts: an offset in UTF-8 bytes into the file's text before the commit
 * @param end where the replaced text ends (exclusive); {@code start == end} for an insertion
 * @param text the text that replaces it
 */
public record TextEdit(String file, long start, long end, String text) {
}
