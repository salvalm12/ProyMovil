// Contenedor principal de inyección de dependencias para bases de datos y repositorios.
package com.example.turnofacil.data

import android.content.Context
import androidx.room.Room
import com.example.turnofacil.data.auth.AuthRepository
import com.example.turnofacil.data.auth.AuthRepositoryImpl
import com.example.turnofacil.data.auth.ControlAcceso
import com.example.turnofacil.data.auth.ControlAccesoSesion
import com.example.turnofacil.data.auth.FakeSessionRepository
import com.example.turnofacil.data.auth.SessionRepository
import com.example.turnofacil.data.auth.SessionRepositoryImpl
import com.example.turnofacil.data.auth.SinRestricciones
import com.example.turnofacil.data.fake.FakeAppointmentRepository
import com.example.turnofacil.data.fake.FakeAuthRepository
import com.example.turnofacil.data.fake.FakeServiceRepository
import com.example.turnofacil.data.fake.FakeSettingsRepository
import com.example.turnofacil.data.local.LocalDataSource
import com.example.turnofacil.data.local.MIGRACION_1_2
import com.example.turnofacil.data.local.RoomLocalDataSource
import com.example.turnofacil.data.local.SeedCallback
import com.example.turnofacil.data.local.TurnoDatabase
import com.example.turnofacil.data.prefs.SettingsRepositoryImpl
import com.example.turnofacil.data.remote.NetworkModule
import com.example.turnofacil.data.remote.RemoteDataSource
import com.example.turnofacil.data.remote.RetrofitRemoteDataSource
import com.example.turnofacil.data.repository.AppointmentRepository
import com.example.turnofacil.data.repository.AppointmentRepositoryImpl
import com.example.turnofacil.data.repository.ServiceRepository
import com.example.turnofacil.data.repository.ServiceRepositoryImpl
import com.example.turnofacil.data.repository.SettingsRepository
import com.example.turnofacil.data.sync.ConnectivityObserver
import com.example.turnofacil.data.sync.SyncScheduler

class AppContainer(context: Context, val useFakes: Boolean = false) {

    private val appContext = context.applicationContext

    val database: TurnoDatabase by lazy {
        Room.databaseBuilder(appContext, TurnoDatabase::class.java, "turnofacil.db")
            .addCallback(SeedCallback())
            .addMigrations(MIGRACION_1_2)
            .build()
    }

    // ---- Usuarios y permisos (RF12, RF13) ----
    val sessionRepository: SessionRepository by lazy {
        if (useFakes) FakeSessionRepository() else SessionRepositoryImpl(appContext)
    }

    val authRepository: AuthRepository by lazy {
        // En la vista previa se entra como ADMIN (id 1) para ver todas las pantallas.
        if (useFakes) FakeAuthRepository(sesionInicial = 1)
        else AuthRepositoryImpl(database.userDao(), sessionRepository)
    }

    /** Los repositorios consultan aquí el rol del usuario antes de cada operación protegida. */
    val controlAcceso: ControlAcceso by lazy {
        if (useFakes) SinRestricciones else ControlAccesoSesion(authRepository)
    }

    val settingsRepository: SettingsRepository by lazy {
        if (useFakes) FakeSettingsRepository() else SettingsRepositoryImpl(appContext)
    }

    val localDataSource: LocalDataSource by lazy {
        RoomLocalDataSource(database)
    }

    val remoteDataSource: RemoteDataSource by lazy {
        RetrofitRemoteDataSource(NetworkModule.api)
    }

    val serviceRepository: ServiceRepository by lazy {
        if (useFakes) FakeServiceRepository()
        else ServiceRepositoryImpl(
            localDataSource = localDataSource,
            remoteDataSource = remoteDataSource,
            onLocalChange = { SyncScheduler.scheduleSync(appContext) },
            controlAcceso = controlAcceso
        )
    }

    val appointmentRepository: AppointmentRepository by lazy {
        if (useFakes) FakeAppointmentRepository(serviceRepository, settingsRepository)
        else AppointmentRepositoryImpl(
            localDataSource = localDataSource,
            remoteDataSource = remoteDataSource,
            settingsRepository = settingsRepository,
            onLocalChange = { SyncScheduler.scheduleSync(appContext) },
            controlAcceso = controlAcceso
        )
    }

    val connectivityObserver: ConnectivityObserver by lazy {
        ConnectivityObserver(appContext)
    }
}
