package com.example.ejercicio.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Fechas {
    private fun formato() =
        SimpleDateFormat("dd/MM/yyyy", Locale("es", "CL")).apply { isLenient = false }

    fun formatear(millis: Long): String = formato().format(Date(millis))

    fun parsear(texto: String): Long? =
        try {
            formato().parse(texto.trim())?.time
        } catch (e: Exception) {
            null
        }
}