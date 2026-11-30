package com.example.turnofacil.ui.navigation

/** Navegación adaptativa que ajusta barras de navegación según el tamaño de pantalla. */

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

enum class WindowSizeCategory {
    COMPACT, MEDIUM, EXPANDED
}

@Composable
fun AdaptiveNavigation(
    windowSizeCategory: WindowSizeCategory,
    /** Solo las pestañas permitidas para el rol del usuario (TopLevelDestination.visiblesPara). */
    destinos: List<TopLevelDestination>,
    currentRoute: String?,
    onNavigateToDestination: (TopLevelDestination) -> Unit,
    content: @Composable () -> Unit
) {
    when (windowSizeCategory) {
        WindowSizeCategory.COMPACT -> {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        destinos.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onNavigateToDestination(dest) },
                                icon = { Icon(painterResource(dest.iconRes), contentDescription = null) },
                                label = { Text(stringResource(dest.labelRes)) }
                            )
                        }
                    }
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    content()
                }
            }
        }
        WindowSizeCategory.MEDIUM -> {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail {
                    destinos.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onNavigateToDestination(dest) },
                            icon = { Icon(painterResource(dest.iconRes), contentDescription = null) },
                            label = { Text(stringResource(dest.labelRes)) }
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    content()
                }
            }
        }
        WindowSizeCategory.EXPANDED -> {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(modifier = Modifier.width(240.dp)) {
                        destinos.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationDrawerItem(
                                label = { Text(stringResource(dest.labelRes)) },
                                selected = selected,
                                onClick = { onNavigateToDestination(dest) },
                                icon = { Icon(painterResource(dest.iconRes), contentDescription = null) },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            }
        }
    }
}
