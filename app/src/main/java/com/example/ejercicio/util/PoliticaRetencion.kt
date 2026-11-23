package com.example.ejercicio.util

import android.content.Context

object PoliticaRetencion {
    private const val ARCHIVO = "politica_retencion"
    private const val CLAVE_DIAS = "dias"

    const val DIAS_POR_DEFECTO = 90
    val OPCIONES = listOf(30, 60, 90, 180)

    fun dias(context: Context): Int {
        val guardado = context
            .getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .getInt(CLAVE_DIAS, DIAS_POR_DEFECTO)
        // Si el valor guardado ya no es una opción válida, se usa el normal
        return if (guardado in OPCIONES) guardado else DIAS_POR_DEFECTO
    }

    fun guardar(context: Context, dias: Int) {
        context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .edit()
            .putInt(CLAVE_DIAS, dias)
            .apply()
    }
}