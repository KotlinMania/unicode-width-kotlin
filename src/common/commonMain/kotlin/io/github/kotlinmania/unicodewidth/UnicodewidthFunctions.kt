package io.github.kotlinmania.unicodewidth

import io.github.kotlinmania.rustlang.core.char.RustChar
import io.github.kotlinmania.unicodewidth.tables.singleCharWidth
import io.github.kotlinmania.unicodewidth.tables.singleCharWidthCjk
import io.github.kotlinmania.unicodewidth.tables.strWidth
import io.github.kotlinmania.unicodewidth.tables.strWidthCjk

public fun RustChar.width(): Int? = singleCharWidth(this)

public fun RustChar.widthCjk(): Int? = singleCharWidthCjk(this)

public fun String.width(): Int = strWidth(this)

public fun String.widthCjk(): Int = strWidthCjk(this)
