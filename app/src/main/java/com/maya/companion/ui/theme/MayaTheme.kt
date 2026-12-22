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
    val Background = Color(0xFF070A14)
    val BackgroundBottom = Color(0xFF0D1326)
    val GlassSurface = Color(0x26FFFFFF)
    val GlassSurfaceStrong = Color(0x38FFFFFF)
    val GlassBorder = Color(0x3DFFFFFF)
    val GlassCard = Color(0xFF12182D)
    val PrimaryCyan = Color(0xFF5CE1E6)
    val PrimaryViolet = Color(0xFF8B7CFF)
    val BlushPink = Color(0xFFFF8FAB)
    val WarmGold = Color(0xFFFFD166)
    val MintGreen = Color(0xFF4ADE80)
    val AlertCoral = Color(0xFFFF6B6B)
    val TextPrimary = Color(0xFFF4F7FF)
    val TextSecondary = Color(0xFFB3BED8)
    val TextMuted = Color(0xFF7B87A6)
}

private val MayaColorScheme = darkColorScheme(
    primary = MayaColors.PrimaryCyan,
    secondary = MayaColors.PrimaryViolet,
    tertiary = MayaColors.BlushPink,
    background = MayaColors.Background,
    surface = MayaColors.GlassCard,
    onPrimary = Color(0xFF050811),
    onSecondary = Color.White,
    onBackground = MayaColors.TextPrimary,
    onSurface = MayaColors.TextPrimary,
    onSurfaceVariant = MayaColors.TextSecondary,
    error = MayaColors.AlertCoral
)

private val MayaTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = MayaColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
        color = MayaColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = MayaColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = MayaColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        color = MayaColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
        color = MayaColors.TextSecondary
    )
)

@Composable
fun MayaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MayaColorScheme,
        typography = MayaTypography,
        content = content
    )
}
