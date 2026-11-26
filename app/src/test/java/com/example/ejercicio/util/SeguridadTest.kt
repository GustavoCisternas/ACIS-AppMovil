package com.example.ejercicio.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeguridadTest {

    @Test
    fun `la sal generada tiene 32 caracteres hexadecimales`() {
        val sal = Seguridad.generarSal()

        assertEquals(32, sal.length)
        assertTrue(sal.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `dos sales generadas son distintas`() {
        assertNotEquals(Seguridad.generarSal(), Seguridad.generarSal())
    }

    @Test
    fun `el hash tiene 64 caracteres y es igual para la misma clave y sal`() {
        val h1 = Seguridad.hash("Clave123", "abc")
        val h2 = Seguridad.hash("Clave123", "abc")

        assertEquals(64, h1.length)
        assertEquals(h1, h2)
    }

    @Test
    fun `el hash cambia si cambia la sal`() {
        assertNotEquals(
            Seguridad.hash("Clave123", "sal1"),
            Seguridad.hash("Clave123", "sal2")
        )
    }

    @Test
    fun `el hash no contiene la clave en texto plano`() {
        assertFalse(Seguridad.hash("Clave123", "abc").contains("Clave123"))
    }

    @Test
    fun `coincide devuelve true con la clave correcta`() {
        val sal = Seguridad.generarSal()
        val hash = Seguridad.hash("Clave123", sal)

        assertTrue(Seguridad.coincide("Clave123", sal, hash))
    }

    @Test
    fun `coincide devuelve false con una clave incorrecta`() {
        val sal = Seguridad.generarSal()
        val hash = Seguridad.hash("Clave123", sal)

        assertFalse(Seguridad.coincide("Clave124", sal, hash))
    }
}