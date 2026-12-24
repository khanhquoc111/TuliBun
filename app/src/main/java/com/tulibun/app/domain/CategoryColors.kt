package com.tulibun.app.domain

const val FALLBACK_CATEGORY_COLOR_KEY = "coral"

val categoryColorKeys = listOf(
    "coral", "rose", "cocoa", "apricot", "sand", "honey", "moss", "sage", "leaf", "mint",
    "teal", "aqua", "ocean", "sky", "blue", "periwinkle", "indigo", "lavender", "plum", "berry",
)

class CategoryColorAlreadyInUse(val existingName: String) : IllegalArgumentException()

class NoAvailableCategoryColor : IllegalStateException()

data class CategoryColorAssignment(
    val id: Long,
    val name: String,
    val colorKey: String,
    val archived: Boolean = false,
)

fun canonicalCategoryColorKey(colorKey: String): String =
    colorKey.takeIf(categoryColorKeys::contains) ?: FALLBACK_CATEGORY_COLOR_KEY

fun categoryUsingColor(
    categories: Iterable<CategoryColorAssignment>,
    colorKey: String,
    editingCategoryId: Long? = null,
): CategoryColorAssignment? {
    val canonicalKey = canonicalCategoryColorKey(colorKey)
    return categories.firstOrNull { category ->
        !category.archived && category.id != editingCategoryId &&
            canonicalCategoryColorKey(category.colorKey) == canonicalKey
    }
}

fun firstAvailableCategoryColor(
    categories: Iterable<CategoryColorAssignment>,
    editingCategoryId: Long? = null,
): String? {
    val used = categories.asSequence()
        .filterNot { it.archived || it.id == editingCategoryId }
        .map { canonicalCategoryColorKey(it.colorKey) }
        .toSet()
    return categoryColorKeys.firstOrNull { it !in used }
}
