package com.pizza.mobileapp.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Suppress("MagicNumber")
data class AppColors(
    val accent: Color = Color(0xFF19C4EA),
    val darkBackground: Color = Color(0xFF13151E),
    val background: Color = Color(0xFFFFFFFF),
    val active: Color = Color(0xFF000000),
    val text: Color = Color(0xFF8D8E99),
    val highlight: Color = Color(0xFFF3E3DA)
)

val LocalColors = staticCompositionLocalOf<AppColors> {
    error("AppColors not provided!")
}
