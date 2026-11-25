package com.example.ejercicio.viewmodel

import com.example.ejercicio.MainDispatcherRule
import com.example.ejercicio.data.ResultadoUsuario
import com.example.ejercicio.data.UsuarioRepository
import com.example.ejercicio.model.Rol
import com.example.ejercicio.usuarioDePrueba
import com.example.ejercicio.util.SesionUsuario
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class UsuariosViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var repositorio: UsuarioRepository
    private lateinit var viewModel: UsuariosViewModel

    @Before
    fun preparar() {
        SesionUsuario.cerrarSesion()
        repositorio = mockk()
        every { repositorio.obtenerTodos() } returns flowOf(emptyList())
        viewModel = UsuariosViewModel(repositorio)
    }

    @After
    fun limpiar() {
        SesionUsuario.cerrarSesion()
    }

    @Test
    fun `el administrador puede elegir cualquier rol`() {
        viewModel.onRolChange(Rol.ADMINISTRADOR)
        assertEquals(Rol.ADMINISTRADOR, viewModel.form.value.rol)

        viewModel.onRolChange("Invitado")
        assertEquals(Rol.ADMINISTRADOR, viewModel.form.value.rol)
    }

    @Test
    fun `crear con el formulario vacio no llama al repositorio`() {
        var cerro = false

        viewModel.crear { cerro = true }

        assertFalse(cerro)
        assertTrue(viewModel.form.value.errores.hayErrores)
        coVerify(exactly = 0) { repositorio.registrar(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `crear un usuario valido avisa y limpia el formulario`() {
        coEvery {
            repositorio.registrar("jefe1", "Jefe Uno", "jefe@acis.cl", "Clave123", Rol.JEFE)
        } returns ResultadoUsuario.Exito(usuarioDePrueba(rol = Rol.JEFE))
        var cerro = false

        viewModel.onNombreUsuarioChange("jefe1")
        viewModel.onNombreCompletoChange("Jefe Uno")
        viewModel.onCorreoChange("jefe@acis.cl")
        viewModel.onClaveChange("Clave123")
        viewModel.onRolChange(Rol.JEFE)
        viewModel.crear { cerro = true }

        assertTrue(cerro)
        assertEquals("Usuario creado", viewModel.mensaje.value)
        assertEquals("", viewModel.form.value.nombreUsuario)
    }

    @Test
    fun `crear un usuario repetido muestra el error del repositorio`() {
        coEvery {
            repositorio.registrar(any(), any(), any(), any(), any())
        } returns ResultadoUsuario.Error("Ese nombre de usuario ya existe")

        viewModel.onNombreUsuarioChange("jefe1")
        viewModel.onNombreCompletoChange("Jefe Uno")
        viewModel.onCorreoChange("jefe@acis.cl")
        viewModel.onClaveChange("Clave123")
        viewModel.crear { }

        assertEquals("Ese nombre de usuario ya existe", viewModel.form.value.errorGeneral)
    }

    @Test
    fun `el administrador no puede desactivarse a si mismo`() {
        val admin = usuarioDePrueba(id = 1, rol = Rol.ADMINISTRADOR)
        SesionUsuario.iniciarSesion(admin)

        viewModel.cambiarEstado(admin, false)

        assertEquals("No puedes desactivar tu propio usuario", viewModel.mensaje.value)
        coVerify(exactly = 0) { repositorio.cambiarEstado(any(), any()) }
    }

    @Test
    fun `desactivar a otro usuario actualiza su estado`() {
        SesionUsuario.iniciarSesion(usuarioDePrueba(id = 1, rol = Rol.ADMINISTRADOR))
        val otro = usuarioDePrueba(id = 2, nombreUsuario = "otro")
        coEvery { repositorio.cambiarEstado(otro, false) } just Runs

        viewModel.cambiarEstado(otro, false)

        coVerify { repositorio.cambiarEstado(otro, false) }
        assertEquals("Usuario desactivado", viewModel.mensaje.value)
    }

    @Test
    fun `reactivar un usuario avisa que fue activado`() {
        val otro = usuarioDePrueba(id = 2, activo = false)
        coEvery { repositorio.cambiarEstado(otro, true) } just Runs

        viewModel.cambiarEstado(otro, true)

        assertEquals("Usuario activado", viewModel.mensaje.value)
    }

    @Test
    fun `limpiar mensaje borra el aviso`() {
        val admin = usuarioDePrueba(id = 1, rol = Rol.ADMINISTRADOR)
        SesionUsuario.iniciarSesion(admin)
        viewModel.cambiarEstado(admin, false)   // genera un mensaje

        viewModel.limpiarMensaje()

        assertEquals(null, viewModel.mensaje.value)
    }
}