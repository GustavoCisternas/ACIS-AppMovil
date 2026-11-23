
package com.example.ejercicio.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Fechas {

    private fun formato() =
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale("es", "CL")
        ).apply {
            isLenient = false
        }

    // Función original: mostrar fecha
    fun formatear(millis: Long): String =
        formato().format(Date(millis))

    // Función original: convertir texto a fecha
    fun parsear(texto: String): Long? =
        try {
            formato().parse(texto.trim())?.time
        } catch (e: Exception) {
            null
        }

    // HU-16: obtener el rango del día local
    // a partir de una fecha del DatePicker (UTC)
    fun rangoDiaLocalDesdeUtc(
        fechaUtc: Long
    ): Pair<Long, Long> {

        val calendarioUtc = Calendar.getInstance(
            TimeZone.getTimeZone("UTC")
        ).apply {
            timeInMillis = fechaUtc
        }

        val inicioLocal = Calendar.getInstance().apply {
            clear()
            set(
                calendarioUtc.get(Calendar.YEAR),
                calendarioUtc.get(Calendar.MONTH),
                calendarioUtc.get(Calendar.DAY_OF_MONTH)
            )
        }

        val finLocal = (inicioLocal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }

        return Pair(
            inicioLocal.timeInMillis,
            finLocal.timeInMillis
        )
    }
}
