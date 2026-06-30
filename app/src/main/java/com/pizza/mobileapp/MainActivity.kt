package com.pizza.mobileapp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation3.runtime.entryProvider
import com.pizza.mobileapp.screens.loading.ui.LoadingScreen
import com.pizza.mobileapp.screens.main.ui.MainScreen
import com.pizza.mobileapp.ui.navigation.NavRoute
import com.pizza.mobileapp.ui.navigation.Navigation
import com.pizza.mobileapp.ui.theme.Theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()
        hideSystemBars()
        setContent {
            Theme {
                Navigation(
                    entryProvider {
                        entry<NavRoute.LoadingScreen> {
                            LoadingScreen()
                        }
                        entry<NavRoute.MainScreen> {
                            MainScreen()
                        }
                    }
                )
            }
        }
    }

    private fun hideSystemBars() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
