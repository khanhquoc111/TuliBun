package com.tulibun.app.ui.budget

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tulibun.app.R
import com.tulibun.app.domain.BudgetStatus
import com.tulibun.app.domain.BudgetUsage
import com.tulibun.app.domain.TulipStage
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.tulipStage
import com.tulibun.app.ui.components.AnalysisCard
import com.tulibun.app.ui.components.LoadError
import com.tulibun.app.ui.components.AnalysisCategoryIcon
import com.tulibun.app.ui.components.AnalysisScreen
import com.tulibun.app.ui.components.AnalysisTrackBar
import com.tulibun.app.ui.components.BunnyExpression
import com.tulibun.app.ui.components.BunnyImage
import com.tulibun.app.ui.components.categoryChartColor
import com.tulibun.app.ui.theme.AnalysisSize
import com.tulibun.app.ui.theme.AnalysisText
import com.tulibun.app.ui.theme.BalanceCardBorder
import com.tulibun.app.ui.theme.ControlShape
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.MilkWhite
import com.tulibun.app.util.formatMoney

private data class BudgetEditor(val category: Category? = null, val limit: Long? = null, val adding: Boolean = false)

@Composable
fun BudgetScreen(factory: BudgetViewModelFactory) {
    val model: BudgetViewModel = viewModel(factory = factory)
    val month by model.month.collectAsStateWithLifecycle()
    val state by model.uiState.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val busy by model.busy.collectAsStateWithLifecycle()
    var editor by remember(month) { mutableStateOf<BudgetEditor?>(null) }
    LaunchedEffect(month) { model.openMonth(month) }
    if (state.loadError) {
        LoadError(model::retryLoad)
        return
    }
    AnalysisScreen(stringResource(R.string.tab_budget), month, model::selectMonth) {
        if (!state.loading && state.month == month) {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AnalysisSize.sectionGap),
            ) {
                BudgetSummary(state, onEdit = {
                    model.clearError()
                    editor = BudgetEditor(limit = state.totalLimit)
                })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.budget_categories), color = Ink, style = AnalysisText.heading)
                    Text(stringResource(R.string.category_count, state.categoryBudgets.size), color = DeepPinkDark, style = AnalysisText.meta)
                }
                state.categoryBudgets.forEach { item ->
                    AnalysisCard(
                        modifier = Modifier.clickable {
                            model.clearError()
                            editor = BudgetEditor(item.category, item.usage.limit)
                        },
                        warning = item.usage.status == BudgetStatus.NEAR_LIMIT || item.usage.status == BudgetStatus.EXCEEDED,
                    ) {
                        CategoryBudgetContent(item)
                    }
                }
                TextButton(
                    onClick = { model.clearError(); editor = BudgetEditor(adding = true) },
                    enabled = state.availableCategories.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.budget_add_category), style = AnalysisText.heading) }
                if (error != null && editor == null) {
                    Text(stringResource(error!!), color = DeepPinkDark, style = AnalysisText.meta)
                }
            }
        }
    }
    editor?.let { current ->
        BudgetEditorDialog(
            editor = current,
            available = state.availableCategories,
            busy = busy,
            error = error,
            onDismiss = { if (!busy) { editor = null; model.clearError() } },
            onSave = { categoryId, amount -> model.save(month, categoryId, amount) { editor = null } },
            onDelete = { categoryId -> model.delete(month, categoryId) { editor = null } },
        )
    }
}

@Composable
private fun BudgetSummary(state: BudgetUiState, onEdit: () -> Unit) {
    val usage = state.totalLimit?.let { BudgetUsage(state.spent, it) }
    val flower = when (tulipStage(state.spent, state.totalLimit)) {
        TulipStage.OPEN -> R.drawable.tulip_open
        TulipStage.HALF -> R.drawable.tulip_half
        TulipStage.BUD, TulipStage.NO_BUDGET -> R.drawable.tulip_bud
        TulipStage.WILTED -> R.drawable.tulip_wilted
    }
    AnalysisCard(Modifier.clickable(onClick = onEdit), highlighted = true) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(AnalysisSize.smallGap)) {
                Text(stringResource(R.string.budget_total, state.month.monthValue), color = InkSoft, style = AnalysisText.meta)
                if (usage == null) {
                    Text(stringResource(R.string.budget_set_total), color = DeepPinkDark, style = AnalysisText.heading)
                } else {
                    Text(formatMoney(state.spent), color = Ink, style = AnalysisText.budgetAmount)
                    Text(stringResource(R.string.budget_limit, formatMoney(usage.limit)), color = InkSoft, style = AnalysisText.meta)
                }
            }
            Box(
                Modifier.size(AnalysisSize.flowerWidth, AnalysisSize.flowerHeight).clip(AnalysisSize.flowerShape)
                    .background(MilkWhite).border(AnalysisSize.border, BalanceCardBorder, AnalysisSize.flowerShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(flower), stringResource(R.string.add_tulip_description),
                    Modifier.size(AnalysisSize.iconMedium).alpha(if (usage == null) 0.45f else 1f),
                )
            }
        }
        if (usage != null) {
            AnalysisTrackBar(usage.percent.min(java.math.BigInteger.valueOf(100)).toFloat() / 100f, DeepPink, budget = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val remaining = usage.remaining
                Text(
                    stringResource(if (remaining < 0) R.string.budget_over else R.string.budget_remaining, formatMoney(if (remaining < 0) -remaining else remaining)),
                    color = Ink, style = AnalysisText.meta,
                )
                Text(stringResource(R.string.budget_percent, usage.percent.toString()), color = DeepPinkDark, style = AnalysisText.chartLabel)
            }
        }
    }
}

@Composable
private fun CategoryBudgetContent(item: CategoryBudgetUi) {
    val usage = item.usage
    val warning = when (usage.status) {
        BudgetStatus.NEAR_LIMIT -> R.string.budget_near
        BudgetStatus.EXCEEDED -> R.string.budget_exceeded
        else -> null
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(AnalysisSize.rowGap), verticalAlignment = Alignment.CenterVertically) {
            AnalysisCategoryIcon(item.category, large = true)
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(AnalysisSize.smallGap), verticalAlignment = Alignment.CenterVertically) {
                    Text(item.category.name, color = Ink, style = AnalysisText.heading, modifier = Modifier.weight(1f, fill = false))
                    if (warning != null) {
                        Text(
                            stringResource(warning), color = MilkWhite, style = AnalysisText.meta,
                            modifier = Modifier.clip(ControlShape).background(DeepPink)
                                .padding(horizontal = AnalysisSize.rowGap),
                        )
                    }
                }
                Text(stringResource(R.string.budget_amounts, formatMoney(usage.spent), formatMoney(usage.limit)), color = InkSoft, style = AnalysisText.meta)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AnalysisSize.rowGap), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.budget_percent, usage.percent.toString()), color = Ink, style = AnalysisText.chartLabel)
            if (warning != null) {
                BunnyImage(if (usage.status == BudgetStatus.EXCEEDED) BunnyExpression.SAD else BunnyExpression.WORRIED, Modifier.size(AnalysisSize.iconMedium))
            }
        }
    }
    AnalysisTrackBar(usage.percent.min(java.math.BigInteger.valueOf(100)).toFloat() / 100f, categoryChartColor(item.category.colorKey))
}

@Composable
private fun BudgetEditorDialog(
    editor: BudgetEditor,
    available: List<Category>,
    busy: Boolean,
    error: Int?,
    onDismiss: () -> Unit,
    onSave: (Long?, Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    var selected by remember(editor) { mutableStateOf(editor.category?.id) }
    var amount by remember(editor) { mutableStateOf(editor.limit?.toString().orEmpty()) }
    var confirmDelete by remember(editor) { mutableStateOf(false) }
    val parsed = amount.toLongOrNull()?.takeIf { it > 0 }
    if (confirmDelete && editor.category != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) confirmDelete = false },
            title = { Text(stringResource(R.string.budget_delete_title)) },
            text = { Column { Text(stringResource(R.string.budget_delete_body, editor.category.name)); if (error != null) Text(stringResource(error), color = DeepPinkDark) } },
            confirmButton = { TextButton(onClick = { onDelete(editor.category.id) }, enabled = !busy) { Text(stringResource(R.string.action_delete)) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }, enabled = !busy) { Text(stringResource(R.string.action_cancel)) } },
        )
        return
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(when {
                editor.adding -> R.string.budget_add_category
                editor.category != null -> R.string.budget_edit_category
                else -> R.string.budget_edit_total
            }))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AnalysisSize.rowGap)) {
                if (editor.adding) {
                    Column(Modifier.heightIn(max = AnalysisSize.chartHeight).verticalScroll(rememberScrollState())) {
                        available.forEach { category ->
                            Row(
                                Modifier.fillMaxWidth().clickable { selected = category.id },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = selected == category.id, onClick = { selected = category.id })
                                Text(category.name, color = Ink, style = AnalysisText.label)
                            }
                        }
                    }
                } else if (editor.category != null) {
                    Text(editor.category.name, color = Ink, style = AnalysisText.label)
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { value -> if (value.all { it in '0'..'9' } && (value.isEmpty() || value.toLongOrNull() != null)) amount = value },
                    label = { Text(stringResource(R.string.budget_limit_input)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) Text(stringResource(error), color = DeepPinkDark, style = AnalysisText.meta)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (parsed != null) onSave(selected, parsed) },
                enabled = !busy && parsed != null && (!editor.adding || selected != null),
            ) { Text(stringResource(R.string.add_save)) }
        },
        dismissButton = {
            Row {
                if (editor.category != null) {
                    TextButton(onClick = { confirmDelete = true }, enabled = !busy) { Text(stringResource(R.string.action_delete)) }
                }
                TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
