package com.example.ejercicio.data

import com.example.ejercicio.model.Rol
import com.example.ejercicio.model.Usuario
import com.example.ejercicio.util.Seguridad
import com.example.ejercicio.util.ValidadorUsuario
import kotlinx.coroutines.flow.Flow
import com.example.ejercicio.model.Tecnico

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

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

    // HU-1: ahora valida con Supabase Auth (el "nombreUsuario" recibido es el correo)
    suspend fun iniciarSesion(correo: String, clave: String): ResultadoUsuario {
        val auth = SupabaseProvider.client.auth
        return try {
            auth.signInWith(Email) {
                email = correo.trim().lowercase()
                password = clave
            }
            val uid = auth.currentUserOrNull()?.id
                ?: return ResultadoUsuario.Error("Usuario o contraseña incorrectos")

            val perfil = SupabaseProvider.client.from("perfiles")
                .select { filter { eq("id", uid) } }
                .decodeSingle<PerfilRemoto>()

            if (!perfil.activo) {
                auth.signOut()
                return ResultadoUsuario.Error("Usuario o contraseña incorrectos")
            }
            ResultadoUsuario.Exito(copiaLocal(perfil))
        } catch (e: RestException) {
            ResultadoUsuario.Error("Usuario o contraseña incorrectos")
        } catch (e: Exception) {
            ResultadoUsuario.Error("No se pudo conectar. Revisa tu internet.")
        }
    }

    // Guarda/actualiza el usuario en Room para que el resto de la app siga igual
    private suspend fun copiaLocal(p: PerfilRemoto): Usuario {
        val existente = dao.buscarPorNombre(p.nombreUsuario) ?: dao.buscarPorCorreo(p.correo)
        val usuario = if (existente == null) {
            val nuevo = Usuario(
                nombreUsuario = p.nombreUsuario,
                nombreCompleto = p.nombreCompleto,
                correo = p.correo,
                claveHash = "",   // la contraseña ya no se guarda en el celular
                sal = "",
                rol = p.rol,
                activo = p.activo,
                fechaConsentimiento = p.fechaConsentimiento
            )
            nuevo.copy(id = dao.insertar(nuevo))
        } else {
            existente.copy(
                nombreUsuario = p.nombreUsuario,
                nombreCompleto = p.nombreCompleto,
                correo = p.correo,
                rol = p.rol,
                activo = p.activo,
                fechaConsentimiento = existente.fechaConsentimiento ?: p.fechaConsentimiento
            ).also { dao.actualizar(it) }
        }

        if (usuario.rol == Rol.TECNICO && tecnicoDao.obtenerPorUsuarioId(usuario.id) == null) {
            tecnicoDao.insertarTecnico(Tecnico(nombre = usuario.nombreCompleto, usuarioId = usuario.id))
        }
        return usuario
    }

    // HU-64: registro en Supabase Auth (el trigger crea el perfil)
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
        val auth = SupabaseProvider.client.auth

        return try {
            auth.signUpWith(Email) {
                email = correoLimpio
                password = clave
                data = buildJsonObject {
                    put("nombre_usuario", usuarioLimpio)
                    put("nombre_completo", nombreCompleto.trim())
                    put("rol", rol)
                }
            }
            auth.signOut()   // igual que hoy: después del registro, la persona inicia sesión
            ResultadoUsuario.Exito(
                Usuario(
                    nombreUsuario = usuarioLimpio,
                    nombreCompleto = nombreCompleto.trim(),
                    correo = correoLimpio,
                    claveHash = "", sal = "", rol = rol
                )
            )
        } catch (e: RestException) {
            ResultadoUsuario.Error("No se pudo crear la cuenta. El usuario o el correo ya existen.")
        } catch (e: Exception) {
            ResultadoUsuario.Error("No se pudo conectar. Revisa tu internet.")
        }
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