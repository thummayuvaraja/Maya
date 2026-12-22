package com.maya.companion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object MayaColors {
    val Void = Color(0xFF03050C)
    val DeepNavy = Color(0xFF080D1D)
    val Surface = Color(0xFF0E1428)
    val SurfaceElevated = Color(0xFF151D38)
    val Glass = Color(0x1FFFFFFF)
    val GlassBorder = Color(0x2BFFFFFF)
    val Cyan = Color(0xFF5CE1E6)
    val Violet = Color(0xFF8B7CFF)
    val Rose = Color(0xFFFF8FAB)
    val Gold = Color(0xFFFFD166)
    val Mint = Color(0xFF4ADE80)
    val Coral = Color(0xFFFF6B6B)
    val TextPrimary = Color(0xFFF6F8FF)
    val TextSecondary = Color(0xFF9BA8C7)
    val TextMuted = Color(0xFF637091)
}

private val MayaScheme = darkColorScheme(
    primary = MayaColors.Cyan,
    secondary = MayaColors.Violet,
    tertiary = MayaColors.Rose,
    background = MayaColors.Void,
    surface = MayaColors.Surface,
    onPrimary = MayaColors.Void,
    onSecondary = Color.White,
    onBackground = MayaColors.TextPrimary,
    onSurface = MayaColors.TextPrimary,
    onSurfaceVariant = MayaColors.TextSecondary,
    error = MayaColors.Coral
)

private val MayaType = Typography(
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = MayaColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = MayaColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = MayaColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = MayaColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Medium,
        color = MayaColors.TextSecondary
    )
)

@Composable
fun MayaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MayaScheme,
        typography = MayaType,
        content = content
    )
}
