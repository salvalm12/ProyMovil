// Define los modelos de dominio, enums y tipos de resultado para la aplicación.
package com.example.turnofacil.domain.model

import java.time.LocalDate
import java.time.LocalTime

enum class AttentionType { IN_STORE, AT_HOME }
enum class AppointmentStatus { PENDING, CONFIRMED, CANCELED }
enum class SyncState { SYNCED, PENDING_CREATE, PENDING_UPDATE, PENDING_DELETE }
enum class SyncTable { SERVICE, APPOINTMENT }
enum class AppError {
    SLOT_TAKEN, OUTSIDE_HOURS, INVALID_NAME, NOT_FOUND, NETWORK, SERVER, UNKNOWN,
    // Autenticación y permisos
    CREDENCIALES_INVALIDAS, EMAIL_YA_REGISTRADO, USUARIO_INACTIVO, SIN_PERMISO
}

enum class TipoNotificacion { RECORDATORIO, CONFIRMACION, CANCELACION }
enum class TipoPropietarioMedia { SERVICIO, CITA }

sealed interface Result<out T> {
    data class Success<T>(val value: T) : Result<T>
    data class Failure(val error: AppError) : Result<Nothing>
}

data class Service(
    val id: Long = 0,
    val remoteId: String? = null,
    val name: String,
    val price: Double,
    val durationMin: Int,
    val active: Boolean = true,
    val updatedAt: Long = 0
)

data class Addon(
    val id: Long = 0,
    val name: String,
    val price: Double,
    val active: Boolean = true
)

data class Appointment(
    val id: Long = 0,
    val remoteId: String? = null,
    val service: Service,
    val addons: List<Addon> = emptyList(),
    val customerName: String,
    val attentionType: AttentionType,
    val date: LocalDate,
    val time: LocalTime,
    val status: AppointmentStatus = AppointmentStatus.PENDING,
    val totalPrice: Double,
    val updatedAt: Long = 0,
    /** Usuario que agendó la cita (null en citas anteriores al login o descargadas del servidor). */
    val userId: Long? = null,
)

data class BusinessHours(
    val open: LocalTime = LocalTime.of(9, 0),
    val close: LocalTime = LocalTime.of(18, 0),
    val slotMinutes: Int = 30
)

data class SyncSummary(
    val sent: Int,
    val received: Int
)

data class RemoteChanges(
    val services: List<Service>,
    val appointments: List<Appointment>,
    val serverTime: Long
)
