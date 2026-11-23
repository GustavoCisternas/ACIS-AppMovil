package com.example.ejercicio.util

import android.content.Context
import com.example.ejercicio.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// HU-6: elimina fotos y ubicaciones cuando se cumple el plazo de retención
object RetencionDatos {

    // Devuelve cuántos registros se anonimizaron
    suspend fun purgar(context: Context): Int = withContext(Dispatchers.IO) {
        val dias = PoliticaRetencion.dias(context)
        val limite = System.currentTimeMillis() - dias * 24L * 60L * 60L * 1000L
        val dao = AppDatabase.getDatabase(context).retencionDao()

        var total = 0

        // 1) Evidencias: se borra el archivo de la foto y se limpia la ruta
        dao.evidenciasVencidas(limite).forEach { evidencia ->
            File(evidencia.fotoUri).delete()
            dao.anonimizarEvidencia(evidencia.id)
            total++
        }

        // 2) Órdenes: se borran las fotos y luego foto y ubicación del registro
        dao.fotosDeOrdenesVencidas(limite).forEach { ruta ->
            File(ruta).delete()
        }
        total += dao.anonimizarOrdenes(limite)

        total
    }
}