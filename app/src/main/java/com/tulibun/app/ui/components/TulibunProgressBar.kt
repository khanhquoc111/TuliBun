package com.tulibun.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import com.tulibun.app.ui.theme.ControlShape
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.ProgressTrack

@Composable
fun TulibunProgressBar(progress: Float, color: Color, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(Dimensions.dp9).clip(ControlShape).background(ProgressTrack)) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(Dimensions.dp9).clip(ControlShape).background(color))
    }
}
