package com.ensa.pymobile.presentation.navigation

import androidx.annotation.DrawableRes
import com.ensa.pymobile.R
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import kotlin.reflect.KClass

/** Les 4 onglets principaux. */
enum class TopLevelTab(val label: String, @DrawableRes val icon: Int, val routeClass: KClass<*>, val route: Route) {
    HOME("Accueil", R.drawable.ic_home, Route.Dashboard::class, Route.Dashboard),
    COURSES("Parcours", R.drawable.ic_menu_book, Route.Modules::class, Route.Modules),
    SANDBOX("Sandbox", R.drawable.ic_code, Route.Sandbox::class, Route.Sandbox()),
    PROFILE("Profil", R.drawable.ic_military_tech, Route.Profile::class, Route.Profile),
}

fun NavDestination?.topLevelTab(): TopLevelTab? =
    TopLevelTab.entries.firstOrNull { tab -> this?.hasRoute(tab.routeClass) == true }

@Composable
fun PyBottomBar(current: TopLevelTab?, onSelect: (TopLevelTab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        TopLevelTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = current == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(ImageVector.vectorResource(tab.icon), contentDescription = tab.label) },
                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}
