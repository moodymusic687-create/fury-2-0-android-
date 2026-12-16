package com.fury.assistant.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object FuryColors {
    val MidnightBlack = Color(0xFF05070D)
    val DeepNavy = Color(0xFF0B1020)
    val GlassSurface = Color(0xAA101729)
    val GlassBorder = Color(0x33C4B5FD)
    val Lavender = Color(0xFFC4B5FD)
    val SoftViolet = Color(0xFF8B5CF6)
    val ElectricBlue = Color(0xFF38BDF8)
    val TextPrimary = Color(0xFFF3F4F6)
    val TextSecondary = Color(0xFF9CA3AF)
    val SuccessMint = Color(0xFF34D399)
    val ErrorCoral = Color(0xFFF87171)
    val WarningAmber = Color(0xFFFBBF24)
}

object FuryGlass {
    val Shape = RoundedCornerShape(20.dp)
    val PillShape = RoundedCornerShape(50)
    val Border = BorderStroke(1.dp, FuryColors.GlassBorder)
}

private val FuryDarkColorScheme = darkColorScheme(
    primary = FuryColors.Lavender,
    secondary = FuryColors.ElectricBlue,
    tertiary = FuryColors.SoftViolet,
    background = FuryColors.MidnightBlack,
    surface = FuryColors.DeepNavy,
    onPrimary = FuryColors.MidnightBlack,
    onSecondary = FuryColors.MidnightBlack,
    onBackground = FuryColors.TextPrimary,
    onSurface = FuryColors.TextPrimary,
    error = FuryColors.ErrorCoral
)

private val FuryTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        letterSpacing = 0.5.sp,
        color = FuryColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        letterSpacing = 0.3.sp,
        color = FuryColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = FuryColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.8.sp,
        color = FuryColors.TextSecondary
    )
)

@Composable
fun FuryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FuryDarkColorScheme,
        typography = FuryTypography,
        content = content
    )
}
