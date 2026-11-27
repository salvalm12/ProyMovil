package com.example.turnofacil.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.turnofacil.data.local.dao.AddonDao
import com.example.turnofacil.data.local.dao.AppointmentDao
import com.example.turnofacil.data.local.dao.MediaDao
import com.example.turnofacil.data.local.dao.NotificationDao
import com.example.turnofacil.data.local.dao.ServiceDao
import com.example.turnofacil.data.local.entity.AddonEntity
import com.example.turnofacil.data.local.entity.AppointmentAddonCrossRef
import com.example.turnofacil.data.local.entity.AppointmentEntity
import com.example.turnofacil.data.local.entity.MediaEntity
import com.example.turnofacil.data.local.entity.NotificationEntity
import com.example.turnofacil.data.local.entity.ServiceEntity
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.TipoNotificacion
import com.example.turnofacil.domain.model.TipoPropietarioMedia
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class TurnoDatabaseTest {

    private lateinit var db: TurnoDatabase
    private lateinit var serviceDao: ServiceDao
    private lateinit var addonDao: AddonDao
    private lateinit var appointmentDao: AppointmentDao
    private lateinit var notificationDao: NotificationDao
    private lateinit var mediaDao: MediaDao

    private val fecha = LocalDate.of(2026, 1, 15)
    private val ahora = 1_767_000_000_000L

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TurnoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        serviceDao = db.serviceDao()
        addonDao = db.addonDao()
        appointmentDao = db.appointmentDao()
        notificationDao = db.notificationDao()
        mediaDao = db.mediaDao()

        runBlocking {
            serviceDao.observeActive().first()
            serviceDao.observeAll().first()
            serviceDao.getById(0L)
            serviceDao.update(ServiceEntity(name = "warmup", price = 0.0, durationMin = 0))
            serviceDao.softDelete(0L, ahora)

            addonDao.observeActive().first()
            addonDao.observeAll().first()
            addonDao.getById(0L)
            addonDao.update(AddonEntity(name = "warmup", price = 0.0))
            addonDao.softDelete(0L)

            appointmentDao.observeByDate(fecha).first()
            appointmentDao.getById(0L)
            appointmentDao.updateStatus(0L, AppointmentStatus.PENDING, ahora)
            appointmentDao.reschedule(0L, fecha, LocalTime.parse("00:00"), ahora)
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test(timeout = 5_000)
    fun insert_y_consultar_servicio() = runBlocking {
        val id = serviceDao.insert(ServiceEntity(name = "Corte", price = 15.0, durationMin = 30))
        val servicio = serviceDao.getById(id)
        assertNotNull(servicio)
        assertEquals("Corte", servicio?.name)
        assertEquals(15.0, servicio?.price ?: 0.0, 0.001)
    }

    @Test(timeout = 5_000)
    fun insert_y_consultar_cita() = runBlocking {
        val serviceId = serviceDao.insert(ServiceEntity(name = "Barba", price = 10.0, durationMin = 20))
        val appEntity = AppointmentEntity(
            serviceId = serviceId,
            customerName = "Juan Perez",
            attentionType = AttentionType.IN_STORE,
            date = fecha,
            time = LocalTime.of(10, 0),
            status = AppointmentStatus.PENDING,
            totalPrice = 10.0
        )
        val appId = appointmentDao.insert(appEntity)
        val app = appointmentDao.getById(appId)
        assertNotNull(app)
        assertEquals("Juan Perez", app?.appointment?.customerName)
        assertEquals(AppointmentStatus.PENDING, app?.appointment?.status)
    }
}
