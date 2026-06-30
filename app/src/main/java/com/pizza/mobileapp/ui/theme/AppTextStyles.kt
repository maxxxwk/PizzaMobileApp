package com.pizza.mobileapp.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pizza.mobileapp.R

private val figtreeFontFamily = FontFamily(
    Font(
        resId = R.font.figtree_light,
        weight = FontWeight.Light
    ),
    Font(
        resId = R.font.figtree_regular,
        weight = FontWeight.Normal
    ),
    Font(
        resId = R.font.figtree_semibold,
        weight = FontWeight.SemiBold
    ),
    Font(
        resId = R.font.figtree_bold,
        weight = FontWeight.Bold
    ),
    Font(
        resId = R.font.figtree_extrabold,
        weight = FontWeight.ExtraBold
    )
)

data class AppTextStyles(
    val heading1: TextStyle = TextStyle(
        fontFamily = figtreeFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 32.sp
    ),
    val heading2: TextStyle = TextStyle(
        fontFamily = figtreeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp
    ),
    val heading3: TextStyle = TextStyle(
        fontFamily = figtreeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),
    val label: TextStyle = TextStyle(
        fontFamily = figtreeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp
    ),
    val body: TextStyle = TextStyle(
        fontFamily = figtreeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp
    ),
    val minCaption: TextStyle = TextStyle(
        fontFamily = figtreeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp
    )
)

val LocalTextStyles = staticCompositionLocalOf<AppTextStyles> {
    error("AppTextStyles not provided!")
}
