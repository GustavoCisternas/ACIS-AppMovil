package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// HU-20: notificaciones dirigidas a usuarios de ACIS
@Entity(
    tableName = "notificaciones",
    indices = [Index(value = ["usuarioId"])]
)
data class Notificacion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val usuarioId: Long,
    val ordenId: Long,
    val titulo: String,
    val mensaje: String,
    val leida: Boolean = false,
    val fechaCreacion: Long = System.currentTimeMillis()
)
