package com.tulibun.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tulibun.app.R
import com.tulibun.app.TulibunApp
import com.tulibun.app.domain.BudgetStatus
import com.tulibun.app.domain.TulipStage
import com.tulibun.app.domain.budgetRemaining
import com.tulibun.app.domain.budgetStatus
import com.tulibun.app.domain.tulipStage
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.ui.components.BunnyExpression
import com.tulibun.app.ui.components.BunnyImage
import com.tulibun.app.ui.components.MonthChip
import com.tulibun.app.ui.components.MonthPickerDialog
import com.tulibun.app.ui.components.SoftCard
import com.tulibun.app.ui.components.TransactionRow
import com.tulibun.app.ui.components.categoryBackground
import com.tulibun.app.ui.components.categoryChartColor
import com.tulibun.app.ui.components.categoryIconResource
import com.tulibun.app.ui.theme.BalanceCardBorder
import com.tulibun.app.ui.theme.BalanceCardStart
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.CardShadow
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.ExpenseText
import com.tulibun.app.ui.theme.IncomeText
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.LeafGreen
import com.tulibun.app.ui.theme.MilkWhite
import com.tulibun.app.ui.theme.ScreenBottom
import com.tulibun.app.ui.theme.ScreenMiddle
import com.tulibun.app.ui.theme.ScreenTop
import com.tulibun.app.ui.theme.SoftPink
import com.tulibun.app.ui.theme.SoftPinkTint
import com.tulibun.app.util.formatMoney
import java.math.BigInteger
import java.time.YearMonth
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun HomeScreen(
    factory: HomeViewModelFactory,
    onAdd: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBudget: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: HomeViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showMonthPicker by remember { mutableStateOf(false) }
    val emptyMonth = !state.loading && state.transactions.isEmpty()

    Column(
        modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(ScreenTop, ScreenMiddle, ScreenBottom)))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        HomeHeader(state.month, { showMonthPicker = true }, emptyMonth)
        Spacer(Modifier.height(12.dp))
        if (emptyMonth) {
            HomeEmptySummaryCard(state)
        } else {
            HomeBalanceCard(state)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeSmallTotal(stringResource(R.string.home_expense), state.stats?.totalExpense ?: 0L, ExpenseText, SoftPinkTint, Modifier.weight(1f))
                HomeSmallTotal(stringResource(R.string.home_income), state.stats?.totalIncome ?: 0L, IncomeText, com.tulibun.app.ui.theme.LeafGreenTint, Modifier.weight(1f))
            }
        }
        if (emptyMonth) {
            Spacer(Modifier.weight(1f))
            HomeEmptyCard(onAdd)
            Spacer(Modifier.weight(1f))
        } else {
            Spacer(Modifier.height(10.dp))
            if (state.loading) {
                Spacer(Modifier.weight(1f))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(11.dp), modifier = Modifier.weight(1f)) {
                    item {
                        HomeBudgetCard(state, onOpenBudget)
                    }
                    item { HomeCategoryCard(state) }
                    item { HomeRecentCard(state, onOpenHistory) }
                    item { Spacer(Modifier.height(2.dp)) }
                }
            }
        }
    }
    if (showMonthPicker) {
        MonthPickerDialog(state.month, onDismiss = { showMonthPicker = false }, onSelect = {
            val delta = it.monthValue - state.month.monthValue + (it.year - state.month.year) * 12
            repeat(kotlin.math.abs(delta)) { if (delta < 0) viewModel.previousMonth() else viewModel.nextMonth() }
            showMonthPicker = false
        })
    }
}

@Composable
private fun HomeHeader(month: YearMonth, onMonthClick: () -> Unit, empty: Boolean) {
    val brandPrefix = stringResource(R.string.brand_prefix)
    val brandSuffix = stringResource(R.string.brand_suffix)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        if (empty) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Ink)) { append(brandPrefix) }
                    withStyle(SpanStyle(color = DeepPinkDark)) { append(brandSuffix) }
                },
                color = Ink,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, fontWeight = FontWeight.ExtraBold),
            )
        } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(46.dp).background(SoftPinkTint, RoundedCornerShape(16.dp)).border(1.5.dp, SoftPink, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                BunnyImage(BunnyExpression.HAPPY, Modifier.size(34.dp))
            }
            Column {
                Text(stringResource(R.string.home_greeting), color = Ink, style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold))
                Text(stringResource(R.string.home_greeting_subtitle), color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
            }
        }
        MonthChip(stringResource(R.string.month_label, month.monthValue), onMonthClick)
    }
}

@Composable
private fun HomeEmptySummaryCard(state: HomeUiState) {
    val stats = state.stats
    Row(
        Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = CardShadow, spotColor = CardShadow)
            .clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(BalanceCardStart, com.tulibun.app.ui.theme.Cream)))
            .border(1.5.dp, BalanceCardBorder, RoundedCornerShape(24.dp)).padding(horizontal = 10.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        EmptySummaryItem(stringResource(R.string.home_balance_short), stats?.balance ?: 0L, Modifier.weight(1f))
        EmptySummaryItem(stringResource(R.string.home_expense), stats?.totalExpense ?: 0L, Modifier.weight(1f))
        EmptySummaryItem(stringResource(R.string.home_income), stats?.totalIncome ?: 0L, Modifier.weight(1f))
    }
}

@Composable
private fun EmptySummaryItem(label: String, amount: Long, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), maxLines = 1)
        Text(formatMoney(amount), color = Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold), maxLines = 1)
    }
}

@Composable
private fun HomeBalanceCard(state: HomeUiState) {
    val balance = state.stats?.balance ?: 0L
    Row(
        Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = CardShadow, spotColor = CardShadow)
            .clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(BalanceCardStart, com.tulibun.app.ui.theme.Cream)))
            .border(1.5.dp, BalanceCardBorder, RoundedCornerShape(24.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(stringResource(R.string.home_current_balance), color = Ink, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
            Text(formatMoney(balance), color = Ink, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold))
        }
        Image(painterResource(R.drawable.tulip_open), contentDescription = stringResource(R.string.add_tulip_description), modifier = Modifier.size(42.dp).background(MilkWhite.copy(alpha = .8f), CircleShape).padding(8.dp))
    }
}

@Composable
private fun HomeSmallTotal(label: String, amount: Long, color: androidx.compose.ui.graphics.Color, background: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Row(modifier.height(62.dp).shadow(5.dp, RoundedCornerShape(20.dp), ambientColor = CardShadow, spotColor = CardShadow)
        .clip(RoundedCornerShape(20.dp)).background(MilkWhite).border(1.dp, Border, RoundedCornerShape(20.dp)).padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(36.dp).background(background, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Text(if (label == stringResource(R.string.home_expense)) "↑" else "↓", color = color, style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.weight(1f)) {
            Text(label, color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
            Text(formatMoney(amount), color = Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold), maxLines = 1)
        }
    }
}

@Composable
private fun HomeBudgetCard(state: HomeUiState, onOpenBudget: () -> Unit) {
    val budget = state.totalBudget
    if (budget == null) {
        SoftCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.home_budget_setup), color = Ink, style = MaterialTheme.typography.titleMedium)
                TextButtonLabel(stringResource(R.string.home_budget_action), onOpenBudget)
            }
        }
        return
    }
    val spent = state.stats?.totalExpense ?: 0L
    val remaining = budgetRemaining(budget.limitAmount, spent)
    val usedPercentageBig = BigInteger.valueOf(spent).multiply(BigInteger.valueOf(100)).divide(BigInteger.valueOf(budget.limitAmount))
    val usedPercentage = usedPercentageBig.coerceAtMost(BigInteger.valueOf(Int.MAX_VALUE.toLong())).toInt()
    val status = budgetStatus(spent, budget.limitAmount)
    val stage = tulipStage(spent, budget.limitAmount)
    val tulipRes = when (stage) {
        TulipStage.OPEN -> R.drawable.tulip_open
        TulipStage.HALF -> R.drawable.tulip_half
        TulipStage.BUD, TulipStage.NO_BUDGET -> R.drawable.tulip_bud
        TulipStage.WILTED -> R.drawable.tulip_wilted
    }
    val flowerBackground = if (status == BudgetStatus.EXCEEDED || status == BudgetStatus.NEAR_LIMIT) SoftPinkTint else com.tulibun.app.ui.theme.LeafGreenTint
    SoftCard(Modifier.fillMaxWidth().clickable(onClick = onOpenBudget)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(tulipRes), contentDescription = stringResource(R.string.add_tulip_description), modifier = Modifier.size(48.dp).background(flowerBackground, RoundedCornerShape(16.dp)).padding(8.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.home_month_budget), color = Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
                    Text(if (usedPercentageBig > BigInteger.valueOf(Int.MAX_VALUE.toLong())) stringResource(R.string.percentage_overflow, Int.MAX_VALUE) else stringResource(R.string.percentage_label, usedPercentage), color = if (usedPercentage >= 90) ExpenseText else DeepPinkDark, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold))
                }
                androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(com.tulibun.app.ui.theme.ProgressTrack)) {
                    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth(usedPercentage.coerceAtMost(100) / 100f).height(9.dp).clip(CircleShape).background(DeepPink))
                }
                Text(stringResource(R.string.home_budget_of, formatMoney(spent), formatMoney(budget.limitAmount)), color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
                Text(stringResource(R.string.home_budget_remaining, formatMoney(remaining)), color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
            }
        }
    }
}

@Composable
private fun TextButtonLabel(label: String, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) { Text(label, color = DeepPinkDark, style = MaterialTheme.typography.labelLarge) }
}

@Composable
private fun HomeCategoryCard(state: HomeUiState) {
    val categories = state.categories.associateBy { it.id }
    val items = state.stats?.topExpenseCategories.orEmpty().take(4)
    if (items.isEmpty()) return
    SoftCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.home_categories_title), color = Ink, style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.month_label, state.month.monthValue), color = DeepPinkDark, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HomeDonut(items.mapNotNull { item -> categories[item.categoryId]?.let { it to item.amount } }, state.stats?.totalExpense ?: 0L)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items.forEach { item ->
                    val category = categories[item.categoryId] ?: return@forEach
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(9.dp).background(categoryChartColor(category.colorKey), CircleShape))
                        Text(category.name, color = Ink, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), maxLines = 1)
                        Text("${item.percentOfTotal}%", color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDonut(items: List<Pair<Category, Long>>, total: Long) {
    Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(4.dp)) {
            var start = -90f
            val colors = items.map { categoryChartColor(it.first.colorKey) }
            items.forEachIndexed { index, item ->
                val sweep = if (total == 0L) 0f else item.second.toFloat() / total.toFloat() * 360f
                drawArc(colors[index], start, sweep, false, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round))
                start += sweep + 2f
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val amount = items.sumOf { it.second }
            val compactAmount = if (amount >= 1_000_000L) stringResource(R.string.compact_millions, amount / 1_000_000) else stringResource(R.string.compact_thousands, amount / 1_000)
            Text(compactAmount, color = Ink, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp))
            Text(stringResource(R.string.home_expense_spent), color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp))
        }
    }
}

private fun formatCompactMoney(amount: Long): String = if (amount >= 1_000_000L) "${amount / 1_000_000}tr" else "${amount / 1_000}k"

@Composable
private fun HomeRecentCard(state: HomeUiState, onOpenHistory: () -> Unit) {
    val categories = state.categories.associateBy { it.id }
    val recent = state.transactions.take(3)
    SoftCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.home_recent_title), color = Ink, style = MaterialTheme.typography.titleMedium)
            TextButtonLabel(stringResource(R.string.home_see_all), onOpenHistory)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            recent.forEach { transaction ->
                val category = categories[transaction.categoryId] ?: return@forEach
                val title = transaction.note?.takeIf(String::isNotBlank) ?: category.name
                val occurrenceDate = java.time.Instant.ofEpochMilli(transaction.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate()
                val today = LocalDate.now()
                val time = timeOf(transaction)
                val detail = when (occurrenceDate) {
                    today -> stringResource(R.string.home_today_time, time)
                    today.minusDays(1) -> stringResource(R.string.home_yesterday_time, time)
                    else -> stringResource(R.string.home_date_time, com.tulibun.app.util.formatDayMonth(occurrenceDate), time)
                }
                TransactionRow(
                    categoryIconResource(category), categoryBackground(category.colorKey), title, detail,
                    stringResource(if (transaction.type.name == "EXPENSE") R.string.transaction_expense_amount else R.string.transaction_income_amount, formatMoney(transaction.amount)),
                    if (transaction.type.name == "EXPENSE") ExpenseText else IncomeText,
                )
            }
        }
    }
}

@Composable
private fun HomeEmptyCard(onAdd: () -> Unit) {
    SoftCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(152.dp).background(Brush.linearGradient(listOf(com.tulibun.app.ui.theme.Cream, SoftPinkTint)), CircleShape), contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.bunny_happy), contentDescription = stringResource(R.string.bunny_content_description), modifier = Modifier.size(112.dp))
            }
            Text(stringResource(R.string.home_empty_title), color = Ink, style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold))
            Text(stringResource(R.string.home_empty_body), color = InkSoft, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 4.dp))
            androidx.compose.material3.Button(onClick = onAdd, shape = CircleShape) {
                Text("+  ${stringResource(R.string.home_empty_add)}", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun timeOf(transaction: Transaction): String = java.time.Instant.ofEpochMilli(transaction.occurredAt).atZone(java.time.ZoneId.systemDefault()).toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
