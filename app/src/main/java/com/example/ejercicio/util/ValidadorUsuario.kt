package com.example.ejercicio.util

import com.example.ejercicio.model.Rol

object ValidadorUsuario {

    private val regexUsuario = Regex("^[a-zA-Z0-9._]{4,20}$")
    private val regexCorreo = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun validarNombreUsuario(valor: String): String? = when {
        valor.isBlank() -> "El usuario es obligatorio"
        !regexUsuario.matches(valor.trim()) ->
            "Usa de 4 a 20 letras, números, punto o guion bajo"
        else -> null
    }

    fun validarNombreCompleto(valor: String): String? = when {
        valor.isBlank() -> "El nombre es obligatorio"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        valor.trim().length > 60 -> "Máximo 60 caracteres"
        else -> null
    }

    fun validarCorreo(valor: String): String? = when {
        valor.isBlank() -> "El correo es obligatorio"
        !regexCorreo.matches(valor.trim()) -> "Ingresa un correo válido"
        else -> null
    }

    fun validarClave(valor: String): String? = when {
        valor.isBlank() -> "La contraseña es obligatoria"
        valor.length < 8 -> "Debe tener al menos 8 caracteres"
        valor.none { it.isLetter() } -> "Debe incluir al menos una letra"
        valor.none { it.isDigit() } -> "Debe incluir al menos un número"
        else -> null
    }

    fun validarConfirmacion(clave: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Repite la contraseña"
        clave != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

    fun validarRol(valor: String): String? =
        if (valor in Rol.todos) null else "Selecciona un perfil válido"
}