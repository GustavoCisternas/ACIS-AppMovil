package com.example.ejercicio.util

import org.junit.Assert.*
import org.junit.Test

class PoliticaRetencionTest {

    @Test
    fun retencionPorDefecto() {
        assertEquals(90, PoliticaRetencion.DIAS_POR_DEFECTO)
    }

    @Test
    fun opcionesPermitidas() {
        assertEquals(
            listOf(30, 60, 90, 180),
            PoliticaRetencion.OPCIONES
        )
    }

    @Test
    fun valorPorDefectoEstaPermitido() {
        assertTrue(
            PoliticaRetencion.DIAS_POR_DEFECTO in
                PoliticaRetencion.OPCIONES
        )
    }
}
