package com.tulibun.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.graphics.toArgb
import com.tulibun.app.ui.navigation.AppNavHost
import com.tulibun.app.ui.theme.TulibunTheme
import com.tulibun.app.ui.theme.ScreenBottom
import com.tulibun.app.ui.theme.ScreenTop

class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ScreenTop.toArgb()
        window.navigationBarColor = ScreenBottom.toArgb()
        setContent {
            TulibunTheme {
                AppNavHost()
            }
        }
    }
}
