package com.example.ejercicio.data

import android.content.Context
import android.content.SharedPreferences

// Órdenes con cambios locales que todavía no se suben a Supabase
object OrdenesPendientes {
    private const val ARCHIVO = "acis_sync"
    private const val CLAVE = "ordenes_pendientes"
    private var prefs: SharedPreferences? = null

    fun iniciar(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext
                .getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        }
        EvidenciasPendientes.iniciar(context)
    }

    @Synchronized
    fun obtener(): Set<Long> =
        prefs?.getStringSet(CLAVE, emptySet())
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet()

    @Synchronized
    fun agregar(id: Long) = guardar(obtener() + id)

    @Synchronized
    fun quitar(id: Long) = guardar(obtener() - id)

    private fun guardar(ids: Set<Long>) {
        prefs?.edit()
            ?.putStringSet(CLAVE, ids.map { it.toString() }.toSet())
            ?.apply()
    }
}