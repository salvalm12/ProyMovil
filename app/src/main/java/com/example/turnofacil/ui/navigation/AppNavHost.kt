package com.example.turnofacil.ui.navigation

/** Host de navegación con sesión: define las rutas, crea cada ViewModel y protege las rutas por permiso. */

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
import com.example.turnofacil.domain.model.Permiso
import com.example.turnofacil.domain.model.Usuario
import com.example.turnofacil.domain.model.puede
import com.example.turnofacil.ui.admin.ServiceAdminScreen
import com.example.turnofacil.ui.admin.ServiceAdminViewModel
import com.example.turnofacil.ui.agenda.AgendaScreen
import com.example.turnofacil.ui.agenda.AgendaViewModel
import com.example.turnofacil.ui.auth.SinPermisoScreen
import com.example.turnofacil.ui.detail.DetailScreen
import com.example.turnofacil.ui.detail.DetailViewModel
import com.example.turnofacil.ui.screens.AgendarCitaScreen
import com.example.turnofacil.ui.screens.ServiciosScreen
import com.example.turnofacil.ui.settings.SettingsScreen
import com.example.turnofacil.ui.settings.SettingsViewModel
import com.example.turnofacil.ui.usuarios.UsuariosScreen
import com.example.turnofacil.ui.usuarios.UsuariosViewModel
import com.example.turnofacil.ui.viewmodel.AgendarCitaViewModel
import com.example.turnofacil.ui.viewmodel.ServiciosViewModel

/**
 * Inyección de dependencias manual: cada `composable(...)` crea su ViewModel con
 * `viewModelFactory { initializer { ... } }` pasando los repositorios del [AppContainer].
 * Así la cadena queda: Application → AppContainer → Activity → Compose → ViewModel → Repository.
 *
 * Protección por rol (RF13): además de ocultar pestañas y botones, cada ruta restringida pasa por
 * [RutaProtegida]; si el usuario no tiene el permiso ve [SinPermisoScreen]. Los repositorios
 * vuelven a validar el permiso antes de modificar datos.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer,
    usuario: Usuario,
    windowSizeCategory: WindowSizeCategory = WindowSizeCategory.COMPACT,
    modifier: Modifier = Modifier
) {
    val veAgendaCompleta = usuario.puede(Permiso.VER_AGENDA_COMPLETA)
    val irAInicio: () -> Unit = {
        navController.navigate(Routes.SERVICES) {
            popUpTo(navController.graph.startDestinationId)
            launchSingleTop = true
        }
    }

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
                onAdminServicios = { navController.navigate(Routes.ADMIN) },
                mostrarAdmin = usuario.puede(Permiso.ADMINISTRAR_SERVICIOS),
            )
        }

        composable(
            route = Routes.BOOKING,
            arguments = listOf(navArgument("serviceId") { type = NavType.LongType; defaultValue = 0L })
        ) { backStackEntry ->
            RutaProtegida(usuario.puede(Permiso.AGENDAR), irAInicio) {
                val serviceId = backStackEntry.arguments?.getLong("serviceId") ?: 0L
                val viewModel: AgendarCitaViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            AgendarCitaViewModel(
                                serviceRepository = container.serviceRepository,
                                appointmentRepository = container.appointmentRepository,
                                settingsRepository = container.settingsRepository,
                                servicioIdInicial = serviceId.takeIf { it > 0 },
                                // El cliente agenda siempre a su nombre; empleado y admin escriben el del cliente.
                                nombreFijo = if (veAgendaCompleta) null else usuario.nombre,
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
                        navController.navigate(if (veAgendaCompleta) Routes.AGENDA else Routes.MIS_CITAS) {
                            popUpTo(Routes.SERVICES)
                            launchSingleTop = true
                        }
                    },
                    onVolver = { navController.popBackStack() },
                    windowSizeCategory = windowSizeCategory,
                )
            }
        }

        composable(Routes.AGENDA) {
            RutaProtegida(veAgendaCompleta, irAInicio) {
                PantallaAgenda(navController, container, usuario, windowSizeCategory, misCitas = false)
            }
        }

        composable(Routes.MIS_CITAS) {
            RutaProtegida(usuario.puede(Permiso.VER_MIS_CITAS), irAInicio) {
                PantallaAgenda(navController, container, usuario, windowSizeCategory, misCitas = true)
            }
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("appointmentId") { type = NavType.LongType; defaultValue = 0L })
        ) { backStackEntry ->
            val permitido = veAgendaCompleta || usuario.puede(Permiso.VER_MIS_CITAS)
            RutaProtegida(permitido, irAInicio) {
                val appointmentId = backStackEntry.arguments?.getLong("appointmentId") ?: 0L
                DetalleCita(
                    appointmentId = appointmentId,
                    container = container,
                    usuario = usuario,
                    onVolver = { navController.popBackStack() },
                )
            }
        }

        composable(Routes.ADMIN) {
            RutaProtegida(usuario.puede(Permiso.ADMINISTRAR_SERVICIOS), irAInicio) {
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
        }

        composable(Routes.USUARIOS) {
            RutaProtegida(usuario.puede(Permiso.ADMINISTRAR_USUARIOS), irAInicio) {
                val viewModel: UsuariosViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer { UsuariosViewModel(container.authRepository) }
                    }
                )
                UsuariosScreen(viewModel = viewModel)
            }
        }

        composable(Routes.SETTINGS) {
            val viewModel: SettingsViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { SettingsViewModel(container.settingsRepository) }
                }
            )
            SettingsScreen(
                viewModel = viewModel,
                usuario = usuario,
                puedeConfigurar = usuario.puede(Permiso.CONFIGURAR_HORARIO_Y_SYNC),
                // Al cerrar sesión, TurnoFacilApp detecta el cambio y vuelve al Login.
                onCerrarSesion = { container.authRepository.logout() },
            )
        }
    }
}

/** Muestra [contenido] solo si [permitido]; si no, la pantalla "Sin permiso". */
@Composable
private fun RutaProtegida(
    permitido: Boolean,
    onIrAInicio: () -> Unit,
    contenido: @Composable () -> Unit,
) {
    if (permitido) contenido() else SinPermisoScreen(onIrAInicio = onIrAInicio)
}

/** Agenda completa (empleado/admin) o "Mis citas" (cliente): misma pantalla, distinta fuente de datos. */
@Composable
private fun PantallaAgenda(
    navController: NavHostController,
    container: AppContainer,
    usuario: Usuario,
    windowSizeCategory: WindowSizeCategory,
    misCitas: Boolean,
) {
    val viewModel: AgendaViewModel = viewModel(
        key = if (misCitas) "mis-citas-${usuario.id}" else "agenda",
        factory = viewModelFactory {
            initializer {
                AgendaViewModel(
                    appointmentRepository = container.appointmentRepository,
                    isOnline = container.connectivityObserver.isConnected,
                    usuarioId = if (misCitas) usuario.id else null,
                )
            }
        }
    )
    AgendaScreen(
        viewModel = viewModel,
        onVerDetalle = { appointmentId -> navController.navigate(Routes.detail(appointmentId)) },
        // Panel derecho en tablet: mismo DetailScreen, con repositorios reales.
        panelDetalle = { appointmentId ->
            DetalleCita(appointmentId = appointmentId, container = container, usuario = usuario, onVolver = null)
        },
        windowSizeCategory = windowSizeCategory,
        puedeConfirmar = usuario.puede(Permiso.CONFIRMAR_CITA),
        puedeCancelar = usuario.puede(Permiso.CANCELAR_CITA),
    )
}

/**
 * Detalle de cita reutilizable (pantalla completa en teléfono o panel en tablet).
 * La `key` incluye el id para que cada cita tenga su propio DetailViewModel.
 * Un cliente solo puede abrir sus propias citas (soloDelUsuario).
 */
@Composable
private fun DetalleCita(
    appointmentId: Long,
    container: AppContainer,
    usuario: Usuario,
    onVolver: (() -> Unit)?,
) {
    val veTodo = usuario.puede(Permiso.VER_AGENDA_COMPLETA)
    val viewModel: DetailViewModel = viewModel(
        key = "detail-$appointmentId",
        factory = viewModelFactory {
            initializer {
                DetailViewModel(
                    citaId = appointmentId,
                    appointmentRepository = container.appointmentRepository,
                    soloDelUsuario = if (veTodo) null else usuario.id,
                )
            }
        }
    )
    DetailScreen(
        viewModel = viewModel,
        onVolver = onVolver,
        puedeConfirmar = usuario.puede(Permiso.CONFIRMAR_CITA),
        puedeReprogramar = usuario.puede(Permiso.REPROGRAMAR_CITA),
        puedeCancelar = usuario.puede(Permiso.CANCELAR_CITA),
    )
}
