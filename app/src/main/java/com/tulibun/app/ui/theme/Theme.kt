package com.tulibun.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TulibunColorScheme = lightColorScheme(
    primary = DeepPink,
    onPrimary = MilkWhite,
    secondary = LeafGreen,
    background = ScreenMiddle,
    surface = MilkWhite,
    onSurface = Ink,
    outline = Border,
)

@Composable
fun TulibunTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TulibunColorScheme, typography = TulibunTypography, content = content)
}
