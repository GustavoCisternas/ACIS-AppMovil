package com.example.ejercicio.util

object SesionUsuario {

    var usuarioActual: String? = null
        private set

    var rolActual: String? = null
        private set

    var idActual: Long? = null
        private set
    var nombreCompletoActual: String? = null
        private set

    fun iniciarSesion(
        usuario: String,
        rol: String,
        id: Long,
        nombreCompleto: String = usuario
    ) {
        usuarioActual = usuario.trim()
        rolActual = rol
        idActual = id
        nombreCompletoActual = nombreCompleto.trim()
    }

    fun cerrarSesion() {
        usuarioActual = null
        rolActual = null
        idActual = null
        nombreCompletoActual = null
    }
}
