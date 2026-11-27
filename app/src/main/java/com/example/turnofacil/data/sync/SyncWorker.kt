package com.example.turnofacil.data.sync

/** Worker de WorkManager para ejecutar la sincronización periódica de datos. */

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.turnofacil.TurnoFacilApplication

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? TurnoFacilApplication ?: return Result.failure()
        val container = app.container

        val resServices = container.serviceRepository.sync()
        val resAppointments = container.appointmentRepository.sync()

        return if (resServices is com.example.turnofacil.domain.model.Result.Success &&
            resAppointments is com.example.turnofacil.domain.model.Result.Success) {
            Result.success()
        } else {
            Result.retry()
        }
    }
}
