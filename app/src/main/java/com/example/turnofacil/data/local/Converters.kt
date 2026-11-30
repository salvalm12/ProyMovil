package com.example.turnofacil.data.local

/** Conversores de tipos de Room para fechas, horas y estados personalizados. */

import androidx.room.TypeConverter
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Rol
import com.example.turnofacil.domain.model.SyncState
import java.time.LocalDate
import java.time.LocalTime

class Converters {

    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun fromLocalTime(value: LocalTime?): String? = value?.toString()

    @TypeConverter
    fun toLocalTime(value: String?): LocalTime? = value?.let(LocalTime::parse)

    @TypeConverter
    fun fromAppointmentStatus(value: AppointmentStatus?): String? = value?.name

    @TypeConverter
    fun toAppointmentStatus(value: String?): AppointmentStatus? = value?.let {
        try { AppointmentStatus.valueOf(it) } catch (e: Exception) { AppointmentStatus.PENDING }
    }

    @TypeConverter
    fun fromSyncState(value: SyncState?): String? = value?.name

    @TypeConverter
    fun toSyncState(value: String?): SyncState? = value?.let {
        try { SyncState.valueOf(it) } catch (e: Exception) { SyncState.PENDING_CREATE }
    }

    @TypeConverter
    fun fromAttentionType(value: AttentionType?): String? = value?.name

    @TypeConverter
    fun toAttentionType(value: String?): AttentionType? = value?.let {
        try { AttentionType.valueOf(it) } catch (e: Exception) { AttentionType.IN_STORE }
    }

    @TypeConverter
    fun fromRol(value: Rol?): String? = value?.name

    /** Un valor desconocido se trata como CLIENTE (el rol con menos permisos). */
    @TypeConverter
    fun toRol(value: String?): Rol? = value?.let {
        try { Rol.valueOf(it) } catch (e: Exception) { Rol.CLIENTE }
    }
}
