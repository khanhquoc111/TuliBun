package com.tulibun.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.tulibun.app.R
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.SoftPink
import com.tulibun.app.ui.theme.SoftPinkTint
import com.tulibun.app.ui.theme.ControlShape
import com.tulibun.app.ui.theme.MonthChipTextStyle

@Composable
fun MonthChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.minimumInteractiveComponentSize().clickable(onClick = onClick),
        shape = ControlShape,
        color = SoftPinkTint,
        border = BorderStroke(1.5.dp, SoftPink),
    ) {
        Row(Modifier.padding(horizontal = 11.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.tulip_open), contentDescription = null, modifier = Modifier.size(14.dp))
            Text(label, color = DeepPinkDark, style = MonthChipTextStyle)
        }
    }
}
