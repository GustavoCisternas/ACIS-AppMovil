package com.example.ejercicio.util

import com.example.ejercicio.model.Rol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorUsuarioTest {

    // ---------- Nombre de usuario ----------
    @Test
    fun `usuario vacio es obligatorio`() {
        assertEquals("El usuario es obligatorio", ValidadorUsuario.validarNombreUsuario("  "))
    }

    @Test
    fun `usuario muy corto es invalido`() {
        assertEquals(
            "Usa de 4 a 20 letras, números, punto o guion bajo",
            ValidadorUsuario.validarNombreUsuario("abc")
        )
    }

    @Test
    fun `usuario con espacios internos es invalido`() {
        assertEquals(
            "Usa de 4 a 20 letras, números, punto o guion bajo",
            ValidadorUsuario.validarNombreUsuario("juan perez")
        )
    }

    @Test
    fun `usuario valido no devuelve error`() {
        assertNull(ValidadorUsuario.validarNombreUsuario("juan.perez_1"))
    }

    // ---------- Nombre completo ----------
    @Test
    fun `nombre completo vacio es obligatorio`() {
        assertEquals("El nombre es obligatorio", ValidadorUsuario.validarNombreCompleto(""))
    }

    @Test
    fun `nombre completo de menos de 3 caracteres es invalido`() {
        assertEquals("Debe tener al menos 3 caracteres", ValidadorUsuario.validarNombreCompleto("Al"))
    }

    @Test
    fun `nombre completo de mas de 60 caracteres es invalido`() {
        assertEquals("Máximo 60 caracteres", ValidadorUsuario.validarNombreCompleto("a".repeat(61)))
    }

    @Test
    fun `nombre completo valido no devuelve error`() {
        assertNull(ValidadorUsuario.validarNombreCompleto("Ana Pérez"))
    }

    // ---------- Correo ----------
    @Test
    fun `correo vacio es obligatorio`() {
        assertEquals("El correo es obligatorio", ValidadorUsuario.validarCorreo(""))
    }

    @Test
    fun `correo sin arroba es invalido`() {
        assertEquals("Ingresa un correo válido", ValidadorUsuario.validarCorreo("correo.acis.cl"))
    }

    @Test
    fun `correo sin punto despues del dominio es invalido`() {
        assertEquals("Ingresa un correo válido", ValidadorUsuario.validarCorreo("ana@acis"))
    }

    @Test
    fun `correo valido no devuelve error`() {
        assertNull(ValidadorUsuario.validarCorreo("ana@acis.cl"))
    }

    // ---------- Contraseña ----------
    @Test
    fun `clave vacia es obligatoria`() {
        assertEquals("La contraseña es obligatoria", ValidadorUsuario.validarClave(""))
    }

    @Test
    fun `clave de menos de 8 caracteres es invalida`() {
        assertEquals("Debe tener al menos 8 caracteres", ValidadorUsuario.validarClave("abc123"))
    }

    @Test
    fun `clave sin letras es invalida`() {
        assertEquals("Debe incluir al menos una letra", ValidadorUsuario.validarClave("12345678"))
    }

    @Test
    fun `clave sin numeros es invalida`() {
        assertEquals("Debe incluir al menos un número", ValidadorUsuario.validarClave("abcdefgh"))
    }

    @Test
    fun `clave valida no devuelve error`() {
        assertNull(ValidadorUsuario.validarClave("Admin123"))
    }

    // ---------- Confirmación ----------
    @Test
    fun `confirmacion vacia pide repetir la clave`() {
        assertEquals("Repite la contraseña", ValidadorUsuario.validarConfirmacion("Clave123", ""))
    }

    @Test
    fun `confirmacion distinta es invalida`() {
        assertEquals(
            "Las contraseñas no coinciden",
            ValidadorUsuario.validarConfirmacion("Clave123", "Clave124")
        )
    }

    @Test
    fun `confirmacion igual no devuelve error`() {
        assertNull(ValidadorUsuario.validarConfirmacion("Clave123", "Clave123"))
    }

    // ---------- Rol ----------
    @Test
    fun `rol existente es valido`() {
        Rol.todos.forEach { assertNull(ValidadorUsuario.validarRol(it)) }
    }

    @Test
    fun `rol inexistente es invalido`() {
        assertEquals("Selecciona un perfil válido", ValidadorUsuario.validarRol("Invitado"))
    }
}