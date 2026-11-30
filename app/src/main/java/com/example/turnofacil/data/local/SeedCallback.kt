// Callback de Room para precargar datos iniciales de servicios y adicionales al crear la base de datos.
package com.example.turnofacil.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

class SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        val ahora = System.currentTimeMillis()

        db.execSQL(
            "INSERT INTO service (id, remote_id, name, price, duration_min, active, sync_state, updated_at) VALUES " +
            "(1, 'srv-1', 'Corte de cabello', 150.0, 30, 1, 'SYNCED', $ahora), " +
            "(2, 'srv-2', 'Corte + barba', 220.0, 45, 1, 'SYNCED', $ahora), " +
            "(3, 'srv-3', 'Diseño de ceja', 60.0, 15, 1, 'SYNCED', $ahora), " +
            "(4, 'srv-4', 'Tinte', 380.0, 60, 1, 'SYNCED', $ahora), " +
            "(5, 'srv-5', 'Tratamiento capilar', 250.0, 40, 1, 'SYNCED', $ahora)"
        )

        db.execSQL(
            "INSERT INTO addon (id, name, price, active) VALUES " +
            "(1, 'Lavado', 50.0, 1), " +
            "(2, 'Diseño de ceja', 60.0, 1), " +
            "(3, 'Tratamiento', 100.0, 1), " +
            "(4, 'Barba', 80.0, 1)"
        )

        insertarUsuariosIniciales(db)
    }
}
