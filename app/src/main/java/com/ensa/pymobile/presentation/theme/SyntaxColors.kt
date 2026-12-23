package com.ensa.pymobile.presentation.theme

import androidx.compose.ui.graphics.Color

/** Coloration syntaxique de l'éditeur (design-system.md §1). */
data class SyntaxColors(
    val keyword: Color,
    val string: Color,
    val number: Color,
    val builtin: Color,
    val comment: Color,
    val plain: Color,
    val gutter: Color,
)

val DarkSyntax = SyntaxColors(
    keyword = Color(0xFFC084FC),
    string = Color(0xFF4ADE80),
    number = Color(0xFFFB923C),
    builtin = Color(0xFF38BDF8),
    comment = Color(0xFF64748B),
    plain = Color(0xFFE2E8F0),
    gutter = Color(0xFF64748B),
)

val LightSyntax = SyntaxColors(
    keyword = Color(0xFF7C3AED),
    string = Color(0xFF15803D),
    number = Color(0xFFC2410C),
    builtin = Color(0xFF0369A1),
    comment = Color(0xFF64748B),
    plain = Color(0xFF0F172A),
    gutter = Color(0xFF94A3B8),
)
