package com.example.turnofacil.ui.navigation

/** Definición de constantes y generadores de rutas de navegación. */

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.turnofacil.R
import com.example.turnofacil.domain.model.Permiso
import com.example.turnofacil.domain.model.Usuario
import com.example.turnofacil.domain.model.puede

object Routes {
    // Sin sesión
    const val LOGIN = "login"
    const val REGISTRO = "registro"

    // Con sesión
    const val SERVICES = "services"
    const val BOOKING = "booking/{serviceId}"
    fun booking(serviceId: Long): String = "booking/$serviceId"

    const val AGENDA = "agenda"
    const val MIS_CITAS = "mis_citas"
    const val DETAIL = "detail/{appointmentId}"
    fun detail(appointmentId: Long): String = "detail/$appointmentId"

    const val ADMIN = "admin"
    const val USUARIOS = "usuarios"
    const val SETTINGS = "settings"
}

/**
 * Pestañas del menú. [permiso] = null significa que cualquier usuario con sesión la ve.
 * El menú se filtra con [visiblesPara], así cada rol solo ve sus pestañas.
 */
enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val permiso: Permiso?,
) {
    SERVICES(Routes.SERVICES, R.string.nav_servicios, R.drawable.ic_storefront, Permiso.VER_SERVICIOS),
    AGENDA(Routes.AGENDA, R.string.nav_agenda, R.drawable.ic_calendar_today, Permiso.VER_AGENDA_COMPLETA),
    MIS_CITAS(Routes.MIS_CITAS, R.string.nav_mis_citas, R.drawable.ic_event, Permiso.VER_MIS_CITAS),
    ADMIN(Routes.ADMIN, R.string.nav_admin, R.drawable.ic_list, Permiso.ADMINISTRAR_SERVICIOS),
    USUARIOS(Routes.USUARIOS, R.string.nav_usuarios, R.drawable.ic_person, Permiso.ADMINISTRAR_USUARIOS),
    SETTINGS(Routes.SETTINGS, R.string.nav_configuracion, R.drawable.ic_settings, null);

    companion object {
        fun visiblesPara(usuario: Usuario): List<TopLevelDestination> =
            entries.filter { it.permiso == null || usuario.puede(it.permiso) }
    }
}
