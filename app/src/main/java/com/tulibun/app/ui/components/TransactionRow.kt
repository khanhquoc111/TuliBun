package com.tulibun.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import com.tulibun.app.ui.theme.DayRowBorder
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.DisplayFont
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.PureWhite
import com.tulibun.app.ui.theme.TransactionIconShape

@Composable
fun TransactionRow(
    categoryIconRes: Int,
    categoryBackground: Color,
    title: String,
    detail: String,
    amount: String,
    amountColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(Dimensions.dp17)).background(PureWhite)
            .border(Dimensions.dp1, DayRowBorder, RoundedCornerShape(Dimensions.dp17)).padding(horizontal = Dimensions.dp9, vertical = Dimensions.dp7),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.dp10),
    ) {
        Image(painterResource(categoryIconRes), contentDescription = null, modifier = Modifier.size(Dimensions.dp36).background(categoryBackground, TransactionIconShape).padding(Dimensions.dp8))
        androidx.compose.foundation.layout.Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimensions.dp2)) {
            Text(title, color = Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = Dimensions.sp13, fontWeight = FontWeight.ExtraBold), maxLines = 1)
            Text(detail, color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = Dimensions.sp11, lineHeight = Dimensions.sp14), maxLines = 1)
        }
        Text(amount, color = amountColor, style = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = Dimensions.sp14, lineHeight = Dimensions.sp18), textAlign = TextAlign.End, maxLines = 1)
    }
}
