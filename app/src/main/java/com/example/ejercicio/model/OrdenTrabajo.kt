package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ordenes_trabajo")
data class OrdenTrabajo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cliente: String,
    val direccion: String,
    val tipo: String,          // "Preventivo" o "Correctivo"
    val prioridad: String,     // "Alta", "Media" o "Baja"
    val estado: String = "Pendiente", // "Pendiente", "En proceso" o "Completada"
    val tecnico: String,
    val descripcion: String,
    val diagnostico: String = "",
    val fechaCreacion: Long = System.currentTimeMillis(),
    val fotoUri: String? = null,       // la usaremos con la cámara
    val latitud: Double? = null,       // las usaremos con el GPS


    val longitud: Double? = null,
    val localId: Long? = null,
    val equipoId: Long? = null,
    val fechaProgramada: Long? = null,

// HU-16: registro de asignación de la orden
    val asignadoPor: String? = null,
    val fechaAsignacion: Long? = null,

    // HU-12 y HU-13: cuándo se cerró la orden
    val fechaCierre: Long? = null,

    // HU-24 / HU-25: respuesta del técnico
    val motivoRechazo: String? = null,
    val fechaRespuesta: Long? = null,

    // HU-26 / HU-28: check-in y check-out con ubicación
    val checkInFecha: Long? = null,
    val checkInLatitud: Double? = null,
    val checkInLongitud: Double? = null,
    val checkOutFecha: Long? = null,
    val checkOutLatitud: Double? = null,
    val checkOutLongitud: Double? = null
)