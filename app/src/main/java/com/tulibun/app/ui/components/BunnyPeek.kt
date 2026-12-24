package com.tulibun.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.tulibun.app.R

@Composable
internal fun BunnyPeek(
    centerX: Float,
    jumpOffsetY: Float,
    rotationDegrees: Float,
    scaleY: Float,
    visibleFraction: Float,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bunny_happy),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopStart)
                .size(BottomNavMotion.BUNNY_SIZE_DP.dp)
                .graphicsLayer {
                    translationX = centerX - size.width / 2f
                    translationY = -size.height * visibleFraction + jumpOffsetY
                    rotationZ = rotationDegrees
                    this.scaleY = scaleY
                    transformOrigin = TransformOrigin(0.5f, 1f)
                },
        )
    }
}
