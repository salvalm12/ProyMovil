// Repositorios falsos en memoria para pruebas y previsualizaciones sin base de datos.
package com.example.turnofacil.data.fake

import com.example.turnofacil.data.repository.AppointmentRepository
import com.example.turnofacil.data.repository.ServiceRepository
import com.example.turnofacil.data.repository.SettingsRepository
import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.AppError
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.BusinessHours
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.domain.model.SyncSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime

class FakeServiceRepository : ServiceRepository {
    private val services = MutableStateFlow<List<Service>>(
        listOf(
            Service(id = 1, name = "Corte de cabello", price = 150.0, durationMin = 30),
            Service(id = 2, name = "Corte + Barba", price = 220.0, durationMin = 45),
            Service(id = 3, name = "Diseño de ceja", price = 60.0, durationMin = 15),
            Service(id = 4, name = "Tinte / Color", price = 380.0, durationMin = 60),
            Service(id = 5, name = "Tratamiento capilar", price = 250.0, durationMin = 40)
        )
    )

    private val addons = MutableStateFlow<List<Addon>>(
        listOf(
            Addon(id = 1, name = "Lavado", price = 50.0),
            Addon(id = 2, name = "Diseño de ceja", price = 60.0),
            Addon(id = 3, name = "Tratamiento", price = 100.0),
            Addon(id = 4, name = "Barba", price = 80.0)
        )
    )

    override fun observeActive(): Flow<List<Service>> =
        services.map { list -> list.filter { it.active } }

    override fun observeAll(): Flow<List<Service>> = services

    override fun observe(id: Long): Flow<Service?> =
        services.map { list -> list.find { it.id == id } }

    override fun observeAddons(): Flow<List<Addon>> = addons

    override suspend fun create(service: Service): Result<Long> {
        val nextId = (services.value.maxOfOrNull { it.id } ?: 0) + 1
        val newService = service.copy(id = nextId)
        services.value = services.value + newService
        return Result.Success(nextId)
    }

    override suspend fun update(service: Service): Result<Unit> {
        services.value = services.value.map { if (it.id == service.id) service else it }
        return Result.Success(Unit)
    }

    override suspend fun deactivate(id: Long): Result<Unit> {
        services.value = services.value.map { if (it.id == id) it.copy(active = false) else it }
        return Result.Success(Unit)
    }

    override suspend fun sync(): Result<SyncSummary> = Result.Success(SyncSummary(0, 0))
}

class FakeAppointmentRepository(
    private val serviceRepository: ServiceRepository = FakeServiceRepository(),
    private val settingsRepository: SettingsRepository = FakeSettingsRepository()
) : AppointmentRepository {

    /** Simula al usuario con sesión abierta: las citas nuevas quedan a su nombre. */
    var usuarioIdParaNuevasCitas: Long? = null

    private val appointments = MutableStateFlow<List<Appointment>>(emptyList())

    override fun observeByDate(date: LocalDate): Flow<List<Appointment>> =
        appointments.map { list -> list.filter { it.date == date } }

    override fun observeByUser(userId: Long): Flow<List<Appointment>> =
        appointments.map { list -> list.filter { it.userId == userId }.sortedWith(compareBy({ it.date }, { it.time })) }

    override fun observe(id: Long): Flow<Appointment?> =
        appointments.map { list -> list.find { it.id == id } }

    override fun observePendingSyncCount(): Flow<Int> = MutableStateFlow(0)

    override suspend fun isSlotFree(date: LocalDate, time: LocalTime, ignoreId: Long): Boolean {
        return appointments.value.none {
            it.id != ignoreId &&
            it.date == date &&
            it.time == time &&
            (it.status == AppointmentStatus.PENDING || it.status == AppointmentStatus.CONFIRMED)
        }
    }

    override suspend fun book(
        serviceId: Long,
        customerName: String,
        attentionType: AttentionType,
        addonIds: Set<Long>,
        date: LocalDate,
        time: LocalTime
    ): Result<Long> {
        if (customerName.isBlank()) return Result.Failure(AppError.INVALID_NAME)

        val hours = settingsRepository.observeHours().first()
        if (time.isBefore(hours.open) || time.isAfter(hours.close)) {
            return Result.Failure(AppError.OUTSIDE_HOURS)
        }

        val activeServices = serviceRepository.observeActive().first()
        val service = activeServices.find { it.id == serviceId }
            ?: return Result.Failure(AppError.NOT_FOUND)

        val allAddons = serviceRepository.observeAddons().first()
        val selectedAddons = allAddons.filter { it.id in addonIds }

        if (!isSlotFree(date, time)) return Result.Failure(AppError.SLOT_TAKEN)

        val totalPrice = service.price + selectedAddons.sumOf { it.price }
        val nextId = (appointments.value.maxOfOrNull { it.id } ?: 0) + 1
        val newApp = Appointment(
            id = nextId,
            service = service,
            addons = selectedAddons,
            customerName = customerName,
            attentionType = attentionType,
            date = date,
            time = time,
            status = AppointmentStatus.PENDING,
            totalPrice = totalPrice,
            updatedAt = System.currentTimeMillis(),
            userId = usuarioIdParaNuevasCitas
        )

        appointments.value = appointments.value + newApp
        return Result.Success(nextId)
    }

    override suspend fun updateStatus(id: Long, status: AppointmentStatus): Result<Unit> {
        appointments.value = appointments.value.map {
            if (it.id == id) it.copy(status = status, updatedAt = System.currentTimeMillis()) else it
        }
        return Result.Success(Unit)
    }

    override suspend fun reschedule(id: Long, date: LocalDate, time: LocalTime): Result<Unit> {
        if (!isSlotFree(date, time, ignoreId = id)) return Result.Failure(AppError.SLOT_TAKEN)
        appointments.value = appointments.value.map {
            if (it.id == id) it.copy(date = date, time = time, updatedAt = System.currentTimeMillis()) else it
        }
        return Result.Success(Unit)
    }

    override suspend fun cancel(id: Long): Result<Unit> {
        return updateStatus(id, AppointmentStatus.CANCELED)
    }

    override suspend fun sync(): Result<SyncSummary> = Result.Success(SyncSummary(0, 0))
}

class FakeSettingsRepository : SettingsRepository {
    private val language = MutableStateFlow("es")
    private val hours = MutableStateFlow(BusinessHours())
    private val lastSync = MutableStateFlow<Long?>(null)
    private val autoSync = MutableStateFlow(true)

    override fun observeLanguage(): Flow<String> = language
    override fun observeHours(): Flow<BusinessHours> = hours
    override fun observeLastSync(): Flow<Long?> = lastSync
    override fun observeAutoSync(): Flow<Boolean> = autoSync

    override suspend fun setLanguage(code: String) { language.value = code }
    override suspend fun setHours(hours: BusinessHours) { this.hours.value = hours }
    override suspend fun setLastSync(epochMs: Long) { lastSync.value = epochMs }
    override suspend fun setAutoSync(enabled: Boolean) { autoSync.value = enabled }
}
