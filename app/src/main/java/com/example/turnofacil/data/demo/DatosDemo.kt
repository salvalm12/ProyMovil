package com.example.turnofacil.data.demo

/** Datos de demostración en memoria para pruebas y previsualizaciones de la UI. */

import com.example.turnofacil.domain.model.Addon
import com.example.turnofacil.domain.model.Appointment
import com.example.turnofacil.domain.model.AppointmentStatus
import com.example.turnofacil.domain.model.AttentionType
import com.example.turnofacil.domain.model.Service
import java.time.LocalDate
import java.time.LocalTime

object DatosDemo {

    val servicios: List<Service> = listOf(
        Service(id = 1, name = "Corte de cabello", price = 150.0, durationMin = 30),
        Service(id = 2, name = "Corte + barba", price = 220.0, durationMin = 45),
        Service(id = 3, name = "Diseño de ceja", price = 60.0, durationMin = 15),
        Service(id = 4, name = "Tinte", price = 380.0, durationMin = 60),
        Service(id = 5, name = "Tratamiento capilar", price = 250.0, durationMin = 40)
    )

    val adicionales: List<Addon> = listOf(
        Addon(id = 1, name = "Lavado", price = 50.0),
        Addon(id = 2, name = "Diseño de ceja", price = 60.0),
        Addon(id = 3, name = "Tratamiento", price = 100.0),
        Addon(id = 4, name = "Barba", price = 80.0)
    )

    val citas: List<Appointment> = listOf(
        Appointment(
            id = 1,
            service = servicios[0],
            addons = listOf(adicionales[0]),
            customerName = "Ana López",
            attentionType = AttentionType.IN_STORE,
            date = LocalDate.now(),
            time = LocalTime.of(9, 0),
            status = AppointmentStatus.CONFIRMED,
            totalPrice = 200.0
        ),
        Appointment(
            id = 2,
            service = servicios[1],
            addons = listOf(adicionales[1]),
            customerName = "Carlos Ramírez",
            attentionType = AttentionType.IN_STORE,
            date = LocalDate.now(),
            time = LocalTime.of(10, 30),
            status = AppointmentStatus.PENDING,
            totalPrice = 280.0
        )
    )

    fun servicioPorId(id: String): Service? {
        val idLong = id.toLongOrNull() ?: return null
        return servicios.firstOrNull { it.id == idLong }
    }

    fun citaPorId(id: String): Appointment? {
        val idLong = id.toLongOrNull() ?: return null
        return citas.firstOrNull { it.id == idLong }
    }

    val serviciosAdicionales: List<String>
        get() = adicionales.map { it.name }
}
