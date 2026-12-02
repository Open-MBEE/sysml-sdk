package org.openmbee.sysml;

/**
 * Which libraries count. For a convenience list, whose contributions it keeps: {@link #NONE} the model's own
 * elements only, {@link #USER} a user's library packages too (the default), {@link #ALL} the standard library
 * too. For an edit ({@link Model#edit(Libraries)}), which it may change: {@link #NONE} the model's own elements
 * only (the default), {@link #USER} a user's library packages too, {@link #ALL} the standard library too.
 */
public enum Libraries {
    NONE("none"), USER("user"), ALL("all");

    private final String literal;

    Libraries(String literal) {
        this.literal = literal;
    }

    /** The contract's literal ({@code "none"}, {@code "user"}, {@code "all"}). */
    public String literal() {
        return literal;
    }

    /** The setting with the contract's literal {@code literal} ({@code "none"}, {@code "user"}, {@code "all"}).
     *
     * @throws IllegalArgumentException for any other string */
    public static Libraries of(String literal) {
        for (Libraries l : values()) if (l.literal.equals(literal)) return l;
        throw new IllegalArgumentException("libraries " + literal + ": none, user, or all");
    }
}
