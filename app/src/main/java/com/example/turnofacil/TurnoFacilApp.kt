package com.example.turnofacil

/** Composable raíz que gestiona la navegación adaptativa y pantallas principales. */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.turnofacil.data.AppContainer
import com.example.turnofacil.ui.navigation.AdaptiveNavigation
import com.example.turnofacil.ui.navigation.AppNavHost
import com.example.turnofacil.ui.navigation.WindowSizeCategory

@PreviewScreenSizes
@Composable
fun TurnoFacilApp() {
    val context = LocalContext.current
    val application = context.applicationContext as? TurnoFacilApplication
    val container = application?.container ?: remember { AppContainer(context, useFakes = true) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val configuration = LocalConfiguration.current
    val windowSizeCategory = when {
        configuration.screenWidthDp < 600 -> WindowSizeCategory.COMPACT
        configuration.screenWidthDp < 840 -> WindowSizeCategory.MEDIUM
        else -> WindowSizeCategory.EXPANDED
    }

    AdaptiveNavigation(
        windowSizeCategory = windowSizeCategory,
        currentRoute = currentRoute,
        onNavigateToDestination = { destination ->
            navController.navigate(destination.route) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    ) {
        AppNavHost(
            navController = navController,
            container = container,
            windowSizeCategory = windowSizeCategory
        )
    }
}
