package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// HU-15: técnicos que pueden recibir órdenes de trabajo
@Entity(tableName = "tecnicos")

data class Tecnico(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val activo: Boolean = true,
    val usuarioId: Long? = null
)
