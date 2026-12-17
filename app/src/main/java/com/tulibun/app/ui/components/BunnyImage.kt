package com.tulibun.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.tulibun.app.R

enum class BunnyExpression { HAPPY, NEUTRAL, WORRIED, SAD }

@Composable
fun BunnyImage(expression: BunnyExpression, modifier: Modifier = Modifier) {
    val resource = when (expression) {
        BunnyExpression.HAPPY -> R.drawable.bunny_happy
        BunnyExpression.NEUTRAL -> R.drawable.bunny_neutral
        BunnyExpression.WORRIED -> R.drawable.bunny_worried
        BunnyExpression.SAD -> R.drawable.bunny_sad
    }
    Image(
        painter = painterResource(resource),
        contentDescription = stringResource(R.string.bunny_content_description),
        modifier = modifier,
    )
}
