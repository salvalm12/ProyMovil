package com.example.turnofacil.auth

import com.example.turnofacil.domain.model.Permiso
import com.example.turnofacil.domain.model.Rol
import com.example.turnofacil.domain.model.Usuario
import com.example.turnofacil.domain.model.puede
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermisosTest {

    @Test
    fun `admin puede administrar pero no tiene mis citas`() {
        assertTrue(Rol.ADMIN.puede(Permiso.ADMINISTRAR_SERVICIOS))
        assertTrue(Rol.ADMIN.puede(Permiso.ADMINISTRAR_USUARIOS))
        assertTrue(Rol.ADMIN.puede(Permiso.VER_AGENDA_COMPLETA))
        assertFalse(Rol.ADMIN.puede(Permiso.VER_MIS_CITAS))
    }

    @Test
    fun `empleado gestiona citas pero no administra`() {
        assertTrue(Rol.EMPLEADO.puede(Permiso.CONFIRMAR_CITA))
        assertTrue(Rol.EMPLEADO.puede(Permiso.REPROGRAMAR_CITA))
        assertFalse(Rol.EMPLEADO.puede(Permiso.ADMINISTRAR_SERVICIOS))
        assertFalse(Rol.EMPLEADO.puede(Permiso.ADMINISTRAR_USUARIOS))
        assertFalse(Rol.EMPLEADO.puede(Permiso.CONFIGURAR_HORARIO_Y_SYNC))
    }

    @Test
    fun `cliente solo agenda, ve y cancela sus citas`() {
        assertTrue(Rol.CLIENTE.puede(Permiso.AGENDAR))
        assertTrue(Rol.CLIENTE.puede(Permiso.VER_MIS_CITAS))
        assertTrue(Rol.CLIENTE.puede(Permiso.CANCELAR_CITA))
        assertFalse(Rol.CLIENTE.puede(Permiso.VER_AGENDA_COMPLETA))
        assertFalse(Rol.CLIENTE.puede(Permiso.CONFIRMAR_CITA))
        assertFalse(Rol.CLIENTE.puede(Permiso.REPROGRAMAR_CITA))
    }

    @Test
    fun `un usuario inactivo no puede nada`() {
        val inactivo = Usuario(1, "Ana", "ana@x.com", Rol.ADMIN, activo = false)
        Permiso.entries.forEach { assertFalse(inactivo.puede(it)) }
    }
}
