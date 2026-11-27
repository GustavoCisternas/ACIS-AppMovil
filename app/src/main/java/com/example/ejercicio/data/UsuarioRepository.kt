package com.example.ejercicio.data

import com.example.ejercicio.model.Rol
import com.example.ejercicio.model.Usuario
import com.example.ejercicio.util.Seguridad
import com.example.ejercicio.util.ValidadorUsuario
import kotlinx.coroutines.flow.Flow
import com.example.ejercicio.model.Tecnico

sealed class ResultadoUsuario {
    data class Exito(val usuario: Usuario) : ResultadoUsuario()
    data class Error(val mensaje: String) : ResultadoUsuario()
}

class UsuarioRepository(
    private val dao: UsuarioDao,
    private val tecnicoDao: TecnicoDao
) {

    // Si la tabla está vacía, crea el administrador inicial
    suspend fun crearAdministradorInicial() {
        if (dao.contar() > 0) return
        val sal = Seguridad.generarSal()
        dao.insertar(
            Usuario(
                nombreUsuario = "admin",
                nombreCompleto = "Administrador ACIS",
                correo = "admin@acis.cl",
                claveHash = Seguridad.hash("Admin123", sal),
                sal = sal,
                rol = Rol.ADMINISTRADOR
            )
        )
    }

    // HU-1: el mensaje de error no dice cuál de los datos falló
    suspend fun iniciarSesion(nombreUsuario: String, clave: String): ResultadoUsuario {
        val usuario = dao.buscarPorNombre(nombreUsuario.trim().lowercase())
        val valido = usuario != null && usuario.activo &&
                Seguridad.coincide(clave, usuario.sal, usuario.claveHash)

        return if (valido && usuario != null) ResultadoUsuario.Exito(usuario)
        else ResultadoUsuario.Error("Usuario o contraseña incorrectos")
    }

    // HU-64 (registro) y HU-4 (el administrador crea usuarios)
    suspend fun registrar(
        nombreUsuario: String,
        nombreCompleto: String,
        correo: String,
        clave: String,
        rol: String
    ): ResultadoUsuario {

        val error = ValidadorUsuario.validarNombreUsuario(nombreUsuario)
            ?: ValidadorUsuario.validarNombreCompleto(nombreCompleto)
            ?: ValidadorUsuario.validarCorreo(correo)
            ?: ValidadorUsuario.validarClave(clave)
            ?: ValidadorUsuario.validarRol(rol)
        if (error != null) return ResultadoUsuario.Error(error)

        val usuarioLimpio = nombreUsuario.trim().lowercase()
        val correoLimpio = correo.trim().lowercase()

        if (dao.buscarPorNombre(usuarioLimpio) != null)
            return ResultadoUsuario.Error("Ese nombre de usuario ya existe")
        if (dao.buscarPorCorreo(correoLimpio) != null)
            return ResultadoUsuario.Error("Ese correo ya está registrado")

        val sal = Seguridad.generarSal()
        val nuevo = Usuario(
            nombreUsuario = usuarioLimpio,
            nombreCompleto = nombreCompleto.trim(),
            correo = correoLimpio,
            claveHash = Seguridad.hash(clave, sal),
            sal = sal,
            rol = rol
        )
        val id = dao.insertar(nuevo)

        if (rol == Rol.TECNICO) {
            val tecnicoExistente = tecnicoDao.obtenerPorUsuarioId(id)

            if (tecnicoExistente == null) {
                tecnicoDao.insertarTecnico(
                    Tecnico(
                        nombre = nuevo.nombreCompleto,
                        usuarioId = id
                    )
                )
            }
        }

        return ResultadoUsuario.Exito(nuevo.copy(id = id))
    }

    // HU-63: recuperar contraseña verificando usuario y correo
    suspend fun recuperarClave(
        nombreUsuario: String,
        correo: String,
        nuevaClave: String
    ): ResultadoUsuario {

        val errorClave = ValidadorUsuario.validarClave(nuevaClave)
        if (errorClave != null) return ResultadoUsuario.Error(errorClave)

        val usuario = dao.buscarPorNombre(nombreUsuario.trim().lowercase())
        if (usuario == null || !usuario.activo ||
            !usuario.correo.equals(correo.trim(), ignoreCase = true)
        ) {
            return ResultadoUsuario.Error("Los datos ingresados no coinciden")
        }

        val sal = Seguridad.generarSal()
        val actualizado = usuario.copy(
            claveHash = Seguridad.hash(nuevaClave, sal),
            sal = sal
        )
        dao.actualizar(actualizado)
        return ResultadoUsuario.Exito(actualizado)
    }

    // HU-65: modificar perfil
    suspend fun actualizarPerfil(
        actual: Usuario,
        nombreCompleto: String,
        correo: String
    ): ResultadoUsuario {

        val error = ValidadorUsuario.validarNombreCompleto(nombreCompleto)
            ?: ValidadorUsuario.validarCorreo(correo)
        if (error != null) return ResultadoUsuario.Error(error)

        val correoLimpio = correo.trim().lowercase()
        val otro = dao.buscarPorCorreo(correoLimpio)
        if (otro != null && otro.id != actual.id)
            return ResultadoUsuario.Error("Ese correo ya está registrado")

        val actualizado = actual.copy(
            nombreCompleto = nombreCompleto.trim(),
            correo = correoLimpio
        )
        dao.actualizar(actualizado)
        return ResultadoUsuario.Exito(actualizado)
    }

    // HU-4: desactivar un usuario (su historial se conserva)
    suspend fun cambiarEstado(usuario: Usuario, activo: Boolean) {
        dao.actualizar(usuario.copy(activo = activo))
    }

    suspend fun obtenerPorId(id: Long): Usuario? = dao.buscarPorId(id)
    fun obtenerTodos(): Flow<List<Usuario>> = dao.obtenerTodos()

    // HU-5: deja constancia de que el usuario aceptó el tratamiento de sus datos
    suspend fun registrarConsentimiento(usuarioId: Long): ResultadoUsuario {
        val usuario = dao.buscarPorId(usuarioId)
            ?: return ResultadoUsuario.Error("No se encontró el usuario")

        val actualizado = usuario.copy(fechaConsentimiento = System.currentTimeMillis())
        dao.actualizar(actualizado)
        return ResultadoUsuario.Exito(actualizado)
    }
}