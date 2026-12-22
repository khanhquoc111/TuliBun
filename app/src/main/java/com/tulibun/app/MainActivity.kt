package com.tulibun.app

import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.tulibun.app.ui.components.LoadError
import kotlinx.coroutines.CancellationException
import com.tulibun.app.ui.navigation.AppNavHost
import com.tulibun.app.reminder.ReminderScheduler
import com.tulibun.app.ui.theme.TulibunTheme

class MainActivity : ComponentActivity() {
    private var openAddRequest by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null && intent?.action == ReminderScheduler.OPEN_ADD) openAddRequest++
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            TulibunTheme {
                var attempt by remember { mutableIntStateOf(0) }
                var ready by remember { mutableStateOf(false) }
                var failed by remember { mutableStateOf(false) }
                LaunchedEffect(attempt) {
                    failed = false
                    try {
                        (application as TulibunApp).initialize()
                        ready = true
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        failed = true
                    }
                }
                when {
                    ready -> AppNavHost(openAddRequest)
                    failed -> LoadError { attempt++ }
                    else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == ReminderScheduler.OPEN_ADD) openAddRequest++
    }
}
