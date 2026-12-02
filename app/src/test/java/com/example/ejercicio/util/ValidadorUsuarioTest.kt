package com.example.ejercicio.util

import org.junit.Assert.*
import org.junit.Test
import com.example.ejercicio.model.Rol

class ValidadorUsuarioTest {

    @Test
    fun usuarioValido() {
        assertNull(ValidadorUsuario.validarNombreUsuario("tecnico3"))
    }

    @Test
    fun usuarioVacio() {
        assertNotNull(ValidadorUsuario.validarNombreUsuario(""))
    }

    @Test
    fun usuarioDemasiadoCorto() {
        assertNotNull(ValidadorUsuario.validarNombreUsuario("abc"))
    }

    @Test
    fun usuarioConCaracteresInvalidos() {
        assertNotNull(ValidadorUsuario.validarNombreUsuario("tec@nico"))
    }

    @Test
    fun nombreCompletoValido() {
        assertNull(ValidadorUsuario.validarNombreCompleto("Carlos Munoz"))
    }

    @Test
    fun correoValido() {
        assertNull(ValidadorUsuario.validarCorreo("tecnico@acis.cl"))
    }

    @Test
    fun correoInvalido() {
        assertNotNull(ValidadorUsuario.validarCorreo("tecnicoacis"))
    }

    @Test
    fun claveValida() {
        assertNull(ValidadorUsuario.validarClave("Tecnico123"))
    }

    @Test
    fun clavesInvalidas() {
        assertNotNull(ValidadorUsuario.validarClave("abc123"))
        assertNotNull(ValidadorUsuario.validarClave("abcdefgh"))
        assertNotNull(ValidadorUsuario.validarClave("12345678"))
    }

    @Test
    fun confirmacionYRol() {
        assertNull(ValidadorUsuario.validarConfirmacion("Clave123", "Clave123"))
        assertNotNull(ValidadorUsuario.validarConfirmacion("Clave123", "Otra1234"))
        assertNull(ValidadorUsuario.validarRol(Rol.TECNICO))
        assertNotNull(ValidadorUsuario.validarRol("Inexistente"))
    }
}
