import Testing
import UnicodeWidth

// Smoke test for the Kotlin → Swift Export → SPM → swift test pipeline.
@Suite("UnicodeWidth Swift Export Tests")
struct UnicodeWidthExportTests {
    @Test("Empty strings have zero width")
    func emptyStringWidths() {
        #expect(unicodeWidth("") == 0)
        #expect(unicodeWidthCjk("") == 0)
    }

    @Test("Full-width strings retain their displayed columns")
    func fullWidthStringWidths() {
        #expect(unicodeWidth("ｈｅｌｌｏ") == 10)
        #expect(unicodeWidthCjk("ｈｅｌｌｏ") == 10)
    }

    @Test("Ambiguous string widths depend on CJK mode")
    func ambiguousStringWidths() {
        #expect(unicodeWidth("₁₂₃₄") == 4)
        #expect(unicodeWidthCjk("₁₂₃₄") == 8)
    }

    @Test("Joined emoji retain their grapheme width")
    func emojiStringWidths() {
        #expect(unicodeWidth("👩") == 2)
        #expect(unicodeWidthCjk("👩") == 2)
        #expect(unicodeWidth("🔬") == 2)
        #expect(unicodeWidthCjk("🔬") == 2)
        #expect(unicodeWidth("👩‍🔬") == 2)
        #expect(unicodeWidthCjk("👩‍🔬") == 2)
    }

    @Test("ASCII and full-width scalar widths")
    func scalarWidths() {
        #expect(unicodeWidth(Int32(0x77)) == 1)
        #expect(unicodeWidthCjk(Int32(0x77)) == 1)
        #expect(unicodeWidth(Int32(0xFF48)) == 2)
        #expect(unicodeWidthCjk(Int32(0xFF48)) == 2)
    }

    @Test("Ambiguous scalar width depends on CJK mode")
    func ambiguousScalarWidths() {
        #expect(unicodeWidth(Int32(0xA1)) == 1)
        #expect(unicodeWidthCjk(Int32(0xA1)) == 2)
    }

    @Test("Control, surrogate, and out-of-range scalars return nil and combining marks have zero width")
    func controlInvalidAndCombiningScalarWidths() {
        #expect(unicodeWidth(Int32(0)) == nil)
        #expect(unicodeWidthCjk(Int32(0)) == nil)
        #expect(unicodeWidth(Int32(0xA)) == nil)
        #expect(unicodeWidthCjk(Int32(0xA)) == nil)
        #expect(unicodeWidth(Int32(0x300)) == 0)
        #expect(unicodeWidthCjk(Int32(0x300)) == 0)
        for invalid: Int32 in [-1, 0xD800, 0xDFFF, 0x110000] {
            #expect(unicodeWidth(invalid) == nil)
            #expect(unicodeWidthCjk(invalid) == nil)
        }
    }
}
