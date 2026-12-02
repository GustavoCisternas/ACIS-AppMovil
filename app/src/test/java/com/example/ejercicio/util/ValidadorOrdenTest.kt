package com.example.ejercicio.util

import org.junit.Assert.*
import org.junit.Test

class ValidadorOrdenTest {

    @Test
    fun validarCliente() {
        assertNull(ValidadorOrden.validarCliente("Cliente ACIS"))
        assertNotNull(ValidadorOrden.validarCliente(""))
        assertNotNull(ValidadorOrden.validarCliente("AB"))
    }

    @Test
    fun validarDireccion() {
        assertNull(ValidadorOrden.validarDireccion("Calle Prueba 123"))
        assertNotNull(ValidadorOrden.validarDireccion("ABC"))
    }

    @Test
    fun validarTecnico() {
        assertNull(ValidadorOrden.validarTecnico("Carlos"))
        assertNotNull(ValidadorOrden.validarTecnico(""))
    }

    @Test
    fun validarDescripcion() {
        assertNull(ValidadorOrden.validarDescripcion("Reparacion de equipo"))
        assertNotNull(ValidadorOrden.validarDescripcion("Corta"))
    }

    @Test
    fun validarDiagnostico() {
        assertNull(ValidadorOrden.validarDiagnostico("Falla en el compresor"))
        assertNotNull(ValidadorOrden.validarDiagnostico(""))
        assertNotNull(ValidadorOrden.validarDiagnostico("Falla"))
    }

    @Test
    fun validarLocal() {
        assertNull(ValidadorOrden.validarLocal(1L))
        assertNotNull(ValidadorOrden.validarLocal(null))
        assertNotNull(ValidadorOrden.validarLocal(0L))
    }

    @Test
    fun validarEquipo() {
        assertNull(ValidadorOrden.validarEquipo(1L))
        assertNotNull(ValidadorOrden.validarEquipo(null))
        assertNotNull(ValidadorOrden.validarEquipo(-1L))
    }

    @Test
    fun validarFechaProgramada() {
        assertNull(ValidadorOrden.validarFechaProgramada(1000L))
        assertNotNull(ValidadorOrden.validarFechaProgramada(null))
        assertNotNull(ValidadorOrden.validarFechaProgramada(0L))
    }
}
