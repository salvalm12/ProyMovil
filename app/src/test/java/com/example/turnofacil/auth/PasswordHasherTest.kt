package com.example.turnofacil.auth

import com.example.turnofacil.data.auth.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `la misma contrasena se verifica y una distinta no`() {
        val guardado = PasswordHasher.hash("Admin123")

        assertTrue(PasswordHasher.verificar("Admin123", guardado.hash, guardado.salt))
        assertFalse(PasswordHasher.verificar("admin123", guardado.hash, guardado.salt))
    }

    @Test
    fun `dos hashes de la misma contrasena son distintos por el salt`() {
        val a = PasswordHasher.hash("Cliente123")
        val b = PasswordHasher.hash("Cliente123")

        assertNotEquals(a.salt, b.salt)
        assertNotEquals(a.hash, b.hash)
    }

    @Test
    fun `datos corruptos no se aceptan`() {
        assertFalse(PasswordHasher.verificar("Admin123", "no-es-base64!", "tampoco"))
    }
}
