package com.example.ejercicio.util

import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class FechasTest {

    @Test
    fun parsearFechaValida() {
        assertNotNull(Fechas.parsear("15/11/2026"))
    }

    @Test
    fun rechazarFechaInvalida() {
        assertNull(Fechas.parsear("31/02/2026"))
    }

    @Test
    fun formatearFecha() {
        val fecha = Fechas.parsear("15/11/2026")!!
        assertEquals("15/11/2026", Fechas.formatear(fecha))
    }

    @Test
    fun rangoDiaLocal() {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.NOVEMBER, 15)
        }

        val (inicio, fin) = Fechas.rangoDiaLocalDesdeUtc(utc.timeInMillis)

        val calendario = Calendar.getInstance().apply {
            timeInMillis = inicio
        }

        assertEquals(15, calendario.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, calendario.get(Calendar.HOUR_OF_DAY))

        calendario.add(Calendar.DAY_OF_MONTH, 1)
        assertEquals(calendario.timeInMillis, fin)
        assertTrue(fin > inicio)
    }
}
