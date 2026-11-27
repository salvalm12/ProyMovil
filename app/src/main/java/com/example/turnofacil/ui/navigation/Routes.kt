package com.example.turnofacil.ui.navigation

/** Definición de constantes y generadores de rutas de navegación. */

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.turnofacil.R

object Routes {
    const val SERVICES = "services"
    const val BOOKING = "booking/{serviceId}"
    fun booking(serviceId: Long): String = "booking/$serviceId"

    const val AGENDA = "agenda"
    const val DETAIL = "detail/{appointmentId}"
    fun detail(appointmentId: Long): String = "detail/$appointmentId"

    const val ADMIN = "admin"
    const val SETTINGS = "settings"
}

enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int
) {
    SERVICES(Routes.SERVICES, R.string.nav_servicios, R.drawable.ic_storefront),
    AGENDA(Routes.AGENDA, R.string.nav_agenda, R.drawable.ic_calendar_today),
    ADMIN(Routes.ADMIN, R.string.nav_admin, R.drawable.ic_list),
    SETTINGS(Routes.SETTINGS, R.string.nav_configuracion, R.drawable.ic_settings)
}
