package com.example.ejercicio.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PerfilRemoto(
    val id: String,
    @SerialName("nombre_usuario") val nombreUsuario: String,
    @SerialName("nombre_completo") val nombreCompleto: String,
    val correo: String,
    val rol: String,
    val activo: Boolean = true,
    @SerialName("fecha_consentimiento") val fechaConsentimiento: Long? = null
)