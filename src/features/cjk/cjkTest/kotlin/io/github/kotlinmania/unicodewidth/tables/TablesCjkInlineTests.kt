// port-lint: tests tables.rs
package io.github.kotlinmania.unicodewidth.tables

import io.github.kotlinmania.rustlang.core.char.RustChar
import io.github.kotlinmania.rustlang.core.num.checkedAdd

internal fun strWidthTestCjk(s: String, init: WidthInfo): Int =
    (run { val scStr0 = s; val scOut1 = ArrayDeque<RustChar>(scStr0.length); var scIdx2 = 0; while (scIdx2 < scStr0.length) { val scHi3 = scStr0[scIdx2].code; if (scHi3 in 0xD800..0xDBFF && scIdx2 + 1 < scStr0.length) { val scLo4 = scStr0[scIdx2 + 1].code; if (scLo4 in 0xDC00..0xDFFF) { scOut1.addLast(RustChar((0x10000 + ((scHi3 - 0xD800) shl 10) + (scLo4 - 0xDC00)).toUInt())); scIdx2 += 2; continue } }; scOut1.addLast(RustChar(scHi3.toUInt())); scIdx2 += 1 }; scOut1 }).asReversed().fold(Pair(0, init), { (sum, nextInfo), c ->
        val (add, info) = widthInStrCjk(c, nextInfo)
        Pair(sum.checkedAdd(add.toInt())!!, info)
    }).first

public var NORMALIZATION_TEST_WIDTHS_CJK: List<WidthInfo> = listOf(WidthInfo.DEFAULT, WidthInfo.LINE_FEED, WidthInfo.EMOJI_MODIFIER, WidthInfo.REGIONAL_INDICATOR, WidthInfo.SEVERAL_REGIONAL_INDICATOR, WidthInfo.EMOJI_PRESENTATION, WidthInfo.ZWJ_EMOJI_PRESENTATION, WidthInfo.VS16_ZWJ_EMOJI_PRESENTATION, WidthInfo.KEYCAP_ZWJ_EMOJI_PRESENTATION, WidthInfo.VS16_KEYCAP_ZWJ_EMOJI_PRESENTATION, WidthInfo.REGIONAL_INDICATOR_ZWJ_PRESENTATION, WidthInfo.EVEN_REGIONAL_INDICATOR_ZWJ_PRESENTATION, WidthInfo.ODD_REGIONAL_INDICATOR_ZWJ_PRESENTATION, WidthInfo.TAG_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.TAG_D1_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.TAG_D2_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.TAG_D3_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.TAG_A1_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.TAG_A2_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.TAG_A3_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.TAG_A4_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.TAG_A5_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.TAG_A6_END_ZWJ_EMOJI_PRESENTATION, WidthInfo.KIRAT_RAI_VOWEL_SIGN_E, WidthInfo.KIRAT_RAI_VOWEL_SIGN_AI, WidthInfo.VARIATION_SELECTOR_1_OR_2, WidthInfo.VARIATION_SELECTOR_16, WidthInfo.JOINING_GROUP_ALEF, WidthInfo.COMBINING_LONG_SOLIDUS_OVERLAY, WidthInfo.SOLIDUS_OVERLAY_ALEF, WidthInfo.HEBREW_LETTER_LAMED, WidthInfo.ZWJ_HEBREW_LETTER_LAMED, WidthInfo.BUGINESE_LETTER_YA, WidthInfo.ZWJ_BUGINESE_LETTER_YA, WidthInfo.BUGINESE_VOWEL_SIGN_I_ZWJ_LETTER_YA, WidthInfo.TIFINAGH_CONSONANT, WidthInfo.ZWJ_TIFINAGH_CONSONANT, WidthInfo.TIFINAGH_JOINER_CONSONANT, WidthInfo.LISU_TONE_LETTER_MYA_NA_JEU, WidthInfo.OLD_TURKIC_LETTER_ORKHON_I, WidthInfo.ZWJ_OLD_TURKIC_LETTER_ORKHON_I, WidthInfo.KHMER_COENG_ELIGIBLE_LETTER)
