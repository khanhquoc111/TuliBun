package com.tulibun.app.ui.addtransaction

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tulibun.app.R
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.domain.model.TransactionType
import com.tulibun.app.ui.components.CategoryTile
import com.tulibun.app.ui.components.NumberPad
import com.tulibun.app.ui.components.categoryBackground
import com.tulibun.app.ui.components.categoryIconResource
import com.tulibun.app.ui.theme.BalanceCardBorder
import com.tulibun.app.ui.theme.BalanceCardStart
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.Cream
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.DeepPinkDark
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isExpense = state.type == TransactionType.EXPENSE
    val visibleCategories = state.categories.filter { it.type == state.type }
    val amount = state.amountDigits.toLongOrNull() ?: 0L
    val formattedAmount = if (amount == 0L) formatMoney(0) else formatMoney(amount)
    BackHandler(onBack = onBack)

    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(ScreenTop, ScreenMiddle, ScreenBottom)))
            .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        AddHeader(state.editing != null)
        Row(Modifier.fillMaxWidth().clip(CircleShape).background(Cream).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TypeOption(stringResource(R.string.type_expense), isExpense, Modifier.weight(1f)) { viewModel.setType(TransactionType.EXPENSE) }
            TypeOption(stringResource(R.string.type_income), !isExpense, Modifier.weight(1f)) { viewModel.setType(TransactionType.INCOME) }
        }
        AmountCard(formattedAmount)
        Text(stringResource(R.string.add_category), color = Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth().heightIn(max = 166.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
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
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp)).background(SoftPinkTint).border(1.dp, Border, RoundedCornerShape(23.dp)).padding(8.dp),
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
            modifier = Modifier.fillMaxWidth().height(46.dp).shadow(8.dp, CircleShape, ambientColor = DeepPink.copy(alpha = .25f), spotColor = DeepPink.copy(alpha = .25f)),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = DeepPink, disabledContainerColor = SoftPink),
        ) {
            Text("✓  ${stringResource(R.string.add_save)}", style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold))
        }
        if (state.editing != null) {
            OutlinedButton(onClick = {
                scope.launch { viewModel.deleteEditing()?.let(onDeleted) }
            }, modifier = Modifier.fillMaxWidth(), shape = CircleShape) {
                Text(stringResource(R.string.add_delete), color = DeepPinkDark)
            }
        }
    }
}

@Composable
private fun AddHeader(editing: Boolean) {
    Row(Modifier.fillMaxWidth().height(42.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(40.dp).background(SoftPinkTint, RoundedCornerShape(14.dp)).border(1.5.dp, SoftPink, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.bunny_happy), contentDescription = stringResource(R.string.bunny_content_description), modifier = Modifier.size(30.dp))
            }
            Text(stringResource(if (editing) R.string.edit_title else R.string.add_title), color = Ink, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold))
        }
        Image(painterResource(R.drawable.tulip_open), contentDescription = stringResource(R.string.add_tulip_description), modifier = Modifier.size(23.dp))
    }
}

@Composable
private fun TypeOption(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.height(32.dp).clip(CircleShape).background(if (selected) DeepPink else Cream).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, color = if (selected) MilkWhite else DeepPinkDark, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold))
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
    Row(Modifier.fillMaxWidth().shadow(7.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
        .background(Brush.linearGradient(listOf(BalanceCardStart, Cream))).border(1.5.dp, BalanceCardBorder, RoundedCornerShape(24.dp)).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(stringResource(R.string.add_amount), color = InkSoft, style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(amount, color = Ink, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp), maxLines = 1)
                Box(Modifier.padding(start = 2.dp).width(2.dp).height(27.dp).graphicsLayer { alpha = cursorAlpha }.background(DeepPink))
            }
        }
        Image(painterResource(R.drawable.tulip_bud), contentDescription = stringResource(R.string.add_tulip_description), modifier = Modifier.size(38.dp).background(MilkWhite.copy(alpha = .85f), CircleShape).padding(9.dp))
    }
}

@Composable
private fun DateChip(date: LocalDate, onClick: () -> Unit) {
    val today = LocalDate.now()
    Row(Modifier.height(38.dp).clip(CircleShape).background(Cream).border(1.dp, Border, CircleShape).clickable(onClick = onClick).padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("▢", color = DeepPinkDark, style = MaterialTheme.typography.bodySmall)
        val dateText = if (date == today) {
            stringResource(R.string.add_today, formatDayMonth(date))
        } else {
            stringResource(R.string.add_date, date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale("vi", "VN")), formatDayMonth(date))
        }
        Text(dateText, color = Ink, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp), maxLines = 1)
    }
}

@Composable
private fun NoteField(note: String, onChange: (String) -> Unit, modifier: Modifier) {
    Row(modifier.height(38.dp).clip(CircleShape).background(MilkWhite).border(1.dp, Border, CircleShape).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Text("✎", color = InkSoft, style = MaterialTheme.typography.bodySmall)
        androidx.compose.foundation.text.BasicTextField(
            value = note,
            onValueChange = onChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(color = Ink, fontSize = 12.sp),
            decorationBox = { inner ->
                Box {
                    if (note.isEmpty()) Text(stringResource(R.string.add_note_hint), color = InkSoft, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp))
                    inner()
                }
            },
        )
    }
}
