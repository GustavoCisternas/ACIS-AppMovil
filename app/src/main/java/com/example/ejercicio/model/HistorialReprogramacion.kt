
package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "historial_reprogramaciones",
    foreignKeys = [
        ForeignKey(
            entity = OrdenTrabajo::class,
            parentColumns = ["id"],
            childColumns = ["ordenId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["ordenId"])]
)
data class HistorialReprogramacion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ordenId: Long,
    val prioridadAnterior: String,
    val prioridadNueva: String,
    val fechaAnterior: Long?,
    val fechaNueva: Long?,
    val modificadoPor: String,
    val fechaModificacion: Long = System.currentTimeMillis()
)
