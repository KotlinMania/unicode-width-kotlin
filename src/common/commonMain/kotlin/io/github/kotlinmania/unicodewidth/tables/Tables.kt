// port-lint: source tables.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.unicodewidth.tables

import io.github.kotlinmania.rustlang.core.char.RustChar
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.cmp.Ordering.Equal
import io.github.kotlinmania.rustlang.core.cmp.Ordering.Greater
import io.github.kotlinmania.rustlang.core.cmp.Ordering.Less
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.slice.binarySearchBy

public open class WidthInfo(
    public var value: UShort,
) {
    public var field0: UShort
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): WidthInfo = WidthInfo(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is WidthInfo) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int = this.value.hashCode()

    override fun toString(): String = "WidthInfo(value=$value)"

    /**
     * Whether this width mode is ligatureTransparent
     * (has 5th MSB set.)
     */
    public open fun isLigatureTransparent(): Boolean = (this.value and 0x800u.toUShort()) == 0x800u.toUShort()

    /**
     * Sets 6th MSB.
     */
    public open fun setZwjBit(): WidthInfo = WidthInfo(this.value or 0x400u.toUShort())

    /**
     * Has top bit set
     */
    public open fun isEmojiPresentation(): Boolean = (this.value and WidthInfo.VARIATION_SELECTOR_16.value) == WidthInfo.VARIATION_SELECTOR_16.value

    public open fun isZwjEmojiPresentation(): Boolean = (this.value and 0xB000u.toUShort()) == 0x9000u.toUShort()

    /**
     * Set top bit
     */
    public open fun setEmojiPresentation(): WidthInfo =
        if ((this.value and LIGATURE_TRANSPARENT_MASK) == LIGATURE_TRANSPARENT_MASK || (this.value and 0x9000u.toUShort()) == 0x1000u.toUShort()) {
            WidthInfo(this.value or WidthInfo.VARIATION_SELECTOR_16.value and WidthInfo.VARIATION_SELECTOR_15.value.inv() and WidthInfo.VARIATION_SELECTOR_1_OR_2.value.inv())
        } else {
            WidthInfo.VARIATION_SELECTOR_16
        }

    /**
     * Clear top bit
     */
    public open fun unsetEmojiPresentation(): WidthInfo =
        if ((this.value and LIGATURE_TRANSPARENT_MASK) == LIGATURE_TRANSPARENT_MASK) {
            WidthInfo(this.value and WidthInfo.VARIATION_SELECTOR_16.value.inv())
        } else {
            WidthInfo.DEFAULT
        }

    /**
     * Has 2nd bit set
     */
    public open fun isTextPresentation(): Boolean = (this.value and WidthInfo.VARIATION_SELECTOR_15.value) == WidthInfo.VARIATION_SELECTOR_15.value

    /**
     * Set 2nd bit
     */
    public open fun setTextPresentation(): WidthInfo =
        if ((this.value and LIGATURE_TRANSPARENT_MASK) == LIGATURE_TRANSPARENT_MASK) {
            WidthInfo(this.value or WidthInfo.VARIATION_SELECTOR_15.value and WidthInfo.VARIATION_SELECTOR_16.value.inv() and WidthInfo.VARIATION_SELECTOR_1_OR_2.value.inv())
        } else {
            WidthInfo(WidthInfo.VARIATION_SELECTOR_15.value)
        }

    /**
     * Clear 2nd bit
     */
    public open fun unsetTextPresentation(): WidthInfo = WidthInfo(this.value and WidthInfo.VARIATION_SELECTOR_15.value.inv())

    /**
     * Has 7th bit set
     */
    public open fun isVs12(): Boolean = (this.value and WidthInfo.VARIATION_SELECTOR_1_OR_2.value) == WidthInfo.VARIATION_SELECTOR_1_OR_2.value

    /**
     * Set 7th bit
     */
    public open fun setVs12(): WidthInfo =
        if ((this.value and LIGATURE_TRANSPARENT_MASK) == LIGATURE_TRANSPARENT_MASK) {
            WidthInfo(this.value or WidthInfo.VARIATION_SELECTOR_1_OR_2.value and WidthInfo.VARIATION_SELECTOR_15.value.inv() and WidthInfo.VARIATION_SELECTOR_16.value.inv())
        } else {
            WidthInfo(WidthInfo.VARIATION_SELECTOR_1_OR_2.value)
        }

    /**
     * Clear 7th bit
     */
    public open fun unsetVs12(): WidthInfo = WidthInfo(this.value and WidthInfo.VARIATION_SELECTOR_1_OR_2.value.inv())

    public companion object {
        /**
         * No special handling necessary
         */
        public val DEFAULT: WidthInfo = WidthInfo(0u.toUShort())

        public val LINE_FEED: WidthInfo = WidthInfo(0x1u.toUShort())

        public val EMOJI_MODIFIER: WidthInfo = WidthInfo(0x2u.toUShort())

        public val REGIONAL_INDICATOR: WidthInfo = WidthInfo(0x3u.toUShort())

        public val SEVERAL_REGIONAL_INDICATOR: WidthInfo = WidthInfo(0x4u.toUShort())

        public val EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x5u.toUShort())

        public val ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x1006u.toUShort())

        public val VS16_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x9006u.toUShort())

        public val KEYCAP_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x1007u.toUShort())

        public val VS16_KEYCAP_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x9007u.toUShort())

        public val REGIONAL_INDICATOR_ZWJ_PRESENTATION: WidthInfo = WidthInfo(0x9u.toUShort())

        public val EVEN_REGIONAL_INDICATOR_ZWJ_PRESENTATION: WidthInfo = WidthInfo(0xAu.toUShort())

        public val ODD_REGIONAL_INDICATOR_ZWJ_PRESENTATION: WidthInfo = WidthInfo(0xBu.toUShort())

        public val TAG_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x10u.toUShort())

        public val TAG_D1_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x11u.toUShort())

        public val TAG_D2_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x12u.toUShort())

        public val TAG_D3_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x13u.toUShort())

        public val TAG_A1_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x19u.toUShort())

        public val TAG_A2_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x1Au.toUShort())

        public val TAG_A3_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x1Bu.toUShort())

        public val TAG_A4_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x1Cu.toUShort())

        public val TAG_A5_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x1Du.toUShort())

        public val TAG_A6_END_ZWJ_EMOJI_PRESENTATION: WidthInfo = WidthInfo(0x1Eu.toUShort())

        public val KIRAT_RAI_VOWEL_SIGN_E: WidthInfo = WidthInfo(0x20u.toUShort())

        public val KIRAT_RAI_VOWEL_SIGN_AI: WidthInfo = WidthInfo(0x21u.toUShort())

        public val VARIATION_SELECTOR_1_OR_2: WidthInfo = WidthInfo(0x200u.toUShort())

        public val VARIATION_SELECTOR_15: WidthInfo = WidthInfo(0x4000u.toUShort())

        public val VARIATION_SELECTOR_16: WidthInfo = WidthInfo(0x8000u.toUShort())

        public val JOINING_GROUP_ALEF: WidthInfo = WidthInfo(0x30FFu.toUShort())

        public val COMBINING_LONG_SOLIDUS_OVERLAY: WidthInfo = WidthInfo(0x3CFFu.toUShort())

        public val SOLIDUS_OVERLAY_ALEF: WidthInfo = WidthInfo(0x38FFu.toUShort())

        public val HEBREW_LETTER_LAMED: WidthInfo = WidthInfo(0x3800u.toUShort())

        public val ZWJ_HEBREW_LETTER_LAMED: WidthInfo = WidthInfo(0x3C00u.toUShort())

        public val BUGINESE_LETTER_YA: WidthInfo = WidthInfo(0x3801u.toUShort())

        public val ZWJ_BUGINESE_LETTER_YA: WidthInfo = WidthInfo(0x3C01u.toUShort())

        public val BUGINESE_VOWEL_SIGN_I_ZWJ_LETTER_YA: WidthInfo = WidthInfo(0x3C02u.toUShort())

        public val TIFINAGH_CONSONANT: WidthInfo = WidthInfo(0x3803u.toUShort())

        public val ZWJ_TIFINAGH_CONSONANT: WidthInfo = WidthInfo(0x3C03u.toUShort())

        public val TIFINAGH_JOINER_CONSONANT: WidthInfo = WidthInfo(0x3C04u.toUShort())

        public val LISU_TONE_LETTER_MYA_NA_JEU: WidthInfo = WidthInfo(0x3C05u.toUShort())

        public val OLD_TURKIC_LETTER_ORKHON_I: WidthInfo = WidthInfo(0x3806u.toUShort())

        public val ZWJ_OLD_TURKIC_LETTER_ORKHON_I: WidthInfo = WidthInfo(0x3C06u.toUShort())

        public val KHMER_COENG_ELIGIBLE_LETTER: WidthInfo = WidthInfo(0x3C07u.toUShort())
    }
}

public val LIGATURE_TRANSPARENT_MASK: UShort = 0x2000u.toUShort()

/**
 * The version of [Unicode](http://www.unicode.org/)
 * that this version of unicode-width is based on.
 */
public val UNICODE_VERSION: Triple<UByte, UByte, UByte> = Triple(16u.toUByte(), 0u.toUByte(), 0u.toUByte())

/**
 * Returns the [UAX #11](https://www.unicode.org/reports/tr11/) based width of `c` by
 * consulting a multi-level lookup table.
 *
 * # Maintenance
 * The tables themselves are autogenerated but this function is hardcoded. You should have
 * nothing to worry about if you re-run `unicode.py` (for example, when updating Unicode.)
 * However, if you change the *actual structure* of the lookup tables (perhaps by editing the
 * `makeTables` function in `unicode.py`) you must ensure that this code reflects those changes.
 */
internal fun lookupWidth(c: RustChar): Pair<UByte, WidthInfo> {
    val cp = c.value.toInt()
    val t1Offset = WIDTH_ROOT.value[cp shr 13]
    // Each sub-table in WIDTH_MIDDLE is 7 bits, and each stored entry is a byte,
    // so each sub-table is 128 bytes in size.
    // (Sub-tables are selected using the computed offset from the previous table.)
    val t2Offset = WIDTH_MIDDLE.value[t1Offset.toInt()][cp shr 7 and 0x3F]
    // Each sub-table in WIDTH_LEAVES is 6 bits, but each stored entry is 2 bits.
    // This is accomplished by packing four stored entries into one byte.
    // So each sub-table is 2**(7-2) == 32 bytes in size.
    // Since this is the last table, each entry represents an encoded width.
    val packedWidths = WIDTH_LEAVES.value[t2Offset.toInt()][cp shr 2 and 0x1F]
    // Extract the packed width
    val width = (packedWidths.toUInt() shr (2 * (cp and 0x3))).toUByte() and 0x3u.toUByte()
    return if (width < 3u.toUByte()) {
        Pair(width, WidthInfo.DEFAULT)
    } else {
        when (c) {
            RustChar(0xau) -> Pair(1u.toUByte(), WidthInfo.LINE_FEED)
            RustChar(0x5dcu) -> {
                Pair(1u.toUByte(), WidthInfo.HEBREW_LETTER_LAMED)
            }
            in RustChar(0x622u)..RustChar(0x882u) -> {
                Pair(1u.toUByte(), WidthInfo.JOINING_GROUP_ALEF)
            }
            in RustChar(0x1780u)..RustChar(0x17afu) -> Pair(1u.toUByte(), WidthInfo.KHMER_COENG_ELIGIBLE_LETTER)
            RustChar(0x17d8u) -> Pair(3u.toUByte(), WidthInfo.DEFAULT)
            RustChar(0x1a10u) -> {
                Pair(1u.toUByte(), WidthInfo.BUGINESE_LETTER_YA)
            }
            in RustChar(0x2d31u)..RustChar(0x2d6fu) -> {
                Pair(1u.toUByte(), WidthInfo.TIFINAGH_CONSONANT)
            }
            in RustChar(0xa4fcu)..RustChar(0xa4fdu) -> Pair(1u.toUByte(), WidthInfo.LISU_TONE_LETTER_MYA_NA_JEU)
            RustChar(0xfe01u) -> Pair(0u.toUByte(), WidthInfo.VARIATION_SELECTOR_1_OR_2)
            RustChar(0xfe0eu) -> Pair(0u.toUByte(), WidthInfo.VARIATION_SELECTOR_15)
            RustChar(0xfe0fu) -> Pair(0u.toUByte(), WidthInfo.VARIATION_SELECTOR_16)
            RustChar(0x10c03u) -> Pair(1u.toUByte(), WidthInfo.OLD_TURKIC_LETTER_ORKHON_I)
            RustChar(0x16d67u) -> Pair(1u.toUByte(), WidthInfo.KIRAT_RAI_VOWEL_SIGN_E)
            RustChar(0x16d68u) -> {
                Pair(1u.toUByte(), WidthInfo.KIRAT_RAI_VOWEL_SIGN_AI)
            }
            in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                Pair(1u.toUByte(), WidthInfo.REGIONAL_INDICATOR)
            }
            in RustChar(0x1f3fbu)..RustChar(0x1f3ffu) -> Pair(2u.toUByte(), WidthInfo.EMOJI_MODIFIER)
            else -> Pair(2u.toUByte(), WidthInfo.EMOJI_PRESENTATION)
        }
    }
}

/**
 * Returns the [UAX #11](https://www.unicode.org/reports/tr11/) based width of `c`, or
 * `None` if `c` is a control character.
 * Ambiguous width characters are treated as narrow.
 */
public fun singleCharWidth(c: RustChar): Int? =
    if (c < RustChar(0x7fu)) {
        if (c >= RustChar(0x20u)) {
            // U+0020 to U+007F (exclusive) are single-width ASCII codepoints
            1
        } else {
            // U+0000 to U+0020 (exclusive) are control codes
            null
        }
    } else if (c >= RustChar(0xa0u)) {
        // No characters >= U+00A0 are control codes, so we can consult the lookup tables
        (lookupWidth(c).first).toInt()
    } else {
        // U+007F to U+00A0 (exclusive) are control codes
        null
    }

/**
 * Returns the [UAX #11](https://www.unicode.org/reports/tr11/) based width of `c`.
 * Ambiguous width characters are treated as narrow.
 */
internal fun widthInStr(c: RustChar, nextInfo: WidthInfo): Pair<Byte, WidthInfo> {
    var nextInfo1 = nextInfo
    if (nextInfo1.isEmojiPresentation()) {
        if (startsEmojiPresentationSeq(c)) {
            val width: Byte =
                if (nextInfo1.isZwjEmojiPresentation()) {
                    0
                } else {
                    2
                }
            return Pair(width, WidthInfo.EMOJI_PRESENTATION)
        } else {
            nextInfo1 = nextInfo1.unsetEmojiPresentation()
        }
    }
    return if (c <= RustChar(0xa0u)) {
        when {
            c == RustChar(0xau) -> Pair(1, WidthInfo.LINE_FEED)
            c == RustChar(0xdu) && nextInfo1 == WidthInfo.LINE_FEED -> Pair(0, WidthInfo.DEFAULT)
            else -> Pair(1, WidthInfo.DEFAULT)
        }
    } else {
        // Fast path
        if (nextInfo1 != WidthInfo.DEFAULT) {
            if (c == RustChar(0xfe0fu)) {
                return Pair(0, nextInfo1.setEmojiPresentation())
            }
            if (c == RustChar(0xfe01u)) {
                return Pair(0, nextInfo1.setVs12())
            }
            if (c == RustChar(0xfe0eu)) {
                return Pair(0, nextInfo1.setTextPresentation())
            }
            if (nextInfo1.isTextPresentation()) {
                if (startsNonIdeographicTextPresentationSeq(c)) {
                    return Pair(1, WidthInfo.DEFAULT)
                } else {
                    nextInfo1 = nextInfo1.unsetTextPresentation()
                }
            } else if (nextInfo1.isVs12()) {
                if (
                    when (c) {
                        RustChar(0x2018u), RustChar(0x2019u), RustChar(0x201cu), RustChar(0x201du) -> true
                        else -> false
                    }
                ) {
                    return Pair(2, WidthInfo.DEFAULT)
                } else {
                    nextInfo1 = nextInfo1.unsetVs12()
                }
            }
            if (nextInfo1.isLigatureTransparent()) {
                if (c == RustChar(0x200du)) {
                    return Pair(0, nextInfo1.setZwjBit())
                } else if (isLigatureTransparent(c)) {
                    return Pair(0, nextInfo1)
                }
            }
            run {
                val matchVal = Pair(nextInfo1, c)
                when {
                    // Arabic Lam-Alef ligature
                    matchVal.first == WidthInfo.JOINING_GROUP_ALEF && (matchVal.second == RustChar(0x644u) || matchVal.second in RustChar(0x6b5u)..RustChar(0x6b8u) || matchVal.second == RustChar(0x76au) || matchVal.second == RustChar(0x8a6u) || matchVal.second == RustChar(0x8c7u)) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    matchVal.first == WidthInfo.JOINING_GROUP_ALEF && isTransparentZeroWidth(c) -> {
                        return Pair(0, WidthInfo.JOINING_GROUP_ALEF)
                    }
                    // Hebrew Alef-ZWJ-Lamed ligature
                    matchVal.first == WidthInfo.ZWJ_HEBREW_LETTER_LAMED && matchVal.second == RustChar(0x5d0u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Khmer coeng signs
                    matchVal.first == WidthInfo.KHMER_COENG_ELIGIBLE_LETTER && matchVal.second == RustChar(0x17d2u) -> {
                        return Pair(-1, WidthInfo.DEFAULT)
                    }
                    // Buginese <a, -i> ZWJ ya ligature
                    matchVal.first == WidthInfo.ZWJ_BUGINESE_LETTER_YA && matchVal.second == RustChar(0x1a17u) -> {
                        return Pair(0, WidthInfo.BUGINESE_VOWEL_SIGN_I_ZWJ_LETTER_YA)
                    }
                    matchVal.first == WidthInfo.BUGINESE_VOWEL_SIGN_I_ZWJ_LETTER_YA && matchVal.second == RustChar(0x1a15u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Tifinagh bi-consonants
                    (matchVal.first == WidthInfo.TIFINAGH_CONSONANT || matchVal.first == WidthInfo.ZWJ_TIFINAGH_CONSONANT) && matchVal.second == RustChar(0x2d7fu) -> {
                        return Pair(1, WidthInfo.TIFINAGH_JOINER_CONSONANT)
                    }
                    matchVal.first == WidthInfo.ZWJ_TIFINAGH_CONSONANT && (matchVal.second in RustChar(0x2d31u)..RustChar(0x2d65u) || matchVal.second == RustChar(0x2d6fu)) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    matchVal.first == WidthInfo.TIFINAGH_JOINER_CONSONANT && (matchVal.second in RustChar(0x2d31u)..RustChar(0x2d65u) || matchVal.second == RustChar(0x2d6fu)) -> {
                        return Pair(-1, WidthInfo.DEFAULT)
                    }
                    // Lisu tone letter combinations
                    matchVal.first == WidthInfo.LISU_TONE_LETTER_MYA_NA_JEU && matchVal.second in RustChar(0xa4f8u)..RustChar(0xa4fbu) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Old Turkic ligature
                    matchVal.first == WidthInfo.ZWJ_OLD_TURKIC_LETTER_ORKHON_I && matchVal.second == RustChar(0x10c32u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Emoji modifier
                    matchVal.first == WidthInfo.EMOJI_MODIFIER && isEmojiModifierBase(c) -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    // Regional indicator
                    (matchVal.first == WidthInfo.REGIONAL_INDICATOR || matchVal.first == WidthInfo.SEVERAL_REGIONAL_INDICATOR) && matchVal.second in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                        return Pair(1, WidthInfo.SEVERAL_REGIONAL_INDICATOR)
                    }
                    // ZWJ emoji
                    (matchVal.first == WidthInfo.EMOJI_PRESENTATION || matchVal.first == WidthInfo.SEVERAL_REGIONAL_INDICATOR || matchVal.first == WidthInfo.EVEN_REGIONAL_INDICATOR_ZWJ_PRESENTATION || matchVal.first == WidthInfo.ODD_REGIONAL_INDICATOR_ZWJ_PRESENTATION || matchVal.first == WidthInfo.EMOJI_MODIFIER) && matchVal.second == RustChar(0x200du) -> {
                        return Pair(0, WidthInfo.ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && matchVal.second == RustChar(0x20e3u) -> {
                        return Pair(0, WidthInfo.KEYCAP_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.VS16_ZWJ_EMOJI_PRESENTATION && startsEmojiPresentationSeq(c) -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.VS16_KEYCAP_ZWJ_EMOJI_PRESENTATION && (matchVal.second in RustChar(0x30u)..RustChar(0x39u) || matchVal.second == RustChar(0x23u) || matchVal.second == RustChar(0x2au)) -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                        return Pair(1, WidthInfo.REGIONAL_INDICATOR_ZWJ_PRESENTATION)
                    }
                    (matchVal.first == WidthInfo.REGIONAL_INDICATOR_ZWJ_PRESENTATION || matchVal.first == WidthInfo.ODD_REGIONAL_INDICATOR_ZWJ_PRESENTATION) && matchVal.second in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                        return Pair(-1, WidthInfo.EVEN_REGIONAL_INDICATOR_ZWJ_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.EVEN_REGIONAL_INDICATOR_ZWJ_PRESENTATION && matchVal.second in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                        return Pair(3, WidthInfo.ODD_REGIONAL_INDICATOR_ZWJ_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0x1f3fbu)..RustChar(0x1f3ffu) -> {
                        return Pair(0, WidthInfo.EMOJI_MODIFIER)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && matchVal.second == RustChar(0xe007fu) -> {
                        return Pair(0, WidthInfo.TAG_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A1_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A1_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A2_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A2_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A3_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A3_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A4_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A4_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A5_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A5_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A6_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    (matchVal.first == WidthInfo.TAG_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A1_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A2_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A3_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A4_END_ZWJ_EMOJI_PRESENTATION) && matchVal.second in RustChar(0xe0030u)..RustChar(0xe0039u) -> {
                        return Pair(0, WidthInfo.TAG_D1_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_D1_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0030u)..RustChar(0xe0039u) -> {
                        return Pair(0, WidthInfo.TAG_D2_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_D2_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0030u)..RustChar(0xe0039u) -> {
                        return Pair(0, WidthInfo.TAG_D3_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    (matchVal.first == WidthInfo.TAG_A3_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A4_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A5_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A6_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_D3_END_ZWJ_EMOJI_PRESENTATION) && matchVal.second == RustChar(0x1f3f4u) -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && lookupWidth(c).second == WidthInfo.EMOJI_PRESENTATION -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_E && matchVal.second == RustChar(0x16d63u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_E && matchVal.second == RustChar(0x16d67u) -> {
                        return Pair(0, WidthInfo.KIRAT_RAI_VOWEL_SIGN_AI)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_E && matchVal.second == RustChar(0x16d68u) -> {
                        return Pair(1, WidthInfo.KIRAT_RAI_VOWEL_SIGN_E)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_E && matchVal.second == RustChar(0x16d69u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_AI && matchVal.second == RustChar(0x16d63u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Fallback
                    else -> {}
                }
            }
        }
        val ret = lookupWidth(c)
        Pair(ret.first.toByte(), ret.second)
    }
}

public fun strWidth(s: String): Int =
    run {
        val scStr0 = s
        val scOut1 = ArrayDeque<RustChar>(scStr0.length)
        var scIdx2 = 0
        while (scIdx2 < scStr0.length) {
            val scHi3 = scStr0[scIdx2].code
            if (scHi3 in 0xD800..0xDBFF && scIdx2 + 1 < scStr0.length && scStr0[scIdx2 + 1].code in 0xDC00..0xDFFF) {
                val scLo4 = scStr0[scIdx2 + 1].code
                scOut1.addLast(RustChar((0x10000 + ((scHi3 - 0xD800) shl 10) + (scLo4 - 0xDC00)).toUInt()))
                scIdx2 += 2
            } else {
                scOut1.addLast(RustChar(scHi3.toUInt()))
                scIdx2 += 1
            }
        }
        scOut1
    }
        .asReversed()
        .fold(Pair(0, WidthInfo.DEFAULT), { (sum, nextInfo), c ->
            val (add, info) = widthInStr(c, nextInfo)
            Pair((sum + (add.toInt())), info)
        })
        .first

/**
 * Returns the [UAX #11](https://www.unicode.org/reports/tr11/) based width of `c` by
 * consulting a multi-level lookup table.
 *
 * # Maintenance
 * The tables themselves are autogenerated but this function is hardcoded. You should have
 * nothing to worry about if you re-run `unicode.py` (for example, when updating Unicode.)
 * However, if you change the *actual structure* of the lookup tables (perhaps by editing the
 * `makeTables` function in `unicode.py`) you must ensure that this code reflects those changes.
 */
internal fun lookupWidthCjk(c: RustChar): Pair<UByte, WidthInfo> {
    val cp = c.value.toInt()
    val t1Offset = WIDTH_ROOT_CJK.value[cp shr 13]
    // Each sub-table in WIDTH_MIDDLE is 7 bits, and each stored entry is a byte,
    // so each sub-table is 128 bytes in size.
    // (Sub-tables are selected using the computed offset from the previous table.)
    val t2Offset = WIDTH_MIDDLE.value[t1Offset.toInt()][cp shr 7 and 0x3F]
    // Each sub-table in WIDTH_LEAVES is 6 bits, but each stored entry is 2 bits.
    // This is accomplished by packing four stored entries into one byte.
    // So each sub-table is 2**(7-2) == 32 bytes in size.
    // Since this is the last table, each entry represents an encoded width.
    val packedWidths = WIDTH_LEAVES.value[t2Offset.toInt()][cp shr 2 and 0x1F]
    // Extract the packed width
    val width = (packedWidths.toUInt() shr (2 * (cp and 0x3))).toUByte() and 0x3u.toUByte()
    return if (width < 3u.toUByte()) {
        Pair(width, WidthInfo.DEFAULT)
    } else {
        when (c) {
            RustChar(0xau) -> Pair(1u.toUByte(), WidthInfo.LINE_FEED)
            RustChar(0x338u) -> Pair(0u.toUByte(), WidthInfo.COMBINING_LONG_SOLIDUS_OVERLAY)
            RustChar(0x5dcu) -> {
                Pair(1u.toUByte(), WidthInfo.HEBREW_LETTER_LAMED)
            }
            in RustChar(0x622u)..RustChar(0x882u) -> {
                Pair(1u.toUByte(), WidthInfo.JOINING_GROUP_ALEF)
            }
            in RustChar(0x1780u)..RustChar(0x17afu) -> Pair(1u.toUByte(), WidthInfo.KHMER_COENG_ELIGIBLE_LETTER)
            RustChar(0x17d8u) -> Pair(3u.toUByte(), WidthInfo.DEFAULT)
            RustChar(0x1a10u) -> {
                Pair(1u.toUByte(), WidthInfo.BUGINESE_LETTER_YA)
            }
            in RustChar(0x2d31u)..RustChar(0x2d6fu) -> {
                Pair(1u.toUByte(), WidthInfo.TIFINAGH_CONSONANT)
            }
            in RustChar(0xa4fcu)..RustChar(0xa4fdu) -> Pair(1u.toUByte(), WidthInfo.LISU_TONE_LETTER_MYA_NA_JEU)
            RustChar(0xfe00u) -> Pair(0u.toUByte(), WidthInfo.VARIATION_SELECTOR_1_OR_2)
            RustChar(0xfe0fu) -> Pair(0u.toUByte(), WidthInfo.VARIATION_SELECTOR_16)
            RustChar(0x10c03u) -> Pair(1u.toUByte(), WidthInfo.OLD_TURKIC_LETTER_ORKHON_I)
            RustChar(0x16d67u) -> Pair(1u.toUByte(), WidthInfo.KIRAT_RAI_VOWEL_SIGN_E)
            RustChar(0x16d68u) -> {
                Pair(1u.toUByte(), WidthInfo.KIRAT_RAI_VOWEL_SIGN_AI)
            }
            in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                Pair(1u.toUByte(), WidthInfo.REGIONAL_INDICATOR)
            }
            in RustChar(0x1f3fbu)..RustChar(0x1f3ffu) -> Pair(2u.toUByte(), WidthInfo.EMOJI_MODIFIER)
            else -> Pair(2u.toUByte(), WidthInfo.EMOJI_PRESENTATION)
        }
    }
}

/**
 * Returns the [UAX #11](https://www.unicode.org/reports/tr11/) based width of `c`, or
 * `None` if `c` is a control character.
 * Ambiguous width characters are treated as wide.
 */
public fun singleCharWidthCjk(c: RustChar): Int? =
    if (c < RustChar(0x7fu)) {
        if (c >= RustChar(0x20u)) {
            // U+0020 to U+007F (exclusive) are single-width ASCII codepoints
            1
        } else {
            // U+0000 to U+0020 (exclusive) are control codes
            null
        }
    } else if (c >= RustChar(0xa0u)) {
        // No characters >= U+00A0 are control codes, so we can consult the lookup tables
        (lookupWidthCjk(c).first).toInt()
    } else {
        // U+007F to U+00A0 (exclusive) are control codes
        null
    }

/**
 * Returns the [UAX #11](https://www.unicode.org/reports/tr11/) based width of `c`.
 * Ambiguous width characters are treated as wide.
 */
internal fun widthInStrCjk(c: RustChar, nextInfo: WidthInfo): Pair<Byte, WidthInfo> {
    var nextInfo1 = nextInfo
    if (nextInfo1.isEmojiPresentation()) {
        if (startsEmojiPresentationSeq(c)) {
            val width: Byte =
                if (nextInfo1.isZwjEmojiPresentation()) {
                    0
                } else {
                    2
                }
            return Pair(width, WidthInfo.EMOJI_PRESENTATION)
        } else {
            nextInfo1 = nextInfo1.unsetEmojiPresentation()
        }
    }
    if (
        (when (nextInfo1) {
            WidthInfo.COMBINING_LONG_SOLIDUS_OVERLAY, WidthInfo.SOLIDUS_OVERLAY_ALEF -> true
            else -> false
        } &&
            when (c) {
                RustChar(0x3cu), RustChar(0x3du), RustChar(0x3eu) -> true
                else -> false
            })
    ) {
        return Pair(2, WidthInfo.DEFAULT)
    }
    return if (c <= RustChar(0xa0u)) {
        when {
            c == RustChar(0xau) -> Pair(1, WidthInfo.LINE_FEED)
            c == RustChar(0xdu) && nextInfo1 == WidthInfo.LINE_FEED -> Pair(0, WidthInfo.DEFAULT)
            else -> Pair(1, WidthInfo.DEFAULT)
        }
    } else {
        // Fast path
        if (nextInfo1 != WidthInfo.DEFAULT) {
            if (c == RustChar(0xfe0fu)) {
                return Pair(0, nextInfo1.setEmojiPresentation())
            }
            if (c == RustChar(0xfe00u)) {
                return Pair(0, nextInfo1.setVs12())
            }
            if (nextInfo1.isVs12()) {
                if (
                    when (c) {
                        RustChar(0x2018u), RustChar(0x2019u), RustChar(0x201cu), RustChar(0x201du) -> true
                        else -> false
                    }
                ) {
                    return Pair(1, WidthInfo.DEFAULT)
                } else {
                    nextInfo1 = nextInfo1.unsetVs12()
                }
            }
            if (nextInfo1.isLigatureTransparent()) {
                if (c == RustChar(0x200du)) {
                    return Pair(0, nextInfo1.setZwjBit())
                } else if (isLigatureTransparent(c)) {
                    return Pair(0, nextInfo1)
                }
            }
            run {
                val matchVal = Pair(nextInfo1, c)
                when {
                    matchVal.first == WidthInfo.COMBINING_LONG_SOLIDUS_OVERLAY && isSolidusTransparent(c) -> {
                        return Pair((lookupWidthCjk(c).first).toByte(), WidthInfo.COMBINING_LONG_SOLIDUS_OVERLAY)
                    }
                    matchVal.first == WidthInfo.JOINING_GROUP_ALEF && matchVal.second == RustChar(0x338u) -> {
                        return Pair(0, WidthInfo.SOLIDUS_OVERLAY_ALEF)
                    }
                    // Arabic Lam-Alef ligature
                    (matchVal.first == WidthInfo.JOINING_GROUP_ALEF || matchVal.first == WidthInfo.SOLIDUS_OVERLAY_ALEF) && (matchVal.second == RustChar(0x644u) || matchVal.second in RustChar(0x6b5u)..RustChar(0x6b8u) || matchVal.second == RustChar(0x76au) || matchVal.second == RustChar(0x8a6u) || matchVal.second == RustChar(0x8c7u)) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    matchVal.first == WidthInfo.JOINING_GROUP_ALEF && isTransparentZeroWidth(c) -> {
                        return Pair(0, WidthInfo.JOINING_GROUP_ALEF)
                    }
                    // Hebrew Alef-ZWJ-Lamed ligature
                    matchVal.first == WidthInfo.ZWJ_HEBREW_LETTER_LAMED && matchVal.second == RustChar(0x5d0u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Khmer coeng signs
                    matchVal.first == WidthInfo.KHMER_COENG_ELIGIBLE_LETTER && matchVal.second == RustChar(0x17d2u) -> {
                        return Pair(-1, WidthInfo.DEFAULT)
                    }
                    // Buginese <a, -i> ZWJ ya ligature
                    matchVal.first == WidthInfo.ZWJ_BUGINESE_LETTER_YA && matchVal.second == RustChar(0x1a17u) -> {
                        return Pair(0, WidthInfo.BUGINESE_VOWEL_SIGN_I_ZWJ_LETTER_YA)
                    }
                    matchVal.first == WidthInfo.BUGINESE_VOWEL_SIGN_I_ZWJ_LETTER_YA && matchVal.second == RustChar(0x1a15u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Tifinagh bi-consonants
                    (matchVal.first == WidthInfo.TIFINAGH_CONSONANT || matchVal.first == WidthInfo.ZWJ_TIFINAGH_CONSONANT) && matchVal.second == RustChar(0x2d7fu) -> {
                        return Pair(1, WidthInfo.TIFINAGH_JOINER_CONSONANT)
                    }
                    matchVal.first == WidthInfo.ZWJ_TIFINAGH_CONSONANT && (matchVal.second in RustChar(0x2d31u)..RustChar(0x2d65u) || matchVal.second == RustChar(0x2d6fu)) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    matchVal.first == WidthInfo.TIFINAGH_JOINER_CONSONANT && (matchVal.second in RustChar(0x2d31u)..RustChar(0x2d65u) || matchVal.second == RustChar(0x2d6fu)) -> {
                        return Pair(-1, WidthInfo.DEFAULT)
                    }
                    // Lisu tone letter combinations
                    matchVal.first == WidthInfo.LISU_TONE_LETTER_MYA_NA_JEU && matchVal.second in RustChar(0xa4f8u)..RustChar(0xa4fbu) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Old Turkic ligature
                    matchVal.first == WidthInfo.ZWJ_OLD_TURKIC_LETTER_ORKHON_I && matchVal.second == RustChar(0x10c32u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Emoji modifier
                    matchVal.first == WidthInfo.EMOJI_MODIFIER && isEmojiModifierBase(c) -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    // Regional indicator
                    (matchVal.first == WidthInfo.REGIONAL_INDICATOR || matchVal.first == WidthInfo.SEVERAL_REGIONAL_INDICATOR) && matchVal.second in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                        return Pair(1, WidthInfo.SEVERAL_REGIONAL_INDICATOR)
                    }
                    // ZWJ emoji
                    (matchVal.first == WidthInfo.EMOJI_PRESENTATION || matchVal.first == WidthInfo.SEVERAL_REGIONAL_INDICATOR || matchVal.first == WidthInfo.EVEN_REGIONAL_INDICATOR_ZWJ_PRESENTATION || matchVal.first == WidthInfo.ODD_REGIONAL_INDICATOR_ZWJ_PRESENTATION || matchVal.first == WidthInfo.EMOJI_MODIFIER) && matchVal.second == RustChar(0x200du) -> {
                        return Pair(0, WidthInfo.ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && matchVal.second == RustChar(0x20e3u) -> {
                        return Pair(0, WidthInfo.KEYCAP_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.VS16_ZWJ_EMOJI_PRESENTATION && startsEmojiPresentationSeq(c) -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.VS16_KEYCAP_ZWJ_EMOJI_PRESENTATION && (matchVal.second in RustChar(0x30u)..RustChar(0x39u) || matchVal.second == RustChar(0x23u) || matchVal.second == RustChar(0x2au)) -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                        return Pair(1, WidthInfo.REGIONAL_INDICATOR_ZWJ_PRESENTATION)
                    }
                    (matchVal.first == WidthInfo.REGIONAL_INDICATOR_ZWJ_PRESENTATION || matchVal.first == WidthInfo.ODD_REGIONAL_INDICATOR_ZWJ_PRESENTATION) && matchVal.second in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                        return Pair(-1, WidthInfo.EVEN_REGIONAL_INDICATOR_ZWJ_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.EVEN_REGIONAL_INDICATOR_ZWJ_PRESENTATION && matchVal.second in RustChar(0x1f1e6u)..RustChar(0x1f1ffu) -> {
                        return Pair(3, WidthInfo.ODD_REGIONAL_INDICATOR_ZWJ_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0x1f3fbu)..RustChar(0x1f3ffu) -> {
                        return Pair(0, WidthInfo.EMOJI_MODIFIER)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && matchVal.second == RustChar(0xe007fu) -> {
                        return Pair(0, WidthInfo.TAG_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A1_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A1_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A2_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A2_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A3_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A3_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A4_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A4_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A5_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_A5_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0061u)..RustChar(0xe007au) -> {
                        return Pair(0, WidthInfo.TAG_A6_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    (matchVal.first == WidthInfo.TAG_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A1_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A2_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A3_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A4_END_ZWJ_EMOJI_PRESENTATION) && matchVal.second in RustChar(0xe0030u)..RustChar(0xe0039u) -> {
                        return Pair(0, WidthInfo.TAG_D1_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_D1_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0030u)..RustChar(0xe0039u) -> {
                        return Pair(0, WidthInfo.TAG_D2_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.TAG_D2_END_ZWJ_EMOJI_PRESENTATION && matchVal.second in RustChar(0xe0030u)..RustChar(0xe0039u) -> {
                        return Pair(0, WidthInfo.TAG_D3_END_ZWJ_EMOJI_PRESENTATION)
                    }
                    (matchVal.first == WidthInfo.TAG_A3_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A4_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A5_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_A6_END_ZWJ_EMOJI_PRESENTATION || matchVal.first == WidthInfo.TAG_D3_END_ZWJ_EMOJI_PRESENTATION) && matchVal.second == RustChar(0x1f3f4u) -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.ZWJ_EMOJI_PRESENTATION && lookupWidthCjk(c).second == WidthInfo.EMOJI_PRESENTATION -> {
                        return Pair(0, WidthInfo.EMOJI_PRESENTATION)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_E && matchVal.second == RustChar(0x16d63u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_E && matchVal.second == RustChar(0x16d67u) -> {
                        return Pair(0, WidthInfo.KIRAT_RAI_VOWEL_SIGN_AI)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_E && matchVal.second == RustChar(0x16d68u) -> {
                        return Pair(1, WidthInfo.KIRAT_RAI_VOWEL_SIGN_E)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_E && matchVal.second == RustChar(0x16d69u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    matchVal.first == WidthInfo.KIRAT_RAI_VOWEL_SIGN_AI && matchVal.second == RustChar(0x16d63u) -> {
                        return Pair(0, WidthInfo.DEFAULT)
                    }
                    // Fallback
                    else -> {}
                }
            }
        }
        val ret = lookupWidthCjk(c)
        Pair(ret.first.toByte(), ret.second)
    }
}

public fun strWidthCjk(s: String): Int =
    run {
        val scStr5 = s
        val scOut6 = ArrayDeque<RustChar>(scStr5.length)
        var scIdx7 = 0
        while (scIdx7 < scStr5.length) {
            val scHi8 = scStr5[scIdx7].code
            if (scHi8 in 0xD800..0xDBFF && scIdx7 + 1 < scStr5.length && scStr5[scIdx7 + 1].code in 0xDC00..0xDFFF) {
                val scLo9 = scStr5[scIdx7 + 1].code
                scOut6.addLast(RustChar((0x10000 + ((scHi8 - 0xD800) shl 10) + (scLo9 - 0xDC00)).toUInt()))
                scIdx7 += 2
            } else {
                scOut6.addLast(RustChar(scHi8.toUInt()))
                scIdx7 += 1
            }
        }
        scOut6
    }
        .asReversed()
        .fold(Pair(0, WidthInfo.DEFAULT), { (sum, nextInfo), c ->
            val (add, info) = widthInStrCjk(c, nextInfo)
            Pair((sum + (add.toInt())), info)
        })
        .first

/**
 * Whether this character is a zero-width character with
 * `JoiningType = Transparent`. Used by the Alef-Lamed ligatures.
 * See also [isLigatureTransparent], a near-subset of this (only ZWJ is excepted)
 * which is transparent for non-Arabic ligatures.
 */
internal fun isTransparentZeroWidth(c: RustChar): Boolean =
    if (lookupWidth(c).first != 0u.toUByte()) {
        // Not zero-width
        false
    } else {
        val cp: UInt = c.value
        NON_TRANSPARENT_ZERO_WIDTHS
            .binarySearchBy({ (lo, hi) ->
                val lo1 =
                    run {
                        val bytesTmp10 = ubyteArrayOf(lo[0], lo[1], lo[2], 0u.toUByte())
                        ((bytesTmp10[3].toUInt() shl 24) or (bytesTmp10[2].toUInt() shl 16) or (bytesTmp10[1].toUInt() shl 8) or bytesTmp10[0].toUInt())
                    }
                val hi1 =
                    run {
                        val bytesTmp11 = ubyteArrayOf(hi[0], hi[1], hi[2], 0u.toUByte())
                        ((bytesTmp11[3].toUInt() shl 24) or (bytesTmp11[2].toUInt() shl 16) or (bytesTmp11[1].toUInt() shl 8) or bytesTmp11[0].toUInt())
                    }
                if (cp < lo1) {
                    Ordering.Greater
                } else if (cp > hi1) {
                    Ordering.Less
                } else {
                    Ordering.Equal
                }
            })
            .isErr()
    }

/**
 * Whether this character is a default-ignorable combining mark
 * or ZWJ. These characters won't interrupt non-Arabic ligatures.
 */
internal fun isLigatureTransparent(c: RustChar): Boolean =
    when (c) {
        RustChar(0x34fu), in RustChar(0x17b4u)..RustChar(0x17b5u), in RustChar(0x180bu)..RustChar(0x180du), RustChar(0x180fu), RustChar(0x200du), in RustChar(0xfe00u)..RustChar(0xfe0fu), in RustChar(0xe0100u)..RustChar(0xe01efu) -> true
        else -> false
    }

/**
 * Whether this character is transparent wrt the effect of
 * U+0338 COMBINING LONG SOLIDUS OVERLAY
 * on its base character.
 */
internal fun isSolidusTransparent(c: RustChar): Boolean {
    val cp: UInt = c.value
    return isLigatureTransparent(c) ||
        SOLIDUS_TRANSPARENT
            .binarySearchBy({ (lo, hi) ->
                val lo1 =
                    run {
                        val bytesTmp12 = ubyteArrayOf(lo[0], lo[1], lo[2], 0u.toUByte())
                        ((bytesTmp12[3].toUInt() shl 24) or (bytesTmp12[2].toUInt() shl 16) or (bytesTmp12[1].toUInt() shl 8) or bytesTmp12[0].toUInt())
                    }
                val hi1 =
                    run {
                        val bytesTmp13 = ubyteArrayOf(hi[0], hi[1], hi[2], 0u.toUByte())
                        ((bytesTmp13[3].toUInt() shl 24) or (bytesTmp13[2].toUInt() shl 16) or (bytesTmp13[1].toUInt() shl 8) or bytesTmp13[0].toUInt())
                    }
                if (cp < lo1) {
                    Ordering.Greater
                } else if (cp > hi1) {
                    Ordering.Less
                } else {
                    Ordering.Equal
                }
            })
            .isOk()
}

/**
 * Whether this character forms an [emoji presentation sequence]
 * (https://www.unicode.org/reports/tr51/#defEmojiPresentationSequence)
 * when followed by `'\u(FEOF)'`.
 * Emoji presentation sequences are considered to have width 2.
 */
public fun startsEmojiPresentationSeq(c: RustChar): Boolean {
    val cp: UInt = c.value
    // First level of lookup uses all but 10 LSB
    val topBits = cp shr 10
    val idxOfLeaf: Int =
        when (topBits) {
            0x0u -> 0
            0x8u -> 1
            0x9u -> 2
            0xAu -> 3
            0xCu -> 4
            0x7Cu -> 5
            0x7Du -> 6
            else -> {
                return false
            }
        }
    // Extract the 3-9th (0-indexed) least significant bits of `cp`,
    // and use them to index into `leafRow`.
    val idxWithinLeaf = Int.tryFrom((cp shr 3) and 0x7Fu).unwrap()
    val leafByte = EMOJI_PRESENTATION_LEAVES.value[idxOfLeaf][idxWithinLeaf]
    // Use the 3 LSB of `cp` to index into `leafByte`.
    return (((leafByte.toUInt() shr ((cp and 7u).toInt())).toUByte()) and 1u.toUByte()) == 1u.toUByte()
}

/**
 * Returns `true` if `c` has default emoji presentation, but forms a [text presentation sequence]
 * (https://www.unicode.org/reports/tr51/#defTextPresentationSequence)
 * when followed by `'\u(FEOE)'`, and is not ideographic.
 * Such sequences are considered to have width 1.
 */
public fun startsNonIdeographicTextPresentationSeq(c: RustChar): Boolean {
    val cp: UInt = c.value
    // First level of lookup uses all but 8 LSB
    val topBits = cp shr 8
    val leaf: List<Pair<UByte, UByte>> =
        when (topBits) {
            0x23u -> TEXT_PRESENTATION_LEAF_0
            0x25u -> TEXT_PRESENTATION_LEAF_1
            0x26u -> TEXT_PRESENTATION_LEAF_2
            0x27u -> TEXT_PRESENTATION_LEAF_3
            0x2Bu -> TEXT_PRESENTATION_LEAF_4
            0x1F0u -> TEXT_PRESENTATION_LEAF_5
            0x1F3u -> TEXT_PRESENTATION_LEAF_6
            0x1F4u -> TEXT_PRESENTATION_LEAF_7
            0x1F5u -> TEXT_PRESENTATION_LEAF_8
            0x1F6u -> TEXT_PRESENTATION_LEAF_9
            else -> {
                return false
            }
        }
    val bottomBits = (cp and 0xFFu).toUByte()
    return leaf
        .binarySearchBy({ (lo, hi) ->
            if (bottomBits < lo) {
                Ordering.Greater
            } else if (bottomBits > hi) {
                Ordering.Less
            } else {
                Ordering.Equal
            }
        })
        .isOk()
}

/**
 * Returns `true` if `c` is an `EmojiModifierBase`.
 */
public fun isEmojiModifierBase(c: RustChar): Boolean {
    val cp: UInt = c.value
    // First level of lookup uses all but 8 LSB
    val topBits = cp shr 8
    val leaf: List<Pair<UByte, UByte>> =
        when (topBits) {
            0x26u -> EMOJI_MODIFIER_LEAF_0
            0x27u -> EMOJI_MODIFIER_LEAF_1
            0x1F3u -> EMOJI_MODIFIER_LEAF_2
            0x1F4u -> EMOJI_MODIFIER_LEAF_3
            0x1F5u -> EMOJI_MODIFIER_LEAF_4
            0x1F6u -> EMOJI_MODIFIER_LEAF_5
            0x1F9u -> EMOJI_MODIFIER_LEAF_6
            0x1FAu -> EMOJI_MODIFIER_LEAF_7
            else -> {
                return false
            }
        }
    val bottomBits = (cp and 0xFFu).toUByte()
    return leaf
        .binarySearchBy({ (lo, hi) ->
            if (bottomBits < lo) {
                Ordering.Greater
            } else if (bottomBits > hi) {
                Ordering.Less
            } else {
                Ordering.Equal
            }
        })
        .isOk()
}

public open class Align32<T>(
    public var value: T,
) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }

    public companion object
}

public open class Align64<T>(
    public var value: T,
) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }

    public companion object
}

public open class Align128<T>(
    public var value: T,
) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }

    public companion object
}

/**
 * Autogenerated. 1 sub-table(s). Consult [lookupWidth] for layout info.)
 */
public val WIDTH_ROOT: Align128<UByteArray> =
    Align128(
        run {
            val hex14 =
                arrayOf(
                    "0001020202030405060708090a0b0c0d020202020202020e020202020202020e0808080808080808080808080808080808080808080808080808080808080808",
                    "0808080808080808080808080808080808080808080808080808080808080808080808080808080808080808080808080f080808080808080808080808080808",
                    "08080808080808080000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000",
                    "00000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000",
                ).joinToString("")
            UByteArray(hex14.length / 2) { i -> ((hex14[i * 2].digitToInt(16) shl 4) or hex14[i * 2 + 1].digitToInt(16)).toUByte() }
        },
    )

/**
 * Autogenerated. 16 sub-table(s). Consult [lookupWidth] for layout info.)
 */
public val WIDTH_ROOT_CJK: Align128<UByteArray> =
    Align128(
        run {
            val hex15 =
                arrayOf(
                    "1011020202030412060708090a0b0c13020202020202020e020202020202020e0808080808080808080808080808080808080808080808080808080808080808",
                    "0808080808080808080808080808080808080808080808080808080808080808080808080808080808080808080808080f08080808080808020202020202020e",
                    "020202020202020e0000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000",
                    "00000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000",
                ).joinToString("")
            UByteArray(hex15.length / 2) { i -> ((hex15[i * 2].digitToInt(16) shl 4) or hex15[i * 2 + 1].digitToInt(16)).toUByte() }
        },
    )

public val WIDTH_MIDDLE_LEN: Int = 20

public val WIDTH_MIDDLE_LEN1: Int = 16

/**
 * Autogenerated. 4 sub-table(s). Consult [lookupWidth] for layout info.
 */
public val WIDTH_MIDDLE: Align64<List<UByteArray>> =
    Align64(
        arrayOf(
            "000102020202030202040205060708090a0b0c0d0e0f101112131415161718191a1b1c1d02021e020202020202021f2021222302242526272829022a02020202",
            "2b2c020202022d2e0202022f303132330202020202023402023536370238393a3b3c3d3e3f393939393939393939393939393939393939393939393939393939",
            "39393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939",
            "39393939393939393940020241420202434445464748024939393939393939393939393939393939393939393939393939393939393939393939393939393939",
            "39393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939394a02020202020202020202020202020202",
            "0202020202020202020202020202020202020202020202020202020202020202020202020202020202020202020202020202393939394b02020202024c4d4e4f",
            "02020250025152020202020202020202020202025354020255025602025758595a5b5c5d5e5f606162630264656667026802696a6b6c02026d6e6f7002717202",
            "02020202020202020202020202020202020202020202020202020202020202020202020202020202730202020202020202020202020202020202020202020202",
            "02020202020202020202020202020202020202020202020202020202020202020202020202020202020202020202020202020202020202020202020202020202",
            "02027402020202020202020202020202020202020275760202027702020278793939393939393939393939393939393939393939393939393939393939393939",
            "3939393939393939393939393939397a3939393939393939397b7c02020202020202020202020202020202020202020202020202020202020202020202020202",
            "020202020202020202020202020202020202020202020202020202020202027d39397e39397f0202020202020202020202020202020202020280020202020202",
            "02020202020202020202020202020202020202020202020202020202020281020202828384028502020202020202020202020202868702020202020202020202",
            "88897602028a0202028b028c02020202028d8e020202020202020202020202028f9002919202939495969798999a029b02029c9d9e9f02020202020202020202",
            "393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939a0",
            "1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d1d0202020202020202020202020202020202020202020202020202020202020202",
            "00a102020202a2a302040205060708090a0b0c0d0e0f101112131415161718191a1b1c1d02021e020202020202021f2021222302242526272829022a02020202",
            "a4a5a6a7a8a9aa2eab39acadaeafb0b1020202020202b202023536370238393a3b3c3d3eb3393939393939393939393939393939393939393939393939393939",
            "3939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939393939394b0202020202b44d4eb5",
            "88897602028a0202028b028c02020202028d8e020202020202020202020202028f90b6b79202939495969798999a029b02029c9d9e9f02020202020202020202",
        ).map { h -> UByteArray(h.length / 2) { i -> ((h[i * 2].digitToInt(16) shl 4) or h[i * 2 + 1].digitToInt(16)).toUByte() } },
    )

public val WIDTH_LEAVES_LEN: Int = 184

public val WIDTH_LEAVES_LEN1: Int = 161

/**
 * Autogenerated. 184 sub-table(s). Consult [lookupWidth] for layout info.
 */
public val WIDTH_LEAVES: Align32<List<UByteArray>> =
    Align32(
        arrayOf(
            "5555755555555555555555555555555555555555555555555555555555555555",
            "5555555555555555555555515555555555555555555555555555555555555555",
            "5555555555555555555555555555555555555555555555555555555555555555",
            "0000000000000000000000000000000000000000000000000000000055555555",
            "1500505555555555555555555555555555555555555555555555555555555555",
            "5555555501000000000000000000001041105555555555575555555555555555",
            "5551555500004054f5dd555555555555555515000000000055555555fc5d5555",
            "5555555555555555555555555555555555555555550500140014045055555555",
            "55555515515555555555555500000000000040555555555555555555d5575555",
            "5555555555555555550500005455555555555555555555555555150000555551",
            "55555555550510000001015055555555555555555555015555555555ffffffff",
            "7f55555550150000555555555555555555550500000000000000000000000000",
            "4055555555555555555555555555455401005451010055550555555555555555",
            "5155555555555555555555555555554401545551551555550555555555555545",
            "4155555555555555555555555555555441151450515555555555555550515555",
            "4155555555555555555555555555555401105451555555550555555555550500",
            "5155555555555555555555555555550401545551550155550555555555555555",
            "4555555555555555555555555555554554555551551555555555555555555555",
            "5454555555555555555555555555550454050450554155550555555555555555",
            "5155555555555555555555555555551444050450554155550555555555555555",
            "5055555555555555555555555555154401545541551555550555555555555555",
            "5155555555555555555555555555555555554515054455155555555555555555",
            "5555555555555555555555555100405555150040555555555555555555555555",
            "5555555555555555555555555100005455550040555555555555555555555555",
            "5555555555555055555555555511515555555555555555555555555501000040",
            "0004550100000100000000000000005455455555555555555555555555555555",
            "5555555555555555555555010400414155555555555550055455555501545555",
            "4541555155555551555555555555555555555555555555555555555555555555",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa0000000000000000",
            "0000000000000000000000000000000000000000000000000000000000000000",
            "5555555555555555555555555555555555555555555555015555555555555555",
            "5555555505505555555555550554555555555555055555555555555505555555",
            "7ffffdf7fffdd75f77d6d5d75510005055450100005557515555555555555555",
            "5555150055555555555555555555555555555555555555555555555555555555",
            "5541555555555555555551555555555555555555555555555555555555555555",
            "5555555555555555401554554555015555555555555555555555555555555555",
            "5555555557151455555555555555555555555555554500404401005415000014",
            "5555555555555555555555550000000000000040555555555555555555555555",
            "0055555555555555555555555500005005545555555555555555150000555555",
            "5055555555555555055000505555555555555555555555555545501100555555",
            "5555555555555555555555000005555555555555555555555555555555555555",
            "5555555555555555555555555555555555555555400000000400545155545055",
            "5555555555555555555555555555555500000000000000000000000000000000",
            "5555150055555555555505405555555555555555555555550000000055555555",
            "5555555555555555555555555555555555555555000000000000000054555555",
            "555555555555f555555569555555555555555555555555555555555555555555",
            "5555555555555555555555555555555555555555555555555555fd57d7555555",
            "555555555555555555555555555555555555555555555555555555555555557d",
            "55555555555f555555555555aaaa55555555ffffff55555555555555555555d5",
            "5555a5aad55555555d55f5555555557d555f55755557555555557555f55d755d",
            "555df55555555555555557555555555555555577d5df55555555555555555555",
            "5555555555fd555555555555575555d555555555555555555555555555555555",
            "555555555555d557555555555555555555555555575d55555555555555555555",
            "5555555555555555555555555555555555555555555555555555551550555555",
            "555555555555555555555555fdffffffffffffffffffffffff5f55d555555555",
            "5555555555555555555555555555555555555555555555550000000000000000",
            "aaaaaaaaaaaa9aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa555555",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa5a555555555555aaaaaaaa",
            "aaaaaaaaaaaaaaaaaaaa0a00aaaaaa6aa9aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            "aaaaaaaaaa6a81aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            "55a9aaaaaaaaaaaaaaaaaaaaa9aaaaaaaaaaaaaaaaaaaaaaaaa8aaaaaaaaaaaa",
            "aaaaaa6aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa5a5595aaaaaaaa",
            "aaaaaaaaaaaaaa6aaaaaaaaaaaaaaaaaaaaa5555aaaaaaaaaaaaaaaaaaaaaaaa",
            "aaaaaa56aaaaaaaaaaaaaaaaaaaaaaaaaa6a555555555555555555555555555f",
            "5555555555555555555555555555555555555555555555555555551540000050",
            "5555555555555505555555555555555555555555555555555555555550555555",
            "4545155555555555554155545555555555555555555555555555555555555555",
            "5555555555555555555555555555555555505555555555550000000050554515",
            "555555555555555555050050555555555515000010555555aaaaaaaaaaaaaa56",
            "4055555555555555555555551505505054555555555555555551555555555555",
            "5555555555555555555501404141555515555554555555555555555555555554",
            "5555555555555555555555550414540551555555555555555555555055455555",
            "5555555555555555555555555555555555555555555555555551545155555555",
            "aaaaaaaaaaaaaaaaaa5555550000000000401500000000000000000000000055",
            "5555555555555545555555555555555555555555555555555555555555555555",
            "0c0000f0aaaa5a5500000000aaaaaaaaaaaaaaaa6aaaaaaaaa6aaa5555555555",
            "5555555555555555555555555555555555555555555555555555555555555515",
            "a9aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa5655555555555555",
            "555555555555550554555555555555555555555555555555aa6a555500005455",
            "5555555555555555555555555555555555555555555555555555555555555551",
            "5555555555555555555555555555555555555555555555555455555555555555",
            "5555555555555555555555555555555555555555555555555555555555054055",
            "0141550055555555555555555555401555555555555555555555555555555555",
            "5555555555555555555555555555555555555555555555555541555555555555",
            "d555555555555555555555555555555555555555555555555555555555555555",
            "5555555555555555550055555555555555555555555555555555015055555555",
            "5555555555555555555515545555555555555555555555555555555555555500",
            "5555555555555555555555555555555555050000545555555555555555555555",
            "0550555555555555555555555555555555555555555555555555555555555555",
            "5155555555555555555555555555000000405555555555555555555514545515",
            "5055555555555555555555551540415545555555555555555555555555555555",
            "4055555555555555551500010054555555555555555555555555555515555555",
            "5055555555555555555555555505004004550114555555555555555555555555",
            "5555555555555555555555155000554551555555555555555555555555555555",
            "5555555555555555555555555555555555555555555555151500405555555555",
            "5055555555555555555555555555154454555551551555555505005400545555",
            "5555555555555555555555555555140044115005405555554155555555555555",
            "5555555555555555555555555555000005445555555555455555555555555555",
            "5555555555555555555555551400441104555555555555555555555555555555",
            "5555555555555555555555150550551054555555555555505555555555555555",
            "5555555555555555555555551500401154555555555555555555555555555555",
            "5555555555555555555515510000555555555555555555555555555555555555",
            "5555555555555511051000555555555555555555555555555555555555555555",
            "5555555555555555555555150000415555555555555555555555555555555555",
            "5555555555555555555555555455150011555555555555555555555555555555",
            "5555555555555555555555555555555555555555550005555455555555555555",
            "0100405555555555555555551500044055155555014001555555555555555555",
            "5500000000405055555555555555555555555555555555555555555555555555",
            "5555555555555555555555550040001055555555555555555555555555555555",
            "5555555505000000000005000441555555555555555555555555555555555555",
            "5555555555555555555555550140451000005555555555555555555555555555",
            "5555555550115555555555555555555555555555555555555555555555555555",
            "5555555555555555555555555555555555555555555555555555555515545555",
            "4055555555555555555555555505405540555555555545555555555555555555",
            "5555555555555555555555555555555554150000005055555555555555555555",
            "5555555555555505000050015555555555555555555555555555555555555555",
            "5555555555555555555555555555555555555555555555555555555500545555",
            "5555555555555555555555550040555555555555555555555555555555555555",
            "55555555555555555555555555555555555555555555555555d5575555555555",
            "5555555555555555555555555555555555555515555555555555555555555555",
            "555555154055555555555555555555555555555555555555aa54555550555555",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa5555",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa5a55555555555555555595",
            "aaaa565555555555555555555555555555555555555555555555555555555555",
            "55555555555555555555555555555555555555555555555555555555aaa9aa69",
            "aaaaaaaaaaaaaaaa6a55555565555555555555556a59555555aa5555aaaaaaaa",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa55",
            "5555555555555541005555555555555555555555555555555555555555555555",
            "0000000000000000000000500000000000405555555555555555555555555555",
            "5555555555555555555555555555555555555555555555555501500100000000",
            "4001005555555555555505505555555555555555555555555555555555555555",
            "5555555555555555555555555555555505545555555555555555555555555555",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa6a5555aaaaaaaaaa6a5555",
            "0000000000000000000000000040150000000000000000000000005455515555",
            "5554555555551500010000005555555555555555555555555555555555555555",
            "0040000000001400100440555555555555555555555555555555555555555555",
            "5555551555555555555555555555555555555555555555555555555555555555",
            "5555555555555555555555455555555555555555555555555555550055555555",
            "5555555555555555555555555555555555555555555555555555550055555555",
            "5555555555555555555555555555555555555555555555555555550555555555",
            "5555555555555555555555555555555555555555004055555555555555555555",
            "5555555555555555555555555555555555004055555555555555555555555555",
            "5557555555555555555555555555555555555555555555555555555555555555",
            "55555555555555555555555555555555555555d5555555555555555555555555",
            "55555575fdff7f555555555555555555555555555555555555f5ffffffffffff",
            "6e555555aaaabaaaaaaaaaeafabfbf55aaaa56555f555555aa5a555555555555",
            "ffffffffffffffff575555fdffdffffffffffffffffffffffffffffffffffff7",
            "ffffffffff555555ffffffffffffffffffff7fd5ff555555ffffffff5757ffff",
            "ffffffffffffffffffffffffffffff7ff7ffffffffffffffffffffffffffffff",
            "ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffd7",
            "ffffffffffffffffffffffffffffff5f5555d57fffffffffffff555555557555",
            "55555555557d555555575555555555555555555555555555555555555555d5ff",
            "ffffffffffffffffffffffffffffffffffffffff555555555555555555555555",
            "ffffffffffffffffffffffffffffffffff5f55577ffd55ff5555d55755ffff57",
            "555555555555555555555555555555555555555555555555ffffff5557555555",
            "555555ffffffffffffffffffffff7fffffdfffffffffffffffffffffffffffff",
            "ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff",
            "55555555555555555555555555555555555555555555555555555555ffffff57",
            "ffff5fd5ffffffffffffffffffffffffff7f55f5ffffffd7ffff5f55ffff5755",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa5a",
            "555555555555555559965561aaa559aa55555555559555555555555555955555",
            "0000000000000000000000000000030000000000000000000000000055555555",
            "5595555555555555555555555555555555555555555555555555555555555555",
            "55551500966a5a5a6aaa0540a659956555555555555555550000000055565555",
            "a956555555555555555555565555555555555555000000000000000054555555",
            "9559595555655555695555555555555555555555aaaaaa6aaaaaaa55aaaa5a55",
            "55555955aaaaaa555555556555555a55555555a5655655555595555555555555",
            "a6969a96595965a996aaaa6655aa555a59555a56655555556aaaa5a55a555555",
            "a5aa5a5555595955555955555555559555555555555555555555555555555555",
            "555555556555f555555569555555555555555555555555555555555555555555",
            "555555555555555555555555555555555555555555555555aaaaaaaaaaaaaaaa",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa55aaaaaaaaaaaaaaaaaa565555",
            "aaaaaaaaa55a55559aaa5a55a5a5555a5aa596a55a555555a55a55955555557d",
            "556959a555af556655555555aaaa55556655ffffff5555559a9a6a9a555555d5",
            "5555a5aad55555a55d55f555555555bd55afaabaaaabaaaa9a55baaafaaebaae",
            "555df55555555555555557555555555955555577d5df55555555555555a5aaaa",
            "aaaaaaaaaafd555555555555575555d555555555555555555555555555555555",
            "555555555555d55755555555555555555555555557ad5a555555555555555555",
            "aaaaaaaaaaaaaa6aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            "030000c0aaaa5a5500000000aaaaaaaaaaaaaaaa6aaaaaaaaa6aaa5555555555",
            "555555555555550554555555555555555555555555555555aa6a555500005459",
            "aaaaaa56aaaaaaaaaaaaaa5aaaaaaaaaaaaaaaaaaaaaaaaaaaaa5a55aaaaaaaa",
            "aaaaaabafeffbfaaaaaaaa5655555555555555555555555555f5ffffffffffff",
        ).map { h -> UByteArray(h.length / 2) { i -> ((h[i * 2].digitToInt(16) shl 4) or h[i * 2 + 1].digitToInt(16)).toUByte() } },
    )

/**
 * Sorted list of codepoint ranges (inclusive)
 * that are zero-width but not `JoiningType = Transparent`
 * Note: can we get better compression?
 */
public val NON_TRANSPARENT_ZERO_WIDTHS: List<Pair<UByteArray, UByteArray>> =
    listOf(
        Pair(ubyteArrayOf(0x05u.toUByte(), 0x06u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x05u.toUByte(), 0x06u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x90u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x91u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xE2u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xE2u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xBEu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBEu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xD7u.toUByte(), 0x09u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xD7u.toUByte(), 0x09u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x3Eu.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Eu.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x57u.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x57u.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xBEu.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBEu.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xD7u.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xD7u.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC0u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC0u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC2u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC2u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC7u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC8u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xCAu.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xCBu.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xD5u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xD6u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x3Eu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Eu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x4Eu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x4Eu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x57u.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x57u.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xCFu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xCFu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xDFu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xDFu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x60u.toUByte(), 0x11u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xFFu.toUByte(), 0x11u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x15u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x15u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x34u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x34u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x0Eu.toUByte(), 0x18u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x0Eu.toUByte(), 0x18u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x35u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x35u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x3Bu.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Bu.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x3Du.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Du.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x43u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x44u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xAAu.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xAAu.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xF2u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF3u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x0Cu.toUByte(), 0x20u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x0Du.toUByte(), 0x20u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x65u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x69u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x2Eu.toUByte(), 0x30u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x2Fu.toUByte(), 0x30u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x64u.toUByte(), 0x31u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x64u.toUByte(), 0x31u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xFAu.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xFAu.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x53u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x53u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC0u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC0u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xB0u.toUByte(), 0xD7u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC6u.toUByte(), 0xD7u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xCBu.toUByte(), 0xD7u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xFBu.toUByte(), 0xD7u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x9Eu.toUByte(), 0xFFu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xA0u.toUByte(), 0xFFu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xF0u.toUByte(), 0xFFu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF8u.toUByte(), 0xFFu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC0u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xC0u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xC2u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xC3u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x35u.toUByte(), 0x12u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x35u.toUByte(), 0x12u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Eu.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Eu.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x4Du.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x4Du.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x57u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x57u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xB8u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xB8u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xC2u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xC2u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xC5u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xC5u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xC7u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xC9u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xCFu.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xCFu.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xD1u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xD1u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xB0u.toUByte(), 0x14u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xB0u.toUByte(), 0x14u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xBDu.toUByte(), 0x14u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xBDu.toUByte(), 0x14u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xAFu.toUByte(), 0x15u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xAFu.toUByte(), 0x15u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xB6u.toUByte(), 0x16u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xB6u.toUByte(), 0x16u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x30u.toUByte(), 0x19u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x30u.toUByte(), 0x19u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Du.toUByte(), 0x19u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Du.toUByte(), 0x19u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Fu.toUByte(), 0x19u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Fu.toUByte(), 0x19u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x41u.toUByte(), 0x19u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x41u.toUByte(), 0x19u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Au.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Au.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x84u.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x89u.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x46u.toUByte(), 0x1Du.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x46u.toUByte(), 0x1Du.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x02u.toUByte(), 0x1Fu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x02u.toUByte(), 0x1Fu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x41u.toUByte(), 0x1Fu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x41u.toUByte(), 0x1Fu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xF0u.toUByte(), 0x6Fu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xF1u.toUByte(), 0x6Fu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x65u.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x66u.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x6Du.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x72u.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x00u.toUByte(), 0x00u.toUByte(), 0x0Eu.toUByte()), ubyteArrayOf(0x00u.toUByte(), 0x00u.toUByte(), 0x0Eu.toUByte())),
        Pair(ubyteArrayOf(0x02u.toUByte(), 0x00u.toUByte(), 0x0Eu.toUByte()), ubyteArrayOf(0x1Fu.toUByte(), 0x00u.toUByte(), 0x0Eu.toUByte())),
        Pair(ubyteArrayOf(0x80u.toUByte(), 0x00u.toUByte(), 0x0Eu.toUByte()), ubyteArrayOf(0xFFu.toUByte(), 0x00u.toUByte(), 0x0Eu.toUByte())),
        Pair(ubyteArrayOf(0xF0u.toUByte(), 0x01u.toUByte(), 0x0Eu.toUByte()), ubyteArrayOf(0xFFu.toUByte(), 0x0Fu.toUByte(), 0x0Eu.toUByte())),
    )

/**
 * Sorted list of codepoint ranges (inclusive)
 * that don't affect how the combining solidus applies
 * (mostly ccc > 1).
 * Note: can we get better compression?
 */
public val SOLIDUS_TRANSPARENT: List<Pair<UByteArray, UByteArray>> =
    listOf(
        Pair(ubyteArrayOf(0x00u.toUByte(), 0x03u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x33u.toUByte(), 0x03u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x39u.toUByte(), 0x03u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x6Fu.toUByte(), 0x03u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x83u.toUByte(), 0x04u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x87u.toUByte(), 0x04u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x91u.toUByte(), 0x05u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBDu.toUByte(), 0x05u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xBFu.toUByte(), 0x05u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBFu.toUByte(), 0x05u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC1u.toUByte(), 0x05u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC2u.toUByte(), 0x05u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC4u.toUByte(), 0x05u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC5u.toUByte(), 0x05u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC7u.toUByte(), 0x05u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC7u.toUByte(), 0x05u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x10u.toUByte(), 0x06u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x1Au.toUByte(), 0x06u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x4Bu.toUByte(), 0x06u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x5Fu.toUByte(), 0x06u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x70u.toUByte(), 0x06u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x70u.toUByte(), 0x06u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xD6u.toUByte(), 0x06u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xDCu.toUByte(), 0x06u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xDFu.toUByte(), 0x06u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xE4u.toUByte(), 0x06u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xE7u.toUByte(), 0x06u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xE8u.toUByte(), 0x06u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xEAu.toUByte(), 0x06u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xEDu.toUByte(), 0x06u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x11u.toUByte(), 0x07u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x11u.toUByte(), 0x07u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x30u.toUByte(), 0x07u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x4Au.toUByte(), 0x07u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xEBu.toUByte(), 0x07u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF3u.toUByte(), 0x07u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xFDu.toUByte(), 0x07u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xFDu.toUByte(), 0x07u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x16u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x19u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x1Bu.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x23u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x25u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x27u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x29u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x2Du.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x59u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x5Bu.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x97u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x9Fu.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xCAu.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xE1u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xE3u.toUByte(), 0x08u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xFFu.toUByte(), 0x08u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x3Cu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Cu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x4Du.toUByte(), 0x09u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x4Du.toUByte(), 0x09u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x51u.toUByte(), 0x09u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x54u.toUByte(), 0x09u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xBCu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBCu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xCDu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xCDu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xFEu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xFEu.toUByte(), 0x09u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x3Cu.toUByte(), 0x0Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Cu.toUByte(), 0x0Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x4Du.toUByte(), 0x0Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x4Du.toUByte(), 0x0Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xBCu.toUByte(), 0x0Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBCu.toUByte(), 0x0Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xCDu.toUByte(), 0x0Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xCDu.toUByte(), 0x0Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x3Cu.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Cu.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x4Du.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x4Du.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xCDu.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xCDu.toUByte(), 0x0Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x3Cu.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Cu.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x4Du.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x4Du.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x55u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x56u.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xBCu.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBCu.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xCDu.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xCDu.toUByte(), 0x0Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x3Bu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Cu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x4Du.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x4Du.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xCAu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xCAu.toUByte(), 0x0Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x38u.toUByte(), 0x0Eu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Au.toUByte(), 0x0Eu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x48u.toUByte(), 0x0Eu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x4Bu.toUByte(), 0x0Eu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xB8u.toUByte(), 0x0Eu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBAu.toUByte(), 0x0Eu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC8u.toUByte(), 0x0Eu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xCBu.toUByte(), 0x0Eu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x18u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x19u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x35u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x35u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x37u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x37u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x39u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x39u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x71u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x75u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x7Au.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x7Du.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x80u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x84u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x86u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x87u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC6u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC6u.toUByte(), 0x0Fu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x37u.toUByte(), 0x10u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x37u.toUByte(), 0x10u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x39u.toUByte(), 0x10u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Au.toUByte(), 0x10u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x8Du.toUByte(), 0x10u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x8Du.toUByte(), 0x10u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x5Du.toUByte(), 0x13u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x5Fu.toUByte(), 0x13u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x14u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x15u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x34u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x34u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xD2u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xD2u.toUByte(), 0x17u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xDDu.toUByte(), 0x17u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xDDu.toUByte(), 0x17u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xA9u.toUByte(), 0x18u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xA9u.toUByte(), 0x18u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x39u.toUByte(), 0x19u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x3Bu.toUByte(), 0x19u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x17u.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x18u.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x60u.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x60u.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x75u.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x7Cu.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x7Fu.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x7Fu.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xB0u.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBDu.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xBFu.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xCEu.toUByte(), 0x1Au.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x34u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x34u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x44u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x44u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x6Bu.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x73u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xAAu.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xABu.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xE6u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xE6u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xF2u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF3u.toUByte(), 0x1Bu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x37u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x37u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xD0u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xD2u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xD5u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xE0u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xEDu.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xEDu.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xF4u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF4u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xF8u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF9u.toUByte(), 0x1Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC0u.toUByte(), 0x1Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xFFu.toUByte(), 0x1Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xD0u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xD1u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xD4u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xD7u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xDBu.toUByte(), 0x20u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xDCu.toUByte(), 0x20u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xE1u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xE1u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xE7u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xE9u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xECu.toUByte(), 0x20u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF0u.toUByte(), 0x20u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xEFu.toUByte(), 0x2Cu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF1u.toUByte(), 0x2Cu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x7Fu.toUByte(), 0x2Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x7Fu.toUByte(), 0x2Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xE0u.toUByte(), 0x2Du.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xFFu.toUByte(), 0x2Du.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x2Au.toUByte(), 0x30u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x2Fu.toUByte(), 0x30u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x99u.toUByte(), 0x30u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x9Au.toUByte(), 0x30u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x6Fu.toUByte(), 0xA6u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x6Fu.toUByte(), 0xA6u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x74u.toUByte(), 0xA6u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x7Du.toUByte(), 0xA6u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x9Eu.toUByte(), 0xA6u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x9Fu.toUByte(), 0xA6u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xF0u.toUByte(), 0xA6u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF1u.toUByte(), 0xA6u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x06u.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x06u.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x2Cu.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x2Cu.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC4u.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC4u.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xE0u.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF1u.toUByte(), 0xA8u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x2Bu.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x2Du.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x53u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x53u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xB3u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xB3u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC0u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC0u.toUByte(), 0xA9u.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xB0u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xB0u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xB2u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xB4u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xB7u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xB8u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xBEu.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xBFu.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xC1u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xC1u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xF6u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xF6u.toUByte(), 0xAAu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0xEDu.toUByte(), 0xABu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0xEDu.toUByte(), 0xABu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x1Eu.toUByte(), 0xFBu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x1Eu.toUByte(), 0xFBu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x20u.toUByte(), 0xFEu.toUByte(), 0x00u.toUByte()), ubyteArrayOf(0x2Fu.toUByte(), 0xFEu.toUByte(), 0x00u.toUByte())),
        Pair(ubyteArrayOf(0x1Bu.toUByte(), 0x01u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x1Bu.toUByte(), 0x01u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x6Bu.toUByte(), 0x01u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x6Bu.toUByte(), 0x01u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xFDu.toUByte(), 0x01u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xFDu.toUByte(), 0x01u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xE0u.toUByte(), 0x02u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xE0u.toUByte(), 0x02u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xF5u.toUByte(), 0x02u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xF5u.toUByte(), 0x02u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x76u.toUByte(), 0x03u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x7Au.toUByte(), 0x03u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xD4u.toUByte(), 0x09u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xD4u.toUByte(), 0x09u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x0Du.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x0Du.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x0Fu.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x0Fu.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x38u.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x38u.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Au.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Au.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Fu.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Fu.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xE5u.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xE6u.toUByte(), 0x0Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x24u.toUByte(), 0x0Du.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x27u.toUByte(), 0x0Du.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x69u.toUByte(), 0x0Du.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x6Du.toUByte(), 0x0Du.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x74u.toUByte(), 0x0Eu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x74u.toUByte(), 0x0Eu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xABu.toUByte(), 0x0Eu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xACu.toUByte(), 0x0Eu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xFDu.toUByte(), 0x0Eu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xFFu.toUByte(), 0x0Eu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x46u.toUByte(), 0x0Fu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x50u.toUByte(), 0x0Fu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x82u.toUByte(), 0x0Fu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x85u.toUByte(), 0x0Fu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x46u.toUByte(), 0x10u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x46u.toUByte(), 0x10u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x70u.toUByte(), 0x10u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x70u.toUByte(), 0x10u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x7Fu.toUByte(), 0x10u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x7Fu.toUByte(), 0x10u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xB9u.toUByte(), 0x10u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xBAu.toUByte(), 0x10u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x00u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x02u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x33u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x34u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x73u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x73u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xC0u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xC0u.toUByte(), 0x11u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xCAu.toUByte(), 0x11u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xCAu.toUByte(), 0x11u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x35u.toUByte(), 0x12u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x36u.toUByte(), 0x12u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xE9u.toUByte(), 0x12u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xEAu.toUByte(), 0x12u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Bu.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Cu.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x4Du.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x4Du.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x66u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x6Cu.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x70u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x74u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xCEu.toUByte(), 0x13u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xD0u.toUByte(), 0x13u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x42u.toUByte(), 0x14u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x42u.toUByte(), 0x14u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x46u.toUByte(), 0x14u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x46u.toUByte(), 0x14u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x5Eu.toUByte(), 0x14u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x5Eu.toUByte(), 0x14u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xC2u.toUByte(), 0x14u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xC3u.toUByte(), 0x14u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xBFu.toUByte(), 0x15u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xC0u.toUByte(), 0x15u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Fu.toUByte(), 0x16u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Fu.toUByte(), 0x16u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xB6u.toUByte(), 0x16u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xB7u.toUByte(), 0x16u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x2Bu.toUByte(), 0x17u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x2Bu.toUByte(), 0x17u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x39u.toUByte(), 0x18u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Au.toUByte(), 0x18u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Du.toUByte(), 0x19u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Eu.toUByte(), 0x19u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x43u.toUByte(), 0x19u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x43u.toUByte(), 0x19u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xE0u.toUByte(), 0x19u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xE0u.toUByte(), 0x19u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x34u.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x34u.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x47u.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x47u.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x99u.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x99u.toUByte(), 0x1Au.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x3Fu.toUByte(), 0x1Cu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x3Fu.toUByte(), 0x1Cu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x42u.toUByte(), 0x1Du.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x42u.toUByte(), 0x1Du.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x44u.toUByte(), 0x1Du.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x45u.toUByte(), 0x1Du.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x97u.toUByte(), 0x1Du.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x97u.toUByte(), 0x1Du.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x41u.toUByte(), 0x1Fu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x42u.toUByte(), 0x1Fu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x2Fu.toUByte(), 0x61u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x2Fu.toUByte(), 0x61u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x30u.toUByte(), 0x6Bu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x36u.toUByte(), 0x6Bu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xF0u.toUByte(), 0x6Fu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xF1u.toUByte(), 0x6Fu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x65u.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x66u.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x6Du.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x72u.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x7Bu.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x82u.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x85u.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x8Bu.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xAAu.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xADu.toUByte(), 0xD1u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x42u.toUByte(), 0xD2u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x44u.toUByte(), 0xD2u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x00u.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x06u.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x08u.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x18u.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x1Bu.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x21u.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x23u.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x24u.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x26u.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x2Au.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x8Fu.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x8Fu.toUByte(), 0xE0u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x30u.toUByte(), 0xE1u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x36u.toUByte(), 0xE1u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xAEu.toUByte(), 0xE2u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xAEu.toUByte(), 0xE2u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xECu.toUByte(), 0xE2u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xEFu.toUByte(), 0xE2u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xECu.toUByte(), 0xE4u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xEFu.toUByte(), 0xE4u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xEEu.toUByte(), 0xE5u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xEFu.toUByte(), 0xE5u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0xD0u.toUByte(), 0xE8u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0xD6u.toUByte(), 0xE8u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x44u.toUByte(), 0xE9u.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x4Au.toUByte(), 0xE9u.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x85u.toUByte(), 0xECu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x85u.toUByte(), 0xECu.toUByte(), 0x01u.toUByte())),
        Pair(ubyteArrayOf(0x15u.toUByte(), 0xEDu.toUByte(), 0x01u.toUByte()), ubyteArrayOf(0x15u.toUByte(), 0xEDu.toUByte(), 0x01u.toUByte())),
    )

/**
 * Array of 1024-bit bitmaps. Index into the correct bitmap with the 10 LSB of your codepoint
 * to get whether it can start an emoji presentation sequence.
 */
public val EMOJI_PRESENTATION_LEAVES: Align128<List<UByteArray>> =
    Align128(
        arrayOf(
            arrayOf(
                "000000000804ff030000000000000000000000000042000000000000000000000000000000000000000000000000000000000000000000000000000000000000",
                "00000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000",
            ).joinToString(""),
            arrayOf(
                "0000000000000010000200000000000000000000000000000000000000000000000000000400000200000000000000000000f003000600000000000000000000",
                "00000000000000000000000000000000000000000000000000000000000000000000000c00010000000000000000000000000000000000000080000000fe0f07",
            ).joinToString(""),
            arrayOf(
                "00000000000000000000000000000000000000000000000004000000000000000000000000000000000000000000000000000000000c40000100000000000078",
                "1f4032214dc4000705ff0f80690100c80000fc1a830c036030c11a000006bf2724bf5420020118009050b800180000000000e000020001800000000000000000",
            ).joinToString(""),
            arrayOf(
                "00000000000000000000000000000000000000000000000000000000000000000000000000003000000000000000000000000000000000000000000000000000",
                "0000000000000000000000000000000000000000000000000000000000000000e000001800000000000021000000000000000000000000000000000000000000",
            ).joinToString(""),
            arrayOf(
                "00000000000001200000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000",
                "00000000000000000000000000000000000080020000000000000000000000000000000000000000000000000000000000000000000000000000000000000000",
            ).joinToString(""),
            arrayOf(
                "1000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000003c000000000000000000000000000000000",
                "040000040080800000000000000000000000000000000000000000000000000000e02010f21f400000000000000000210000c8ce80700000547cf0ff0120a800",
            ).joinToString(""),
            arrayOf(
                "0001208040000080c663080000040020000000000800098800080084703c802e00210c00000000000006ffffff80f903803c0100200106101c000e700a810804",
                "00000100000000000000000000000000802012010020041600e800003f0209000000000000000000000000000000000000000000000000000000000000000000",
            ).joinToString(""),
        ).map { h -> UByteArray(h.length / 2) { i -> ((h[i * 2].digitToInt(16) shl 4) or h[i * 2 + 1].digitToInt(16)).toUByte() } },
    )

public val TEXT_PRESENTATION_LEAF_0: List<Pair<UByte, UByte>> = listOf(Pair(0x1Au.toUByte(), 0x1Bu.toUByte()), Pair(0xE9u.toUByte(), 0xECu.toUByte()), Pair(0xF0u.toUByte(), 0xF0u.toUByte()), Pair(0xF3u.toUByte(), 0xF3u.toUByte()))

public val TEXT_PRESENTATION_LEAF_1: List<Pair<UByte, UByte>> = listOf(Pair(0xFDu.toUByte(), 0xFEu.toUByte()))

public val TEXT_PRESENTATION_LEAF_2: List<Pair<UByte, UByte>> =
    listOf(
        Pair(0x14u.toUByte(), 0x15u.toUByte()),
        Pair(0x48u.toUByte(), 0x53u.toUByte()),
        Pair(0x7Fu.toUByte(), 0x7Fu.toUByte()),
        Pair(0x93u.toUByte(), 0x93u.toUByte()),
        Pair(0xA1u.toUByte(), 0xA1u.toUByte()),
        Pair(0xAAu.toUByte(), 0xABu.toUByte()),
        Pair(0xBDu.toUByte(), 0xBEu.toUByte()),
        Pair(0xC4u.toUByte(), 0xC5u.toUByte()),
        Pair(0xCEu.toUByte(), 0xCEu.toUByte()),
        Pair(0xD4u.toUByte(), 0xD4u.toUByte()),
        Pair(0xEAu.toUByte(), 0xEAu.toUByte()),
        Pair(0xF2u.toUByte(), 0xF3u.toUByte()),
        Pair(0xF5u.toUByte(), 0xF5u.toUByte()),
        Pair(0xFAu.toUByte(), 0xFAu.toUByte()),
        Pair(0xFDu.toUByte(), 0xFDu.toUByte()),
    )

public val TEXT_PRESENTATION_LEAF_3: List<Pair<UByte, UByte>> =
    listOf(
        Pair(0x05u.toUByte(), 0x05u.toUByte()),
        Pair(0x0Au.toUByte(), 0x0Bu.toUByte()),
        Pair(0x28u.toUByte(), 0x28u.toUByte()),
        Pair(0x4Cu.toUByte(), 0x4Cu.toUByte()),
        Pair(0x4Eu.toUByte(), 0x4Eu.toUByte()),
        Pair(0x53u.toUByte(), 0x55u.toUByte()),
        Pair(0x57u.toUByte(), 0x57u.toUByte()),
        Pair(0x95u.toUByte(), 0x97u.toUByte()),
        Pair(0xB0u.toUByte(), 0xB0u.toUByte()),
        Pair(0xBFu.toUByte(), 0xBFu.toUByte()),
    )

public val TEXT_PRESENTATION_LEAF_4: List<Pair<UByte, UByte>> = listOf(Pair(0x1Bu.toUByte(), 0x1Cu.toUByte()), Pair(0x50u.toUByte(), 0x50u.toUByte()), Pair(0x55u.toUByte(), 0x55u.toUByte()))

public val TEXT_PRESENTATION_LEAF_5: List<Pair<UByte, UByte>> = listOf(Pair(0x04u.toUByte(), 0x04u.toUByte()))

public val TEXT_PRESENTATION_LEAF_6: List<Pair<UByte, UByte>> =
    listOf(
        Pair(0x0Du.toUByte(), 0x0Fu.toUByte()),
        Pair(0x15u.toUByte(), 0x15u.toUByte()),
        Pair(0x1Cu.toUByte(), 0x1Cu.toUByte()),
        Pair(0x78u.toUByte(), 0x78u.toUByte()),
        Pair(0x93u.toUByte(), 0x93u.toUByte()),
        Pair(0xA7u.toUByte(), 0xA7u.toUByte()),
        Pair(0xACu.toUByte(), 0xAEu.toUByte()),
        Pair(0xC2u.toUByte(), 0xC2u.toUByte()),
        Pair(0xC4u.toUByte(), 0xC4u.toUByte()),
        Pair(0xC6u.toUByte(), 0xC6u.toUByte()),
        Pair(0xCAu.toUByte(), 0xCAu.toUByte()),
        Pair(0xE0u.toUByte(), 0xE0u.toUByte()),
        Pair(0xEDu.toUByte(), 0xEDu.toUByte()),
    )

public val TEXT_PRESENTATION_LEAF_7: List<Pair<UByte, UByte>> =
    listOf(
        Pair(0x08u.toUByte(), 0x08u.toUByte()),
        Pair(0x15u.toUByte(), 0x15u.toUByte()),
        Pair(0x1Fu.toUByte(), 0x1Fu.toUByte()),
        Pair(0x26u.toUByte(), 0x26u.toUByte()),
        Pair(0x42u.toUByte(), 0x42u.toUByte()),
        Pair(0x46u.toUByte(), 0x49u.toUByte()),
        Pair(0x4Du.toUByte(), 0x4Eu.toUByte()),
        Pair(0x53u.toUByte(), 0x53u.toUByte()),
        Pair(0x6Au.toUByte(), 0x6Au.toUByte()),
        Pair(0x7Du.toUByte(), 0x7Du.toUByte()),
        Pair(0xA3u.toUByte(), 0xA3u.toUByte()),
        Pair(0xB0u.toUByte(), 0xB0u.toUByte()),
        Pair(0xB3u.toUByte(), 0xB3u.toUByte()),
        Pair(0xBBu.toUByte(), 0xBBu.toUByte()),
        Pair(0xBFu.toUByte(), 0xBFu.toUByte()),
        Pair(0xCBu.toUByte(), 0xCBu.toUByte()),
        Pair(0xDAu.toUByte(), 0xDAu.toUByte()),
        Pair(0xDFu.toUByte(), 0xDFu.toUByte()),
        Pair(0xE4u.toUByte(), 0xE6u.toUByte()),
        Pair(0xEAu.toUByte(), 0xEDu.toUByte()),
        Pair(0xF7u.toUByte(), 0xF7u.toUByte()),
        Pair(0xF9u.toUByte(), 0xFBu.toUByte()),
    )

public val TEXT_PRESENTATION_LEAF_8: List<Pair<UByte, UByte>> = listOf(Pair(0x08u.toUByte(), 0x08u.toUByte()), Pair(0x0Du.toUByte(), 0x0Du.toUByte()), Pair(0x12u.toUByte(), 0x13u.toUByte()), Pair(0x50u.toUByte(), 0x67u.toUByte()))

public val TEXT_PRESENTATION_LEAF_9: List<Pair<UByte, UByte>> =
    listOf(
        Pair(0x10u.toUByte(), 0x10u.toUByte()),
        Pair(0x87u.toUByte(), 0x87u.toUByte()),
        Pair(0x8Du.toUByte(), 0x8Du.toUByte()),
        Pair(0x91u.toUByte(), 0x91u.toUByte()),
        Pair(0x94u.toUByte(), 0x94u.toUByte()),
        Pair(0x98u.toUByte(), 0x98u.toUByte()),
        Pair(0xADu.toUByte(), 0xADu.toUByte()),
        Pair(0xB2u.toUByte(), 0xB2u.toUByte()),
        Pair(0xB9u.toUByte(), 0xBAu.toUByte()),
        Pair(0xBCu.toUByte(), 0xBCu.toUByte()),
    )

public val EMOJI_MODIFIER_LEAF_0: List<Pair<UByte, UByte>> = listOf(Pair(0x1Du.toUByte(), 0x1Du.toUByte()), Pair(0xF9u.toUByte(), 0xF9u.toUByte()))

public val EMOJI_MODIFIER_LEAF_1: List<Pair<UByte, UByte>> = listOf(Pair(0x0Au.toUByte(), 0x0Du.toUByte()))

public val EMOJI_MODIFIER_LEAF_2: List<Pair<UByte, UByte>> = listOf(Pair(0x85u.toUByte(), 0x85u.toUByte()), Pair(0xC2u.toUByte(), 0xC4u.toUByte()), Pair(0xC7u.toUByte(), 0xC7u.toUByte()), Pair(0xCAu.toUByte(), 0xCCu.toUByte()))

public val EMOJI_MODIFIER_LEAF_3: List<Pair<UByte, UByte>> =
    listOf(
        Pair(0x42u.toUByte(), 0x43u.toUByte()),
        Pair(0x46u.toUByte(), 0x50u.toUByte()),
        Pair(0x66u.toUByte(), 0x78u.toUByte()),
        Pair(0x7Cu.toUByte(), 0x7Cu.toUByte()),
        Pair(0x81u.toUByte(), 0x83u.toUByte()),
        Pair(0x85u.toUByte(), 0x87u.toUByte()),
        Pair(0x8Fu.toUByte(), 0x8Fu.toUByte()),
        Pair(0x91u.toUByte(), 0x91u.toUByte()),
        Pair(0xAAu.toUByte(), 0xAAu.toUByte()),
    )

public val EMOJI_MODIFIER_LEAF_4: List<Pair<UByte, UByte>> = listOf(Pair(0x74u.toUByte(), 0x75u.toUByte()), Pair(0x7Au.toUByte(), 0x7Au.toUByte()), Pair(0x90u.toUByte(), 0x90u.toUByte()), Pair(0x95u.toUByte(), 0x96u.toUByte()))

public val EMOJI_MODIFIER_LEAF_5: List<Pair<UByte, UByte>> =
    listOf(
        Pair(0x45u.toUByte(), 0x47u.toUByte()),
        Pair(0x4Bu.toUByte(), 0x4Fu.toUByte()),
        Pair(0xA3u.toUByte(), 0xA3u.toUByte()),
        Pair(0xB4u.toUByte(), 0xB6u.toUByte()),
        Pair(0xC0u.toUByte(), 0xC0u.toUByte()),
        Pair(0xCCu.toUByte(), 0xCCu.toUByte()),
    )

public val EMOJI_MODIFIER_LEAF_6: List<Pair<UByte, UByte>> =
    listOf(
        Pair(0x0Cu.toUByte(), 0x0Cu.toUByte()),
        Pair(0x0Fu.toUByte(), 0x0Fu.toUByte()),
        Pair(0x18u.toUByte(), 0x1Fu.toUByte()),
        Pair(0x26u.toUByte(), 0x26u.toUByte()),
        Pair(0x30u.toUByte(), 0x39u.toUByte()),
        Pair(0x3Cu.toUByte(), 0x3Eu.toUByte()),
        Pair(0x77u.toUByte(), 0x77u.toUByte()),
        Pair(0xB5u.toUByte(), 0xB6u.toUByte()),
        Pair(0xB8u.toUByte(), 0xB9u.toUByte()),
        Pair(0xBBu.toUByte(), 0xBBu.toUByte()),
        Pair(0xCDu.toUByte(), 0xCFu.toUByte()),
        Pair(0xD1u.toUByte(), 0xDDu.toUByte()),
    )

public val EMOJI_MODIFIER_LEAF_7: List<Pair<UByte, UByte>> = listOf(Pair(0xC3u.toUByte(), 0xC5u.toUByte()), Pair(0xF0u.toUByte(), 0xF8u.toUByte()))
