package com.example.turnofacil.ui.navigation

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
import com.example.turnofacil.ui.agenda.AgendaScreen
import com.example.turnofacil.ui.detail.DetailScreen
import com.example.turnofacil.ui.screens.AgendarCitaScreen
import com.example.turnofacil.ui.screens.ServiciosScreen
import com.example.turnofacil.ui.settings.SettingsScreen
import com.example.turnofacil.ui.viewmodel.AgendarCitaViewModel
import com.example.turnofacil.ui.viewmodel.ServiciosViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer,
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
                    initializer { ServiciosViewModel(container.servicioRepositorio) }
                }
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            ServiciosScreen(
                uiState = uiState,
                onAgendar = { serviceId ->
                    val idLong = serviceId?.toLongOrNull() ?: 1L
                    navController.navigate(Routes.booking(idLong))
                },
                onAdminServicios = {
                    navController.navigate(Routes.ADMIN)
                }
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
                            container.servicioRepositorio,
                            container.citaRepositorio,
                            serviceId.takeIf { it > 0 }?.toString()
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
                onHoraChange = viewModel::onHoraChange,
                onConfirmar = {
                    viewModel.enviar()
                    navController.navigate(Routes.AGENDA) {
                        popUpTo(Routes.SERVICES)
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.AGENDA) {
            AgendaScreen(
                onVerDetalle = { appointmentId ->
                    val idLong = appointmentId.toLongOrNull() ?: 1L
                    navController.navigate(Routes.detail(idLong))
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("appointmentId") { type = NavType.LongType; defaultValue = 0L })
        ) { backStackEntry ->
            val appointmentId = backStackEntry.arguments?.getLong("appointmentId") ?: 0L
            DetailScreen(
                citaIdParam = appointmentId.toString(),
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN) {
            ServiceAdminScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen()
        }
    }
}
