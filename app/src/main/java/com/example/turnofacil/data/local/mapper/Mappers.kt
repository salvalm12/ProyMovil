package com.example.turnofacil.data.local.mapper

/** Funciones de mapeo entre entidades locales Room y modelos de dominio. */

import com.example.turnofacil.data.local.entity.AddonEntity
import com.example.turnofacil.data.local.entity.AppointmentEntity
import com.example.turnofacil.data.local.entity.ServiceEntity
import com.example.turnofacil.data.local.entity.UserEntity
import com.example.turnofacil.domain.model.Usuario
import com.example.turnofacil.data.local.relation.AppointmentWithDetails
import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.domain.model.SyncState

fun ServiceEntity.toDomain(): Service = Service(
    id = id,
    remoteId = remoteId,
    name = name,
    price = price,
    durationMin = durationMin,
    active = active,
    updatedAt = updatedAt
)

fun Service.toEntity(syncState: SyncState): ServiceEntity = ServiceEntity(
    id = id,
    remoteId = remoteId,
    name = name,
    price = price,
    durationMin = durationMin,
    active = active,
    syncState = syncState,
    updatedAt = if (updatedAt > 0) updatedAt else System.currentTimeMillis()
)

fun AddonEntity.toDomain(): Addon = Addon(
    id = id,
    name = name,
    price = price,
    active = active
)

fun Addon.toEntity(): AddonEntity = AddonEntity(
    id = id,
    name = name,
    price = price,
    active = active
)

fun AppointmentWithDetails.toDomain(): Appointment = Appointment(
    id = appointment.id,
    remoteId = appointment.remoteId,
    service = service.toDomain(),
    addons = addons.map { it.toDomain() },
    customerName = appointment.customerName,
    attentionType = appointment.attentionType,
    date = appointment.date,
    time = appointment.time,
    status = appointment.status,
    totalPrice = appointment.totalPrice,
    updatedAt = appointment.updatedAt,
    userId = appointment.userId,
)

fun Appointment.toEntity(syncState: SyncState): AppointmentEntity = AppointmentEntity(
    id = id,
    serviceId = service.id,
    remoteId = remoteId,
    customerName = customerName,
    attentionType = attentionType,
    date = date,
    time = time,
    status = status,
    totalPrice = totalPrice,
    syncState = syncState,
    updatedAt = if (updatedAt > 0) updatedAt else System.currentTimeMillis(),
    userId = userId,
)

fun UserEntity.toDomain(): Usuario = Usuario(
    id = id,
    nombre = nombre,
    email = email,
    rol = rol,
    activo = activo,
)
