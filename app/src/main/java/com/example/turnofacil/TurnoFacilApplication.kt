package com.example.turnofacil

/** Clase de aplicación Android para inicializar dependencias y tareas en segundo plano. */

import android.app.Application
import com.example.turnofacil.data.AppContainer
import com.example.turnofacil.data.sync.SyncScheduler

class TurnoFacilApplication : Application() {

    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        SyncScheduler.scheduleSync(this)
    }
}
