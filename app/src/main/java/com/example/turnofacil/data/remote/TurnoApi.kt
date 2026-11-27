package com.example.turnofacil.data.remote

/** Interfaz Retrofit que define los endpoints del servicio web REST. */

import com.example.turnofacil.data.remote.dto.AppointmentDto
import com.example.turnofacil.data.remote.dto.ServiceDto
import com.example.turnofacil.data.remote.dto.StatusDto
import com.example.turnofacil.data.remote.dto.SyncResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TurnoApi {

    @GET("services")
    suspend fun getServices(): List<ServiceDto>

    @POST("services")
    suspend fun createService(@Body service: ServiceDto): ServiceDto

    @PUT("services/{id}")
    suspend fun updateService(@Path("id") id: String, @Body service: ServiceDto)

    @DELETE("services/{id}")
    suspend fun deleteService(@Path("id") id: String)

    @GET("appointments")
    suspend fun getAppointments(@Query("date") date: String): List<AppointmentDto>

    @GET("appointments/{id}")
    suspend fun getAppointment(@Path("id") id: String): AppointmentDto

    @POST("appointments")
    suspend fun createAppointment(@Body appointment: AppointmentDto): AppointmentDto

    @PUT("appointments/{id}")
    suspend fun updateAppointment(@Path("id") id: String, @Body appointment: AppointmentDto)

    @PATCH("appointments/{id}/status")
    suspend fun setStatus(@Path("id") id: String, @Body status: StatusDto)

    @GET("sync")
    suspend fun getSync(@Query("since") since: Long): SyncResponseDto
}
