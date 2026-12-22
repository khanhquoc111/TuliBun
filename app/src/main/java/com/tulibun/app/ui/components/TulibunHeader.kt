package com.tulibun.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import com.tulibun.app.R
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.IconBadgeShape
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.SoftPink
import com.tulibun.app.ui.theme.SoftPinkTint

@Composable
fun TulibunHeader(title: String, home: Boolean = false, modifier: Modifier = Modifier) {
    val brandPrefix = stringResource(R.string.brand_prefix)
    val brandSuffix = stringResource(R.string.brand_suffix)
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimensions.dp10)) {
        if (home) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Ink)) { append(brandPrefix) }
                    withStyle(SpanStyle(color = DeepPink)) { append(brandSuffix) }
                },
                style = MaterialTheme.typography.headlineSmall,
            )
        } else {
            Box(
                Modifier
                    .background(SoftPinkTint, IconBadgeShape)
                    .border(Dimensions.dp1, SoftPink, IconBadgeShape)
                    .padding(Dimensions.dp6),
            ) {
                Image(painterResource(R.drawable.bunny_happy), contentDescription = null, modifier = Modifier.size(Dimensions.dp32))
            }
            Text(title, color = Ink, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
