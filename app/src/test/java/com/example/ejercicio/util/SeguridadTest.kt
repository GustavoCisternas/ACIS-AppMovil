package com.example.ejercicio.util

import org.junit.Assert.*
import org.junit.Test

class SeguridadTest {

    @Test
    fun longitudYFormatoDeSal() {
        val sal = Seguridad.generarSal()
        assertEquals(32, sal.length)
        assertTrue(sal.matches(Regex("[0-9a-f]{32}")))
    }

    @Test
    fun salesDiferentes() {
        assertNotEquals(Seguridad.generarSal(), Seguridad.generarSal())
    }

    @Test
    fun hashTieneFormatoSha256() {
        val hash = Seguridad.hash("Clave123", "salPrueba")
        assertEquals(64, hash.length)
        assertTrue(hash.matches(Regex("[0-9a-f]{64}")))
    }

    @Test
    fun hashConsistente() {
        val primero = Seguridad.hash("Clave123", "salPrueba")
        val segundo = Seguridad.hash("Clave123", "salPrueba")
        assertEquals(primero, segundo)
        assertNotEquals(primero, Seguridad.hash("Clave123", "otraSal"))
    }

    @Test
    fun verificarContrasena() {
        val sal = Seguridad.generarSal()
        val hash = Seguridad.hash("Clave123", sal)

        assertTrue(Seguridad.coincide("Clave123", sal, hash))
        assertFalse(Seguridad.coincide("Incorrecta", sal, hash))
    }
}
