package com.example.ejercicio.data

import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrdenRemota(
    val id: Long? = null,
    val cliente: String,
    val direccion: String,
    val tipo: String,
    val prioridad: String,
    val estado: String = "Pendiente",
    val tecnico: String,
    val descripcion: String,
    val diagnostico: String = "",
    @SerialName("fecha_creacion") val fechaCreacion: Long,
    val latitud: Double? = null,
    val longitud: Double? = null
)

class OrdenesRemotasRepository {
    private val tabla get() = SupabaseProvider.client.from("ordenes_trabajo")

    suspend fun listar(): List<OrdenRemota> =
        tabla.select().decodeList<OrdenRemota>()

    suspend fun crear(orden: OrdenRemota): OrdenRemota =
        tabla.insert(orden) { select() }.decodeSingle<OrdenRemota>()
}