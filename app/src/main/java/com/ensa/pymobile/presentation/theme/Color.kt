package com.ensa.pymobile.presentation.theme

import androidx.compose.ui.graphics.Color

// docs/design/tokens.json + design-system.md
val PythonBlue = Color(0xFF3776AB)
val PythonGold = Color(0xFFFFD43B)

object LightPalette {
    val primary = Color(0xFF2B6CB0)
    val onPrimary = Color(0xFFFFFFFF)
    val secondary = Color(0xFFD69E2E)
    val background = Color(0xFFF8FAFC)
    val surface = Color(0xFFFFFFFF)
    val surfaceVariant = Color(0xFFE2E8F0)
    val onSurface = Color(0xFF0F172A)
    val onSurfaceVariant = Color(0xFF475569)
    val success = Color(0xFF16A34A)
    val error = Color(0xFFDC2626)
    val warning = Color(0xFFD97706)
}

object DarkPalette {
    val primary = Color(0xFF63B3ED)
    val onPrimary = Color(0xFF0B1F33)
    val secondary = Color(0xFFFFD43B)
    val background = Color(0xFF0F172A)
    val surface = Color(0xFF1E293B)
    val surfaceVariant = Color(0xFF334155)
    val onSurface = Color(0xFFF1F5F9)
    val onSurfaceVariant = Color(0xFF94A3B8)
    val success = Color(0xFF4ADE80)
    val error = Color(0xFFF87171)
    val warning = Color(0xFFFBBF24)
}

/** Couleurs hors Material 3 (succès, avertissement, accents). */
data class ExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val gold: Color,
    val goldContainer: Color,
    val codeBackground: Color,
    val codeHeader: Color,
)

val LightExtended = ExtendedColors(
    success = LightPalette.success,
    onSuccess = Color.White,
    successContainer = Color(0xFFDCFCE7),
    warning = LightPalette.warning,
    warningContainer = Color(0xFFFEF3C7),
    gold = LightPalette.secondary,
    goldContainer = Color(0xFFFEF3C7),
    codeBackground = Color(0xFF0F172A),
    codeHeader = Color(0xFF1E293B),
)

val DarkExtended = ExtendedColors(
    success = DarkPalette.success,
    onSuccess = Color(0xFF052E16),
    successContainer = Color(0xFF14532D),
    warning = DarkPalette.warning,
    warningContainer = Color(0xFF422006),
    gold = DarkPalette.secondary,
    goldContainer = Color(0xFF3F3A1A),
    codeBackground = Color(0xFF111827),
    codeHeader = Color(0xFF1E293B),
)
