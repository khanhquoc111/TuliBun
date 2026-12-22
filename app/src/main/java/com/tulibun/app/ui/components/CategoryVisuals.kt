package com.tulibun.app.ui.components

import androidx.compose.ui.graphics.Color
import com.tulibun.app.R
import com.tulibun.app.domain.model.Category
import com.tulibun.app.ui.theme.Cream
import com.tulibun.app.ui.theme.LeafGreenTint
import com.tulibun.app.ui.theme.LavenderTint
import com.tulibun.app.ui.theme.SoftPinkTint
import com.tulibun.app.ui.theme.CategoryCreamChart
import com.tulibun.app.ui.theme.CategoryGreenChart
import com.tulibun.app.ui.theme.CategoryLavenderChart
import com.tulibun.app.ui.theme.CategoryPinkChart

fun categoryIconResource(category: Category): Int = when (category.iconKey) {
    "food" -> R.drawable.ic_cat_food
    "coffee" -> R.drawable.ic_cat_coffee
    "transport" -> R.drawable.ic_cat_transport
    "shopping" -> R.drawable.ic_cat_shopping
    "bills" -> R.drawable.ic_cat_bills
    "health" -> R.drawable.ic_cat_health
    "entertainment" -> R.drawable.ic_cat_entertainment
    "education" -> R.drawable.ic_cat_education
    "gift", "other" -> R.drawable.ic_cat_gift
    "home" -> R.drawable.ic_cat_home
    "salary" -> R.drawable.ic_cat_salary
    "savings" -> R.drawable.ic_cat_savings
    else -> R.drawable.ic_cat_gift
}

fun categoryBackground(colorKey: String): Color = when (colorKey) {
    "cream" -> Cream
    "green" -> LeafGreenTint
    "lavender" -> LavenderTint
    else -> SoftPinkTint
}

fun categoryChartColor(colorKey: String): Color = when (colorKey) {
    "cream" -> CategoryCreamChart
    "green" -> CategoryGreenChart
    "lavender" -> CategoryLavenderChart
    else -> CategoryPinkChart
}
