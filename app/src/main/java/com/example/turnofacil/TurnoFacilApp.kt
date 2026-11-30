package com.example.turnofacil

/** Composable raíz: muestra Login/Registro sin sesión y la app con menú adaptable con sesión. */

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.turnofacil.data.AppContainer
import com.example.turnofacil.domain.model.Usuario
import com.example.turnofacil.ui.auth.LoginScreen
import com.example.turnofacil.ui.auth.LoginViewModel
import com.example.turnofacil.ui.auth.RegistroScreen
import com.example.turnofacil.ui.auth.RegistroViewModel
import com.example.turnofacil.ui.navigation.AdaptiveNavigation
import com.example.turnofacil.ui.navigation.AppNavHost
import com.example.turnofacil.ui.navigation.Routes
import com.example.turnofacil.ui.navigation.TopLevelDestination
import com.example.turnofacil.ui.navigation.WindowSizeCategory
import kotlinx.coroutines.flow.map

/** Estado de la sesión visto desde la UI. */
private sealed interface EstadoSesion {
    data object Cargando : EstadoSesion
    data object SinSesion : EstadoSesion
    data class ConSesion(val usuario: Usuario) : EstadoSesion
}

@PreviewScreenSizes
@Composable
fun TurnoFacilApp() {
    val context = LocalContext.current
    val application = context.applicationContext as? TurnoFacilApplication
    val container = application?.container ?: remember { AppContainer(context, useFakes = true) }

    val configuration = LocalConfiguration.current
    val windowSizeCategory = when {
        configuration.screenWidthDp < 600 -> WindowSizeCategory.COMPACT
        configuration.screenWidthDp < 840 -> WindowSizeCategory.MEDIUM
        else -> WindowSizeCategory.EXPANDED
    }

    val estadoFlow = remember(container) {
        container.authRepository.observarUsuarioActual().map { usuario ->
            if (usuario == null) EstadoSesion.SinSesion else EstadoSesion.ConSesion(usuario)
        }
    }
    val estado by estadoFlow.collectAsStateWithLifecycle(initialValue = EstadoSesion.Cargando)

    when (val actual = estado) {
        EstadoSesion.Cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        EstadoSesion.SinSesion -> FlujoSinSesion(container)
        // key(id): al cambiar de usuario se crea un NavController nuevo (no queda historial del anterior).
        is EstadoSesion.ConSesion -> key(actual.usuario.id) {
            AppConSesion(container, actual.usuario, windowSizeCategory)
        }
    }
}

@Composable
private fun FlujoSinSesion(container: AppContainer) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            val viewModel: LoginViewModel = viewModel(
                factory = viewModelFactory { initializer { LoginViewModel(container.authRepository) } }
            )
            LoginScreen(viewModel = viewModel, onCrearCuenta = { navController.navigate(Routes.REGISTRO) })
        }
        composable(Routes.REGISTRO) {
            val viewModel: RegistroViewModel = viewModel(
                factory = viewModelFactory { initializer { RegistroViewModel(container.authRepository) } }
            )
            RegistroScreen(viewModel = viewModel, onVolver = { navController.popBackStack() })
        }
    }
}

@Composable
private fun AppConSesion(
    container: AppContainer,
    usuario: Usuario,
    windowSizeCategory: WindowSizeCategory,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    AdaptiveNavigation(
        windowSizeCategory = windowSizeCategory,
        destinos = TopLevelDestination.visiblesPara(usuario),
        currentRoute = navBackStackEntry?.destination?.route,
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
            usuario = usuario,
            windowSizeCategory = windowSizeCategory
        )
    }
}
