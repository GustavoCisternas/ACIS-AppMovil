package com.example.ejercicio.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.data.ResultadoUsuario
import com.example.ejercicio.data.UsuarioRepository
import com.example.ejercicio.model.Rol
import com.example.ejercicio.util.SesionUsuario
import com.example.ejercicio.util.ValidadorUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUi(
    val usuario: String = "",
    val clave: String = "",
    val error: String? = null,
    val mensaje: String? = null,
    val cargando: Boolean = false
)

data class ErroresRegistro(
    val nombreUsuario: String? = null,
    val nombreCompleto: String? = null,
    val correo: String? = null,
    val clave: String? = null,
    val confirmacion: String? = null
) {
    val hayErrores: Boolean
        get() = listOf(nombreUsuario, nombreCompleto, correo, clave, confirmacion)
            .any { it != null }
}

data class RegistroUi(
    val nombreUsuario: String = "",
    val nombreCompleto: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmacion: String = "",
    val rol: String = Rol.TECNICO,
    val errores: ErroresRegistro = ErroresRegistro(),
    val errorGeneral: String? = null,
    val cargando: Boolean = false
)

class AuthViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _login = MutableStateFlow(LoginUi())
    val login: StateFlow<LoginUi> = _login.asStateFlow()

    private val _registro = MutableStateFlow(RegistroUi())
    val registro: StateFlow<RegistroUi> = _registro.asStateFlow()

    // Crea el usuario "admin" la primera vez que se abre la app
    fun asegurarAdministrador() {
        viewModelScope.launch { repositorio.crearAdministradorInicial() }
    }

    // ---------- Login (HU-1) ----------
    fun onLoginUsuarioChange(valor: String) {
        _login.update { it.copy(usuario = valor, error = null, mensaje = null) }
    }

    fun onLoginClaveChange(valor: String) {
        _login.update { it.copy(clave = valor, error = null, mensaje = null) }
    }

    fun iniciarSesion(onExito: () -> Unit) {
        val actual = _login.value
        if (actual.cargando) return

        _login.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            when (val r = repositorio.iniciarSesion(actual.usuario, actual.clave)) {
                is ResultadoUsuario.Exito -> {
                    SesionUsuario.iniciarSesion(r.usuario)
                    _login.value = LoginUi()
                    onExito()
                }
                is ResultadoUsuario.Error -> {
                    _login.update { it.copy(cargando = false, error = r.mensaje) }
                }
            }
        }
    }

    // HU-2: cerrar sesión
    fun cerrarSesion() {
        SesionUsuario.cerrarSesion()
        _login.value = LoginUi()
    }

    // ---------- Registro (HU-64) ----------
    fun onRegistroNombreUsuarioChange(v: String) = _registro.update {
        it.copy(
            nombreUsuario = v, errorGeneral = null,
            errores = it.errores.copy(nombreUsuario = ValidadorUsuario.validarNombreUsuario(v))
        )
    }

    fun onRegistroNombreCompletoChange(v: String) = _registro.update {
        it.copy(
            nombreCompleto = v, errorGeneral = null,
            errores = it.errores.copy(nombreCompleto = ValidadorUsuario.validarNombreCompleto(v))
        )
    }

    fun onRegistroCorreoChange(v: String) = _registro.update {
        it.copy(
            correo = v, errorGeneral = null,
            errores = it.errores.copy(correo = ValidadorUsuario.validarCorreo(v))
        )
    }

    fun onRegistroClaveChange(v: String) = _registro.update {
        it.copy(
            clave = v, errorGeneral = null,
            errores = it.errores.copy(
                clave = ValidadorUsuario.validarClave(v),
                confirmacion = if (it.confirmacion.isNotEmpty())
                    ValidadorUsuario.validarConfirmacion(v, it.confirmacion)
                else it.errores.confirmacion
            )
        )
    }

    fun onRegistroConfirmacionChange(v: String) = _registro.update {
        it.copy(
            confirmacion = v, errorGeneral = null,
            errores = it.errores.copy(confirmacion = ValidadorUsuario.validarConfirmacion(it.clave, v))
        )
    }

    fun onRegistroRolChange(rol: String) {
        if (rol in Rol.registrables) _registro.update { it.copy(rol = rol) }
    }

    fun limpiarRegistro() {
        _registro.value = RegistroUi()
    }

    fun registrar(onExito: () -> Unit) {
        val f = _registro.value
        if (f.cargando) return

        val errores = ErroresRegistro(
            nombreUsuario = ValidadorUsuario.validarNombreUsuario(f.nombreUsuario),
            nombreCompleto = ValidadorUsuario.validarNombreCompleto(f.nombreCompleto),
            correo = ValidadorUsuario.validarCorreo(f.correo),
            clave = ValidadorUsuario.validarClave(f.clave),
            confirmacion = ValidadorUsuario.validarConfirmacion(f.clave, f.confirmacion)
        )
        if (errores.hayErrores) {
            _registro.update { it.copy(errores = errores) }
            return
        }

        _registro.update { it.copy(cargando = true, errorGeneral = null) }

        viewModelScope.launch {
            val r = repositorio.registrar(
                f.nombreUsuario, f.nombreCompleto, f.correo, f.clave, f.rol
            )
            when (r) {
                is ResultadoUsuario.Exito -> {
                    _login.value = LoginUi(
                        usuario = r.usuario.nombreUsuario,
                        mensaje = "Cuenta creada. Ahora inicia sesión."
                    )
                    _registro.value = RegistroUi()
                    onExito()
                }
                is ResultadoUsuario.Error -> {
                    _registro.update { it.copy(cargando = false, errorGeneral = r.mensaje) }
                }
            }
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val dao = AppDatabase.getDatabase(application).usuarioDao()
                    return AuthViewModel(UsuarioRepository(dao)) as T
                }
            }
    }
}