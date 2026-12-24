package com.tulibun.app.ui.history

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.domain.model.TransactionType
import com.tulibun.app.R
import com.tulibun.app.ui.components.BunnyExpression
import com.tulibun.app.ui.components.BunnyImage
import com.tulibun.app.ui.components.categoryBackground
import com.tulibun.app.ui.components.categoryIconResource
import com.tulibun.app.ui.components.LoadError
import com.tulibun.app.ui.components.MonthChip
import com.tulibun.app.ui.components.MonthPickerDialog
import com.tulibun.app.ui.components.SoftCard
import com.tulibun.app.ui.components.TransactionRow
import com.tulibun.app.ui.components.TulibunDialog
import com.tulibun.app.ui.components.TulibunFilterChip
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.DayRowBorder
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.ExpenseText
import com.tulibun.app.ui.theme.IncomeText
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.MilkWhite
import com.tulibun.app.ui.theme.NavigationGlyphSize
import com.tulibun.app.ui.theme.NavigationTouchSize
import com.tulibun.app.ui.theme.ScreenBottom
import com.tulibun.app.ui.theme.ScreenMiddle
import com.tulibun.app.ui.theme.ScreenTop
import com.tulibun.app.ui.theme.SoftPinkTint
import com.tulibun.app.util.formatDayMonth
import com.tulibun.app.util.formatMoney
import java.time.format.TextStyle
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

@Composable
fun HistoryScreen(
    factory: HistoryViewModelFactory,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: (Transaction) -> Unit,
) {
    val viewModel: HistoryViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (state.loadError) {
        LoadError(viewModel::retryLoad)
        return
    }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showCategoryFilter by remember { mutableStateOf(true) }
    var pendingDelete by remember { mutableStateOf<Pair<Transaction, Category>?>(null) }
    val categories = androidx.compose.runtime.remember(state.categories) { state.categories.associateBy { it.id } }
    val expenseCategories = androidx.compose.runtime.remember(state.categories) {
        state.categories.filter { it.type == TransactionType.EXPENSE && !it.isArchived }
    }
    val groups = remember(state.transactions) {
        state.transactions.groupBy { Instant.ofEpochMilli(it.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate() }
            .toSortedMap(compareByDescending { it })
    }
    BackHandler(onBack = onBack)

    Column(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(ScreenTop, ScreenMiddle, ScreenBottom))).padding(horizontal = Dimensions.dp16, vertical = Dimensions.dp14)) {
        HistoryHeader(state.month, { showMonthPicker = true }, onBack)
        Spacer(Modifier.height(Dimensions.dp12))
        HistorySearchBar(state.query, viewModel::setQuery, showCategoryFilter) { showCategoryFilter = !showCategoryFilter }
        if (showCategoryFilter) {
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(Dimensions.dp7)) {
                item { TulibunFilterChip(stringResource(R.string.history_all_categories), state.selectedCategoryId == null, { viewModel.selectCategory(null) }) }
                items(expenseCategories.size) { index ->
                    val category = expenseCategories[index]
                    TulibunFilterChip(category.name, state.selectedCategoryId == category.id, { viewModel.selectCategory(category.id) })
                }
            }
        }

        if (state.loading) {
            Spacer(Modifier.weight(1f))
        } else if (groups.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Dimensions.dp12)) {
                    BunnyImage(BunnyExpression.SAD, Modifier.size(Dimensions.dp62))
                    Text(stringResource(R.string.history_not_found), color = InkSoft, style = MaterialTheme.typography.bodyLarge)
                }
            }
        } else {
            val listState = rememberLazyListState()
            LazyColumn(Modifier.weight(1f), state = listState, verticalArrangement = Arrangement.spacedBy(Dimensions.dp10)) {
                groups.forEach { (day, items) ->
                    item(key = day.toString()) {
                        HistoryDayCard(day, items, categories, onEdit) { transaction, category -> pendingDelete = transaction to category }
                    }
                }
                item { Spacer(Modifier.height(Dimensions.dp2)) }
            }
        }
    }
    if (showMonthPicker) {
        MonthPickerDialog(state.month, onDismiss = { showMonthPicker = false }, onSelect = {
            viewModel.setMonth(it)
            showMonthPicker = false
        })
    }
    pendingDelete?.let { (transaction, category) ->
        TulibunDialog(
            title = stringResource(R.string.transaction_delete_title),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onDismissRequest = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                onDelete(transaction)
            },
        ) {
            Text(stringResource(R.string.transaction_delete_details, category.name, formatMoney(transaction.amount)), color = Ink)
            transaction.note?.takeIf(String::isNotBlank)?.let { Text(stringResource(R.string.transaction_delete_note, it), color = InkSoft) }
        }
    }
}

@Composable
private fun HistoryHeader(month: java.time.YearMonth, onMonth: () -> Unit, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimensions.dp8)) {
            val backDescription = stringResource(R.string.navigate_back)
            Box(
                Modifier.size(NavigationTouchSize).clip(CircleShape).background(SoftPinkTint)
                    .border(Dimensions.dp1_5, com.tulibun.app.ui.theme.SoftPink, CircleShape)
                    .clickable(onClick = onBack).semantics { contentDescription = backDescription },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(NavigationGlyphSize)) {
                    val s = size.minDimension
                    val arrow = Path().apply {
                        moveTo(s * .48f, s * .22f)
                        lineTo(s * .2f, s * .5f)
                        lineTo(s * .48f, s * .78f)
                        moveTo(s * .22f, s * .5f)
                        lineTo(s * .82f, s * .5f)
                    }
                    drawPath(arrow, DeepPinkDark, style = Stroke(s * .085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            Box(Modifier.size(Dimensions.dp42).background(SoftPinkTint, RoundedCornerShape(Dimensions.dp15)).border(Dimensions.dp1_5, com.tulibun.app.ui.theme.SoftPink, RoundedCornerShape(Dimensions.dp15)), contentAlignment = Alignment.Center) {
                BunnyImage(BunnyExpression.HAPPY, Modifier.size(Dimensions.dp32))
            }
            Text(stringResource(R.string.history_title), color = Ink, style = MaterialTheme.typography.headlineSmall.copy(fontSize = Dimensions.sp21, fontWeight = FontWeight.Bold))
        }
        MonthChip(stringResource(R.string.month_label, month.monthValue), onMonth)
    }
}

@Composable
private fun HistorySearchBar(query: String, onQuery: (String) -> Unit, categoriesShown: Boolean, onToggleFilter: () -> Unit) {
    val filterDescription = stringResource(R.string.history_filter_description)
    Row(Modifier.fillMaxWidth().height(Dimensions.dp42).clip(CircleShape).background(MilkWhite).border(Dimensions.dp1_5, Border, CircleShape).padding(horizontal = Dimensions.dp14), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimensions.dp9)) {
        SearchGlyph()
        BasicTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink, fontSize = Dimensions.sp13, fontWeight = FontWeight.Bold),
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) Text(stringResource(R.string.history_search_hint), color = InkSoft, style = MaterialTheme.typography.bodyMedium.copy(fontSize = Dimensions.sp13))
                    inner()
                }
            },
        )
        FilterGlyph(
            Modifier.size(Dimensions.dp24).clickable(onClick = onToggleFilter).semantics {
                contentDescription = filterDescription
            },
            selected = categoriesShown,
        )
    }
}

@Composable
private fun SearchGlyph() {
    Canvas(Modifier.size(Dimensions.dp17)) {
        drawCircle(InkSoft, radius = size.minDimension * .34f, center = androidx.compose.ui.geometry.Offset(size.width * .42f, size.height * .42f), style = androidx.compose.ui.graphics.drawscope.Stroke(Dimensions.dp2.toPx()))
        drawLine(InkSoft, androidx.compose.ui.geometry.Offset(size.width * .68f, size.height * .68f), androidx.compose.ui.geometry.Offset(size.width * .95f, size.height * .95f), Dimensions.dp2.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
}

@Composable
private fun FilterGlyph(modifier: Modifier, selected: Boolean) {
    Canvas(modifier.padding(Dimensions.dp4)) {
        val color = if (selected) DeepPinkDark else InkSoft
        drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height * .2f), androidx.compose.ui.geometry.Offset(size.width, size.height * .2f), Dimensions.dp2.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .2f, size.height * .5f), androidx.compose.ui.geometry.Offset(size.width * .8f, size.height * .5f), Dimensions.dp2.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .4f, size.height * .8f), androidx.compose.ui.geometry.Offset(size.width * .6f, size.height * .8f), Dimensions.dp2.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryDayCard(
    date: LocalDate,
    transactions: List<Transaction>,
    categories: Map<Long, Category>,
    onEdit: (Long) -> Unit,
    onDeleteRequest: (Transaction, Category) -> Unit,
) {
    val today = LocalDate.now()
    val yesterday = today.minusDays(1)
    val dateTitle = when (date) {
        today -> "${stringResource(R.string.history_today)} · ${formatDayMonth(date)}"
        yesterday -> "${stringResource(R.string.history_yesterday)} · ${formatDayMonth(date)}"
        else -> "${date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("vi", "VN"))} · ${formatDayMonth(date)}"
    }
    val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.fold(0L) { sum, item -> Math.addExact(sum, item.amount) }
    SoftCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Dimensions.dp2), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(dateTitle, color = Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = Dimensions.sp14, fontWeight = FontWeight.Bold))
            Text(stringResource(R.string.day_expense_total, formatMoney(totalExpense)), color = ExpenseText, style = MaterialTheme.typography.titleMedium.copy(fontSize = Dimensions.sp13, fontWeight = FontWeight.Bold))
        }
        Spacer(Modifier.height(Dimensions.dp8))
        Column(verticalArrangement = Arrangement.spacedBy(Dimensions.dp8)) {
            transactions.forEach { transaction ->
                val category = categories[transaction.categoryId] ?: return@forEach
                val note = transaction.note?.takeIf(String::isNotBlank)
                val title = note ?: category.name
                val time = Instant.ofEpochMilli(transaction.occurredAt).atZone(ZoneId.systemDefault()).toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                val detail = note?.let { stringResource(R.string.transaction_detail_note, category.name, time) } ?: time
                val amount = stringResource(if (transaction.type == TransactionType.EXPENSE) R.string.transaction_expense_amount else R.string.transaction_income_amount, formatMoney(transaction.amount))
                val amountColor = if (transaction.type == TransactionType.EXPENSE) ExpenseText else IncomeText
                val dismissState = rememberSwipeToDismissBoxState(confirmValueChange = { value ->
                    if (value == SwipeToDismissBoxValue.EndToStart) {
                        onDeleteRequest(transaction, category)
                        false
                    } else false
                })
                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = { DismissBackground() },
                    enableDismissFromStartToEnd = false,
                    enableDismissFromEndToStart = true,
                ) {
                    Box(Modifier.clickable { onEdit(transaction.id) }) {
                        TransactionRow(categoryIconResource(category), categoryBackground(category.colorKey), title, detail, amount, amountColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun DismissBackground() {
    Row(Modifier.fillMaxSize().clip(RoundedCornerShape(Dimensions.dp17)).background(SoftPinkTint).padding(horizontal = Dimensions.dp14), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
        Text(stringResource(R.string.action_delete), color = DeepPinkDark, style = MaterialTheme.typography.labelLarge)
    }
}
