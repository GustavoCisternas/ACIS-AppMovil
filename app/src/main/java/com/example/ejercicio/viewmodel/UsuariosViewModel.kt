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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NuevoUsuarioUi(
    val nombreUsuario: String = "",
    val nombreCompleto: String = "",
    val correo: String = "",
    val clave: String = "",
    val rol: String = Rol.TECNICO,
    val errores: ErroresRegistro = ErroresRegistro(),
    val errorGeneral: String? = null,
    val cargando: Boolean = false
)

class UsuariosViewModel(
    private val repositorio: UsuarioRepository
) : ViewModel() {

    val usuarios: StateFlow<List<Usuario>> = repositorio.obtenerTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _form = MutableStateFlow(NuevoUsuarioUi())
    val form: StateFlow<NuevoUsuarioUi> = _form.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun onNombreUsuarioChange(v: String) = _form.update {
        it.copy(
            nombreUsuario = v, errorGeneral = null,
            errores = it.errores.copy(nombreUsuario = ValidadorUsuario.validarNombreUsuario(v))
        )
    }

    fun onNombreCompletoChange(v: String) = _form.update {
        it.copy(
            nombreCompleto = v, errorGeneral = null,
            errores = it.errores.copy(nombreCompleto = ValidadorUsuario.validarNombreCompleto(v))
        )
    }

    fun onCorreoChange(v: String) = _form.update {
        it.copy(
            correo = v, errorGeneral = null,
            errores = it.errores.copy(correo = ValidadorUsuario.validarCorreo(v))
        )
    }

    fun onClaveChange(v: String) = _form.update {
        it.copy(
            clave = v, errorGeneral = null,
            errores = it.errores.copy(clave = ValidadorUsuario.validarClave(v))
        )
    }

    fun onRolChange(rol: String) {
        if (rol in Rol.todos) _form.update { it.copy(rol = rol) }
    }

    fun limpiarFormulario() {
        _form.value = NuevoUsuarioUi()
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    // HU-4: crear un usuario asignándole un perfil
    fun crear(onExito: () -> Unit) {
        val f = _form.value
        if (f.cargando) return

        val errores = ErroresRegistro(
            nombreUsuario = ValidadorUsuario.validarNombreUsuario(f.nombreUsuario),
            nombreCompleto = ValidadorUsuario.validarNombreCompleto(f.nombreCompleto),
            correo = ValidadorUsuario.validarCorreo(f.correo),
            clave = ValidadorUsuario.validarClave(f.clave)
        )
        if (errores.hayErrores) {
            _form.update { it.copy(errores = errores) }
            return
        }

        _form.update { it.copy(cargando = true, errorGeneral = null) }

        viewModelScope.launch {
            val r = repositorio.registrar(
                f.nombreUsuario, f.nombreCompleto, f.correo, f.clave, f.rol
            )
            when (r) {
                is ResultadoUsuario.Exito -> {
                    _form.value = NuevoUsuarioUi()
                    _mensaje.value = "Usuario creado"
                    onExito()
                }
                is ResultadoUsuario.Error -> {
                    _form.update { it.copy(cargando = false, errorGeneral = r.mensaje) }
                }
            }
        }
    }

    // HU-4: desactivar o reactivar (el historial se conserva)
    fun cambiarEstado(usuario: Usuario, activo: Boolean) {
        if (!activo && usuario.id == SesionUsuario.idActual) {
            _mensaje.value = "No puedes desactivar tu propio usuario"
            return
        }
        viewModelScope.launch {
            repositorio.cambiarEstado(usuario, activo)
            _mensaje.value = if (activo) "Usuario activado" else "Usuario desactivado"
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val dao = AppDatabase.getDatabase(application).usuarioDao()
                    return UsuariosViewModel(UsuarioRepository(
                        dao,
                        AppDatabase.getDatabase(application).tecnicoDao()
                    )) as T
                }
            }
    }
}