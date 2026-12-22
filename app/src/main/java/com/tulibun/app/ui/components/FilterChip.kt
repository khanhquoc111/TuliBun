package com.tulibun.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.ControlShape
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.FilterChipTextStyle
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.PureWhite

@Composable
fun TulibunFilterChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.minimumInteractiveComponentSize().clickable(onClick = onClick),
        shape = ControlShape,
        color = if (selected) DeepPink else PureWhite,
        border = if (selected) null else BorderStroke(Dimensions.dp1, Border),
    ) {
        Text(label, modifier = Modifier.padding(horizontal = Dimensions.dp14, vertical = Dimensions.dp8), color = if (selected) PureWhite else InkSoft, style = FilterChipTextStyle)
    }
}
