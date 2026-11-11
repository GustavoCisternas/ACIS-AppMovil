package com.example.ejercicio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.model.ErroresOrden
import com.example.ejercicio.model.FormularioOrden
import com.example.ejercicio.model.OrdenTrabajo
import com.example.ejercicio.util.ValidadorOrden
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OrdenViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).ordenTrabajoDao()

    // Lista de órdenes: viene de la base de datos y se actualiza sola
    val ordenes: StateFlow<List<OrdenTrabajo>> = dao.obtenerTodas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---------- Formulario de nueva OT ----------
    private val _formulario = MutableStateFlow(FormularioOrden())
    val formulario: StateFlow<FormularioOrden> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(ErroresOrden())
    val errores: StateFlow<ErroresOrden> = _errores.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    fun onClienteChange(valor: String) {
        _formulario.update { it.copy(cliente = valor) }
        _errores.update { it.copy(cliente = ValidadorOrden.validarCliente(valor)) }
    }

    fun onDireccionChange(valor: String) {
        _formulario.update { it.copy(direccion = valor) }
        _errores.update { it.copy(direccion = ValidadorOrden.validarDireccion(valor)) }
    }

    fun onTecnicoChange(valor: String) {
        _formulario.update { it.copy(tecnico = valor) }
        _errores.update { it.copy(tecnico = ValidadorOrden.validarTecnico(valor)) }
    }

    fun onDescripcionChange(valor: String) {
        _formulario.update { it.copy(descripcion = valor) }
        _errores.update { it.copy(descripcion = ValidadorOrden.validarDescripcion(valor)) }
    }

    fun onTipoChange(valor: String) {
        _formulario.update { it.copy(tipo = valor) }
    }

    fun onPrioridadChange(valor: String) {
        _formulario.update { it.copy(prioridad = valor) }
    }

    // Valida todo; si está correcto, guarda en la base de datos
    fun guardarOrden(onExito: () -> Unit) {
        val resultado = ValidadorOrden.validarTodo(_formulario.value)
        _errores.value = resultado
        if (!resultado.esValido()) return

        viewModelScope.launch {
            _guardando.value = true
            val f = _formulario.value
            dao.insertar(
                OrdenTrabajo(
                    cliente = f.cliente.trim(),
                    direccion = f.direccion.trim(),
                    tipo = f.tipo,
                    prioridad = f.prioridad,
                    tecnico = f.tecnico.trim(),
                    descripcion = f.descripcion.trim()
                )
            )
            _formulario.value = FormularioOrden()
            _errores.value = ErroresOrden()
            _guardando.value = false
            onExito()
        }
    }

    // ---------- Detalle de una OT ----------
    fun obtenerOrden(id: Long): Flow<OrdenTrabajo?> = dao.obtenerPorId(id)

    fun cambiarEstado(orden: OrdenTrabajo, nuevoEstado: String) {
        viewModelScope.launch {
            dao.actualizar(orden.copy(estado = nuevoEstado))
        }
    }

    // ---------- Diagnóstico para cerrar la OT ----------
    private val _diagnostico = MutableStateFlow("")
    val diagnostico: StateFlow<String> = _diagnostico.asStateFlow()

    private val _errorDiagnostico = MutableStateFlow<String?>(null)
    val errorDiagnostico: StateFlow<String?> = _errorDiagnostico.asStateFlow()

    fun onDiagnosticoChange(valor: String) {
        _diagnostico.value = valor
        _errorDiagnostico.value = ValidadorOrden.validarDiagnostico(valor)
    }

    // No deja cerrar la OT si el diagnóstico no es válido
    fun finalizarOrden(orden: OrdenTrabajo, onExito: () -> Unit) {
        val error = ValidadorOrden.validarDiagnostico(_diagnostico.value)
        _errorDiagnostico.value = error
        if (error != null) return

        viewModelScope.launch {
            dao.actualizar(
                orden.copy(
                    estado = "Completada",
                    diagnostico = _diagnostico.value.trim()
                )
            )
            _diagnostico.value = ""
            onExito()
        }
    }
}