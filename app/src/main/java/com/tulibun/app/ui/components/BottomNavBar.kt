package com.tulibun.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tulibun.app.R
import com.tulibun.app.ui.navigation.Routes
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.PureWhite
import com.tulibun.app.ui.theme.BottomBarShape
import com.tulibun.app.ui.theme.ScreenMiddle

private enum class NavIcon { HOME, STATS, BUDGET, SETTINGS }

@Composable
fun BottomNavBar(selectedRoute: String, onNavigate: (String) -> Unit, onAdd: () -> Unit) {
    val addDescription = stringResource(R.string.nav_add_content_description)
    Box(
        Modifier.fillMaxWidth()
            .shadow(8.dp, BottomBarShape, clip = false)
            .background(PureWhite, BottomBarShape),
    ) {
        Box(Modifier.matchParentSize().border(1.5.dp, Border, BottomBarShape))
        Box(Modifier.fillMaxWidth().navigationBarsPadding().height(70.dp)) {
            Row(Modifier.fillMaxWidth().height(70.dp), verticalAlignment = Alignment.CenterVertically) {
                NavItem(R.string.tab_home, NavIcon.HOME, selectedRoute == Routes.HOME, Modifier.weight(1f)) { onNavigate(Routes.HOME) }
                NavItem(R.string.tab_stats, NavIcon.STATS, selectedRoute == Routes.STATS, Modifier.weight(1f)) { onNavigate(Routes.STATS) }
                Spacer(Modifier.width(68.dp))
                NavItem(R.string.tab_budget, NavIcon.BUDGET, selectedRoute == Routes.BUDGET, Modifier.weight(1f)) { onNavigate(Routes.BUDGET) }
                NavItem(R.string.tab_settings, NavIcon.SETTINGS, selectedRoute == Routes.SETTINGS, Modifier.weight(1f)) { onNavigate(Routes.SETTINGS) }
            }
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-16).dp)
                    .size(56.dp)
                    .shadow(8.dp, CircleShape)
                    .background(DeepPink, CircleShape)
                    .border(4.dp, ScreenMiddle, CircleShape)
                    .clickable(onClick = onAdd)
                    .semantics { contentDescription = addDescription },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(24.dp)) {
                    val s = size.minDimension
                    drawLine(PureWhite, Offset(s * .5f, s * .16f), Offset(s * .5f, s * .84f), 2.5.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(PureWhite, Offset(s * .16f, s * .5f), Offset(s * .84f, s * .5f), 2.5.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun NavItem(labelRes: Int, icon: NavIcon, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color = if (selected) DeepPinkDark else InkSoft
    androidx.compose.foundation.layout.Column(
        modifier = modifier.height(60.dp).clickable(onClick = onClick),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NavGlyph(icon, color)
        Spacer(Modifier.height(3.dp))
        Text(stringResource(labelRes), color = color, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun NavGlyph(icon: NavIcon, color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val scale = size.minDimension / 24f
        fun p(x: Float, y: Float) = Offset(x * scale, y * scale)
        fun line(points: List<Pair<Float, Float>>, close: Boolean = false) {
            val path = Path().apply {
                moveTo(points.first().first * scale, points.first().second * scale)
                points.drop(1).forEach { lineTo(it.first * scale, it.second * scale) }
                if (close) close()
            }
            drawPath(path, color, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        when (icon) {
            NavIcon.HOME -> {
                line(listOf(3f to 10f, 12f to 3f, 21f to 10f))
                line(listOf(5f to 9f, 5f to 20f, 19f to 20f, 19f to 9f))
                line(listOf(10f to 20f, 10f to 14f, 14f to 14f, 14f to 20f))
            }
            NavIcon.STATS -> {
                line(listOf(4f to 20f, 4f to 4f))
                line(listOf(4f to 20f, 21f to 20f))
                line(listOf(7f to 16f, 11f to 12f, 14f to 15f, 20f to 8f))
            }
            NavIcon.BUDGET -> {
                line(listOf(4f to 7f, 20f to 7f, 20f to 20f, 4f to 20f, 4f to 7f))
                line(listOf(4f to 10f, 20f to 10f))
                drawCircle(color, radius = 1.1.dp.toPx(), center = p(16f, 15f))
            }
            NavIcon.SETTINGS -> {
                drawCircle(color, radius = 7.2.dp.toPx(), center = p(12f, 12f), style = Stroke(1.8.dp.toPx()))
                drawCircle(color, radius = 2.6.dp.toPx(), center = p(12f, 12f), style = Stroke(1.8.dp.toPx()))
                listOf(0f, 45f, 90f, 135f).forEach { angle ->
                    val rad = Math.toRadians(angle.toDouble())
                    drawLine(color, p(12f + 8.8f * kotlin.math.cos(rad).toFloat(), 12f + 8.8f * kotlin.math.sin(rad).toFloat()), p(12f + 10.7f * kotlin.math.cos(rad).toFloat(), 12f + 10.7f * kotlin.math.sin(rad).toFloat()), 1.8.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        }
    }
}
