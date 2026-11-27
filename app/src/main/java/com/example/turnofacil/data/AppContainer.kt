// Contenedor principal de inyección de dependencias para bases de datos y repositorios.
package com.example.turnofacil.data

import android.content.Context
import androidx.room.Room
import com.example.turnofacil.data.fake.FakeAppointmentRepository
import com.example.turnofacil.data.fake.FakeServiceRepository
import com.example.turnofacil.data.fake.FakeSettingsRepository
import com.example.turnofacil.data.local.LocalDataSource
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
            .build()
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
            onLocalChange = { SyncScheduler.scheduleSync(appContext) }
        )
    }

    val appointmentRepository: AppointmentRepository by lazy {
        if (useFakes) FakeAppointmentRepository(serviceRepository, settingsRepository)
        else AppointmentRepositoryImpl(
            localDataSource = localDataSource,
            remoteDataSource = remoteDataSource,
            settingsRepository = settingsRepository,
            onLocalChange = { SyncScheduler.scheduleSync(appContext) }
        )
    }

    val connectivityObserver: ConnectivityObserver by lazy {
        ConnectivityObserver(appContext)
    }
}
