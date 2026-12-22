package com.tulibun.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.tulibun.app.R
import com.tulibun.app.ui.theme.ControlShape
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.MonthChipTextStyle
import com.tulibun.app.ui.theme.SoftPink
import com.tulibun.app.ui.theme.SoftPinkTint

@Composable
fun MonthChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.minimumInteractiveComponentSize().clickable(onClick = onClick),
        shape = ControlShape,
        color = SoftPinkTint,
        border = BorderStroke(Dimensions.dp1_5, SoftPink),
    ) {
        Row(Modifier.padding(horizontal = Dimensions.dp11, vertical = Dimensions.dp5), horizontalArrangement = Arrangement.spacedBy(Dimensions.dp5), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.tulip_open), contentDescription = null, modifier = Modifier.size(Dimensions.dp14))
            Text(label, color = DeepPinkDark, style = MonthChipTextStyle)
        }
    }
}
