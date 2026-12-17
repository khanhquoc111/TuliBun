package com.tulibun.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.PureWhite
import com.tulibun.app.ui.theme.ControlShape
import com.tulibun.app.ui.theme.FilterChipTextStyle

@Composable
fun TulibunFilterChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.minimumInteractiveComponentSize().clickable(onClick = onClick),
        shape = ControlShape,
        color = if (selected) DeepPink else PureWhite,
        border = if (selected) null else BorderStroke(1.dp, Border),
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), color = if (selected) PureWhite else InkSoft, style = FilterChipTextStyle)
    }
}
