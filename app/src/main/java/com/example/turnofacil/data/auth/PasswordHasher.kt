package com.example.turnofacil.data.auth

/** Hash de contraseñas con PBKDF2-HMAC-SHA256 y salt aleatorio por usuario. */

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

    private const val ALGORITMO = "PBKDF2WithHmacSHA256"
    private const val ITERACIONES = 120_000
    private const val LONGITUD_BITS = 256
    private const val BYTES_SALT = 16

    data class HashConSalt(val hash: String, val salt: String)

    /** Genera un salt nuevo y el hash de [password]. Dos llamadas con el mismo password dan hashes distintos. */
    fun hash(password: String): HashConSalt {
        val salt = ByteArray(BYTES_SALT).also { SecureRandom().nextBytes(it) }
        return HashConSalt(
            hash = codificar(derivar(password, salt)),
            salt = codificar(salt),
        )
    }

    /** Compara en tiempo constante para no filtrar información por tiempos de respuesta. */
    fun verificar(password: String, hashGuardado: String, saltGuardado: String): Boolean {
        val salt = try { Base64.getDecoder().decode(saltGuardado) } catch (e: IllegalArgumentException) { return false }
        val esperado = try { Base64.getDecoder().decode(hashGuardado) } catch (e: IllegalArgumentException) { return false }
        return MessageDigest.isEqual(derivar(password, salt), esperado)
    }

    private fun derivar(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERACIONES, LONGITUD_BITS)
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun codificar(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)
}
