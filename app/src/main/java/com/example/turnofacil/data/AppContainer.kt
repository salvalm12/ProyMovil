package com.example.turnofacil.data

import android.content.Context
import androidx.room.Room
import com.example.turnofacil.data.fake.FakeAppointmentRepository
import com.example.turnofacil.data.fake.FakeServiceRepository
import com.example.turnofacil.data.fake.FakeSettingsRepository
import com.example.turnofacil.data.local.TurnoDatabase
import com.example.turnofacil.data.prefs.SettingsRepositoryImpl
import com.example.turnofacil.data.repository.AppointmentRepository
import com.example.turnofacil.data.repository.CitaRepositorioRoom
import com.example.turnofacil.data.repository.ServiceRepository
import com.example.turnofacil.data.repository.ServicioRepositorioRoom
import com.example.turnofacil.data.repository.SettingsRepository
import com.example.turnofacil.ui.viewmodel.CitaRepositorio
import com.example.turnofacil.ui.viewmodel.ServicioRepositorio

class AppContainer(context: Context, val useFakes: Boolean = true) {

    val database: TurnoDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            TurnoDatabase::class.java,
            "turnofacil.db"
        ).build()
    }

    val settingsRepository: SettingsRepository by lazy {
        if (useFakes) FakeSettingsRepository() else SettingsRepositoryImpl(context.applicationContext)
    }

    val serviceRepository: ServiceRepository by lazy {
        FakeServiceRepository()
    }

    val appointmentRepository: AppointmentRepository by lazy {
        FakeAppointmentRepository(serviceRepository, settingsRepository)
    }

    // Adaptadores para ViewModels legacy o de transición
    val servicioRepositorio: ServicioRepositorio by lazy {
        ServicioRepositorioRoom(database)
    }

    val citaRepositorio: CitaRepositorio by lazy {
        CitaRepositorioRoom(database)
    }
}
