package com.pizza.mobileapp.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.ui.NavDisplay
import com.pizza.mobileapp.ui.theme.AppTheme
import kotlinx.serialization.serializer

@Composable
fun Navigation(entryProvider: (NavRoute) -> NavEntry<NavRoute>) {
    val rootStack: NavBackStack<NavRoute> = rememberSerializable(
        serializer = NavBackStackSerializer(elementSerializer = serializer())
    ) { NavBackStack(NavRoute.LoadingScreen) }
    CompositionLocalProvider(
        LocalNavigator provides rememberNavigator(rootStack)
    ) {
        NavDisplay(
            modifier = Modifier.background(AppTheme.colors.background),
            backStack = rootStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider
        )
    }
}
