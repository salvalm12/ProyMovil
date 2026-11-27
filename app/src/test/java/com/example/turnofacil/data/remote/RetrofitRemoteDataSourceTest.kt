package com.example.turnofacil.data.remote

import com.example.turnofacil.data.remote.dto.AppointmentDto
import com.example.turnofacil.data.remote.dto.ServiceDto
import com.example.turnofacil.data.remote.dto.StatusDto
import com.example.turnofacil.data.remote.dto.SyncResponseDto
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Result
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class FakeTurnoApi(private val shouldThrow409: Boolean = false) : TurnoApi {
    override suspend fun getServices(): List<ServiceDto> {
        if (shouldThrow409) {
            throw HttpException(Response.error<List<ServiceDto>>(409, "".toResponseBody(null)))
        }
        return listOf(ServiceDto(id = 1, remoteId = "srv-1", name = "Corte", price = 15.0, durationMin = 30, active = true))
    }

    override suspend fun createService(service: ServiceDto): ServiceDto = service
    override suspend fun updateService(id: String, service: ServiceDto) {}
    override suspend fun deleteService(id: String) {}
    override suspend fun getAppointments(date: String): List<AppointmentDto> = emptyList()
    override suspend fun getAppointment(id: String): AppointmentDto = error("Not implemented")
    override suspend fun createAppointment(appointment: AppointmentDto): AppointmentDto = appointment
    override suspend fun updateAppointment(id: String, appointment: AppointmentDto) {}
    override suspend fun setStatus(id: String, status: StatusDto) {}
    override suspend fun getSync(since: Long): SyncResponseDto = SyncResponseDto()
}

class RetrofitRemoteDataSourceTest {

    @Test
    fun getServices_returns_success_list() = runBlocking {
        val dataSource = RetrofitRemoteDataSource(FakeTurnoApi(shouldThrow409 = false))
        val result = dataSource.getServices()
        assertTrue(result is Result.Success)
        val services = (result as Result.Success).value
        assertEquals(1, services.size)
        assertEquals("Corte", services[0].name)
    }

    @Test
    fun getServices_returns_slot_taken_on_409() = runBlocking {
        val dataSource = RetrofitRemoteDataSource(FakeTurnoApi(shouldThrow409 = true))
        val result = dataSource.getServices()
        assertTrue(result is Result.Failure)
        assertEquals(AppError.SLOT_TAKEN, (result as Result.Failure).error)
    }
}
