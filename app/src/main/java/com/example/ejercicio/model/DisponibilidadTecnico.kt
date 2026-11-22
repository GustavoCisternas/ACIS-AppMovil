package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// HU-15: disponibilidad de técnicos por fecha
@Entity(
    tableName = "disponibilidad_tecnicos",
    foreignKeys = [
        ForeignKey(
            entity = Tecnico::class,
            parentColumns = ["id"],
            childColumns = ["tecnicoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tecnicoId", "fecha"], unique = true)
    ]
)
data class DisponibilidadTecnico(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tecnicoId: Long,
    val fecha: Long,
    val disponible: Boolean = true,
    val motivo: String = ""
)
