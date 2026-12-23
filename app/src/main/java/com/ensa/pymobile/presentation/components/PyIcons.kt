package com.ensa.pymobile.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.ensa.pymobile.R

/**
 * Icônes Material embarquées en vector drawables (res/drawable/ic_*.xml).
 * Remplace material-icons-extended, trop lourd en debug (≈40 Mo de dex, démarrage très lent).
 */
object PyIcons {
    val Lightbulb: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_lightbulb)
    val Schedule: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_schedule)
    val ErrorOutline: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_error_outline)
    val ExpandLess: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_expand_less)
    val ExpandMore: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_expand_more)
    val Code: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_code)
    val MenuBook: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_menu_book)
    val MilitaryTech: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_military_tech)
    val DarkMode: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_dark_mode)
    val LightMode: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_light_mode)
    val Sync: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_sync)
    val Trophy: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_trophy)
    val LockOpen: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_lock_open)
    val Lock: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_lock)
    val Home: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_home)
}

/** Correspondance icon_name du seed → icône. */
@Composable
fun badgeIcon(name: String): ImageVector = ImageVector.vectorResource(
    when (name) {
        "terminal" -> R.drawable.ic_terminal
        "local_fire_department" -> R.drawable.ic_fire
        "functions" -> R.drawable.ic_functions
        "emoji_events" -> R.drawable.ic_trophy
        "bolt" -> R.drawable.ic_bolt
        "verified" -> R.drawable.ic_verified
        "data_object" -> R.drawable.ic_data_object
        "alt_route" -> R.drawable.ic_alt_route
        "category" -> R.drawable.ic_category
        "table_chart" -> R.drawable.ic_table_chart
        else -> R.drawable.ic_trophy
    },
)
