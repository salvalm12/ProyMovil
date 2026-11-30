package com.example.turnofacil.data.local

/** Migraciones de Room. Nunca se usa fallbackToDestructiveMigration: los datos del usuario se conservan. */

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.turnofacil.data.auth.PasswordHasher
import com.example.turnofacil.domain.model.Rol

/** Versión 1 → 2: tabla `usuario` y columna `appointment.user_id` (RF12 y RF13). */
val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `usuario` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`nombre` TEXT NOT NULL, " +
                "`email` TEXT NOT NULL, " +
                "`password_hash` TEXT NOT NULL, " +
                "`salt` TEXT NOT NULL, " +
                "`rol` TEXT NOT NULL, " +
                "`activo` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL)"
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_usuario_email` ON `usuario` (`email`)")
        // SQLite permite agregar una columna con REFERENCES si su valor por defecto es NULL.
        db.execSQL(
            "ALTER TABLE `appointment` ADD COLUMN `user_id` INTEGER " +
                "REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_appointment_user_id` ON `appointment` (`user_id`)")
        insertarUsuariosIniciales(db)
    }
}

/**
 * Cuentas de ejemplo para la demo (se crean en instalaciones nuevas y al migrar):
 * admin@turnofacil.com / Admin123, empleado@turnofacil.com / Empleado123,
 * cliente@turnofacil.com / Cliente123.
 */
fun insertarUsuariosIniciales(db: SupportSQLiteDatabase) {
    val ahora = System.currentTimeMillis()
    listOf(
        Triple("Administrador", "admin@turnofacil.com", "Admin123") to Rol.ADMIN,
        Triple("Empleado Demo", "empleado@turnofacil.com", "Empleado123") to Rol.EMPLEADO,
        Triple("Cliente Demo", "cliente@turnofacil.com", "Cliente123") to Rol.CLIENTE,
    ).forEach { (datos, rol) ->
        val (nombre, email, password) = datos
        val credencial = PasswordHasher.hash(password)
        db.execSQL(
            "INSERT OR IGNORE INTO `usuario` (`nombre`, `email`, `password_hash`, `salt`, `rol`, `activo`, `updated_at`) " +
                "VALUES (?, ?, ?, ?, ?, 1, ?)",
            arrayOf<Any>(nombre, email, credencial.hash, credencial.salt, rol.name, ahora)
        )
    }
}
