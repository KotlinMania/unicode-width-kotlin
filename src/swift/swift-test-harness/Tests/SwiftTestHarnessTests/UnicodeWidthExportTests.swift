import RustLang
import Testing
import UnicodeWidth

private typealias RustChar = ExportedKotlinPackages.io.github.kotlinmania.rustlang.core.char.RustChar

// Smoke test for the Kotlin → Swift Export → SPM → swift test pipeline.
@Suite("UnicodeWidth Swift Export Tests")
struct UnicodeWidthExportTests {
    @Test("Empty strings have zero width")
    func emptyStringWidths() {
        #expect(width("") == 0)
        #expect(widthCjk("") == 0)
    }

    @Test("Full-width strings retain their displayed columns")
    func fullWidthStringWidths() {
        #expect(width("ｈｅｌｌｏ") == 10)
        #expect(widthCjk("ｈｅｌｌｏ") == 10)
    }

    @Test("Ambiguous string widths depend on CJK mode")
    func ambiguousStringWidths() {
        #expect(width("₁₂₃₄") == 4)
        #expect(widthCjk("₁₂₃₄") == 8)
    }

    @Test("Joined emoji retain their grapheme width")
    func emojiStringWidths() {
        #expect(width("👩") == 2)
        #expect(widthCjk("👩") == 2)
        #expect(width("🔬") == 2)
        #expect(widthCjk("🔬") == 2)
        #expect(width("👩‍🔬") == 2)
        #expect(widthCjk("👩‍🔬") == 2)
    }

    @Test("ASCII and full-width scalar widths")
    func scalarWidths() {
        #expect(width(RustChar(value: 0x77)) == 1)
        #expect(widthCjk(RustChar(value: 0x77)) == 1)
        #expect(width(RustChar(value: 0xFF48)) == 2)
        #expect(widthCjk(RustChar(value: 0xFF48)) == 2)
    }

    @Test("Ambiguous scalar width depends on CJK mode")
    func ambiguousScalarWidths() {
        #expect(width(RustChar(value: 0xA1)) == 1)
        #expect(widthCjk(RustChar(value: 0xA1)) == 2)
    }

    @Test("Control, surrogate, and out-of-range scalars return nil and combining marks have zero width")
    func controlInvalidAndCombiningScalarWidths() {
        #expect(width(RustChar(value: 0)) == nil)
        #expect(widthCjk(RustChar(value: 0)) == nil)
        #expect(width(RustChar(value: 0xA)) == nil)
        #expect(widthCjk(RustChar(value: 0xA)) == nil)
        #expect(width(RustChar(value: 0x300)) == 0)
        #expect(widthCjk(RustChar(value: 0x300)) == 0)
        for invalid: UInt32 in [0xD800, 0xDFFF, 0x110000] {
            #expect(RustChar.Companion.shared.fromU32(i: invalid) == nil)
        }
    }
}
