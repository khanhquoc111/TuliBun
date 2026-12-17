package com.tulibun.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.CardShape
import com.tulibun.app.ui.theme.CardShadow
import com.tulibun.app.ui.theme.MilkWhite

@Composable
fun SoftCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.shadow(6.dp, CardShape, ambientColor = CardShadow, spotColor = CardShadow),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MilkWhite),
        border = BorderStroke(1.5.dp, Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        androidx.compose.foundation.layout.Column(Modifier.padding(16.dp), content = content)
    }
}
