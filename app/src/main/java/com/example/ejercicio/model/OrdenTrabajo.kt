package com.example.ejercicio.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ordenes_trabajo")
data class OrdenTrabajo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cliente: String,
    val direccion: String,
    val tipo: String,
    val prioridad: String,
    val estado: String = "Pendiente",
    val tecnico: String,
    val descripcion: String,
    val diagnostico: String = "",
    val fechaCreacion: Long = System.currentTimeMillis(),
    val fotoUri: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val localId: Long? = null,
    val equipoId: Long? = null,
    val fechaProgramada: Long? = null,

    // HU-16: registro de asignacion
    val asignadoPor: String? = null,
    val fechaAsignacion: Long? = null,

    // HU-27: registro de intervencion
    @ColumnInfo(defaultValue = "''")
    val actividades: String = "",

    @ColumnInfo(defaultValue = "''")
    val materiales: String = "",

    // Registro de check-in
    val fechaCheckIn: Long? = null,
    val latitudCheckIn: Double? = null,
    val longitudCheckIn: Double? = null,

    // HU-28: registro de check-out
    val fechaCheckOut: Long? = null,
    val latitudCheckOut: Double? = null,
    val longitudCheckOut: Double? = null,

    // HU-28: duracion de la atencion
    val duracionAtencionMs: Long? = null,

    // HU-29: registro de visita no realizada
    val motivoNoRealizada: String? = null,
    val comentarioNoRealizada: String? = null,
    val fechaNoRealizada: Long? = null,
    val registradoNoRealizadaPor: String? = null,

    // HU-12 y HU-13: cuándo se cerró la OT (null = aún abierta)
    val fechaCierre: Long? = null
)