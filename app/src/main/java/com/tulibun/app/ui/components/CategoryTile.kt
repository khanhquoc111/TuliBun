package com.tulibun.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.CategoryTileShape
import com.tulibun.app.ui.theme.CategoryTileTextStyle
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.IconBadgeShape
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.PureWhite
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
            .border(BorderStroke(if (selected) Dimensions.dp2 else Dimensions.dp1, if (selected) DeepPink else Border), CategoryTileShape)
            .clickable(onClick = onClick)
            .padding(horizontal = Dimensions.dp4, vertical = Dimensions.dp7),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.dp5),
    ) {
        Image(painterResource(iconRes), contentDescription = null, modifier = Modifier.size(Dimensions.dp34).background(if (selected) SoftPinkTint else backgroundColor, IconBadgeShape).padding(Dimensions.dp7))
        Text(label, color = Ink, style = CategoryTileTextStyle.copy(fontSize = Dimensions.sp11, lineHeight = Dimensions.sp13), maxLines = 1)
    }
}
