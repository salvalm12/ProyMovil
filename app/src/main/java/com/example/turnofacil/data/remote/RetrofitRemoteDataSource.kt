package com.example.turnofacil.data.remote

/** Implementación remota de fuente de datos usando Retrofit para API REST. */

import com.example.turnofacil.data.remote.dto.StatusDto
import com.example.turnofacil.data.remote.mapper.toDomain
import com.example.turnofacil.data.remote.mapper.toDto
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.RemoteChanges
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate

class RetrofitRemoteDataSource(
    private val api: TurnoApi
) : RemoteDataSource {

    private inline fun <T> safeApiCall(block: () -> T): Result<T> {
        return try {
            Result.Success(block())
        } catch (e: IOException) {
            Result.Failure(AppError.NETWORK)
        } catch (e: Throwable) {
            val code = (e as? HttpException)?.code()
            when (code) {
                404 -> Result.Failure(AppError.NOT_FOUND)
                409 -> Result.Failure(AppError.SLOT_TAKEN)
                in 500..599 -> Result.Failure(AppError.SERVER)
                else -> Result.Failure(AppError.UNKNOWN)
            }
        }
    }

    override suspend fun getServices(): Result<List<Service>> = safeApiCall {
        api.getServices().map { it.toDomain() }
    }

    override suspend fun createService(s: Service): Result<String> = safeApiCall {
        val created = api.createService(s.toDto())
        created.remoteId ?: created.id?.toString() ?: ""
    }

    override suspend fun updateService(s: Service): Result<Unit> = safeApiCall {
        val idStr = s.remoteId ?: s.id.toString()
        api.updateService(idStr, s.toDto())
    }

    override suspend fun deleteService(remoteId: String): Result<Unit> = safeApiCall {
        api.deleteService(remoteId)
    }

    override suspend fun getAppointments(date: LocalDate): Result<List<Appointment>> = safeApiCall {
        api.getAppointments(date.toString()).map { it.toDomain() }
    }

    override suspend fun createAppointment(a: Appointment): Result<String> = safeApiCall {
        val created = api.createAppointment(a.toDto())
        created.remoteId ?: created.id?.toString() ?: ""
    }

    override suspend fun updateAppointment(a: Appointment): Result<Unit> = safeApiCall {
        val idStr = a.remoteId ?: a.id.toString()
        api.updateAppointment(idStr, a.toDto())
    }

    override suspend fun setStatus(remoteId: String, status: AppointmentStatus): Result<Unit> = safeApiCall {
        api.setStatus(remoteId, StatusDto(status.name))
    }

    override suspend fun changesSince(epochMs: Long): Result<RemoteChanges> = safeApiCall {
        val response = api.getSync(epochMs)
        RemoteChanges(
            services = response.services.map { it.toDomain() },
            appointments = response.appointments.map { it.toDomain() },
            serverTime = response.serverTime
        )
    }
}
