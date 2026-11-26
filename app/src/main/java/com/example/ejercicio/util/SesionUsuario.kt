package com.example.ejercicio.util

object SesionUsuario {

    // Usuario que inició sesión en ACIS
    var usuarioActual: String? = null
        private set

    fun iniciarSesion(usuario: String) {
        usuarioActual = usuario.trim()
    }

    fun cerrarSesion() {
        usuarioActual = null
    }
}
