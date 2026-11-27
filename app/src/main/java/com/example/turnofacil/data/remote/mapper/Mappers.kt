package com.example.turnofacil.data.remote.mapper

/** Funciones de mapeo entre DTOs remotos y modelos de dominio. */

import com.example.turnofacil.data.remote.dto.AddonDto
import com.example.turnofacil.data.remote.dto.AppointmentDto
import com.example.turnofacil.data.remote.dto.ServiceDto
import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Service
import java.time.LocalDate
import java.time.LocalTime

fun ServiceDto.toDomain(): Service = Service(
    id = id ?: 0L,
    remoteId = remoteId ?: id?.toString(),
    name = name,
    price = price,
    durationMin = durationMin,
    active = active,
    updatedAt = updatedAt
)

fun Service.toDto(): ServiceDto = ServiceDto(
    id = if (id > 0) id else null,
    remoteId = remoteId ?: if (id > 0) id.toString() else null,
    name = name,
    price = price,
    durationMin = durationMin,
    active = active,
    updatedAt = updatedAt
)

fun AddonDto.toDomain(): Addon = Addon(
    id = id,
    name = name,
    price = price,
    active = active
)

fun Addon.toDto(): AddonDto = AddonDto(
    id = id,
    name = name,
    price = price,
    active = active
)

fun AppointmentDto.toDomain(): Appointment = Appointment(
    id = id ?: 0L,
    remoteId = remoteId ?: id?.toString(),
    service = service.toDomain(),
    addons = addons.map { it.toDomain() },
    customerName = customerName,
    attentionType = try { AttentionType.valueOf(attentionType) } catch (e: Exception) { AttentionType.IN_STORE },
    date = LocalDate.parse(date),
    time = LocalTime.parse(time),
    status = try { AppointmentStatus.valueOf(status) } catch (e: Exception) { AppointmentStatus.PENDING },
    totalPrice = totalPrice,
    updatedAt = updatedAt
)

fun Appointment.toDto(): AppointmentDto = AppointmentDto(
    id = if (id > 0) id else null,
    remoteId = remoteId ?: if (id > 0) id.toString() else null,
    service = service.toDto(),
    addons = addons.map { it.toDto() },
    customerName = customerName,
    attentionType = attentionType.name,
    date = date.toString(),
    time = time.toString(),
    status = status.name,
    totalPrice = totalPrice,
    updatedAt = updatedAt
)
