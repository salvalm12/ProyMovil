// Interfaz de fuente de datos remota para consumo de la API REST.
package com.example.turnofacil.data.remote

import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.RemoteChanges
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import java.time.LocalDate

interface RemoteDataSource {
    suspend fun getServices(): Result<List<Service>>
    suspend fun createService(s: Service): Result<String>
    suspend fun updateService(s: Service): Result<Unit>
    suspend fun deleteService(remoteId: String): Result<Unit>
    suspend fun getAppointments(date: LocalDate): Result<List<Appointment>>
    suspend fun createAppointment(a: Appointment): Result<String>
    suspend fun updateAppointment(a: Appointment): Result<Unit>
    suspend fun setStatus(remoteId: String, status: AppointmentStatus): Result<Unit>
    suspend fun changesSince(epochMs: Long): Result<RemoteChanges>
}
