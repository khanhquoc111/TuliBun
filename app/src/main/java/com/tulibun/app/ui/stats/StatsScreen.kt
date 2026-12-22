package com.tulibun.app.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tulibun.app.R
import com.tulibun.app.domain.MonthStats
import com.tulibun.app.domain.roundedThousands
import com.tulibun.app.ui.components.AnalysisCard
import com.tulibun.app.ui.components.LoadError
import com.tulibun.app.ui.components.AnalysisCategoryIcon
import com.tulibun.app.ui.components.AnalysisScreen
import com.tulibun.app.ui.components.AnalysisTrackBar
import com.tulibun.app.ui.components.BunnyExpression
import com.tulibun.app.ui.components.BunnyImage
import com.tulibun.app.ui.components.categoryChartColor
import com.tulibun.app.ui.theme.AnalysisGrid
import com.tulibun.app.ui.theme.AnalysisSize
import com.tulibun.app.ui.theme.AnalysisText
import com.tulibun.app.ui.theme.ControlShape
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.Lavender
import com.tulibun.app.ui.theme.LeafGreen
import com.tulibun.app.ui.theme.PositivePill
import com.tulibun.app.ui.theme.PositivePillBorder
import com.tulibun.app.ui.theme.PositivePillText
import com.tulibun.app.ui.theme.SoftPink
import com.tulibun.app.ui.theme.SoftPinkTint
import com.tulibun.app.util.formatMoney

@Composable
fun StatsScreen(factory: StatsViewModelFactory) {
    val model: StatsViewModel = viewModel(factory = factory)
    val state by model.uiState.collectAsStateWithLifecycle()
    if (state.loadError) {
        LoadError(model::retryLoad)
        return
    }
    AnalysisScreen(stringResource(R.string.tab_stats), state.month, model::selectMonth) {
        val stats = state.stats
        if (stats != null) {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AnalysisSize.sectionGap),
            ) {
                if (stats.totalExpense == 0L) {
                    Column(
                        Modifier.fillMaxWidth().padding(AnalysisSize.cardHorizontal),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AnalysisSize.sectionGap),
                    ) {
                        Box(Modifier.size(AnalysisSize.emptyBunny)) {
                            BunnyImage(BunnyExpression.NEUTRAL, Modifier.size(AnalysisSize.flowerWidth))
                            Image(painterResource(R.drawable.tulip_open), null, Modifier.align(Alignment.BottomEnd).size(AnalysisSize.emptyTulip))
                        }
                        Text(stringResource(R.string.stats_empty), color = InkSoft, style = AnalysisText.label)
                    }
                } else {
                    StatsSummary(state, stats)
                    WeeklyChart(stats)
                    AnalysisCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.stats_categories), color = Ink, style = AnalysisText.heading)
                            Text(stringResource(R.string.category_count, state.expenseCategoryCount), color = InkSoft, style = AnalysisText.meta)
                        }
                        val categories = state.categories.associateBy { it.id }
                        stats.topExpenseCategories.forEach { item ->
                            val category = categories[item.categoryId] ?: return@forEach
                            Column(verticalArrangement = Arrangement.spacedBy(AnalysisSize.smallGap)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AnalysisSize.rowGap)) {
                                        AnalysisCategoryIcon(category)
                                        Text(category.name, color = Ink, style = AnalysisText.label)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(AnalysisSize.smallGap), verticalAlignment = Alignment.CenterVertically) {
                                        Text(formatMoney(item.amount), color = Ink, style = AnalysisText.chartLabel)
                                        Text(stringResource(R.string.percentage_label, item.percentOfTotal), color = InkSoft, style = AnalysisText.meta)
                                    }
                                }
                                AnalysisTrackBar(item.percentOfTotal / 100f, categoryChartColor(category.colorKey))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsSummary(state: StatsUiState, stats: MonthStats) {
    AnalysisCard(highlighted = true) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column {
                Text(stringResource(R.string.stats_total, state.month.monthValue), color = InkSoft, style = AnalysisText.meta)
                Text(formatMoney(stats.totalExpense), color = Ink, style = AnalysisText.amount)
            }
            stats.spendingChangePercent?.let { change ->
                val down = change.signum() < 0
                val label = change.stripTrailingZeros().toPlainString().replace('.', ',')
                Box(
                    Modifier.clip(ControlShape)
                        .background(if (down) PositivePill else SoftPinkTint)
                        .border(AnalysisSize.border, if (down) PositivePillBorder else SoftPink, ControlShape)
                        .padding(horizontal = AnalysisSize.rowGap, vertical = AnalysisSize.smallGap),
                ) {
                    Text(
                        stringResource(if (down) R.string.stats_change_down else if (change.signum() > 0) R.string.stats_change_up else R.string.stats_change_same, label),
                        color = if (down) PositivePillText else DeepPinkDark,
                        style = AnalysisText.chartLabel,
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.stats_previous, formatMoney(state.previousExpense)), color = InkSoft, style = AnalysisText.meta)
            stats.savingsComparedToPrevious?.let {
                Text(stringResource(R.string.stats_savings, formatMoney(it)), color = InkSoft, style = AnalysisText.meta)
            }
        }
    }
}

@Composable
private fun WeeklyChart(stats: MonthStats) {
    val max = stats.weeklyExpenses.maxOfOrNull { it.amount } ?: 0
    val maxIndex = stats.weeklyExpenses.indexOfFirst { it.amount == max }
    val colors = listOf(SoftPink, SoftPink, Lavender, LeafGreen)
    AnalysisCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.stats_weekly), color = Ink, style = AnalysisText.heading)
            Text(stringResource(R.string.stats_units), color = InkSoft, style = AnalysisText.meta)
        }
        Box(Modifier.fillMaxWidth().height(AnalysisSize.chartHeight)) {
            Canvas(Modifier.matchParentSize()) {
                for (line in 1..3) {
                    val y = size.height * line / 4
                    drawLine(AnalysisGrid, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y))
                }
            }
            Row(Modifier.fillMaxWidth().height(AnalysisSize.chartHeight), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.Bottom) {
                stats.weeklyExpenses.forEachIndexed { index, week ->
                    val fraction = if (max == 0L) 0f else (week.amount.toBigDecimal().divide(max.toBigDecimal(), java.math.MathContext.DECIMAL64)).toFloat()
                    val color = if (index == maxIndex && max > 0) DeepPink else colors[index]
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(AnalysisSize.smallGap)) {
                        Text(stringResource(R.string.compact_thousands, roundedThousands(week.amount)), color = if (index == maxIndex) DeepPinkDark else InkSoft, style = AnalysisText.small)
                        Box(Modifier.size(AnalysisSize.chartBarWidth, AnalysisSize.chartBarHeight * fraction).clip(AnalysisSize.chartRadius).background(color))
                        Text(stringResource(R.string.stats_week, week.bucket.weekNumber), color = Ink, style = AnalysisText.chartLabel)
                    }
                }
            }
        }
    }
}
