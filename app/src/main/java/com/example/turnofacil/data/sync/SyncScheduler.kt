package com.example.turnofacil.data.sync

/** Programador de tareas de sincronización en segundo plano con WorkManager. */

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.example.turnofacil.data.prefs.SettingsRepositoryImpl
import java.util.concurrent.TimeUnit

/**
 * - [scheduleSync]: se llama al iniciar la app y tras cada cambio local. Respeta el
 *   switch "Sincronización automática" de Configuración.
 * - [syncNow]: botón "Sincronizar ahora"; siempre encola una sincronización.
 * Ambas esperan a que haya red (NetworkType.CONNECTED).
 */
object SyncScheduler {

    private const val ONE_TIME_WORK = "TurnoFacilOneTimeSync"
    private const val PERIODIC_WORK = "TurnoFacilPeriodicSync"

    private val constraints: Constraints
        get() = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    fun scheduleSync(context: Context) {
        if (SettingsRepositoryImpl.isAutoSyncEnabled(context)) {
            syncNow(context)
            schedulePeriodic(context)
        } else {
            cancelPeriodic(context)
        }
    }

    fun syncNow(context: Context) {
        val syncRequest = OneTimeWorkRequest.Builder(SyncWorker::class.java)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            ONE_TIME_WORK,
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )
    }

    private fun schedulePeriodic(context: Context) {
        val periodicRequest = PeriodicWorkRequest.Builder(SyncWorker::class.java, 15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )
    }

    private fun cancelPeriodic(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK)
    }
}
