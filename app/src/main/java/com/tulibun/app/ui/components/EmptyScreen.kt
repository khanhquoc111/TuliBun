package com.tulibun.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.ScreenBottom
import com.tulibun.app.ui.theme.ScreenMiddle
import com.tulibun.app.ui.theme.ScreenTop

@Composable
fun EmptyScreen(titleRes: Int, home: Boolean = false) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colorStops = arrayOf(0f to ScreenTop, 0.34f to ScreenMiddle, 1f to ScreenBottom)))
            .padding(horizontal = Dimensions.dp16, vertical = Dimensions.dp16),
    ) {
        TulibunHeader(title = stringResource(titleRes), home = home, modifier = Modifier.fillMaxWidth())
        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
    }
}
