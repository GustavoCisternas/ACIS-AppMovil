package com.example.ejercicio.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.data.ResultadoUsuario
import com.example.ejercicio.data.UsuarioRepository
import com.example.ejercicio.model.Rol
import com.example.ejercicio.model.Usuario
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

data class RecuperarUi(
    val usuario: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmacion: String = "",
    val errores: ErroresRegistro = ErroresRegistro(),
    val errorGeneral: String? = null,
    val cargando: Boolean = false
)

data class PerfilUi(
    val nombreUsuario: String = "",
    val rol: String = "",
    val nombreCompleto: String = "",
    val correo: String = "",
    val errores: ErroresRegistro = ErroresRegistro(),
    val errorGeneral: String? = null,
    val mensaje: String? = null,
    val cargando: Boolean = false
)

class AuthViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    private val _login = MutableStateFlow(LoginUi())
    val login: StateFlow<LoginUi> = _login.asStateFlow()

    private val _registro = MutableStateFlow(RegistroUi())
    val registro: StateFlow<RegistroUi> = _registro.asStateFlow()

    private val _recuperar = MutableStateFlow(RecuperarUi())
    val recuperar: StateFlow<RecuperarUi> = _recuperar.asStateFlow()

    private val _perfil = MutableStateFlow(PerfilUi())
    val perfil: StateFlow<PerfilUi> = _perfil.asStateFlow()

    private var usuarioPerfil: Usuario? = null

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

    fun iniciarSesion(onExito: (requiereConsentimiento: Boolean) -> Unit) {
        val actual = _login.value
        if (actual.cargando) return

        _login.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            when (val r = repositorio.iniciarSesion(actual.usuario, actual.clave)) {
                is ResultadoUsuario.Exito -> {
                    SesionUsuario.iniciarSesion(
                        usuario = r.usuario.nombreUsuario,
                        rol = r.usuario.rol,
                        id = r.usuario.id
                    )
                    _login.value = LoginUi()

                    // HU-5: el técnico debe aceptar el tratamiento de datos la primera vez
                    val requiere = r.usuario.rol == Rol.TECNICO &&
                            r.usuario.fechaConsentimiento == null
                    onExito(requiere)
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

    // ---------- Recuperar contraseña (HU-63) ----------
    fun onRecuperarUsuarioChange(v: String) = _recuperar.update {
        it.copy(
            usuario = v, errorGeneral = null,
            errores = it.errores.copy(nombreUsuario = ValidadorUsuario.validarNombreUsuario(v))
        )
    }

    fun onRecuperarCorreoChange(v: String) = _recuperar.update {
        it.copy(
            correo = v, errorGeneral = null,
            errores = it.errores.copy(correo = ValidadorUsuario.validarCorreo(v))
        )
    }

    fun onRecuperarClaveChange(v: String) = _recuperar.update {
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

    fun onRecuperarConfirmacionChange(v: String) = _recuperar.update {
        it.copy(
            confirmacion = v, errorGeneral = null,
            errores = it.errores.copy(confirmacion = ValidadorUsuario.validarConfirmacion(it.clave, v))
        )
    }

    fun limpiarRecuperar() {
        _recuperar.value = RecuperarUi()
    }

    fun recuperarClave(onExito: () -> Unit) {
        val f = _recuperar.value
        if (f.cargando) return

        val errores = ErroresRegistro(
            nombreUsuario = ValidadorUsuario.validarNombreUsuario(f.usuario),
            correo = ValidadorUsuario.validarCorreo(f.correo),
            clave = ValidadorUsuario.validarClave(f.clave),
            confirmacion = ValidadorUsuario.validarConfirmacion(f.clave, f.confirmacion)
        )
        if (errores.hayErrores) {
            _recuperar.update { it.copy(errores = errores) }
            return
        }

        _recuperar.update { it.copy(cargando = true, errorGeneral = null) }

        viewModelScope.launch {
            when (val r = repositorio.recuperarClave(f.usuario, f.correo, f.clave)) {
                is ResultadoUsuario.Exito -> {
                    _login.value = LoginUi(
                        usuario = r.usuario.nombreUsuario,
                        mensaje = "Contraseña actualizada. Ingresa con la nueva."
                    )
                    _recuperar.value = RecuperarUi()
                    onExito()
                }
                is ResultadoUsuario.Error -> {
                    _recuperar.update { it.copy(cargando = false, errorGeneral = r.mensaje) }
                }
            }
        }
    }

    // ---------- Perfil (HU-65) ----------
    fun cargarPerfil() {
        val id = SesionUsuario.idActual ?: return
        viewModelScope.launch {
            val u = repositorio.obtenerPorId(id) ?: return@launch
            usuarioPerfil = u
            _perfil.value = PerfilUi(
                nombreUsuario = u.nombreUsuario,
                rol = u.rol,
                nombreCompleto = u.nombreCompleto,
                correo = u.correo
            )
        }
    }

    fun onPerfilNombreChange(v: String) = _perfil.update {
        it.copy(
            nombreCompleto = v, errorGeneral = null, mensaje = null,
            errores = it.errores.copy(nombreCompleto = ValidadorUsuario.validarNombreCompleto(v))
        )
    }

    fun onPerfilCorreoChange(v: String) = _perfil.update {
        it.copy(
            correo = v, errorGeneral = null, mensaje = null,
            errores = it.errores.copy(correo = ValidadorUsuario.validarCorreo(v))
        )
    }

    fun guardarPerfil() {
        val actual = usuarioPerfil ?: return
        val f = _perfil.value
        if (f.cargando) return

        val errores = ErroresRegistro(
            nombreCompleto = ValidadorUsuario.validarNombreCompleto(f.nombreCompleto),
            correo = ValidadorUsuario.validarCorreo(f.correo)
        )
        if (errores.hayErrores) {
            _perfil.update { it.copy(errores = errores) }
            return
        }

        _perfil.update { it.copy(cargando = true, errorGeneral = null, mensaje = null) }

        viewModelScope.launch {
            when (val r = repositorio.actualizarPerfil(actual, f.nombreCompleto, f.correo)) {
                is ResultadoUsuario.Exito -> {
                    usuarioPerfil = r.usuario
                    _perfil.update {
                        it.copy(
                            cargando = false,
                            nombreCompleto = r.usuario.nombreCompleto,
                            correo = r.usuario.correo,
                            mensaje = "Perfil actualizado"
                        )
                    }
                }
                is ResultadoUsuario.Error -> {
                    _perfil.update { it.copy(cargando = false, errorGeneral = r.mensaje) }
                }
            }
        }
    }

    // ---------- Consentimiento de datos (HU-5) ----------
    private val _errorConsentimiento = MutableStateFlow<String?>(null)
    val errorConsentimiento: StateFlow<String?> = _errorConsentimiento.asStateFlow()

    fun aceptarConsentimiento(onExito: () -> Unit) {
        val id = SesionUsuario.idActual ?: return

        viewModelScope.launch {
            when (val r = repositorio.registrarConsentimiento(id)) {
                is ResultadoUsuario.Exito -> {
                    _errorConsentimiento.value = null
                    onExito()
                }
                is ResultadoUsuario.Error -> {
                    _errorConsentimiento.value = r.mensaje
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
                    return AuthViewModel(UsuarioRepository(
                        dao,
                        AppDatabase.getDatabase(application).tecnicoDao()
                    )) as T
                }
            }
    }
}