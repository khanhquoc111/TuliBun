package com.tulibun.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.tulibun.app.R
import com.tulibun.app.domain.model.Category
import com.tulibun.app.ui.theme.AnalysisCardEnd
import com.tulibun.app.ui.theme.AnalysisSize
import com.tulibun.app.ui.theme.AnalysisTrack
import com.tulibun.app.ui.theme.BalanceCardBorder
import com.tulibun.app.ui.theme.BalanceCardStart
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.CardShadow
import com.tulibun.app.ui.theme.CardShape
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.MilkWhite
import com.tulibun.app.ui.theme.ScreenBottom
import com.tulibun.app.ui.theme.ScreenMiddle
import com.tulibun.app.ui.theme.ScreenTop
import com.tulibun.app.ui.theme.SoftPink
import java.time.YearMonth

@Composable
fun AnalysisScreen(
    title: String,
    month: YearMonth,
    onMonthSelected: (YearMonth) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    var showPicker by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(ScreenTop, ScreenMiddle, ScreenBottom)))
            .padding(horizontal = AnalysisSize.screenPadding, vertical = AnalysisSize.screenVerticalPadding),
        verticalArrangement = Arrangement.spacedBy(AnalysisSize.sectionGap),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TulibunHeader(title)
            MonthChip(stringResource(R.string.month_label, month.monthValue), { showPicker = true })
        }
        content()
    }
    if (showPicker) {
        MonthPickerDialog(month, onDismiss = { showPicker = false }, onSelect = {
            onMonthSelected(it)
            showPicker = false
        })
    }
}

@Composable
fun AnalysisCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    warning: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val background = if (highlighted) Brush.linearGradient(listOf(BalanceCardStart, AnalysisCardEnd))
        else Brush.linearGradient(listOf(MilkWhite, MilkWhite))
    val border = when {
        warning -> com.tulibun.app.ui.theme.DeepPink
        highlighted -> BalanceCardBorder
        else -> Border
    }
    val shape = if (highlighted) CardShape else AnalysisSize.cardRadius
    Column(
        modifier.fillMaxWidth().shadow(AnalysisSize.shadow, shape, ambientColor = CardShadow, spotColor = CardShadow)
            .clip(shape).background(background).border(AnalysisSize.border, border, shape)
            .padding(horizontal = AnalysisSize.cardHorizontal, vertical = AnalysisSize.cardVertical),
        verticalArrangement = Arrangement.spacedBy(AnalysisSize.cardGap),
        content = content,
    )
}

@Composable
fun AnalysisCategoryIcon(category: Category, large: Boolean = false) {
    val size = if (large) AnalysisSize.iconMedium else AnalysisSize.iconSmall
    val shape = if (large) AnalysisSize.mediumIconShape else AnalysisSize.smallIconShape
    Box(Modifier.size(size).clip(shape).background(categoryBackground(category.colorKey)), contentAlignment = Alignment.Center) {
        Image(painterResource(categoryIconResource(category)), null, Modifier.size(if (large) AnalysisSize.iconSmall else AnalysisSize.iconTiny))
    }
}

@Composable
fun AnalysisTrackBar(progress: Float, color: androidx.compose.ui.graphics.Color, budget: Boolean = false) {
    val height = if (budget) AnalysisSize.budgetTrackHeight else AnalysisSize.trackHeight
    Box(Modifier.fillMaxWidth().height(height).clip(com.tulibun.app.ui.theme.ControlShape).background(AnalysisTrack)) {
        val fill = if (budget) Modifier.background(Brush.horizontalGradient(listOf(SoftPink, DeepPink))) else Modifier.background(color)
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(height).then(fill))
    }
}
