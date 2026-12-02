package com.example.ejercicio.data

import com.example.ejercicio.model.OrdenTrabajo
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Una orden tal como viene de Supabase (todas las columnas)
@Serializable
data class OrdenRemota(
    val id: Long,
    val cliente: String? = null,
    val direccion: String? = null,
    val tipo: String? = null,
    val prioridad: String? = null,
    val estado: String? = null,
    val tecnico: String? = null,
    val descripcion: String? = null,
    val diagnostico: String? = null,
    @SerialName("fecha_creacion") val fechaCreacion: Long? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    @SerialName("local_id") val localId: Long? = null,
    @SerialName("equipo_id") val equipoId: Long? = null,
    @SerialName("fecha_programada") val fechaProgramada: Long? = null,
    @SerialName("asignado_por") val asignadoPor: String? = null,
    @SerialName("fecha_asignacion") val fechaAsignacion: Long? = null,
    val actividades: String? = null,
    val materiales: String? = null,
    @SerialName("fecha_check_in") val fechaCheckIn: Long? = null,
    @SerialName("latitud_check_in") val latitudCheckIn: Double? = null,
    @SerialName("longitud_check_in") val longitudCheckIn: Double? = null,
    @SerialName("fecha_check_out") val fechaCheckOut: Long? = null,
    @SerialName("latitud_check_out") val latitudCheckOut: Double? = null,
    @SerialName("longitud_check_out") val longitudCheckOut: Double? = null,
    @SerialName("duracion_atencion_ms") val duracionAtencionMs: Long? = null,
    @SerialName("motivo_no_realizada") val motivoNoRealizada: String? = null,
    @SerialName("comentario_no_realizada") val comentarioNoRealizada: String? = null,
    @SerialName("fecha_no_realizada") val fechaNoRealizada: Long? = null,
    @SerialName("registrado_no_realizada_por") val registradoNoRealizadaPor: String? = null,
    @SerialName("fecha_cierre") val fechaCierre: Long? = null
)

// Lo que se envía al crear una orden (sin id: lo asigna Supabase)
@Serializable
data class OrdenNuevaRemota(
    val cliente: String,
    val direccion: String,
    val tipo: String,
    val prioridad: String,
    val estado: String,
    val tecnico: String,
    val descripcion: String,
    @SerialName("fecha_creacion") val fechaCreacion: Long,
    @SerialName("local_id") val localId: Long?,
    @SerialName("equipo_id") val equipoId: Long?,
    @SerialName("fecha_programada") val fechaProgramada: Long?
)

// Convierte la orden de Supabase a la que usa Room
fun OrdenRemota.aLocal(): OrdenTrabajo = OrdenTrabajo(
    id = id,
    cliente = cliente ?: "",
    direccion = direccion ?: "",
    tipo = tipo ?: "",
    prioridad = prioridad ?: "",
    estado = estado ?: "Pendiente",
    tecnico = tecnico ?: "",
    descripcion = descripcion ?: "",
    diagnostico = diagnostico ?: "",
    fechaCreacion = fechaCreacion ?: System.currentTimeMillis(),
    latitud = latitud,
    longitud = longitud,
    localId = localId,
    equipoId = equipoId,
    fechaProgramada = fechaProgramada,
    asignadoPor = asignadoPor,
    fechaAsignacion = fechaAsignacion,
    actividades = actividades ?: "",
    materiales = materiales ?: "",
    fechaCheckIn = fechaCheckIn,
    latitudCheckIn = latitudCheckIn,
    longitudCheckIn = longitudCheckIn,
    fechaCheckOut = fechaCheckOut,
    latitudCheckOut = latitudCheckOut,
    longitudCheckOut = longitudCheckOut,
    duracionAtencionMs = duracionAtencionMs,
    motivoNoRealizada = motivoNoRealizada,
    comentarioNoRealizada = comentarioNoRealizada,
    fechaNoRealizada = fechaNoRealizada,
    registradoNoRealizadaPor = registradoNoRealizadaPor,
    fechaCierre = fechaCierre
)

class OrdenesRemotasRepository {
    private val tabla get() = SupabaseProvider.client.from("ordenes_trabajo")

    suspend fun listar(): List<OrdenRemota> =
        tabla.select().decodeList<OrdenRemota>()

    suspend fun crear(nueva: OrdenNuevaRemota): OrdenRemota =
        tabla.insert(nueva) { select() }.decodeSingle<OrdenRemota>()

    // Sube el estado actual de una orden a Supabase
    suspend fun actualizar(orden: OrdenTrabajo) {
        tabla.update(orden.aActualizacionRemota()) {
            filter { eq("id", orden.id) }
        }
    }
}

// Todo lo que se sube al actualizar una orden.
// Sin valores por defecto a propósito: así los campos vacíos viajan como NULL
// (necesario, por ejemplo, al reprogramar una visita "No realizada").
@Serializable
data class OrdenActualizacionRemota(
    val cliente: String,
    val direccion: String,
    val tipo: String,
    val prioridad: String,
    val estado: String,
    val tecnico: String,
    val descripcion: String,
    val diagnostico: String,
    val latitud: Double?,
    val longitud: Double?,
    @SerialName("local_id") val localId: Long?,
    @SerialName("equipo_id") val equipoId: Long?,
    @SerialName("fecha_programada") val fechaProgramada: Long?,
    @SerialName("asignado_por") val asignadoPor: String?,
    @SerialName("fecha_asignacion") val fechaAsignacion: Long?,
    val actividades: String,
    val materiales: String,
    @SerialName("fecha_check_in") val fechaCheckIn: Long?,
    @SerialName("latitud_check_in") val latitudCheckIn: Double?,
    @SerialName("longitud_check_in") val longitudCheckIn: Double?,
    @SerialName("fecha_check_out") val fechaCheckOut: Long?,
    @SerialName("latitud_check_out") val latitudCheckOut: Double?,
    @SerialName("longitud_check_out") val longitudCheckOut: Double?,
    @SerialName("duracion_atencion_ms") val duracionAtencionMs: Long?,
    @SerialName("motivo_no_realizada") val motivoNoRealizada: String?,
    @SerialName("comentario_no_realizada") val comentarioNoRealizada: String?,
    @SerialName("fecha_no_realizada") val fechaNoRealizada: Long?,
    @SerialName("registrado_no_realizada_por") val registradoNoRealizadaPor: String?,
    @SerialName("fecha_cierre") val fechaCierre: Long?
)

fun OrdenTrabajo.aActualizacionRemota() = OrdenActualizacionRemota(
    cliente = cliente,
    direccion = direccion,
    tipo = tipo,
    prioridad = prioridad,
    estado = estado,
    tecnico = tecnico,
    descripcion = descripcion,
    diagnostico = diagnostico,
    latitud = latitud,
    longitud = longitud,
    localId = localId,
    equipoId = equipoId,
    fechaProgramada = fechaProgramada,
    asignadoPor = asignadoPor,
    fechaAsignacion = fechaAsignacion,
    actividades = actividades,
    materiales = materiales,
    fechaCheckIn = fechaCheckIn,
    latitudCheckIn = latitudCheckIn,
    longitudCheckIn = longitudCheckIn,
    fechaCheckOut = fechaCheckOut,
    latitudCheckOut = latitudCheckOut,
    longitudCheckOut = longitudCheckOut,
    duracionAtencionMs = duracionAtencionMs,
    motivoNoRealizada = motivoNoRealizada,
    comentarioNoRealizada = comentarioNoRealizada,
    fechaNoRealizada = fechaNoRealizada,
    registradoNoRealizadaPor = registradoNoRealizadaPor,
    fechaCierre = fechaCierre
)