package com.tulibun.app.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object SettingsSize {
    val screenPadding = 16.dp
    val sectionGap = 14.dp
    val smallGap = 7.dp
    val rowGap = 11.dp
    val cardHorizontal = 12.dp
    val cardVertical = 8.dp
    val rowHorizontal = 4.dp
    val rowVertical = 10.dp
    val icon = 38.dp
    val iconPadding = 9.dp
    val footerBunny = 76.dp
    val colorSwatch = 40.dp
    val swatchBorder = 1.5.dp
    val pillHorizontal = 12.dp
    val pillVertical = 4.dp
}

object SettingsText {
    val group = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, lineHeight = 18.sp)
    val title = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, lineHeight = 18.sp)
    val subtitle = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, lineHeight = 16.sp)
}
