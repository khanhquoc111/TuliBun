package com.tulibun.app

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import com.tulibun.app.ui.navigation.AppNavHost
import com.tulibun.app.reminder.ReminderScheduler
import com.tulibun.app.ui.theme.TulibunTheme
import com.tulibun.app.ui.theme.ScreenBottom
import com.tulibun.app.ui.theme.ScreenTop

class MainActivity : ComponentActivity() {
    private var openAddRequest by mutableIntStateOf(0)

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null && intent?.action == ReminderScheduler.OPEN_ADD) openAddRequest++
        window.statusBarColor = ScreenTop.toArgb()
        window.navigationBarColor = ScreenBottom.toArgb()
        setContent {
            TulibunTheme {
                AppNavHost(openAddRequest)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == ReminderScheduler.OPEN_ADD) openAddRequest++
    }
}
