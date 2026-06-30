package com.pizza.mobileapp.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface NavRoute : NavKey {
    @Serializable
    data object LoadingScreen : NavRoute

    @Serializable
    data object MainScreen : NavRoute
}
