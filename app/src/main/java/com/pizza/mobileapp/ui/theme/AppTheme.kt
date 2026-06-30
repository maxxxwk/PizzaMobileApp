package com.pizza.mobileapp.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

object AppTheme {
    val textStyles: AppTextStyles
        @Composable
        @ReadOnlyComposable
        get() = LocalTextStyles.current
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalColors.current
}

@Composable
fun Theme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalTextStyles provides AppTextStyles(),
        LocalColors provides AppColors(),
        content = content
    )
}
