package com.example.ejercicio.util

import org.junit.Assert.*
import org.junit.Test
import org.junit.After

class SesionInactividadTest {

    @After
    fun limpiar() {
        SesionInactividad.cerradaPorInactividad = false
        SesionInactividad.registrarActividad()
    }

    @Test
    fun tiempoMaximoEsCincoMinutos() {
        assertEquals(300000L, SesionInactividad.TIEMPO_MAXIMO_MS)
    }

    @Test
    fun actividadRecienteNoExpira() {
        SesionInactividad.registrarActividad()
        assertFalse(SesionInactividad.haExpirado())
    }

    @Test
    fun registrarEstadoDeCierre() {
        SesionInactividad.cerradaPorInactividad = true
        assertTrue(SesionInactividad.cerradaPorInactividad)

        SesionInactividad.cerradaPorInactividad = false
        assertFalse(SesionInactividad.cerradaPorInactividad)
    }
}
