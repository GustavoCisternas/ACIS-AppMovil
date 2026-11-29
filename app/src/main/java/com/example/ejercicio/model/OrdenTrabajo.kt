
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
    val materiales: String = ""
)
