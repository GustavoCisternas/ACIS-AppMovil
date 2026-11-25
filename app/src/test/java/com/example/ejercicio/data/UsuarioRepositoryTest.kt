package com.example.ejercicio.data

import com.example.ejercicio.model.Rol
import com.example.ejercicio.model.Usuario
import com.example.ejercicio.usuarioDePrueba
import com.example.ejercicio.util.Seguridad
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UsuarioRepositoryTest {

    // DAO falso: si el repositorio llama algo que no preparamos, la prueba falla
    private lateinit var dao: UsuarioDao
    private lateinit var repositorio: UsuarioRepository

    @Before
    fun preparar() {
        dao = mockk()
        repositorio = UsuarioRepository(dao)
    }

    // ---------- Administrador inicial ----------
    @Test
    fun `crea el administrador inicial cuando no hay usuarios`() = runTest {
        val capturado = slot<Usuario>()
        coEvery { dao.contar() } returns 0
        coEvery { dao.insertar(capture(capturado)) } returns 1L

        repositorio.crearAdministradorInicial()

        assertEquals("admin", capturado.captured.nombreUsuario)
        assertEquals(Rol.ADMINISTRADOR, capturado.captured.rol)
        assertNotEquals("Admin123", capturado.captured.claveHash)
        assertTrue(
            Seguridad.coincide("Admin123", capturado.captured.sal, capturado.captured.claveHash)
        )
    }

    @Test
    fun `no crea el administrador si ya existen usuarios`() = runTest {
        coEvery { dao.contar() } returns 3

        repositorio.crearAdministradorInicial()

        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    // ---------- Inicio de sesión (HU-1) ----------
    @Test
    fun `iniciar sesion con datos correctos devuelve el usuario`() = runTest {
        val usuario = usuarioDePrueba()
        coEvery { dao.buscarPorNombre("juan") } returns usuario

        val r = repositorio.iniciarSesion("  JUAN ", "Clave123")

        assertTrue(r is ResultadoUsuario.Exito)
        assertEquals(usuario, (r as ResultadoUsuario.Exito).usuario)
    }

    @Test
    fun `iniciar sesion con clave incorrecta da un error generico`() = runTest {
        coEvery { dao.buscarPorNombre("juan") } returns usuarioDePrueba()

        val r = repositorio.iniciarSesion("juan", "ClaveMala1")

        assertEquals(
            "Usuario o contraseña incorrectos",
            (r as ResultadoUsuario.Error).mensaje
        )
    }

    @Test
    fun `iniciar sesion con usuario inexistente da el mismo error generico`() = runTest {
        coEvery { dao.buscarPorNombre("nadie") } returns null

        val r = repositorio.iniciarSesion("nadie", "Clave123")

        assertEquals(
            "Usuario o contraseña incorrectos",
            (r as ResultadoUsuario.Error).mensaje
        )
    }

    @Test
    fun `un usuario desactivado no puede iniciar sesion`() = runTest {
        coEvery { dao.buscarPorNombre("juan") } returns usuarioDePrueba(activo = false)

        val r = repositorio.iniciarSesion("juan", "Clave123")

        assertTrue(r is ResultadoUsuario.Error)
    }

    // ---------- Registro (HU-64 y HU-4) ----------
    @Test
    fun `registrar un usuario valido lo guarda con la clave en hash`() = runTest {
        val capturado = slot<Usuario>()
        coEvery { dao.buscarPorNombre("anita") } returns null
        coEvery { dao.buscarPorCorreo("anita@acis.cl") } returns null
        coEvery { dao.insertar(capture(capturado)) } returns 7L

        val r = repositorio.registrar(" anita ", " anita Pérez ", " anita@acis.cl ", "Clave123", Rol.TECNICO)

        val usuario = (r as ResultadoUsuario.Exito).usuario
        assertEquals(7L, usuario.id)
        assertEquals("anita", usuario.nombreUsuario)
        assertEquals("anita@acis.cl", usuario.correo)
        assertEquals("anita Pérez", usuario.nombreCompleto)
        assertNotEquals("Clave123", capturado.captured.claveHash)
        assertTrue(
            Seguridad.coincide("Clave123", capturado.captured.sal, capturado.captured.claveHash)
        )
    }

    @Test
    fun `registrar con un usuario repetido es rechazado`() = runTest {
        coEvery { dao.buscarPorNombre("anita") } returns usuarioDePrueba(nombreUsuario = "anita")

        val r = repositorio.registrar("anita", "anita Pérez", "anita@acis.cl", "Clave123", Rol.TECNICO)

        assertEquals("Ese nombre de usuario ya existe", (r as ResultadoUsuario.Error).mensaje)
        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    @Test
    fun `registrar con un correo repetido es rechazado`() = runTest {
        coEvery { dao.buscarPorNombre("anita") } returns null
        coEvery { dao.buscarPorCorreo("anita@acis.cl") } returns usuarioDePrueba(correo = "anita@acis.cl")

        val r = repositorio.registrar("anita", "anita Pérez", "anita@acis.cl", "Clave123", Rol.TECNICO)

        assertEquals("Ese correo ya está registrado", (r as ResultadoUsuario.Error).mensaje)
        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    @Test
    fun `registrar con datos invalidos no consulta la base`() = runTest {
        val r = repositorio.registrar("anita", "anita Pérez", "anita@acis.cl", "123", Rol.TECNICO)

        assertEquals("Debe tener al menos 8 caracteres", (r as ResultadoUsuario.Error).mensaje)
        coVerify(exactly = 0) { dao.buscarPorNombre(any()) }
    }

    // ---------- Recuperar contraseña (HU-63) ----------
    @Test
    fun `recuperar clave con usuario y correo correctos cambia la clave`() = runTest {
        val capturado = slot<Usuario>()
        coEvery { dao.buscarPorNombre("juan") } returns usuarioDePrueba()
        coEvery { dao.actualizar(capture(capturado)) } just Runs

        val r = repositorio.recuperarClave("juan", "JUAN@ACIS.CL", "NuevaClave9")

        assertTrue(r is ResultadoUsuario.Exito)
        assertTrue(
            Seguridad.coincide("NuevaClave9", capturado.captured.sal, capturado.captured.claveHash)
        )
        assertFalse(
            Seguridad.coincide("Clave123", capturado.captured.sal, capturado.captured.claveHash)
        )
    }

    @Test
    fun `recuperar clave con un correo distinto es rechazado`() = runTest {
        coEvery { dao.buscarPorNombre("juan") } returns usuarioDePrueba()

        val r = repositorio.recuperarClave("juan", "otro@acis.cl", "NuevaClave9")

        assertEquals("Los datos ingresados no coinciden", (r as ResultadoUsuario.Error).mensaje)
        coVerify(exactly = 0) { dao.actualizar(any()) }
    }

    @Test
    fun `recuperar clave de un usuario desactivado es rechazado`() = runTest {
        coEvery { dao.buscarPorNombre("juan") } returns usuarioDePrueba(activo = false)

        val r = repositorio.recuperarClave("juan", "juan@acis.cl", "NuevaClave9")

        assertTrue(r is ResultadoUsuario.Error)
    }

    @Test
    fun `recuperar clave con una clave nueva invalida no consulta la base`() = runTest {
        val r = repositorio.recuperarClave("juan", "juan@acis.cl", "sinnumeros")

        assertEquals("Debe incluir al menos un número", (r as ResultadoUsuario.Error).mensaje)
        coVerify(exactly = 0) { dao.buscarPorNombre(any()) }
    }

    // ---------- Perfil (HU-65) ----------
    @Test
    fun `actualizar perfil guarda el nombre y el correo normalizados`() = runTest {
        val actual = usuarioDePrueba(id = 1)
        coEvery { dao.buscarPorCorreo("nuevo@acis.cl") } returns null
        coEvery { dao.actualizar(any()) } just Runs

        val r = repositorio.actualizarPerfil(actual, "  Juan Pablo  ", "NUEVO@acis.cl")

        val usuario = (r as ResultadoUsuario.Exito).usuario
        assertEquals("Juan Pablo", usuario.nombreCompleto)
        assertEquals("nuevo@acis.cl", usuario.correo)
    }

    @Test
    fun `actualizar perfil con el correo de otro usuario es rechazado`() = runTest {
        val actual = usuarioDePrueba(id = 1)
        coEvery { dao.buscarPorCorreo("otro@acis.cl") } returns
                usuarioDePrueba(id = 99, correo = "otro@acis.cl")

        val r = repositorio.actualizarPerfil(actual, "Juan Pérez", "otro@acis.cl")

        assertEquals("Ese correo ya está registrado", (r as ResultadoUsuario.Error).mensaje)
        coVerify(exactly = 0) { dao.actualizar(any()) }
    }

    @Test
    fun `actualizar perfil conservando el propio correo es valido`() = runTest {
        val actual = usuarioDePrueba(id = 1)
        coEvery { dao.buscarPorCorreo("juan@acis.cl") } returns actual
        coEvery { dao.actualizar(any()) } just Runs

        val r = repositorio.actualizarPerfil(actual, "Juan Pablo", "juan@acis.cl")

        assertTrue(r is ResultadoUsuario.Exito)
    }

    @Test
    fun `actualizar perfil con nombre invalido es rechazado`() = runTest {
        val r = repositorio.actualizarPerfil(usuarioDePrueba(), "ab", "juan@acis.cl")

        assertEquals("Debe tener al menos 3 caracteres", (r as ResultadoUsuario.Error).mensaje)
    }

    // ---------- Gestión de usuarios (HU-4) ----------
    @Test
    fun `desactivar un usuario conserva sus datos y solo cambia el estado`() = runTest {
        val usuario = usuarioDePrueba()
        coEvery { dao.actualizar(any()) } just Runs

        repositorio.cambiarEstado(usuario, false)

        coVerify { dao.actualizar(usuario.copy(activo = false)) }
    }

    @Test
    fun `obtener todos devuelve la lista del DAO`() = runTest {
        val usuario = usuarioDePrueba()
        every { dao.obtenerTodos() } returns flowOf(listOf(usuario))

        assertEquals(listOf(usuario), repositorio.obtenerTodos().first())
    }

    // ---------- Consentimiento (HU-5) ----------
    @Test
    fun `registrar consentimiento guarda la fecha de aceptacion`() = runTest {
        val capturado = slot<Usuario>()
        coEvery { dao.buscarPorId(1) } returns usuarioDePrueba()
        coEvery { dao.actualizar(capture(capturado)) } just Runs

        val r = repositorio.registrarConsentimiento(1)

        assertTrue(r is ResultadoUsuario.Exito)
        assertNotNull(capturado.captured.fechaConsentimiento)
    }

    @Test
    fun `registrar consentimiento de un usuario inexistente da error`() = runTest {
        coEvery { dao.buscarPorId(5) } returns null

        val r = repositorio.registrarConsentimiento(5)

        assertEquals("No se encontró el usuario", (r as ResultadoUsuario.Error).mensaje)
    }

    @Test
    fun `obtener por id devuelve el usuario del DAO`() = runTest {
        val usuario = usuarioDePrueba()
        coEvery { dao.buscarPorId(1) } returns usuario

        assertEquals(usuario, repositorio.obtenerPorId(1))
    }
}