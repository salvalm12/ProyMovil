package com.example.turnofacil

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
