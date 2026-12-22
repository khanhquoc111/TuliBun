package com.tulibun.app.ui.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tulibun.app.BuildConfig
import com.tulibun.app.R
import com.tulibun.app.ui.components.LoadError
import com.tulibun.app.ui.components.BunnyExpression
import com.tulibun.app.ui.components.BunnyImage
import com.tulibun.app.ui.components.TulibunHeader
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.CardShadow
import com.tulibun.app.ui.theme.CardShape
import com.tulibun.app.ui.theme.ControlShape
import com.tulibun.app.ui.theme.Cream
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.LavenderTint
import com.tulibun.app.ui.theme.LeafGreenTint
import com.tulibun.app.ui.theme.MilkWhite
import com.tulibun.app.ui.theme.ScreenBottom
import com.tulibun.app.ui.theme.ScreenMiddle
import com.tulibun.app.ui.theme.ScreenTop
import com.tulibun.app.ui.theme.SettingsSize
import com.tulibun.app.ui.theme.SettingsText
import com.tulibun.app.ui.theme.SoftPinkTint
import java.time.LocalTime
import java.util.Locale

@Composable
fun SettingsScreen(factory: SettingsViewModelFactory, onCategories: () -> Unit) {
    val model: SettingsViewModel = viewModel(factory = factory)
    val state by model.uiState.collectAsStateWithLifecycle()
    if (state.loadError) {
        LoadError(model::retryLoad)
        return
    }
    val context = LocalContext.current
    fun allowed(): Boolean = context.getSystemService(android.app.NotificationManager::class.java).areNotificationsEnabled() &&
        (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    var permissionAllowed by remember { mutableStateOf(allowed()) }
    var showTime by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionAllowed = granted && allowed()
        model.setReminderEnabled(permissionAllowed)
        if (!permissionAllowed) model.notify(R.string.reminder_permission_denied, openSettings = true)
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) model.export(uri)
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.read(uri)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissionAllowed = allowed()
        if (permissionAllowed) model.refreshReminders()
    }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(ScreenTop, ScreenMiddle, ScreenBottom)))) {
        Column(Modifier.fillMaxSize().padding(SettingsSize.screenPadding), verticalArrangement = Arrangement.spacedBy(SettingsSize.sectionGap)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TulibunHeader(stringResource(R.string.tab_settings))
                Row(
                    Modifier.clip(ControlShape).background(SoftPinkTint).border(AnalysisBorder, DeepPink, ControlShape)
                        .padding(horizontal = SettingsSize.pillHorizontal, vertical = SettingsSize.pillVertical),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SettingsSize.smallGap),
                ) {
                    Image(painterResource(R.drawable.tulip_open), null, Modifier.size(SettingsSize.pillHorizontal))
                    Text(stringResource(R.string.app_name), color = DeepPink, style = SettingsText.subtitle)
                }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(SettingsSize.sectionGap)) {
                SettingsGroup(stringResource(R.string.settings_group_tools)) {
                    SettingsRow(
                        R.drawable.ic_settings_bell, SoftPinkTint, stringResource(R.string.settings_reminder),
                        stringResource(R.string.settings_reminder_time, state.settings.reminderTime),
                        onClick = { showTime = true },
                        trailing = {
                            Switch(
                                checked = state.settings.reminderEnabled && permissionAllowed,
                                onCheckedChange = { enabled ->
                                    if (!enabled) model.setReminderEnabled(false)
                                    else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                        permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else if (!allowed()) {
                                        model.setReminderEnabled(false)
                                        model.notify(R.string.reminder_permission_denied, openSettings = true)
                                    } else model.setReminderEnabled(true)
                                },
                                enabled = !state.actions.busy,
                                colors = SwitchDefaults.colors(checkedTrackColor = DeepPink),
                            )
                        },
                    )
                    SettingsDivider()
                    SettingsRow(R.drawable.ic_settings_currency, Cream, stringResource(R.string.settings_currency), stringResource(R.string.settings_currency_value),
                        onClick = { model.notify(R.string.settings_currency_notice) })
                    SettingsDivider()
                    SettingsRow(R.drawable.ic_settings_palette, LavenderTint, stringResource(R.string.settings_theme), stringResource(R.string.settings_theme_value))
                    SettingsDivider()
                    SettingsRow(R.drawable.ic_settings_categories, SoftPinkTint, stringResource(R.string.settings_categories), stringResource(R.string.settings_categories_sub), onClick = onCategories)
                }
                SettingsGroup(stringResource(R.string.settings_group_csv)) {
                    SettingsRow(R.drawable.ic_settings_download, LeafGreenTint, stringResource(R.string.settings_backup), stringResource(R.string.settings_backup_sub),
                        onClick = { if (!state.actions.busy) export.launch(backupFileName()) })
                    SettingsDivider()
                    SettingsRow(R.drawable.ic_settings_upload, SoftPinkTint, stringResource(R.string.settings_restore), stringResource(R.string.settings_restore_sub),
                        onClick = { if (!state.actions.busy) import.launch(arrayOf("text/csv", "text/comma-separated-values", "application/vnd.ms-excel")) })
                }
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                BunnyImage(BunnyExpression.HAPPY, Modifier.size(SettingsSize.footerBunny))
                Text(stringResource(R.string.settings_version, BuildConfig.VERSION_NAME), color = InkSoft, style = SettingsText.subtitle,
                    modifier = Modifier.clip(ControlShape).background(Cream).border(AnalysisBorder, Border, ControlShape)
                        .padding(horizontal = SettingsSize.pillHorizontal, vertical = SettingsSize.pillVertical))
            }
        }
        SettingsNoticeHost(model, state.actions.notice, Modifier.align(Alignment.BottomCenter))
    }
    if (showTime) {
        val time = LocalTime.parse(state.settings.reminderTime)
        LaunchedEffect(Unit) {
            TimePickerDialog(context, { _, hour, minute ->
                model.setReminderTime(String.format(Locale.ROOT, "%02d:%02d", hour, minute))
                showTime = false
            }, time.hour, time.minute, true).apply { setOnDismissListener { showTime = false }; show() }
        }
    }
    state.actions.pending?.let { pending ->
        AlertDialog(
            onDismissRequest = model::dismissImport,
            title = { Text(stringResource(R.string.csv_import_confirm, pending.transactions.size)) },
            text = { Text(stringResource(R.string.csv_import_explain)) },
            confirmButton = { TextButton(onClick = model::importPending) { Text(stringResource(R.string.action_import)) } },
            dismissButton = { TextButton(onClick = model::dismissImport) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

private val AnalysisBorder get() = com.tulibun.app.ui.theme.AnalysisSize.border
private fun backupFileName(): String = "tulibun_backup_" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + ".csv"

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(SettingsSize.smallGap)) {
        Text(title, color = InkSoft, style = SettingsText.group, modifier = Modifier.padding(start = SettingsSize.rowHorizontal))
        Column(
            Modifier.fillMaxWidth().shadow(SettingsSize.rowHorizontal, CardShape, ambientColor = CardShadow, spotColor = CardShadow)
                .clip(CardShape).background(MilkWhite).border(AnalysisBorder, Border, CardShape)
                .padding(horizontal = SettingsSize.cardHorizontal, vertical = SettingsSize.cardVertical),
            content = content,
        )
    }
}

@Composable
private fun SettingsDivider() = HorizontalDivider(color = Border)

@Composable
private fun SettingsRow(
    icon: Int, background: Color, title: String, subtitle: String,
    onClick: (() -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = SettingsSize.rowHorizontal, vertical = SettingsSize.rowVertical),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SettingsSize.rowGap),
    ) {
        Image(painterResource(icon), null, Modifier.size(SettingsSize.icon).background(background, com.tulibun.app.ui.theme.TransactionIconShape).padding(SettingsSize.iconPadding))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, style = SettingsText.title)
            Text(subtitle, color = InkSoft, style = SettingsText.subtitle)
        }
        if (trailing != null) trailing() else if (onClick != null || title == stringResource(R.string.settings_theme)) {
            Text(stringResource(R.string.settings_chevron), color = InkSoft, style = SettingsText.title)
        }
    }
}

@Composable
fun SettingsNoticeHost(model: SettingsViewModel, notice: SettingsNotice?, modifier: Modifier = Modifier) {
    val host = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(notice?.id) {
        if (notice != null) {
            val message = context.getString(notice.text, *notice.args.toTypedArray())
            val result = host.showSnackbar(message, actionLabel = if (notice.openSettings) context.getString(R.string.open_settings) else null)
            model.clearNotice(notice.id)
            if (result == SnackbarResult.ActionPerformed && notice.openSettings) {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                runCatching { context.startActivity(intent) }
            }
        }
    }
    SnackbarHost(host, modifier)
}
