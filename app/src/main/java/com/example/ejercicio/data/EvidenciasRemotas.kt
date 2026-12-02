package com.example.ejercicio.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ejercicio.util.SesionUsuario
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class EvidenciaNuevaRemota(
    @SerialName("id_orden") val idOrden: Long,
    @SerialName("ruta_foto") val rutaFoto: String,
    val observaciones: String,
    @SerialName("fecha_creacion") val fechaCreacion: Long,
    @SerialName("subido_por") val subidoPor: String? = null
)

@Serializable
data class EvidenciaRemota(val id: Long)

class EvidenciasRemotasRepository {

    // Sube la foto al almacén y registra la evidencia en la tabla
    suspend fun subir(
        idOrden: Long,
        archivo: File,
        observaciones: String,
        fechaCreacion: Long
    ) {
        val cliente = SupabaseProvider.client
        val ruta = "orden_$idOrden/${fechaCreacion}_${archivo.name}"

        // upsert = true: si se reintenta, reemplaza el mismo archivo en vez de fallar
        cliente.storage.from("evidencias").upload(
            path = ruta,
            data = archivo.readBytes()
        ) {
            upsert = true
        }

        cliente.from("evidencias").insert(
            EvidenciaNuevaRemota(
                idOrden = idOrden,
                rutaFoto = ruta,
                observaciones = observaciones,
                fechaCreacion = fechaCreacion,
                subidoPor = SesionUsuario.usuarioActual
            )
        ) { select() }.decodeSingle<EvidenciaRemota>()
    }
}

// Evidencias guardadas en el celular que todavía no se suben
object EvidenciasPendientes {
    private const val ARCHIVO = "acis_sync"
    private const val CLAVE = "evidencias_pendientes"
    private var prefs: SharedPreferences? = null

    fun iniciar(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext
                .getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        }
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