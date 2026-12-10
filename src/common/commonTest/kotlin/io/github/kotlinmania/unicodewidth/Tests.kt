// port-lint: tests tests/tests.rs
// Copyright 2012-2025 The Rust Project Developers. See the COPYRIGHT
// file at the top-level directory of this distribution and at
// http://rust-lang.org/COPYRIGHT.
//
// Licensed under the Apache License, Version 2.0 <LICENSE-APACHE or
// http://www.apache.org/licenses/LICENSE-2.0> or the MIT license
// <LICENSE-MIT or http://opensource.org/licenses/MIT>, at your
// option. This file may not be copied, modified, or distributed
// except according to those terms.
package io.github.kotlinmania.unicodewidth

import io.github.kotlinmania.rustlang.core.char.RustChar
import io.github.kotlinmania.unicodewidth.tables.singleCharWidth
import io.github.kotlinmania.unicodewidth.tables.singleCharWidthCjk
import io.github.kotlinmania.unicodewidth.testdata.emojiTestLines
import kotlin.test.Test
import kotlin.test.assertEquals

private fun assertCpWidth(codePoint: Int, nocjk: Int?, cjk: Int?) {
    val label = "U+${codePoint.toString(16).uppercase().padStart(4, '0')}"
    val ch = RustChar(codePoint.toUInt())
    assertEquals(nocjk, ch.width(), "$label has the wrong width")
    assertEquals(cjk, ch.widthCjk(), "$label has the wrong width (CJK)")
}

private fun assertStrWidth(s: String, nocjk: Int, cjk: Int) {
    assertEquals(nocjk, s.width(), "${s.debugQuote()} has the wrong width")
    assertEquals(cjk, s.widthCjk(), "${s.debugQuote()} has the wrong width (CJK)")
}

// Encodes a Unicode scalar value as a Kotlin String.
private fun cp(codePoint: Int): String {
    if (codePoint < 0x10000) return codePoint.toChar().toString()
    val v = codePoint - 0x10000
    val hi = (0xD800 or (v shr 10)).toChar()
    val lo = (0xDC00 or (v and 0x3FF)).toChar()
    return charArrayOf(hi, lo).concatToString()
}

// Renders a string as a debug-style quoted form for assertion messages.
private fun String.debugQuote(): String {
    val sb = StringBuilder()
    sb.append('"')
    for (c in this) {
        when {
            c == '\\' || c == '"' -> {
                sb.append('\\')
                sb.append(c)
            }

            c == '\n' -> {
                sb.append("\\n")
            }

            c == '\r' -> {
                sb.append("\\r")
            }

            c == '\t' -> {
                sb.append("\\t")
            }

            c.code < 0x20 || c.code == 0x7F -> {
                sb.append("\\u{").append(c.code.toString(16)).append('}')
            }

            else -> {
                sb.append(c)
            }
        }
    }
    sb.append('"')
    return sb.toString()
}

// Iterates every Unicode scalar value in `'\0'..=char::MAX` (Rust's char range,
// which excludes the surrogate range U+D800..U+DFFF).
private inline fun forEachCodePoint(block: (Int) -> Unit) {
    var c = 0
    while (c <= 0x10FFFF) {
        if (c == 0xD800) {
            c = 0xE000
            continue
        }
        block(c)
        c++
    }
}

class Tests {
    @Test
    fun testStr() {
        assertStrWidth("ｈｅｌｌｏ", 10, 10)
        assertStrWidth("\u0000\u0000\u0000\u0001\u0001", 5, 5)
        assertStrWidth("", 0, 0)
        assertStrWidth("₁₂₃₄", 4, 8)
    }

    @Test
    fun testEmoji() {
        assertStrWidth(cp(0x1F469), 2, 2) // Woman
        assertStrWidth(cp(0x1F52C), 2, 2) // Microscope
        assertStrWidth(cp(0x1F469) + cp(0x200D) + cp(0x1F52C), 2, 2) // Woman scientist
    }

    // From README
    @Test
    fun testBadDevanagari() {
        assertEquals(1, "क".width()) // Devanagari letter Ka
        assertEquals(1, "ष".width()) // Devanagari letter Ssa
        assertEquals(2, "क्ष".width()) // Ka + Virama + Ssa
    }

    @Test
    fun testChar() {
        assertCpWidth('ｈ'.code, 2, 2)
        assertCpWidth(0x00, null, null)
        assertCpWidth(0x01, null, null)
        assertCpWidth(0x2081, 1, 2)
    }

    @Test
    fun testChar2() {
        assertCpWidth(0x0A, null, null)
        assertCpWidth('w'.code, 1, 1)
        assertCpWidth('ｈ'.code, 2, 2)
        assertCpWidth(0xAD, 0, 0)
        assertCpWidth(0x1160, 0, 0)
        assertCpWidth(0xA1, 1, 2)
        assertCpWidth(0x300, 0, 0)
    }

    @Test
    fun unicode12() {
        assertCpWidth(0x1F971, 2, 2)
    }

    @Test
    fun testDefaultIgnorable() {
        assertCpWidth(0x1160, 0, 0)
        assertCpWidth(0x3164, 0, 0)
        assertCpWidth(0xFFA0, 0, 0)
        assertCpWidth(0xE0000, 0, 0)
    }

    @Test
    fun testAmbiguous() {
        assertStrWidth("·", 1, 2)
        assertStrWidth("·", 1, 2)
        assertStrWidth("¨", 1, 1)
        assertStrWidth("ˉ", 1, 1)
    }

    @Test
    fun testJamo() {
        assertCpWidth(0x1100, 2, 2)
        assertCpWidth(0xA97C, 2, 2)
        // Special case: U+115F HANGUL CHOSEONG FILLER
        assertCpWidth(0x115F, 2, 2)
        assertCpWidth(0x1160, 0, 0)
        assertCpWidth(0xD7C6, 0, 0)
        assertCpWidth(0x11A8, 0, 0)
        assertCpWidth(0xD7FB, 0, 0)
    }

    @Test
    fun testPrependedConcatenationMarks() {
        for (c in intArrayOf(
            0x0600,
            0x0601,
            0x0602,
            0x0603,
            0x0604,
            0x06DD,
            0x110BD,
            0x110CD,
        )) {
            assertCpWidth(c, 1, 1)
        }

        for (c in intArrayOf(0x0605, 0x070F, 0x0890, 0x0891, 0x08E2)) {
            assertCpWidth(c, 0, 0)
        }
    }

    @Test
    fun testGcbPrepend() {
        assertStrWidth("ൎഉ", 1, 1)
        assertStrWidth(cp(0x11A89), 0, 0)
    }

    @Test
    fun testInterlinearAnnotationChars() {
        assertCpWidth(0xFFF9, 1, 1)
        assertCpWidth(0xFFFA, 1, 1)
        assertCpWidth(0xFFFB, 1, 1)
    }

    @Test
    fun testHieroglyphFormatControls() {
        assertCpWidth(0x13430, 1, 1)
        assertCpWidth(0x13436, 1, 1)
        assertCpWidth(0x1343C, 1, 1)
    }

    @Test
    fun testMarks() {
        // Nonspacing marks have 0 width
        assertCpWidth(0x0301, 0, 0)
        // Enclosing marks have 0 width
        assertCpWidth(0x20DD, 0, 0)
        // Some spacing marks have width 1
        assertCpWidth(0x09CB, 1, 1)
        // But others have width 0
        assertCpWidth(0x09BE, 0, 0)
    }

    @Test
    fun testDevanagariCaret() {
        assertCpWidth(0xA8FA, 0, 0)
    }

    @Test
    fun testSolidusOverlay() {
        assertStrWidth("≮", 1, 2)
        assertStrWidth("≠", 1, 2)
        assertStrWidth("≯", 1, 2)
        assertStrWidth("≠́", 1, 2)
        assertStrWidth("≠́", 1, 2)
        assertStrWidth("=️̸", 1, 2)
        assertStrWidth("#️̸", 2, 2)
        assertStrWidth("#̸️", 1, 1)

        assertStrWidth("ڸ̸ا", 1, 1)
        assertStrWidth("ڸ̸︎ا", 1, 1)
        assertStrWidth("ڸ̸️ا", 1, 1)
        assertStrWidth("ڸ︎̸ا", 1, 1)
        assertStrWidth("ڸ️̸ا", 1, 1)

        assertStrWidth("≠ا", 2, 3)
    }

    @Test
    fun testEmojiPresentation() {
        assertCpWidth(0x0023, 1, 1)
        assertCpWidth(0xFE0F, 0, 0)
        assertStrWidth("#️", 2, 2)
        assertStrWidth("a#️a", 4, 4)
        assertStrWidth("#a️", 2, 2)
        assertStrWidth("a️", 1, 1)
        assertStrWidth("##️a", 4, 4)
        assertStrWidth("*️", 2, 2)
        assertStrWidth("⏹️", 2, 2)
        assertStrWidth("Ⓜ️", 2, 2)
        assertStrWidth(cp(0x1F6F3) + "️", 2, 2)
        assertStrWidth(cp(0x1F700) + "️", 1, 1)
        assertStrWidth("*́️", 1, 1)
        assertStrWidth("*‍️", 1, 1)
        assertStrWidth("*︎️", 1, 1)
    }

    @Test
    fun testTextPresentation() {
        assertCpWidth(0xFE0E, 0, 0)
        assertCpWidth(0x2648, 2, 2)
        assertStrWidth("♈︎", 1, 2)
        assertStrWidth("♈︎️", 1, 2)
        assertStrWidth("♈️︎", 2, 2)
        assertStrWidth(cp(0x1F21A) + "︎", 2, 2)
        assertStrWidth("́︎", 0, 0)
        assertStrWidth("a︎", 1, 1)
        assertStrWidth(cp(0x18000) + "︎", 2, 2)
        assertStrWidth("♈́︎", 2, 2)
        assertStrWidth("♈‍︎", 2, 2)
    }

    @Test
    fun testControlLineBreak() {
        assertCpWidth(0x2028, 1, 1)
        assertCpWidth(0x2029, 1, 1)
        assertCpWidth('\r'.code, null, null)
        assertCpWidth('\n'.code, null, null)
        assertStrWidth("\r", 1, 1)
        assertStrWidth("\n", 1, 1)
        assertStrWidth("\r\n", 1, 1)
        assertStrWidth("\u0000", 1, 1)
        assertStrWidth("1\t2\r\n34", 7, 7)
        assertStrWidth("\r️\n", 2, 2)
        assertStrWidth("\r‍\n", 2, 2)
    }

    @Test
    fun charStrConsistent() {
        forEachCodePoint { c ->
            val s = cp(c)
            val ch = RustChar(c.toUInt())
            assertEquals(ch.width() ?: 1, s.width())
            assertEquals(ch.widthCjk() ?: 1, s.widthCjk())
        }
    }

    @Test
    fun testLisuTones() {
        for (c in 0xA4F8..0xA4FD) {
            assertCpWidth(c, 1, 1)
            assertStrWidth(cp(c), 1, 1)
        }
        for (c1 in 0xA4F8..0xA4FD) {
            for (c2 in 0xA4F8..0xA4FD) {
                val s = cp(c1) + cp(c2)
                if (c1 in 0xA4F8..0xA4FB && c2 in 0xA4FC..0xA4FD) {
                    assertStrWidth(s, 1, 1)
                } else {
                    assertStrWidth(s, 2, 2)
                }
            }
        }

        assertStrWidth("ꓪꓹ", 2, 2)
        assertStrWidth("ꓪꓹꓼ", 2, 2)
        assertStrWidth("ꓪꓹ️ꓼ", 2, 2)
        assertStrWidth("ꓪꓹ‍ꓼ", 2, 2)
        assertStrWidth("ꓪꓹꓼ️", 2, 2)
        assertStrWidth("ꓪꓹ́ꓼ", 3, 3)
        assertStrWidth("ꓪꓹꓹ", 3, 3)
        assertStrWidth("ꓪꓼꓼ", 3, 3)
    }

    @Test
    fun testHebrewAlefLamed() {
        assertStrWidth("א", 1, 1)
        assertStrWidth("ל", 1, 1)
        assertStrWidth("אל", 2, 2)
        assertStrWidth("א‍ל", 1, 1)
        assertStrWidth(
            "א‍‍‍‍‍‍‍ל",
            1,
            1,
        )
        assertStrWidth("אא‍ל", 2, 2)
        assertStrWidth(
            "אא‍‍‍‍‍‍ל",
            2,
            2,
        )
        assertStrWidth("א️‍️ל️", 1, 1)
        assertStrWidth("א︎‍︎ל︎", 1, 1)
    }

    @Test
    fun testArabicLamAlef() {
        assertStrWidth("ل", 1, 1)
        assertStrWidth("ڸ", 1, 1)

        assertStrWidth("أ", 1, 1)
        assertStrWidth("ا", 1, 1)

        assertStrWidth("لأ", 1, 1)
        assertStrWidth("لا", 1, 1)
        assertStrWidth("ڸأ", 1, 1)
        assertStrWidth("ڸا", 1, 1)

        assertStrWidth("لٟٞأ", 1, 1)
        assertStrWidth("لٟٞا", 1, 1)
        assertStrWidth("ڸٟٞأ", 1, 1)
        assertStrWidth("ڸٟٞا", 1, 1)

        assertStrWidth("ڸ︎ا", 1, 1)
        assertStrWidth("ڸ️ا", 1, 1)
        assertStrWidth("ڸ឵ا", 1, 1)

        assertStrWidth("للأ", 2, 2)
        assertStrWidth("للا", 2, 2)
        assertStrWidth("ڸڸأ", 2, 2)
        assertStrWidth("ڸڸا", 2, 2)

        assertStrWidth("ل‍أ", 2, 2)
        assertStrWidth("ل‍ا", 2, 2)
        assertStrWidth("ڸ‍أ", 2, 2)
        assertStrWidth("ڸ‍ا", 2, 2)

        assertStrWidth("ل" + cp(0x1E94B) + "أ", 3, 3)
        assertStrWidth("ل" + cp(0x1E94B) + "ا", 3, 3)
        assertStrWidth("ڸ" + cp(0x1E94B) + "أ", 3, 3)
        assertStrWidth("ڸ" + cp(0x1E94B) + "ا", 3, 3)
    }

    @Test
    fun testBugineseAIYa() {
        assertStrWidth("ᨕ", 1, 1)
        assertStrWidth("ᨗ", 0, 0)
        assertStrWidth("ᨐ", 1, 1)

        assertStrWidth("ᨕᨗ‍ᨐ", 1, 1)
        assertStrWidth(
            "ᨕᨗ‍‍‍‍ᨐ",
            1,
            1,
        )
        assertStrWidth("ᨕᨗ‍̸", 1, 1)
        assertStrWidth("ᨕ︎ᨗ‍", 1, 1)
        assertStrWidth("ᨕ️ᨗ‍", 1, 1)
        assertStrWidth("ᨕᨗ︎‍", 1, 1)
        assertStrWidth("ᨕᨗ️‍", 1, 1)
        assertStrWidth("ᨕᨗ‍︎", 1, 1)
        assertStrWidth("ᨕᨗ‍️", 1, 1)
        assertStrWidth(
            "ᨕ឵‍︎ᨗ‍️‍️",
            1,
            1,
        )

        assertStrWidth("ᨕᨕᨗ‍ᨐ", 2, 2)
        assertStrWidth(
            "ᨕᨕᨗ‍‍‍‍ᨐ",
            2,
            2,
        )

        assertStrWidth("ᨕᨗᨐ", 2, 2)
        assertStrWidth("ᨕ‍ᨐ", 2, 2)
        assertStrWidth("ᨕᨐ", 2, 2)
        assertStrWidth("ᨕᨗᨗ‍ᨐ", 2, 2)
        assertStrWidth("ᨕ̸ᨗ‍ᨐ", 2, 2)
    }

    @Test
    fun testTifinaghBiconsonants() {
        assertStrWidth("ⵏ", 1, 1)
        assertStrWidth("ⴾ", 1, 1)
        assertStrWidth("⵿", 1, 1)

        assertStrWidth("ⵏ‍ⴾ", 1, 1)
        assertStrWidth("ⵏ⵿ⴾ", 1, 1)
        assertStrWidth("ⵏ‍ⴾ", 1, 1)
        assertStrWidth(
            "ⵏ️‍⵿︎‍឵ⴾ",
            1,
            1,
        )

        assertStrWidth("ⵏ⵿́ⴾ", 3, 3)
        assertStrWidth("ⵏ́‍ⴾ", 2, 2)
        assertStrWidth("ⵏⴾ", 2, 2)
        assertStrWidth("ⵏ⵿⵿ⴾ", 4, 4)
        assertStrWidth("⵿ⴾ", 2, 2)
        assertStrWidth("⵿⵿ⵦ", 3, 3)
        assertStrWidth("ⵦ⵿ⴾ", 3, 3)
    }

    @Test
    fun testOldTurkicLigature() {
        assertStrWidth(cp(0x10C32), 1, 1)
        assertStrWidth(cp(0x10C03), 1, 1)
        assertStrWidth(cp(0x10C32) + cp(0x10C03), 2, 2)

        assertStrWidth(cp(0x10C32) + "‍" + cp(0x10C03), 1, 1)
        assertStrWidth(cp(0x10C32) + "️‍︎" + cp(0x10C03), 1, 1)

        assertStrWidth(cp(0x10C32) + "⵿" + cp(0x10C03), 3, 3)
        assertStrWidth(cp(0x10C32) + "́‍" + cp(0x10C03), 2, 2)
        assertStrWidth(cp(0x10C03) + "‍" + cp(0x10C32), 2, 2)
        assertStrWidth("‍" + cp(0x10C32), 1, 1)
    }

    @Test
    fun testKhmerCoeng() {
        assertStrWidth("ល", 1, 1)
        assertStrWidth("ង", 1, 1)
        assertStrWidth("លង", 2, 2)
        assertStrWidth("ល្ង", 1, 1)

        forEachCodePoint { c ->
            val matchesRange =
                c in 0x1780..0x1782 ||
                    c in 0x1784..0x1787 ||
                    c in 0x1789..0x178C ||
                    c in 0x178E..0x1793 ||
                    c in 0x1795..0x1798 ||
                    c in 0x179B..0x179D ||
                    c == 0x17A0 ||
                    c == 0x17A2 ||
                    c == 0x17A7 ||
                    c in 0x17AB..0x17AC ||
                    c == 0x17AF
            if (matchesRange) {
                assertStrWidth("្" + cp(c), 0, 0)
                assertStrWidth("្‍‍" + cp(c), 0, 0)
            } else {
                assertStrWidth(
                    "្" + cp(c),
                    RustChar(c.toUInt()).width() ?: 1,
                    RustChar(c.toUInt()).widthCjk() ?: 1,
                )
            }
        }
    }

    @Test
    fun testKhmerQaa() {
        assertStrWidth("ឤ", 2, 2)
        assertStrWidth("អឦ", 2, 2)
    }

    @Test
    fun testKhmerSignBeyyal() {
        assertStrWidth("៘", 3, 3)
        assertStrWidth("។ល។", 3, 3)
    }

    @Test
    fun testEmojiModifier() {
        assertStrWidth(cp(0x1F46A), 2, 2)
        assertStrWidth(cp(0x1F3FB), 2, 2)
        assertStrWidth(cp(0x1F46A) + cp(0x1F3FB), 2, 2)
        assertStrWidth(cp(0x1F46A) + "‍‍" + cp(0x1F3FB), 4, 4)
    }

    @Test
    fun testEmojiZwj() {
        assertStrWidth("🧑‍🤝‍🧑", 2, 2)

        assertStrWidth("🇮🇱🕊️🇵🇸", 6, 6)
        assertStrWidth("🇵🇸‍🕊️‍🇮🇱", 2, 2)
        assertStrWidth("🇮🇱‍🕊️‍‍🇵🇸", 4, 4)
        assertStrWidth("🇵🇸‍‍🕊️‍🇮🇱", 4, 4)

        assertStrWidth("🇦🇦‍🇦🇦", 2, 2)
        assertStrWidth("🇦🇦‍🇦🇦🇦", 3, 3)
        assertStrWidth("🇦🇦‍🇦🇦🇦", 3, 3)

        assertStrWidth("🇦🇦‍‍🇦🇦", 4, 4)
        assertStrWidth("🇦🇦‍🇦‍🇦🇦", 5, 5)
        assertStrWidth("🇦🇦‍🇦🇦‍🇦🇦", 2, 2)
        assertStrWidth("🇦🇦‍🇦🇦🇦‍🇦🇦", 5, 5)
        assertStrWidth("🇦🇦‍🇦🇦🇦🇦‍🇦🇦", 4, 4)
        assertStrWidth("🇦🇦‍🇦🇦🇦🇦🇦‍🇦🇦", 7, 7)
        assertStrWidth("🇦🇦‍🇦🇦🇦🇦🇦🇦‍🇦🇦", 6, 6)
        assertStrWidth("🇦🇦‍🇦🇦🇦🇦🇦🇦🇦‍🇦🇦", 9, 9)

        assertStrWidth("🏴󠁧󠁢󠁷󠁬󠁳󠁿", 2, 2)
        assertStrWidth("🏴󠁧󠁢󠁥󠁮󠁧󠁿‍🏴󠁧󠁢󠁳󠁣󠁴󠁿‍🏴󠁧󠁢󠁷󠁬󠁳󠁿", 2, 2)

        assertStrWidth("🇦👪‍🏿", 3, 3)
        assertStrWidth("🇦🏿‍🏿", 3, 3)

        assertCpWidth(0x1F3F4, 2, 2)
        assertStrWidth(cp(0xE0031), 0, 0)
        assertStrWidth(cp(0xE0063), 0, 0)
        assertStrWidth(cp(0xE007F), 0, 0)
        assertStrWidth("🏴‍Ⓜ️", 2, 2)
        assertStrWidth("🏴" + cp(0xE0031) + "‍Ⓜ️", 4, 4)
        assertStrWidth("🏴" + cp(0xE0063) + "‍Ⓜ️", 4, 4)
        assertStrWidth("🏴" + cp(0xE007F) + "‍Ⓜ️", 4, 4)
        assertStrWidth("🏴" + cp(0xE0031) + cp(0xE007F) + "‍Ⓜ️", 4, 4)
        assertStrWidth("🏴" + cp(0xE0031) + cp(0xE0031) + cp(0xE007F) + "‍Ⓜ️", 4, 4)
        assertStrWidth("🏴" + cp(0xE0031) + cp(0xE0031) + cp(0xE0031) + cp(0xE007F) + "‍Ⓜ️", 2, 2)
        assertStrWidth(
            "🏴" + cp(0xE0031) + cp(0xE0031) + cp(0xE0031) + cp(0xE0031) + cp(0xE007F) + "‍Ⓜ️",
            4,
            4,
        )
        assertStrWidth(
            "🏴" + cp(0xE0031) + cp(0xE0031) + cp(0xE0031) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️",
            2,
            2,
        )
        assertStrWidth(
            "🏴" + cp(0xE0031) + cp(0xE0031) + cp(0xE0031) + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️",
            2,
            2,
        )
        assertStrWidth(
            "🏴" + cp(0xE0031) + cp(0xE0031) + cp(0xE0031) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️",
            2,
            2,
        )
        assertStrWidth(
            "🏴" + cp(0xE0031) + cp(0xE0031) + cp(0xE0031) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️",
            2,
            2,
        )
        assertStrWidth(
            "🏴" + cp(0xE0031) + cp(0xE0031) + cp(0xE0031) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️",
            4,
            4,
        )
        assertStrWidth("🏴" + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️", 4, 4)
        assertStrWidth("🏴" + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️", 2, 2)
        assertStrWidth(
            "🏴" + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️",
            2,
            2,
        )
        assertStrWidth(
            "🏴" + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️",
            2,
            2,
        )
        assertStrWidth(
            "🏴" + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️",
            2,
            2,
        )
        assertStrWidth(
            "🏴" + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE0063) + cp(0xE007F) + "‍Ⓜ️",
            4,
            4,
        )

        assertStrWidth("a‍🏴󠁧󠁢󠁷󠁬󠁳󠁿", 3, 3)
        assertStrWidth("👪‍a", 3, 3)
        assertStrWidth("a‍a", 2, 2)

        assertStrWidth("*️", 2, 2)
        assertStrWidth("*⃣", 1, 1)
        assertStrWidth("*️⃣", 2, 2)
        assertStrWidth("*️", 2, 2)
        assertStrWidth("*⃣️", 1, 1)
        assertStrWidth("*️⃣‍👪", 2, 2)
        assertStrWidth("*⃣️‍👪", 3, 3)
        assertStrWidth("*⃣‍👪", 3, 3)
        assertStrWidth("*️‍👪", 2, 2)
        assertStrWidth("*️⃣⃣‍👪", 4, 4)
        assertStrWidth("*️️⃣‍👪", 4, 4)

        assertStrWidth(
            "🇦👪‍🏿‍👪🏻‍Ⓜ️‍*️‍🇦🇦‍🏴󠁧󠁢󠁷󠁬󠁳󠁿‍👪",
            3,
            3,
        )
    }

    // emoji_test_file previously needed filesystem access unavailable in commonTest.
    // Exact checked-in lines, including source comments, are now embedded as test data.
    @Test
    fun emojiTestFile() {
        var cases = 0
        for (line in emojiTestLines()) {
            if (line.isEmpty() || line.startsWith('#')) {
                continue
            }
            val (cps, statusText) = line.split(';', limit = 2)
            val status = statusText.trim()
            if (status.startsWith("fully-qualified") || status.startsWith("component")) {
                val emoji =
                    cps
                        .trim()
                        .split(' ')
                        .joinToString("") { cp(it.toInt(16)) }
                assertStrWidth(emoji, 2, 2)
                cases++
            }
        }
        assertEquals(3790, cases)
    }

    @Test
    fun ambiguousLineBreak() {
        assertStrWidth("⓪", 1, 2)
        assertStrWidth("☖", 1, 2)
        assertStrWidth("➀", 1, 2)
    }

    @Test
    fun testVs1Vs2() {
        assertCpWidth(0xFE00, 0, 0)
        assertCpWidth(0xFE01, 0, 0)
        forEachCodePoint { c ->
            if (c == 0x2018 || c == 0x2019 || c == 0x201C || c == 0x201D) {
                assertCpWidth(c, 1, 2)
                assertStrWidth(cp(c) + "︀", 1, 1)
                assertStrWidth(cp(c) + "︀︁", 1, 1)
                assertStrWidth(cp(c) + "︁", 2, 2)
                assertStrWidth(cp(c) + "︁︀", 2, 2)
            } else {
                assertEquals(
                    RustChar(c.toUInt()).width() ?: 1,
                    (cp(c) + "︀").width(),
                    "U+${c.toString(16).uppercase()}",
                )
                assertEquals(
                    RustChar(c.toUInt()).widthCjk() ?: 1,
                    (cp(c) + "︀").widthCjk(),
                    "U+${c.toString(16).uppercase()}",
                )
                assertEquals(
                    RustChar(c.toUInt()).width() ?: 1,
                    (cp(c) + "︁").width(),
                    "U+${c.toString(16).uppercase()}",
                )
                assertEquals(
                    RustChar(c.toUInt()).widthCjk() ?: 1,
                    (cp(c) + "︁").widthCjk(),
                    "U+${c.toString(16).uppercase()}",
                )
            }
        }
    }

    @Test
    fun testInvalidUnicodeScalarsReturnNull() {
        val invalidScalars =
            intArrayOf(
                Int.MIN_VALUE,
                -1,
                0xD800,
                0xDBFF,
                0xDC00,
                0xDFFF,
                0x110000,
                Int.MAX_VALUE,
            )
        for (invalid in invalidScalars) {
            val ch = RustChar.fromU32(invalid.toUInt())
            assertEquals(null, ch, "RustChar.fromU32($invalid)")
            assertEquals(null, ch?.let { singleCharWidth(it) }, "singleCharWidth($invalid)")
            assertEquals(null, ch?.let { singleCharWidthCjk(it) }, "singleCharWidthCjk($invalid)")
            assertEquals(null, ch?.width(), "width($invalid)")
            assertEquals(null, ch?.widthCjk(), "widthCjk($invalid)")
        }
        // Valid scalars adjacent to surrogate and max-scalar boundaries remain valid
        assertEquals(1, singleCharWidth(RustChar(0xD7FFu)))
        assertEquals(1, singleCharWidth(RustChar(0xE000u)))
        assertEquals(2, singleCharWidthCjk(RustChar(0xE000u)))
        assertEquals(1, singleCharWidth(RustChar(0x10FFFFu)))
        assertEquals(1, singleCharWidthCjk(RustChar(0x10FFFFu)))
    }
}

// Test interfaces are unsealed
internal class Foo :
    UnicodeWidthChar,
    UnicodeWidthStr {
    override fun width(): Int = 0

    override fun widthCjk(): Int = 0
}
