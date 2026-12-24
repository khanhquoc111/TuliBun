package com.tulibun.app.domain

import com.tulibun.app.data.seed.DefaultCategories
import com.tulibun.app.ui.theme.CategoryPalette
import com.tulibun.app.ui.theme.categoryColorPaletteIsAligned
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow
import kotlin.math.sqrt

class CategoryColorsTest {
    @Test
    fun `palette has twenty aligned colors and sufficiently separated accents`() {
        assertEquals(20, CategoryPalette.size)
        assertEquals(20, CategoryPalette.map { it.key }.distinct().size)
        assertTrue(categoryColorPaletteIsAligned())
        var minimumDistance = Double.POSITIVE_INFINITY
        var minimumPair = ""
        for (first in CategoryPalette.indices) {
            for (second in 0 until first) {
                val distance = deltaE76(lab(CategoryPalette[first].accent), lab(CategoryPalette[second].accent))
                minimumDistance = minOf(
                    minimumDistance,
                    distance,
                )
                if (distance == minimumDistance) minimumPair = "${CategoryPalette[second].key}/${CategoryPalette[first].key}"
            }
        }
        assertTrue(
                "Minimum accent ΔE76 was $minimumDistance for $minimumPair with labs " +
                CategoryPalette.map { lab(it.accent).toList() },
            minimumDistance >= 15.0,
        )
    }

    @Test
    fun `the fourteen defaults use distinct palette keys`() {
        val keys = DefaultCategories.all.map { it.colorKey }
        assertEquals(14, keys.size)
        assertEquals(keys.size, keys.distinct().size)
        assertTrue(keys.all(categoryColorKeys::contains))
    }

    @Test
    fun `unknown colors use the fallback and archived categories release their colors`() {
        assertEquals(FALLBACK_CATEGORY_COLOR_KEY, canonicalCategoryColorKey("removed-color"))
        val categories = listOf(
            CategoryColorAssignment(1, "Ăn uống", FALLBACK_CATEGORY_COLOR_KEY),
            CategoryColorAssignment(2, "Đã ẩn", "blue", archived = true),
        )
        assertEquals("Ăn uống", categoryUsingColor(categories, "removed-color")?.name)
        assertEquals("rose", firstAvailableCategoryColor(categories, editingCategoryId = 2))
    }

    @Test
    fun `editing can retain its own color while another category cannot reuse it`() {
        val categories = listOf(CategoryColorAssignment(1, "Ăn uống", "peach"))
        assertNull(categoryUsingColor(categories, "peach", editingCategoryId = 1))
        assertEquals("Ăn uống", categoryUsingColor(categories, "peach")?.name)
        assertNotNull(firstAvailableCategoryColor(categories))
        assertNull(firstAvailableCategoryColor(categoryColorKeys.mapIndexed { index, key ->
            CategoryColorAssignment(index.toLong(), key, key)
        }))
    }

    @Test
    fun `archived categories do not block an otherwise used color`() {
        assertNull(
            categoryUsingColor(
                listOf(CategoryColorAssignment(1, "Ẩn", "peach", archived = true)),
                "peach",
            ),
        )
    }

    private fun lab(color: androidx.compose.ui.graphics.Color): DoubleArray {
        fun linear(channel: Float): Double {
            val value = channel.toDouble()
            return if (value <= .04045) value / 12.92 else ((value + .055) / 1.055).pow(2.4)
        }
        fun labCurve(value: Double): Double =
            if (value > (6.0 / 29).pow(3)) value.pow(1.0 / 3.0)
            else value / (3 * (6.0 / 29).pow(2)) + 4.0 / 29

        val red = linear(color.red)
        val green = linear(color.green)
        val blue = linear(color.blue)
        val x = labCurve((.4124564 * red + .3575761 * green + .1804375 * blue) / .95047)
        val y = labCurve(.2126729 * red + .7151522 * green + .072175 * blue)
        val z = labCurve((.0193339 * red + .119192 * green + .9503041 * blue) / 1.08883)
        return doubleArrayOf(116 * y - 16, 500 * (x - y), 200 * (y - z))
    }

    private fun deltaE76(first: DoubleArray, second: DoubleArray): Double =
        sqrt(first.indices.sumOf { (first[it] - second[it]).pow(2) })
}
