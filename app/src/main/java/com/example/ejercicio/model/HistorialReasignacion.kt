package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "historial_reasignaciones",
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
data class HistorialReasignacion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ordenId: Long,
    val tecnicoAnterior: String,
    val tecnicoNuevo: String,
    val reasignadoPor: String,
    val fechaReasignacion: Long = System.currentTimeMillis()
)
