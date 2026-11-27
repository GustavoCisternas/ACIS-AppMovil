package com.example.ejercicio.util

object SesionUsuario {

    var usuarioActual: String? = null
        private set

    var rolActual: String? = null
        private set

    var idActual: Long? = null
        private set

    fun iniciarSesion(
        usuario: String,
        rol: String,
        id: Long
    ) {
        usuarioActual = usuario.trim()
        rolActual = rol
        idActual = id
    }

    fun cerrarSesion() {
        usuarioActual = null
        rolActual = null
        idActual = null
    }
}
