package com.example.ejercicio.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object SesionInactividad {

    // Para PROBAR déjalo en 15 segundos. Al terminar, cámbialo a 5 * 60 * 1000L
    const val TIEMPO_MAXIMO_MS = 5 * 60 * 1000L

    private var ultimaActividad = System.currentTimeMillis()

    var cerradaPorInactividad by mutableStateOf(false)

    fun registrarActividad() {
        ultimaActividad = System.currentTimeMillis()
    }

    fun haExpirado(): Boolean =
        System.currentTimeMillis() - ultimaActividad > TIEMPO_MAXIMO_MS
}