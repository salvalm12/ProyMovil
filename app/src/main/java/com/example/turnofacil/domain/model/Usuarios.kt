package com.example.turnofacil.domain.model

/** Usuarios finales, roles y permisos (RF12 autenticación, RF13 roles y permisos). */

enum class Rol { ADMIN, EMPLEADO, CLIENTE }

/** Cada acción protegida de la app. La UI y los repositorios preguntan por permisos, no por roles. */
enum class Permiso {
    VER_SERVICIOS,
    AGENDAR,
    VER_AGENDA_COMPLETA,
    VER_MIS_CITAS,
    CONFIRMAR_CITA,
    CANCELAR_CITA,
    REPROGRAMAR_CITA,
    ADMINISTRAR_SERVICIOS,
    ADMINISTRAR_USUARIOS,
    CONFIGURAR_HORARIO_Y_SYNC,
}

data class Usuario(
    val id: Long = 0,
    val nombre: String,
    val email: String,
    val rol: Rol,
    val activo: Boolean = true,
)

/** Matriz rol × permiso (tabla de RF13 en docs/requerimientos.md). */
fun Rol.permisos(): Set<Permiso> = when (this) {
    Rol.ADMIN -> Permiso.entries.toSet() - Permiso.VER_MIS_CITAS
    Rol.EMPLEADO -> setOf(
        Permiso.VER_SERVICIOS,
        Permiso.AGENDAR,
        Permiso.VER_AGENDA_COMPLETA,
        Permiso.CONFIRMAR_CITA,
        Permiso.CANCELAR_CITA,
        Permiso.REPROGRAMAR_CITA,
    )
    Rol.CLIENTE -> setOf(
        Permiso.VER_SERVICIOS,
        Permiso.AGENDAR,
        Permiso.VER_MIS_CITAS,
        Permiso.CANCELAR_CITA,
    )
}

fun Rol.puede(permiso: Permiso): Boolean = permiso in permisos()

fun Usuario.puede(permiso: Permiso): Boolean = activo && rol.puede(permiso)
