package com.example.turnofacil.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.turnofacil.data.local.RoomLocalDataSource
import com.example.turnofacil.data.local.TurnoDatabase
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Result
import com.example.turnofacil.domain.model.Service
import com.example.turnofacil.domain.model.SyncState
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class RepositoriosRoomTest {

    private lateinit var db: TurnoDatabase
    private lateinit var localDataSource: RoomLocalDataSource

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TurnoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        localDataSource = RoomLocalDataSource(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test(timeout = 5_000)
    fun insertAppointment_y_validar_slot() = runBlocking {
        val serviceId = db.serviceDao().insert(
            com.example.turnofacil.data.local.entity.ServiceEntity(
                name = "Corte",
                price = 100.0,
                durationMin = 30
            )
        )

        val service = Service(id = serviceId, name = "Corte", price = 100.0, durationMin = 30)
        val date = LocalDate.now()
        val time = LocalTime.of(10, 0)

        val app = Appointment(
            service = service,
            customerName = "Juan Perez",
            attentionType = AttentionType.IN_STORE,
            date = date,
            time = time,
            status = AppointmentStatus.PENDING,
            totalPrice = 100.0
        )

        val res1 = localDataSource.insertAppointment(app, SyncState.PENDING_CREATE)
        assertTrue(res1 is Result.Success)

        val res2 = localDataSource.insertAppointment(app, SyncState.PENDING_CREATE)
        assertTrue(res2 is Result.Failure)
    }
}
