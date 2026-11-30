package com.example.ejercicio.util

import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlin.math.abs

// HU-30: registro de horas confiables
object HoraConfiableUtils {

    private const val URL_SERVIDOR =
        "https://www.google.com/generate_204"

    private const val TOLERANCIA_MS = 120_000L

    private const val TIMEOUT_MS = 5_000

    suspend fun obtenerHoraConfiable(): Long =
        withContext(Dispatchers.IO) {

            val conexion = URL(URL_SERVIDOR)
                .openConnection() as HttpsURLConnection

            try {

                conexion.requestMethod = "GET"
                conexion.connectTimeout = TIMEOUT_MS
                conexion.readTimeout = TIMEOUT_MS
                conexion.useCaches = false
                conexion.instanceFollowRedirects = false

                conexion.setRequestProperty(
                    "Cache-Control",
                    "no-cache, no-store"
                )

                val inicio = SystemClock.elapsedRealtime()

                val codigoRespuesta = conexion.responseCode

                val tiempoRespuesta =
                    SystemClock.elapsedRealtime() - inicio

                check(codigoRespuesta in 200..299) {
                    "No se pudo verificar la hora del servidor."
                }

                check(tiempoRespuesta <= TIMEOUT_MS) {
                    "La conexión tardó demasiado. Intenta nuevamente."
                }

                val horaServidor = conexion.getHeaderFieldDate(
                    "Date",
                    -1L
                )

                check(horaServidor > 0L) {
                    "El servidor no proporcionó una hora válida."
                }

                val horaDispositivo =
                    System.currentTimeMillis()

                val diferencia = abs(
                    horaServidor - horaDispositivo
                )

                check(diferencia <= TOLERANCIA_MS) {
                    "La hora del dispositivo no coincide con " +
                            "la hora del servidor. Activa la fecha " +
                            "y hora automáticas en los ajustes."
                }

                // Se devuelve la hora externa, no la del dispositivo.
                horaServidor

            } finally {
                conexion.disconnect()
            }
        }
}