package com.tulibun.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AnalysisSize {
    val screenPadding = 16.dp
    val screenVerticalPadding = 14.dp
    val sectionGap = 12.dp
    val cardHorizontal = 15.dp
    val cardVertical = 13.dp
    val cardGap = 11.dp
    val smallGap = 7.dp
    val rowGap = 8.dp
    val iconSmall = 28.dp
    val iconTiny = 18.dp
    val iconMedium = 36.dp
    val flowerWidth = 56.dp
    val flowerHeight = 58.dp
    val emptyBunny = 56.dp
    val emptyTulip = 22.dp
    val chartHeight = 130.dp
    val chartBarHeight = 76.dp
    val chartBarWidth = 36.dp
    val chartGap = 14.dp
    val trackHeight = 8.dp
    val budgetTrackHeight = 10.dp
    val shadow = 6.dp
    val border = 1.5.dp
    val budgetCardRadius = 22.dp
    val iconRadius = 10.dp
    val mediumIconRadius = 13.dp
    val flowerRadius = 18.dp
    val chartRadius = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
    val cardRadius = RoundedCornerShape(budgetCardRadius)
    val smallIconShape = RoundedCornerShape(iconRadius)
    val mediumIconShape = RoundedCornerShape(mediumIconRadius)
    val flowerShape = RoundedCornerShape(flowerRadius)
}

object AnalysisText {
    val amount = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 28.sp)
    val budgetAmount = amount.copy(fontSize = 22.sp, lineHeight = 26.sp)
    val heading = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp)
    val label = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, lineHeight = 17.sp)
    val meta = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp)
    val chartLabel = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp)
    val small = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, lineHeight = 15.sp)
}

val AnalysisCardEnd = Color(0xFFFFF6E8)
val AnalysisGrid = Color(0xFFF5E9EE)
val AnalysisTrack = Color(0xFFF4E9EE)
val PositivePill = Color(0xFFEDF9EC)
val PositivePillBorder = Color(0xFFCBEAC7)
val PositivePillText = Color(0xFF2E6B2B)
