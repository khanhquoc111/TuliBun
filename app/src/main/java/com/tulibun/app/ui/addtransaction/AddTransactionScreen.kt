package com.tulibun.app.ui.addtransaction

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.domain.model.TransactionType
import com.tulibun.app.R
import com.tulibun.app.ui.components.categoryBackground
import com.tulibun.app.ui.components.categoryIconResource
import com.tulibun.app.ui.components.CategoryTile
import com.tulibun.app.ui.components.LoadError
import com.tulibun.app.ui.components.NumberPad
import com.tulibun.app.ui.theme.BalanceCardBorder
import com.tulibun.app.ui.theme.BalanceCardStart
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.Cream
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.MilkWhite
import com.tulibun.app.ui.theme.ScreenBottom
import com.tulibun.app.ui.theme.ScreenMiddle
import com.tulibun.app.ui.theme.ScreenTop
import com.tulibun.app.ui.theme.SoftPink
import com.tulibun.app.ui.theme.SoftPinkTint
import com.tulibun.app.util.formatDayMonth
import com.tulibun.app.util.formatMoney
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun AddTransactionScreen(
    factory: AddTransactionViewModelFactory,
    onBack: () -> Unit,
    onSaved: (Transaction, Transaction?) -> Unit,
    onDeleted: (Transaction) -> Unit,
    onError: (Int) -> Unit,
) {
    val viewModel: AddTransactionViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(onBack = onBack)
    if (state.loadError) {
        LoadError(viewModel::load)
        return
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteConfirmation by androidx.compose.runtime.remember { mutableStateOf(false) }
    val isExpense = state.type == TransactionType.EXPENSE
    val visibleCategories = state.categories.filter { it.type == state.type }
    val amount = state.amountDigits.toLongOrNull() ?: 0L
    val formattedAmount = if (amount == 0L) formatMoney(0) else formatMoney(amount)

    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(ScreenTop, ScreenMiddle, ScreenBottom)))
            .verticalScroll(rememberScrollState()).padding(horizontal = Dimensions.dp16, vertical = Dimensions.dp12),
        verticalArrangement = Arrangement.spacedBy(Dimensions.dp9),
    ) {
        AddHeader(state.editing != null)
        Row(Modifier.fillMaxWidth().clip(CircleShape).background(Cream).padding(Dimensions.dp4), horizontalArrangement = Arrangement.spacedBy(Dimensions.dp4)) {
            TypeOption(stringResource(R.string.type_expense), isExpense, Modifier.weight(1f)) { viewModel.setType(TransactionType.EXPENSE) }
            TypeOption(stringResource(R.string.type_income), !isExpense, Modifier.weight(1f)) { viewModel.setType(TransactionType.INCOME) }
        }
        AmountCard(formattedAmount)
        Text(stringResource(R.string.add_category), color = Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = Dimensions.sp14))
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth().heightIn(max = Dimensions.dp166),
            horizontalArrangement = Arrangement.spacedBy(Dimensions.dp8),
            verticalArrangement = Arrangement.spacedBy(Dimensions.dp7),
            userScrollEnabled = visibleCategories.size > 8,
        ) {
            items(visibleCategories.size) { index ->
                val category = visibleCategories[index]
                CategoryTile(
                    label = category.name,
                    iconRes = categoryIconResource(category),
                    backgroundColor = categoryBackground(category.colorKey),
                    selected = category.id == state.selectedCategoryId,
                    onClick = { viewModel.selectCategory(category.id) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Dimensions.dp8), verticalAlignment = Alignment.CenterVertically) {
            DateChip(state.date) {
                val today = LocalDate.now()
                DatePickerDialog(context, { _, year, month, day -> viewModel.setDate(LocalDate.of(year, month + 1, day)) }, state.date.year, state.date.monthValue - 1, state.date.dayOfMonth).apply {
                    datePicker.maxDate = System.currentTimeMillis()
                    show()
                }
            }
            NoteField(state.note, viewModel::setNote, Modifier.weight(1f))
        }
        NumberPad(
            onDigit = viewModel::enterDigits,
            onDelete = viewModel::deleteDigit,
            onClear = viewModel::clearAmount,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Dimensions.dp23)).background(SoftPinkTint).border(Dimensions.dp1, Border, RoundedCornerShape(Dimensions.dp23)).padding(Dimensions.dp8),
        )
        Button(
            onClick = {
                scope.launch {
                    when (val result = viewModel.save()) {
                        is SaveTransactionResult.Saved -> onSaved(result.current, result.previous)
                        SaveTransactionResult.MissingCategory -> onError(R.string.add_error_missing_category)
                        SaveTransactionResult.Failed -> onError(R.string.add_error_save)
                    }
                }
            },
            enabled = amount > 0L && state.selectedCategoryId != null && !state.loading,
            modifier = Modifier.fillMaxWidth().height(Dimensions.dp46).shadow(Dimensions.dp8, CircleShape, ambientColor = DeepPink.copy(alpha = .25f), spotColor = DeepPink.copy(alpha = .25f)),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = DeepPink, disabledContainerColor = SoftPink),
        ) {
            Text(stringResource(R.string.add_save_label), style = MaterialTheme.typography.labelLarge.copy(fontSize = Dimensions.sp17, fontWeight = FontWeight.ExtraBold))
        }
        if (state.editing != null) {
            OutlinedButton(onClick = { showDeleteConfirmation = true }, modifier = Modifier.fillMaxWidth(), shape = CircleShape) {
                Text(stringResource(R.string.add_delete), color = DeepPinkDark)
            }
        }
    }
    val editing = state.editing
    if (showDeleteConfirmation && editing != null) {
        val categoryName = state.categories.firstOrNull { it.id == editing.categoryId }?.name
            ?: stringResource(R.string.category_hidden_fallback)
        com.tulibun.app.ui.components.TulibunDialog(
            title = stringResource(R.string.transaction_delete_title),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onDismissRequest = { showDeleteConfirmation = false },
            onConfirm = {
                scope.launch {
                    viewModel.deleteEditing()?.let {
                        showDeleteConfirmation = false
                        onDeleted(it)
                    }
                }
            },
        ) {
            Text(stringResource(R.string.transaction_delete_details, categoryName, formatMoney(editing.amount)), color = Ink)
            editing.note?.takeIf(String::isNotBlank)?.let { Text(stringResource(R.string.transaction_delete_note, it), color = InkSoft) }
        }
    }
}

@Composable
private fun AddHeader(editing: Boolean) {
    Row(Modifier.fillMaxWidth().height(Dimensions.dp42), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimensions.dp10)) {
            Box(Modifier.size(Dimensions.dp40).background(SoftPinkTint, RoundedCornerShape(Dimensions.dp14)).border(Dimensions.dp1_5, SoftPink, RoundedCornerShape(Dimensions.dp14)), contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.bunny_happy), contentDescription = stringResource(R.string.bunny_content_description), modifier = Modifier.size(Dimensions.dp30))
            }
            Text(stringResource(if (editing) R.string.edit_title else R.string.add_title), color = Ink, style = MaterialTheme.typography.headlineSmall.copy(fontSize = Dimensions.sp20, fontWeight = FontWeight.Bold))
        }
        Image(painterResource(R.drawable.tulip_open), contentDescription = stringResource(R.string.add_tulip_description), modifier = Modifier.size(Dimensions.dp23))
    }
}

@Composable
private fun TypeOption(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.height(Dimensions.dp32).clip(CircleShape).background(if (selected) DeepPink else Cream).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, color = if (selected) MilkWhite else DeepPinkDark, style = MaterialTheme.typography.labelLarge.copy(fontSize = Dimensions.sp13, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun AmountCard(amount: String) {
    val cursorAlpha by rememberInfiniteTransition(label = "amount_cursor").animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(500), repeatMode = RepeatMode.Reverse),
        label = "amount_cursor_alpha",
    )
    Row(Modifier.fillMaxWidth().shadow(Dimensions.dp7, RoundedCornerShape(Dimensions.dp24)).clip(RoundedCornerShape(Dimensions.dp24))
        .background(Brush.linearGradient(listOf(BalanceCardStart, Cream))).border(Dimensions.dp1_5, BalanceCardBorder, RoundedCornerShape(Dimensions.dp24)).padding(horizontal = Dimensions.dp16, vertical = Dimensions.dp10),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(stringResource(R.string.add_amount), color = InkSoft, style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(amount, color = Ink, style = MaterialTheme.typography.headlineSmall.copy(fontSize = Dimensions.sp32, fontWeight = FontWeight.Bold, lineHeight = Dimensions.sp38), maxLines = 1)
                Box(Modifier.padding(start = Dimensions.dp2).width(Dimensions.dp2).height(Dimensions.dp27).graphicsLayer { alpha = cursorAlpha }.background(DeepPink))
            }
        }
        Image(painterResource(R.drawable.tulip_bud), contentDescription = stringResource(R.string.add_tulip_description), modifier = Modifier.size(Dimensions.dp38).background(MilkWhite.copy(alpha = .85f), CircleShape).padding(Dimensions.dp9))
    }
}

@Composable
private fun DateChip(date: LocalDate, onClick: () -> Unit) {
    val today = LocalDate.now()
    Row(Modifier.height(Dimensions.dp38).clip(CircleShape).background(Cream).border(Dimensions.dp1, Border, CircleShape).clickable(onClick = onClick).padding(horizontal = Dimensions.dp11), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimensions.dp6)) {
        Text(stringResource(R.string.add_date_glyph), color = DeepPinkDark, style = MaterialTheme.typography.bodySmall)
        val dateText = if (date == today) {
            stringResource(R.string.add_today, formatDayMonth(date))
        } else {
            stringResource(R.string.add_date, date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale("vi", "VN")), formatDayMonth(date))
        }
        Text(dateText, color = Ink, style = MaterialTheme.typography.labelLarge.copy(fontSize = Dimensions.sp11), maxLines = 1)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteField(note: String, onChange: (String) -> Unit, modifier: Modifier) {
    val requester = androidx.compose.runtime.remember { BringIntoViewRequester() }
    var focused by androidx.compose.runtime.remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(focused) {
        if (focused) {
            kotlinx.coroutines.delay(150)
            requester.bringIntoView()
        }
    }
    Row(modifier.height(Dimensions.dp38).clip(CircleShape).background(MilkWhite).border(Dimensions.dp1, Border, CircleShape).padding(horizontal = Dimensions.dp10), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimensions.dp7)) {
        Text(stringResource(R.string.add_note_glyph), color = InkSoft, style = MaterialTheme.typography.bodySmall)
        androidx.compose.foundation.text.BasicTextField(
            value = note,
            onValueChange = onChange,
            modifier = Modifier.weight(1f).bringIntoViewRequester(requester).onFocusChanged { focused = it.isFocused },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(color = Ink, fontSize = Dimensions.sp12),
            decorationBox = { inner ->
                Box {
                    if (note.isEmpty()) Text(stringResource(R.string.add_note_hint), color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = Dimensions.sp12))
                    inner()
                }
            },
        )
    }
}
