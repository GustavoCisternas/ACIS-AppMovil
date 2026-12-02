package com.example.ejercicio.util

import org.junit.Assert.*
import org.junit.Test

class ValidadorGestionTest {

    @Test
    fun validarNombre() {
        assertNull(ValidadorGestion.validarNombre("Cliente ACIS"))
        assertNotNull(ValidadorGestion.validarNombre(""))
        assertNotNull(ValidadorGestion.validarNombre("AB"))
        assertNotNull(ValidadorGestion.validarNombre("A".repeat(51)))
    }

    @Test
    fun validarDireccion() {
        assertNull(ValidadorGestion.validarDireccion("Calle Prueba 123"))
        assertNotNull(ValidadorGestion.validarDireccion(""))
    }

    @Test
    fun validarAdministrador() {
        assertNull(ValidadorGestion.validarAdministrador("Juan Perez"))
        assertNotNull(ValidadorGestion.validarAdministrador(""))
    }

    @Test
    fun validarMarcaYModelo() {
        assertNull(ValidadorGestion.validarMarca("Samsung"))
        assertNull(ValidadorGestion.validarModelo("ABC123"))
        assertNotNull(ValidadorGestion.validarMarca(""))
        assertNotNull(ValidadorGestion.validarModelo(""))
        assertNotNull(ValidadorGestion.validarModelo("A".repeat(31)))
    }

    @Test
    fun validarTipoEquipo() {
        assertNull(ValidadorGestion.validarTipo("Refrigerador"))
        assertNotNull(ValidadorGestion.validarTipo(null))
        assertNotNull(ValidadorGestion.validarTipo(""))
    }

    @Test
    fun validarUltimaMantencion() {
        assertNull(ValidadorGestion.validarUltimaMantencion(""))
        assertNull(ValidadorGestion.validarUltimaMantencion("01/01/2020"))
        assertNotNull(ValidadorGestion.validarUltimaMantencion("31/02/2026"))
        assertNotNull(ValidadorGestion.validarUltimaMantencion("01/01/2099"))
        assertNotNull(ValidadorGestion.validarUltimaMantencion("2020-01-01"))
    }
}
