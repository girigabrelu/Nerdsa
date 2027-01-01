package com.nerpy.dsa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Soft, calm, premium light palette
val NerpyBg = Color(0xFFF8F9FB)          // Warm off-white canvas
val NerpySurface = Color(0xFFFFFFFF)     // Clean white cards
val NerpySurfaceAlt = Color(0xFFF1F4F8)  // Soft neutral tint
val NerpyCodeBg = Color(0xFFF4F6FA)      // Comfortable light editor surface
val NerpyCodeGutter = Color(0xFFEBEEF4)  // Subtle line-number gutter
val NerpyCodeActiveLine = Color(0xFFE7EEF7)
val NerpyBorder = Color(0xFFE4E9F0)      // Hairline divider

val NerpyPrimary = Color(0xFF4F7CAC)     // Soft slate blue
val NerpyPrimarySoft = Color(0xFFEAF1F8) // Soft blue wash
val NerpyLavender = Color(0xFF8B7EC8)    // Muted lavender
val NerpyLavenderSoft = Color(0xFFF2EFFA)
val NerpyMint = Color(0xFF3E9C7B)        // Mint green
val NerpyMintSoft = Color(0xFFEBF6F1)
val NerpyAmber = Color(0xFFC88A3B)       // Warm muted amber
val NerpyAmberSoft = Color(0xFFFDF5E8)
val NerpyCoral = Color(0xFFC75C5C)       // Muted coral red
val NerpyCoralSoft = Color(0xFFFBEFEF)

val NerpyTextPrimary = Color(0xFF1F2937)   // Deep charcoal ink
val NerpyTextSecondary = Color(0xFF64748B) // Muted slate

private val NerpyLightColors = lightColorScheme(
    primary = NerpyPrimary,
    onPrimary = Color.White,
    primaryContainer = NerpyPrimarySoft,
    onPrimaryContainer = Color(0xFF284766),
    secondary = NerpyMint,
    onSecondary = Color.White,
    secondaryContainer = NerpyMintSoft,
    onSecondaryContainer = Color(0xFF215A46),
    tertiary = NerpyLavender,
    onTertiary = Color.White,
    tertiaryContainer = NerpyLavenderSoft,
    onTertiaryContainer = Color(0xFF473E76),
    background = NerpyBg,
    onBackground = NerpyTextPrimary,
    surface = NerpySurface,
    onSurface = NerpyTextPrimary,
    surfaceVariant = NerpySurfaceAlt,
    onSurfaceVariant = NerpyTextSecondary,
    outline = NerpyBorder,
    outlineVariant = Color(0xFFEDF1F5),
    error = NerpyCoral,
    onError = Color.White,
    errorContainer = NerpyCoralSoft,
    onErrorContainer = Color(0xFF6F2C2C)
)

@Composable
fun NerpyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NerpyLightColors,
        typography = NerpyTypography,
        content = content
    )
}

fun categoryColor(category: String): Color = when {
    category.contains("ARRAY", ignoreCase = true) -> NerpyPrimary
    category.contains("POINTER", ignoreCase = true) -> NerpyLavender
    category.contains("TREE", ignoreCase = true) || category.contains("GRAPH", ignoreCase = true) -> NerpyMint
    else -> NerpyAmber
}

fun categorySoftColor(category: String): Color = when {
    category.contains("ARRAY", ignoreCase = true) -> NerpyPrimarySoft
    category.contains("POINTER", ignoreCase = true) -> NerpyLavenderSoft
    category.contains("TREE", ignoreCase = true) || category.contains("GRAPH", ignoreCase = true) -> NerpyMintSoft
    else -> NerpyAmberSoft
}

fun difficultyColor(difficulty: String): Color = when (difficulty.lowercase()) {
    "easy" -> NerpyMint
    "medium" -> NerpyAmber
    "hard" -> NerpyCoral
    else -> NerpyTextSecondary
}

fun difficultySoftColor(difficulty: String): Color = when (difficulty.lowercase()) {
    "easy" -> NerpyMintSoft
    "medium" -> NerpyAmberSoft
    "hard" -> NerpyCoralSoft
    else -> NerpySurfaceAlt
}
