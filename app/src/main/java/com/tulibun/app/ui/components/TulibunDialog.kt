package com.tulibun.app.ui.components

import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.DialogProperties
import com.tulibun.app.R
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.DialogSize
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.MilkWhite

@Composable
fun TulibunDialog(
    title: String,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = stringResource(R.string.add_save),
    dismissText: String = stringResource(R.string.action_cancel),
    confirmEnabled: Boolean = true,
    dismissEnabled: Boolean = true,
    destructive: Boolean = false,
    leadingActions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            Modifier.fillMaxSize().padding(horizontal = DialogSize.screenPadding, vertical = DialogSize.screenPadding),
            contentAlignment = Alignment.Center,
        ) {
            val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
            SideEffect { dialogWindow?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE) }
            val maxDialogHeight = maxHeight * DialogSize.maxHeightFraction
            Column(
                modifier.widthIn(max = DialogSize.maxWidth).fillMaxWidth()
                    .heightIn(max = maxDialogHeight)
                    .clip(DialogSize.shape)
                    .background(MilkWhite)
                    .border(DialogSize.borderWidth, Border, DialogSize.shape)
                    .padding(horizontal = DialogSize.horizontalPadding, vertical = DialogSize.verticalPadding),
                verticalArrangement = Arrangement.spacedBy(DialogSize.contentGap),
            ) {
                Text(title, color = Ink, style = MaterialTheme.typography.headlineSmall)
                Column(
                    Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState()),
                    content = content,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    leadingActions()
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismissRequest, enabled = dismissEnabled) {
                        Text(dismissText, color = InkSoft)
                    }
                    Button(
                        onClick = onConfirm,
                        enabled = confirmEnabled,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (destructive) DeepPinkDark else DeepPink,
                        ),
                        shape = RoundedCornerShape(Dimensions.dp24),
                    ) {
                        Text(confirmText)
                    }
                }
            }
        }
    }
}
