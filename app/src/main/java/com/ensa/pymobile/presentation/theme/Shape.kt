package com.ensa.pymobile.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Rayons de tokens.json : carte 16, bouton 12, chip 999. */
object PyRadius {
    val card = RoundedCornerShape(16.dp)
    val button = RoundedCornerShape(12.dp)
    val chip = RoundedCornerShape(999.dp)
    val small = RoundedCornerShape(8.dp)
}

/** Espacements (grille 8 dp, marges latérales 16 dp). */
object PySpacing {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
}

val PyShapes = Shapes(
    small = PyRadius.small,
    medium = PyRadius.button,
    large = PyRadius.card,
)
