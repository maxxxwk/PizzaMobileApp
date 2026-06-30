package com.pizza.mobileapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack

class Navigator(private val rootStack: NavBackStack<NavRoute>) {
    fun toMainScreen() {
        rootStack.clear()
        rootStack.add(NavRoute.MainScreen)
    }
}

@Composable
fun rememberNavigator(
    rootStack: NavBackStack<NavRoute>
): Navigator = remember(rootStack) { Navigator(rootStack) }

val LocalNavigator = staticCompositionLocalOf<Navigator> {
    error("RootNavigator not provided!")
}
