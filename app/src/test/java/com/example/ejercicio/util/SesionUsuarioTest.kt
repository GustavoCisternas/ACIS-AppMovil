package com.example.ejercicio.util

import org.junit.Assert.*
import org.junit.Test
import org.junit.Before
import org.junit.After

class SesionUsuarioTest {

    @Before
    fun preparar() {
        SesionUsuario.cerrarSesion()
    }

    @After
    fun limpiar() {
        SesionUsuario.cerrarSesion()
    }

    @Test
    fun iniciarSesion() {
        SesionUsuario.iniciarSesion("tecnico3", "Tecnico", 3L)

        assertEquals("tecnico3", SesionUsuario.usuarioActual)
        assertEquals("Tecnico", SesionUsuario.rolActual)
        assertEquals(3L, SesionUsuario.idActual)
    }

    @Test
    fun eliminarEspacios() {
        SesionUsuario.iniciarSesion(" tecnico3 ", "Tecnico", 3L)

        assertEquals("tecnico3", SesionUsuario.usuarioActual)
    }

    @Test
    fun guardarNombreCompleto() {
        SesionUsuario.iniciarSesion(
            "tecnico3", "Tecnico", 3L, "Carlos Munoz"
        )

        assertEquals("Carlos Munoz", SesionUsuario.nombreCompletoActual)
    }

    @Test
    fun cerrarSesion() {
        SesionUsuario.iniciarSesion("admin", "Administrador", 1L)
        SesionUsuario.cerrarSesion()

        assertNull(SesionUsuario.usuarioActual)
        assertNull(SesionUsuario.rolActual)
        assertNull(SesionUsuario.idActual)
        assertNull(SesionUsuario.nombreCompletoActual)
    }
}
