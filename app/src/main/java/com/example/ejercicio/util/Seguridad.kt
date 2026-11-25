package com.example.ejercicio.util

import java.security.MessageDigest
import java.security.SecureRandom

object Seguridad {

    fun generarSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(clave: String, sal: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((sal + clave).toByteArray(Charsets.UTF_8))
        return digest.toHex()
    }

    fun coincide(clave: String, sal: String, hashGuardado: String): Boolean =
        hash(clave, sal) == hashGuardado

    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(it) }
}