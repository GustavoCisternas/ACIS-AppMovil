package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// EP-1: usuarios de la app, cada uno con un rol
@Entity(
    tableName = "usuarios",
    indices = [
        Index(value = ["nombreUsuario"], unique = true),
        Index(value = ["correo"], unique = true)
    ]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombreUsuario: String,
    val nombreCompleto: String,
    val correo: String,
    val claveHash: String,   // nunca la clave real
    val sal: String,
    val rol: String,
    val activo: Boolean = true,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val fechaConsentimiento: Long? = null   // HU-5: cuándo aceptó el tratamiento de datos
)

object Rol {
    const val ADMINISTRADOR = "Administrador"
    const val JEFE = "Jefe de mantenimiento"
    const val TECNICO = "Técnico"
    const val CLIENTE = "Cliente"

    val todos = listOf(ADMINISTRADOR, JEFE, TECNICO, CLIENTE)

    // Roles que una persona puede elegir al registrarse sola
    val registrables = listOf(TECNICO, CLIENTE)
}