package com.example.turnofacil.ui.navigation

/** Host de navegación principal: define las rutas y crea cada ViewModel con sus repositorios. */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.turnofacil.data.AppContainer
import com.example.turnofacil.ui.admin.ServiceAdminScreen
import com.example.turnofacil.ui.admin.ServiceAdminViewModel
import com.example.turnofacil.ui.agenda.AgendaScreen
import com.example.turnofacil.ui.agenda.AgendaViewModel
import com.example.turnofacil.ui.detail.DetailScreen
import com.example.turnofacil.ui.detail.DetailViewModel
import com.example.turnofacil.ui.screens.AgendarCitaScreen
import com.example.turnofacil.ui.screens.ServiciosScreen
import com.example.turnofacil.ui.settings.SettingsScreen
import com.example.turnofacil.ui.settings.SettingsViewModel
import com.example.turnofacil.ui.viewmodel.AgendarCitaViewModel
import com.example.turnofacil.ui.viewmodel.ServiciosViewModel

/**
 * Inyección de dependencias manual: cada `composable(...)` crea su ViewModel con
 * `viewModelFactory { initializer { ... } }` pasando los repositorios del [AppContainer].
 * Así la cadena queda: Application → AppContainer → Activity → Compose → ViewModel → Repository.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer,
    windowSizeCategory: WindowSizeCategory = WindowSizeCategory.COMPACT,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SERVICES,
        modifier = modifier
    ) {
        composable(Routes.SERVICES) {
            val viewModel: ServiciosViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { ServiciosViewModel(container.serviceRepository) }
                }
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            ServiciosScreen(
                uiState = uiState,
                onAgendar = { serviceId ->
                    // 0 = sin servicio preseleccionado (se toma el primero del catálogo).
                    navController.navigate(Routes.booking(serviceId?.toLongOrNull() ?: 0L))
                },
                onAdminServicios = { navController.navigate(Routes.ADMIN) }
            )
        }

        composable(
            route = Routes.BOOKING,
            arguments = listOf(navArgument("serviceId") { type = NavType.LongType; defaultValue = 0L })
        ) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getLong("serviceId") ?: 0L
            val viewModel: AgendarCitaViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        AgendarCitaViewModel(
                            serviceRepository = container.serviceRepository,
                            appointmentRepository = container.appointmentRepository,
                            settingsRepository = container.settingsRepository,
                            servicioIdInicial = serviceId.takeIf { it > 0 },
                        )
                    }
                }
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            AgendarCitaScreen(
                uiState = uiState,
                onServicioChange = viewModel::onServicioChange,
                onNombreChange = viewModel::onNombreChange,
                onTipoAtencionChange = viewModel::onTipoAtencionChange,
                onAdicionalToggle = viewModel::onAdicionalToggle,
                onFechaChange = viewModel::onFechaChange,
                onHoraChange = viewModel::onHoraChange,
                onConfirmar = viewModel::enviar,
                // Solo se llama cuando la cita ya se guardó (guardadoExitoso = true).
                onGuardado = {
                    navController.navigate(Routes.AGENDA) {
                        popUpTo(Routes.SERVICES)
                        launchSingleTop = true
                    }
                },
                onVolver = { navController.popBackStack() },
                windowSizeCategory = windowSizeCategory,
            )
        }

        composable(Routes.AGENDA) {
            val viewModel: AgendaViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        AgendaViewModel(
                            appointmentRepository = container.appointmentRepository,
                            isOnline = container.connectivityObserver.isConnected,
                        )
                    }
                }
            )
            AgendaScreen(
                viewModel = viewModel,
                onVerDetalle = { appointmentId -> navController.navigate(Routes.detail(appointmentId)) },
                // Panel derecho en tablet: mismo DetailScreen, con repositorios reales.
                panelDetalle = { appointmentId ->
                    DetalleCita(appointmentId = appointmentId, container = container, onVolver = null)
                },
                windowSizeCategory = windowSizeCategory,
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("appointmentId") { type = NavType.LongType; defaultValue = 0L })
        ) { backStackEntry ->
            val appointmentId = backStackEntry.arguments?.getLong("appointmentId") ?: 0L
            DetalleCita(
                appointmentId = appointmentId,
                container = container,
                onVolver = { navController.popBackStack() },
            )
        }

        composable(Routes.ADMIN) {
            val viewModel: ServiceAdminViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { ServiceAdminViewModel(container.serviceRepository) }
                }
            )
            ServiceAdminScreen(
                viewModel = viewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            val viewModel: SettingsViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { SettingsViewModel(container.settingsRepository) }
                }
            )
            SettingsScreen(viewModel = viewModel)
        }
    }
}

/**
 * Detalle de cita reutilizable (pantalla completa en teléfono o panel en tablet).
 * La `key` incluye el id para que cada cita tenga su propio DetailViewModel; sin ella,
 * al tocar otra cita en el panel se seguiría mostrando la primera.
 */
@Composable
private fun DetalleCita(
    appointmentId: Long,
    container: AppContainer,
    onVolver: (() -> Unit)?,
) {
    val viewModel: DetailViewModel = viewModel(
        key = "detail-$appointmentId",
        factory = viewModelFactory {
            initializer { DetailViewModel(appointmentId, container.appointmentRepository) }
        }
    )
    DetailScreen(viewModel = viewModel, onVolver = onVolver)
}
