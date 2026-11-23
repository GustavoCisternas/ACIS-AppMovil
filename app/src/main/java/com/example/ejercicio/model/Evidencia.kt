package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "evidencias",
    foreignKeys = [
        ForeignKey(
            entity = OrdenTrabajo::class,
            parentColumns = ["id"],
            childColumns = ["idOrden"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idOrden"])]
)
data class Evidencia(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val idOrden: Long,

    val fotoUri: String,

    val observaciones: String,

    val fechaCreacion: Long = System.currentTimeMillis()
)
