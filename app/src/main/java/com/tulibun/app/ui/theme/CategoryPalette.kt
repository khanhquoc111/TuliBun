package com.tulibun.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.tulibun.app.R
import com.tulibun.app.domain.FALLBACK_CATEGORY_COLOR_KEY
import com.tulibun.app.domain.categoryColorKeys

data class CategoryColorOption(
    val key: String,
    val label: Int,
    val background: Color,
    val accent: Color,
)

val CategoryPalette = listOf(
    CategoryColorOption("coral", R.string.category_color_coral, Color(0xFFF0E8EA), Color(0xFF935A6B)),
    CategoryColorOption("rose", R.string.category_color_rose, Color(0xFFF8EFF0), Color(0xFFD09093)),
    CategoryColorOption("cocoa", R.string.category_color_cocoa, Color(0xFFF0E8E7), Color(0xFF935C52)),
    CategoryColorOption("apricot", R.string.category_color_apricot, Color(0xFFF7F0ED), Color(0xFFC7967C)),
    CategoryColorOption("sand", R.string.category_color_sand, Color(0xFFEEE9E4), Color(0xFF846541)),
    CategoryColorOption("honey", R.string.category_color_honey, Color(0xFFF4F2EB), Color(0xFFB19F72)),
    CategoryColorOption("moss", R.string.category_color_moss, Color(0xFFEAEBE4), Color(0xFF6C6D41)),
    CategoryColorOption("sage", R.string.category_color_sage, Color(0xFFF0F3EC), Color(0xFF93A77A)),
    CategoryColorOption("leaf", R.string.category_color_leaf, Color(0xFFE6EBE7), Color(0xFF4E7350)),
    CategoryColorOption("mint", R.string.category_color_mint, Color(0xFFEBF3F0), Color(0xFF73AC91)),
    CategoryColorOption("teal", R.string.category_color_teal, Color(0xFFE1ECEA), Color(0xFF2C766A)),
    CategoryColorOption("aqua", R.string.category_color_aqua, Color(0xFFE8F4F4), Color(0xFF5CADAE)),
    CategoryColorOption("ocean", R.string.category_color_ocean, Color(0xFFDEECEE), Color(0xFF137583)),
    CategoryColorOption("sky", R.string.category_color_sky, Color(0xFFE9F3F7), Color(0xFF61AAC5)),
    CategoryColorOption("blue", R.string.category_color_blue, Color(0xFFE3EBF0), Color(0xFF357093)),
    CategoryColorOption("periwinkle", R.string.category_color_periwinkle, Color(0xFFEEF2F8), Color(0xFF83A3CF)),
    CategoryColorOption("indigo", R.string.category_color_indigo, Color(0xFFE9EAF0), Color(0xFF606894)),
    CategoryColorOption("lavender", R.string.category_color_lavender, Color(0xFFF3F1F7), Color(0xFFAA99C6)),
    CategoryColorOption("plum", R.string.category_color_plum, Color(0xFFEDE9EE), Color(0xFF825F84)),
    CategoryColorOption("berry", R.string.category_color_berry, Color(0xFFF7F0F4), Color(0xFFC691AF)),
)

private val paletteByKey = CategoryPalette.associateBy(CategoryColorOption::key)

fun categoryColorOption(colorKey: String): CategoryColorOption =
    paletteByKey[colorKey] ?: requireNotNull(paletteByKey[FALLBACK_CATEGORY_COLOR_KEY])

fun categoryColorPaletteIsAligned(): Boolean = CategoryPalette.map(CategoryColorOption::key) == categoryColorKeys
