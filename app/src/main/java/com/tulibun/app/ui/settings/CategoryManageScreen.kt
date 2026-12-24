package com.tulibun.app.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tulibun.app.R
import com.tulibun.app.ui.components.LoadError
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.model.TransactionType
import com.tulibun.app.domain.CategoryColorAssignment
import com.tulibun.app.domain.FALLBACK_CATEGORY_COLOR_KEY
import com.tulibun.app.domain.canonicalCategoryColorKey
import com.tulibun.app.domain.categoryUsingColor
import com.tulibun.app.domain.firstAvailableCategoryColor
import com.tulibun.app.ui.components.AnalysisCategoryIcon
import com.tulibun.app.ui.components.SoftCard
import com.tulibun.app.ui.components.TulibunDialog
import com.tulibun.app.ui.components.TulibunTextField
import com.tulibun.app.ui.components.TulibunFilterChip
import com.tulibun.app.ui.components.TulibunHeader
import com.tulibun.app.ui.components.categoryBackground
import com.tulibun.app.ui.components.categoryIconResource
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.ControlShape
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.CategoryPalette
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.NavigationGlyphSize
import com.tulibun.app.ui.theme.NavigationTouchSize
import com.tulibun.app.ui.theme.ScreenBottom
import com.tulibun.app.ui.theme.ScreenMiddle
import com.tulibun.app.ui.theme.ScreenTop
import com.tulibun.app.ui.theme.SettingsSize
import com.tulibun.app.ui.theme.SettingsText
import com.tulibun.app.ui.theme.SoftPink
import com.tulibun.app.ui.theme.SoftPinkTint

private val iconOptions = listOf(
    "food" to R.string.category_icon_food, "coffee" to R.string.category_icon_coffee,
    "transport" to R.string.category_icon_transport, "shopping" to R.string.category_icon_shopping,
    "bills" to R.string.category_icon_bills, "health" to R.string.category_icon_health,
    "entertainment" to R.string.category_icon_entertainment, "education" to R.string.category_icon_education,
    "gift" to R.string.category_icon_gift, "home" to R.string.category_icon_home,
    "salary" to R.string.category_icon_salary, "savings" to R.string.category_icon_savings,
)
@Composable
fun CategoryManageScreen(factory: SettingsViewModelFactory, onBack: () -> Unit) {
    val model: SettingsViewModel = viewModel(factory = factory)
    val state by model.uiState.collectAsStateWithLifecycle()
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var editing by remember { mutableStateOf<Category?>(null) }
    var adding by remember { mutableStateOf(false) }
    val colorAssignments = remember(state.categories) {
        state.categories.map { CategoryColorAssignment(it.id, it.name, it.colorKey, it.isArchived) }
    }
    val firstFreeColor = remember(colorAssignments) { firstAvailableCategoryColor(colorAssignments) }
    val backLabel = stringResource(R.string.navigate_back)
    BackHandler(onBack = onBack)
    if (state.loadError) {
        LoadError(model::retryLoad)
        return
    }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(ScreenTop, ScreenMiddle, ScreenBottom)))) {
        Column(Modifier.fillMaxSize().padding(SettingsSize.screenPadding), verticalArrangement = Arrangement.spacedBy(SettingsSize.sectionGap)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SettingsSize.smallGap)) {
                Box(
                    Modifier.size(NavigationTouchSize).clip(CircleShape).background(SoftPinkTint).border(SettingsSize.rowHorizontal / 3, SoftPink, CircleShape)
                        .clickable(onClick = onBack).semantics { contentDescription = backLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(stringResource(R.string.settings_back_arrow), color = DeepPink)
                }
                TulibunHeader(stringResource(R.string.settings_categories))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(SettingsSize.smallGap)) {
                TulibunFilterChip(stringResource(R.string.type_expense), type == TransactionType.EXPENSE, { type = TransactionType.EXPENSE })
                TulibunFilterChip(stringResource(R.string.type_income), type == TransactionType.INCOME, { type = TransactionType.INCOME })
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(SettingsSize.smallGap)) {
                val categories = state.categories.filter { it.type == type }
                if (categories.isEmpty()) item { Text(stringResource(R.string.category_empty), color = Ink) }
                items(categories, key = { it.id }) { category ->
                    SoftCard {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SettingsSize.rowGap)) {
                            AnalysisCategoryIcon(category, large = true)
                            Text(category.name, Modifier.weight(1f), color = Ink, style = SettingsText.title)
                            TextButton(onClick = { model.clearNotice(state.actions.notice?.id ?: 0); editing = category }) { Text(stringResource(R.string.action_edit)) }
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(SettingsSize.smallGap)) {
                        Button(
                            onClick = {
                                if (firstFreeColor == null) model.notify(R.string.category_colors_exhausted)
                                else { model.clearNotice(state.actions.notice?.id ?: 0); adding = true }
                            },
                            enabled = firstFreeColor != null,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(stringResource(R.string.category_add)) }
                        if (firstFreeColor == null) Text(stringResource(R.string.category_colors_exhausted), color = DeepPink)
                    }
                }
            }
        }
        SettingsNoticeHost(model, if (adding || editing != null) null else state.actions.notice, Modifier.align(Alignment.BottomCenter))
    }
    if (adding || editing != null) {
        CategoryEditor(
            category = editing, type = type, busy = state.actions.busy, notice = state.actions.notice,
            assignments = colorAssignments,
            initialColor = canonicalCategoryColorKey(editing?.colorKey ?: firstFreeColor ?: FALLBACK_CATEGORY_COLOR_KEY),
            onDismiss = { state.actions.notice?.let { model.clearNotice(it.id) }; adding = false; editing = null },
            onSave = { category ->
                state.actions.notice?.let { model.clearNotice(it.id) }
                model.saveCategory(category) { adding = false; editing = null }
            },
            onArchive = { id ->
                state.actions.notice?.let { model.clearNotice(it.id) }
                model.archiveCategory(id) { adding = false; editing = null }
            },
            onColorConflict = { name -> model.notify(R.string.category_color_in_use, name) },
            onColorSelected = { state.actions.notice?.let { model.clearNotice(it.id) } },
        )
    }
}

@Composable
private fun CategoryEditor(
    category: Category?, type: TransactionType, busy: Boolean, notice: SettingsNotice?,
    assignments: List<CategoryColorAssignment>, initialColor: String, onDismiss: () -> Unit,
    onSave: (Category) -> Unit, onArchive: (Long) -> Unit,
    onColorConflict: (String) -> Unit,
    onColorSelected: () -> Unit,
) {
    var name by remember(category) { mutableStateOf(category?.name.orEmpty()) }
    var icon by remember(category) { mutableStateOf(category?.iconKey?.takeIf { key -> iconOptions.any { it.first == key } } ?: "food") }
    var color by remember(category) { mutableStateOf(initialColor) }
    var confirmArchive by remember(category) { mutableStateOf(false) }
    val error = notice?.text
    if (confirmArchive && category != null) {
        TulibunDialog(
            onDismissRequest = { confirmArchive = false },
            title = stringResource(R.string.category_archive),
            confirmText = stringResource(R.string.category_archive),
            confirmEnabled = !busy,
            dismissEnabled = !busy,
            destructive = true,
            onConfirm = { onArchive(category.id) },
        ) {
            Text(stringResource(R.string.category_archive_confirm, category.name))
            if (error == R.string.category_error) Text(stringResource(R.string.category_error), color = DeepPink)
        }
        return
    }
    fun draft() = Category(
        id = category?.id ?: 0, name = name.trim(), iconKey = icon, colorKey = color,
        type = category?.type ?: type, sortOrder = category?.sortOrder ?: 0,
    )
    TulibunDialog(
        onDismissRequest = onDismiss,
        title = stringResource(if (category == null) R.string.category_add else R.string.category_edit),
        confirmText = stringResource(R.string.add_save),
        confirmEnabled = name.isNotBlank() && !busy,
        dismissEnabled = !busy,
        onConfirm = { onSave(draft()) },
        leadingActions = {
            if (category != null) TextButton(onClick = { confirmArchive = true }, enabled = !busy) { Text(stringResource(R.string.category_archive)) }
        },
    ) {
            Column(verticalArrangement = Arrangement.spacedBy(SettingsSize.smallGap)) {
                TulibunTextField(value = name, onValueChange = { name = it }, label = stringResource(R.string.category_name))
                Text(stringResource(R.string.category_icon), style = SettingsText.title)
                iconOptions.chunked(4).forEach { options ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        options.forEach { (key, label) ->
                            val description = stringResource(label)
                            val preview = Category(name = description, iconKey = key, colorKey = color, type = type, sortOrder = 0)
                            Box(
                                Modifier.size(NavigationTouchSize).clip(ControlShape).background(categoryBackground(color))
                                    .border(SettingsSize.rowHorizontal / 2, if (icon == key) DeepPink else Border, ControlShape)
                                    .clickable { icon = key }.semantics { contentDescription = description },
                                contentAlignment = Alignment.Center,
                            ) { Image(painterResource(categoryIconResource(preview)), null, Modifier.size(NavigationGlyphSize)) }
                        }
                    }
                }
                Text(stringResource(R.string.category_color), style = SettingsText.title)
                CategoryPalette.chunked(5).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        row.forEach { option ->
                            val description = stringResource(option.label)
                            val usedBy = categoryUsingColor(assignments, option.key, category?.id)
                            val accessibleDescription = usedBy?.let { stringResource(R.string.category_color_in_use, it.name) } ?: description
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier.size(SettingsSize.colorSwatch).clip(CircleShape).background(option.background)
                                        .border(SettingsSize.swatchBorder, if (color == option.key) DeepPink else Border, CircleShape)
                                        .clickable {
                                            if (usedBy != null) onColorConflict(usedBy.name)
                                            else { color = option.key; onColorSelected() }
                                        }
                                        .semantics { contentDescription = accessibleDescription },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (usedBy != null) Text(stringResource(R.string.category_color_used), color = InkSoft, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                                    else if (color == option.key) Text(stringResource(R.string.category_color_selected), color = Ink, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                                }
                                Text(
                                    description,
                                    color = InkSoft,
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    maxLines = 2,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                    }
                }
                notice?.let { Text(stringResource(it.text, *it.args.toTypedArray()), color = DeepPink) }
            }
    }
}
