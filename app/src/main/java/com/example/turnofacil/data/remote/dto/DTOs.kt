package com.example.turnofacil.data.remote.dto

/** Objetos de transferencia de datos DTO serializables para la API remota. */

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ServiceDto(
    val id: Long? = null,
    @SerialName("remote_id") val remoteId: String? = null,
    val name: String,
    val price: Double,
    @SerialName("duration_min") val durationMin: Int,
    val active: Boolean = true,
    @SerialName("updated_at") val updatedAt: Long = 0
)

@Serializable
data class AddonDto(
    val id: Long = 0,
    val name: String,
    val price: Double,
    val active: Boolean = true
)

@Serializable
data class AppointmentDto(
    val id: Long? = null,
    @SerialName("remote_id") val remoteId: String? = null,
    val service: ServiceDto,
    val addons: List<AddonDto> = emptyList(),
    @SerialName("customer_name") val customerName: String,
    @SerialName("attention_type") val attentionType: String,
    val date: String,
    val time: String,
    val status: String,
    @SerialName("total_price") val totalPrice: Double,
    @SerialName("updated_at") val updatedAt: Long = 0
)

@Serializable
data class StatusDto(
    val status: String
)

@Serializable
data class SyncResponseDto(
    val services: List<ServiceDto> = emptyList(),
    val appointments: List<AppointmentDto> = emptyList(),
    @SerialName("server_time") val serverTime: Long = 0
)
