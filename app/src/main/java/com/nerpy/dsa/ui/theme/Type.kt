package com.nerpy.dsa.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nerpy.dsa.R

/**
 * Bundled offline Inter font family (Regular 400, Medium 500, SemiBold 600, Bold 700).
 * Used across all UI headings, body text, buttons, labels, navigation, and settings.
 */
val NerpyUiFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.inter_regular, weight = FontWeight.Normal),
    Font(resId = R.font.inter_medium, weight = FontWeight.Medium),
    Font(resId = R.font.inter_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.inter_bold, weight = FontWeight.Bold)
)

/**
 * Bundled offline JetBrains Mono font family.
 * Used exclusively for Python code editors, code blocks, test-case I/O, and console output.
 */
val JetBrainsMonoFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.jetbrains_mono_regular, weight = FontWeight.Normal),
    Font(resId = R.font.jetbrains_mono_medium, weight = FontWeight.Medium),
    Font(resId = R.font.jetbrains_mono_bold, weight = FontWeight.Bold)
)

/**
 * Clean, compact Material 3 typography inspired by LeetCode's reading hierarchy.
 */
val NerpyTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp
    ),
    displaySmall = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
        color = NerpyTextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
        color = NerpyTextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
        color = NerpyTextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.15).sp,
        color = NerpyTextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        color = NerpyTextPrimary
    ),
    titleSmall = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        color = NerpyTextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
        color = NerpyTextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp,
        color = NerpyTextPrimary
    ),
    bodySmall = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        color = NerpyTextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        color = NerpyTextPrimary
    ),
    labelMedium = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp,
        color = NerpyTextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = NerpyUiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
        color = NerpyTextSecondary
    )
)
