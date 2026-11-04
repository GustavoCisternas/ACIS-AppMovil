package com.example.ejercicio

import androidx.compose.runtime.mutableStateMapOf

object OrdenesRepository {

    private val estados = mutableStateMapOf(
        "OT-001" to "Pendiente",
        "OT-002" to "En proceso",
        "OT-003" to "Completada"
    )

    fun obtenerEstado(idOrden: String): String {
        return estados[idOrden] ?: "Sin estado"
    }

    fun actualizarEstado(idOrden: String, nuevoEstado: String) {
        if (estados.containsKey(idOrden)) {
            estados[idOrden] = nuevoEstado
        }
    }
}
