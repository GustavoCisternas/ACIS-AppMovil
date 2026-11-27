package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "historial_postergaciones_cancelaciones",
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
data class HistorialPostergacionCancelacion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ordenId: Long,
    val accion: String,
    val estadoAnterior: String,
    val estadoNuevo: String,
    val motivo: String,
    val realizadoPor: String,
    val fechaCambio: Long = System.currentTimeMillis()
)
