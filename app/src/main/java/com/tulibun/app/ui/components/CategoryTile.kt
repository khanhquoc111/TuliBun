package com.tulibun.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.PureWhite
import com.tulibun.app.ui.theme.CategoryTileShape
import com.tulibun.app.ui.theme.CategoryTileTextStyle
import com.tulibun.app.ui.theme.IconBadgeShape
import com.tulibun.app.ui.theme.SoftPinkTint

@Composable
fun CategoryTile(
    label: String,
    iconRes: Int,
    backgroundColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .background(PureWhite, CategoryTileShape)
            .border(BorderStroke(if (selected) 2.dp else 1.dp, if (selected) DeepPink else Border), CategoryTileShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Image(painterResource(iconRes), contentDescription = null, modifier = Modifier.size(34.dp).background(if (selected) SoftPinkTint else backgroundColor, IconBadgeShape).padding(7.dp))
        Text(label, color = Ink, style = CategoryTileTextStyle.copy(fontSize = 11.sp, lineHeight = 13.sp), maxLines = 1)
    }
}
