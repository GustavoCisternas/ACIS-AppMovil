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
import io.mockk.just
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private lateinit var repositorio: UsuarioRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun preparar() {
        SesionUsuario.cerrarSesion()
        repositorio = mockk()
        viewModel = AuthViewModel(repositorio)
    }

    @After
    fun limpiar() {
        SesionUsuario.cerrarSesion()
    }

    // ---------- Administrador inicial ----------
    @Test
    fun `asegurar administrador pide al repositorio crearlo`() {
        coEvery { repositorio.crearAdministradorInicial() } just Runs

        viewModel.asegurarAdministrador()

        coVerify { repositorio.crearAdministradorInicial() }
    }

    // ---------- Login (HU-1) ----------
    @Test
    fun `login exitoso guarda la sesion con su rol y navega`() {
        val usuario = usuarioDePrueba(rol = Rol.JEFE, fechaConsentimiento = null)
        coEvery { repositorio.iniciarSesion("juan", "Clave123") } returns
                ResultadoUsuario.Exito(usuario)
        var navego = false

        viewModel.onLoginUsuarioChange("juan")
        viewModel.onLoginClaveChange("Clave123")
        viewModel.iniciarSesion { navego = true }

        assertTrue(navego)
        assertEquals(Rol.JEFE, SesionUsuario.rolActual)
        assertEquals("", viewModel.login.value.clave)
    }

    @Test
    fun `login fallido muestra el error y no abre sesion`() {
        coEvery { repositorio.iniciarSesion("juan", "mala") } returns
                ResultadoUsuario.Error("Usuario o contraseña incorrectos")
        var navego = false

        viewModel.onLoginUsuarioChange("juan")
        viewModel.onLoginClaveChange("mala")
        viewModel.iniciarSesion { navego = true }

        assertFalse(navego)
        assertNull(SesionUsuario.rolActual)
        assertEquals("Usuario o contraseña incorrectos", viewModel.login.value.error)
        assertFalse(viewModel.login.value.cargando)
    }

    @Test
    fun `un tecnico que no ha aceptado queda con el consentimiento pendiente`() {
        val tecnico = usuarioDePrueba(rol = Rol.TECNICO, fechaConsentimiento = null)
        coEvery { repositorio.iniciarSesion("juan", "Clave123") } returns
                ResultadoUsuario.Exito(tecnico)

        viewModel.onLoginUsuarioChange("juan")
        viewModel.onLoginClaveChange("Clave123")
        viewModel.iniciarSesion { }

        assertTrue(SesionUsuario.consentimientoPendiente)
    }

    @Test
    fun `un jefe no queda con el consentimiento pendiente`() {
        val jefe = usuarioDePrueba(rol = Rol.JEFE)
        coEvery { repositorio.iniciarSesion("juan", "Clave123") } returns
                ResultadoUsuario.Exito(jefe)

        viewModel.onLoginUsuarioChange("juan")
        viewModel.onLoginClaveChange("Clave123")
        viewModel.iniciarSesion { }

        assertFalse(SesionUsuario.consentimientoPendiente)
    }

    @Test
    fun `escribir en el login borra el error anterior`() {
        coEvery { repositorio.iniciarSesion(any(), any()) } returns
                ResultadoUsuario.Error("Usuario o contraseña incorrectos")

        viewModel.onLoginUsuarioChange("juan")
        viewModel.onLoginClaveChange("mala")
        viewModel.iniciarSesion { }
        viewModel.onLoginClaveChange("otra")

        assertNull(viewModel.login.value.error)
    }

    // ---------- Cerrar sesión (HU-2) ----------
    @Test
    fun `cerrar sesion limpia la sesion y el formulario`() {
        SesionUsuario.iniciarSesion(usuarioDePrueba())
        viewModel.onLoginUsuarioChange("juan")

        viewModel.cerrarSesion()

        assertNull(SesionUsuario.rolActual)
        assertEquals("", viewModel.login.value.usuario)
    }

    // ---------- Registro (HU-64) ----------
    @Test
    fun `una clave debil marca error en el campo clave`() {
        viewModel.onRegistroClaveChange("abc")

        assertNotNull(viewModel.registro.value.errores.clave)
    }

    @Test
    fun `una clave valida no marca error`() {
        viewModel.onRegistroClaveChange("Clave123")

        assertNull(viewModel.registro.value.errores.clave)
    }

    @Test
    fun `cambiar la clave revalida la confirmacion ya escrita`() {
        viewModel.onRegistroClaveChange("Clave123")
        viewModel.onRegistroConfirmacionChange("Clave123")
        assertNull(viewModel.registro.value.errores.confirmacion)

        viewModel.onRegistroClaveChange("Clave456")

        assertEquals(
            "Las contraseñas no coinciden",
            viewModel.registro.value.errores.confirmacion
        )
    }

    @Test
    fun `solo se pueden elegir los roles permitidos al registrarse`() {
        viewModel.onRegistroRolChange(Rol.ADMINISTRADOR)
        assertEquals(Rol.TECNICO, viewModel.registro.value.rol)

        viewModel.onRegistroRolChange(Rol.CLIENTE)
        assertEquals(Rol.CLIENTE, viewModel.registro.value.rol)
    }

    @Test
    fun `registrar con el formulario vacio no llama al repositorio`() {
        var navego = false

        viewModel.registrar { navego = true }

        assertFalse(navego)
        assertTrue(viewModel.registro.value.errores.hayErrores)
        coVerify(exactly = 0) { repositorio.registrar(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `registro exitoso vuelve al login con un mensaje`() {
        val creado = usuarioDePrueba(nombreUsuario = "anita")
        coEvery {
            repositorio.registrar("anita", "anita Pérez", "anita@acis.cl", "Clave123", Rol.TECNICO)
        } returns ResultadoUsuario.Exito(creado)
        var navego = false

        llenarRegistro()
        viewModel.registrar { navego = true }

        assertTrue(navego)
        assertEquals("anita", viewModel.login.value.usuario)
        assertEquals("Cuenta creada. Ahora inicia sesión.", viewModel.login.value.mensaje)
        assertEquals("", viewModel.registro.value.nombreUsuario)
    }

    @Test
    fun `registro rechazado por el repositorio muestra el error`() {
        coEvery {
            repositorio.registrar(any(), any(), any(), any(), any())
        } returns ResultadoUsuario.Error("Ese nombre de usuario ya existe")
        var navego = false

        llenarRegistro()
        viewModel.registrar { navego = true }

        assertFalse(navego)
        assertEquals("Ese nombre de usuario ya existe", viewModel.registro.value.errorGeneral)
        assertFalse(viewModel.registro.value.cargando)
    }

    // ---------- Recuperar contraseña (HU-63) ----------
    @Test
    fun `recuperar clave exitoso vuelve al login con un mensaje`() {
        coEvery {
            repositorio.recuperarClave("juan", "juan@acis.cl", "NuevaClave9")
        } returns ResultadoUsuario.Exito(usuarioDePrueba())
        var navego = false

        llenarRecuperar()
        viewModel.recuperarClave { navego = true }

        assertTrue(navego)
        assertEquals(
            "Contraseña actualizada. Ingresa con la nueva.",
            viewModel.login.value.mensaje
        )
    }

    @Test
    fun `recuperar clave con datos que no coinciden muestra el error`() {
        coEvery {
            repositorio.recuperarClave(any(), any(), any())
        } returns ResultadoUsuario.Error("Los datos ingresados no coinciden")

        llenarRecuperar()
        viewModel.recuperarClave { }

        assertEquals(
            "Los datos ingresados no coinciden",
            viewModel.recuperar.value.errorGeneral
        )
    }

    @Test
    fun `recuperar clave con el formulario vacio no llama al repositorio`() {
        viewModel.recuperarClave { }

        assertTrue(viewModel.recuperar.value.errores.hayErrores)
        coVerify(exactly = 0) { repositorio.recuperarClave(any(), any(), any()) }
    }

    // ---------- Perfil (HU-65) ----------
    @Test
    fun `cargar perfil trae los datos del usuario en sesion`() {
        val usuario = usuarioDePrueba(id = 1)
        SesionUsuario.iniciarSesion(usuario)
        coEvery { repositorio.obtenerPorId(1) } returns usuario

        viewModel.cargarPerfil()

        assertEquals("Juan Pérez", viewModel.perfil.value.nombreCompleto)
        assertEquals("juan@acis.cl", viewModel.perfil.value.correo)
        assertEquals(Rol.TECNICO, viewModel.perfil.value.rol)
    }

    @Test
    fun `guardar perfil actualiza el nombre en la sesion`() {
        val usuario = usuarioDePrueba(id = 1)
        SesionUsuario.iniciarSesion(usuario)
        coEvery { repositorio.obtenerPorId(1) } returns usuario
        coEvery {
            repositorio.actualizarPerfil(usuario, "Juan Pablo", "juan@acis.cl")
        } returns ResultadoUsuario.Exito(usuario.copy(nombreCompleto = "Juan Pablo"))

        viewModel.cargarPerfil()
        viewModel.onPerfilNombreChange("Juan Pablo")
        viewModel.guardarPerfil()

        assertEquals("Perfil actualizado", viewModel.perfil.value.mensaje)
        assertEquals("Juan Pablo", SesionUsuario.nombreCompletoActual)
    }

    @Test
    fun `guardar perfil con datos invalidos no llama al repositorio`() {
        val usuario = usuarioDePrueba(id = 1)
        SesionUsuario.iniciarSesion(usuario)
        coEvery { repositorio.obtenerPorId(1) } returns usuario

        viewModel.cargarPerfil()
        viewModel.onPerfilCorreoChange("correo-malo")
        viewModel.guardarPerfil()

        assertNotNull(viewModel.perfil.value.errores.correo)
        coVerify(exactly = 0) { repositorio.actualizarPerfil(any(), any(), any()) }
    }

    // ---------- Consentimiento (HU-5) ----------
    @Test
    fun `aceptar el consentimiento lo quita como pendiente`() {
        val tecnico = usuarioDePrueba(id = 1, rol = Rol.TECNICO)
        SesionUsuario.iniciarSesion(tecnico)
        assertTrue(SesionUsuario.consentimientoPendiente)
        coEvery { repositorio.registrarConsentimiento(1) } returns
                ResultadoUsuario.Exito(tecnico.copy(fechaConsentimiento = 123L))
        var navego = false

        viewModel.aceptarConsentimiento { navego = true }

        assertTrue(navego)
        assertFalse(SesionUsuario.consentimientoPendiente)
    }

    @Test
    fun `si falla el registro del consentimiento sigue pendiente`() {
        SesionUsuario.iniciarSesion(usuarioDePrueba(id = 1, rol = Rol.TECNICO))
        coEvery { repositorio.registrarConsentimiento(1) } returns
                ResultadoUsuario.Error("No se encontró el usuario")
        var navego = false

        viewModel.aceptarConsentimiento { navego = true }

        assertFalse(navego)
        assertTrue(SesionUsuario.consentimientoPendiente)
        assertEquals("No se encontró el usuario", viewModel.errorConsentimiento.value)
    }

    // ---------- Apoyo ----------
    private fun llenarRegistro() {
        viewModel.onRegistroNombreUsuarioChange("anita")
        viewModel.onRegistroNombreCompletoChange("anita Pérez")
        viewModel.onRegistroCorreoChange("anita@acis.cl")
        viewModel.onRegistroClaveChange("Clave123")
        viewModel.onRegistroConfirmacionChange("Clave123")
    }

    private fun llenarRecuperar() {
        viewModel.onRecuperarUsuarioChange("juan")
        viewModel.onRecuperarCorreoChange("juan@acis.cl")
        viewModel.onRecuperarClaveChange("NuevaClave9")
        viewModel.onRecuperarConfirmacionChange("NuevaClave9")
    }
}