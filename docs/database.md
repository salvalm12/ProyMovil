# Documentación de la Base de Datos Room — TurnoFácil

La base de datos local de TurnoFácil está construida sobre Room (SQLite) con exportación de esquema habilitada (`exportSchema = true`).

## Esquema de Tablas

1. **`service`**: Almacena el catálogo de servicios. La eliminación es lógica (`active = false`).
2. **`addon`**: Adicionales opcionales para las citas.
3. **`appointment`**: Citas agendadas por los clientes. Posee un índice sobre `(date, time)` para acelerar consultas de disponibilidad.
4. **`appointment_addon_cross_ref`**: Tabla intermedia N-M entre citas y adicionales.
5. **`notification`**: Notificaciones y recordatorios locales (RF10).
6. **`media`**: Archivos multimedia asociados a servicios o citas (RF11).
7. **`usuario`** (versión 2): Usuarios finales con rol `ADMIN`, `EMPLEADO` o `CLIENTE`. El email es único y la contraseña se guarda como hash PBKDF2-HMAC-SHA256 con salt aleatorio. `appointment.user_id` apunta al usuario que agendó (`ON DELETE SET NULL`).

### Migración 1 → 2
`data/local/Migraciones.kt` crea la tabla `usuario`, agrega `appointment.user_id` con su índice e inserta las cuentas de prueba. No se usa `fallbackToDestructiveMigration`, así que las citas existentes se conservan.

## Cobertura de Operaciones CRUD y Sincronización

- **Agregar**: `insertAppointment` y `saveService` guardan el estado local `PENDING_CREATE`.
- **Editar**: `updateAppointment` y `reschedule` actualizan fecha/hora y asignan `PENDING_UPDATE`.
- **Baja Lógica**: `softDelete` marca `active = false` en servicios para mantener el historial.
- **Transacciones de Horario**: `insertAppointment` ejecuta `withTransaction` verificando `countActiveAt(date, time) == 0`. En caso de traslape retorna `Result.Failure(AppError.SLOT_TAKEN)`.
- **Resolución de Conflictos**: `applyRemote` aplica *last-write-wins* comparando `updated_at`.
