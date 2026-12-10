package io.github.kotlinmania.unicodewidth

/**
 * Methods for determining displayed width of Unicode characters.
 */
public interface UnicodeWidthChar {
    /**
     * Returns the character's displayed width in columns, or `None` if the
     * character is a control character.
     *
     * This function treats characters in the Ambiguous category according
     * to [Unicode Standard Annex #11](http://www.unicode.org/reports/tr11/)
     * as 1 column wide. This is consistent with the recommendations for non-CJK
     * contexts, or when the context cannot be reliably determined.
     */
    public fun width(): Int?

    /**
     * Returns the character's displayed width in columns, or `None` if the
     * character is a control character.
     *
     * This function treats characters in the Ambiguous category according
     * to [Unicode Standard Annex #11](http://www.unicode.org/reports/tr11/)
     * as 2 columns wide. This is consistent with the recommendations for
     * CJK contexts.
     */
    public fun widthCjk(): Int?
}

/**
 * Methods for determining displayed width of Unicode strings.
 */
public interface UnicodeWidthStr {
    /**
     * Returns the string's displayed width in columns.
     *
     * This function treats characters in the Ambiguous category according
     * to [Unicode Standard Annex #11](http://www.unicode.org/reports/tr11/)
     * as 1 column wide. This is consistent with the recommendations for
     * non-CJK contexts, or when the context cannot be reliably determined.
     */
    public fun width(): Int

    /**
     * Returns the string's displayed width in columns.
     *
     * This function treats characters in the Ambiguous category according
     * to [Unicode Standard Annex #11](http://www.unicode.org/reports/tr11/)
     * as 2 column wide. This is consistent with the recommendations for
     * CJK contexts.
     */
    public fun widthCjk(): Int
}
