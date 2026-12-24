package com.ensa.pymobile.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = LightPalette.primary,
    onPrimary = LightPalette.onPrimary,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A5F),
    secondary = LightPalette.secondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF713F12),
    background = LightPalette.background,
    onBackground = LightPalette.onSurface,
    surface = LightPalette.surface,
    onSurface = LightPalette.onSurface,
    surfaceVariant = LightPalette.surfaceVariant,
    onSurfaceVariant = LightPalette.onSurfaceVariant,
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerLow = LightPalette.surface,
    outline = Color(0xFFCBD5E1),
    outlineVariant = LightPalette.surfaceVariant,
    error = LightPalette.error,
    errorContainer = Color(0xFFFEE2E2),
)

private val DarkColors = darkColorScheme(
    primary = DarkPalette.primary,
    onPrimary = DarkPalette.onPrimary,
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = DarkPalette.secondary,
    onSecondary = Color(0xFF3F2E00),
    secondaryContainer = Color(0xFF3F3A1A),
    onSecondaryContainer = Color(0xFFFEF3C7),
    background = DarkPalette.background,
    onBackground = DarkPalette.onSurface,
    surface = DarkPalette.surface,
    onSurface = DarkPalette.onSurface,
    surfaceVariant = DarkPalette.surfaceVariant,
    onSurfaceVariant = DarkPalette.onSurfaceVariant,
    surfaceContainer = Color(0xFF1E293B),
    surfaceContainerLow = Color(0xFF1E293B),
    outline = Color(0xFF475569),
    outlineVariant = DarkPalette.surfaceVariant,
    error = DarkPalette.error,
    errorContainer = Color(0xFF450A0A),
)

private val LocalExtendedColors = staticCompositionLocalOf { LightExtended }
private val LocalSyntaxColors = staticCompositionLocalOf { DarkSyntax }

/** Accès aux couleurs étendues : `PyTheme.colors.success`, `PyTheme.syntax.keyword`. */
object PyTheme {
    val colors: ExtendedColors @Composable @ReadOnlyComposable get() = LocalExtendedColors.current
    val syntax: SyntaxColors @Composable @ReadOnlyComposable get() = LocalSyntaxColors.current
}

/** Thème Material 3 PyMobile (clair / sombre). */
@Composable
fun PyMobileTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalExtendedColors provides if (darkTheme) DarkExtended else LightExtended,
        LocalSyntaxColors provides if (darkTheme) DarkSyntax else LightSyntax,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = PyTypography,
            shapes = PyShapes,
            content = content,
        )
    }
}
