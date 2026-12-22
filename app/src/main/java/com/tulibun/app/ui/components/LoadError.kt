package com.tulibun.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tulibun.app.R
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.ScreenMiddle
import com.tulibun.app.ui.theme.SettingsSize

@Composable
fun LoadError(onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().background(ScreenMiddle), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SettingsSize.sectionGap),
        ) {
            Text(stringResource(R.string.load_error), color = Ink)
            Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
        }
    }
}
