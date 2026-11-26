package com.example.ejercicio.util

import com.example.ejercicio.model.Rol
import com.example.ejercicio.model.Usuario

object SesionUsuario {

    // Nombre de usuario que inició sesión (lo usan asignar/reasignar OT)
    var usuarioActual: String? = null
        private set

    var idActual: Long? = null
        private set

    var nombreCompletoActual: String? = null
        private set

    var rolActual: String? = null
        private set

    var consentimientoPendiente: Boolean = false
        private set

    fun iniciarSesion(usuario: Usuario) {
        usuarioActual = usuario.nombreUsuario
        idActual = usuario.id
        nombreCompletoActual = usuario.nombreCompleto
        rolActual = usuario.rol
        consentimientoPendiente =
            usuario.rol == Rol.TECNICO && usuario.fechaConsentimiento == null
    }

    // Versión antigua: se elimina en el Paso 3
    fun iniciarSesion(usuario: String) {
        usuarioActual = usuario.trim()
    }

    fun cerrarSesion() {
        usuarioActual = null
        idActual = null
        nombreCompletoActual = null
        rolActual = null
    }

    fun consentimientoAceptado() {
        consentimientoPendiente = false
    }

    fun actualizarDatos(usuario: Usuario) {
        nombreCompletoActual = usuario.nombreCompleto
    }

    val esAdministrador get() = rolActual == Rol.ADMINISTRADOR
    val esJefe get() = rolActual == Rol.JEFE
    val esTecnico get() = rolActual == Rol.TECNICO
    val esCliente get() = rolActual == Rol.CLIENTE
}