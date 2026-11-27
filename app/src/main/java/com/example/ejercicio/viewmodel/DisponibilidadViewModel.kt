package com.example.ejercicio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.model.Tecnico
import com.example.ejercicio.model.DisponibilidadTecnico
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DisponibilidadViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val dao = AppDatabase
        .getDatabase(application)
        .tecnicoDao()

    val tecnicos: StateFlow<List<Tecnico>> =
        dao.obtenerTecnicos().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun agregarTecnico(nombre: String) {
        val nombreLimpio = nombre.trim()

        if (nombreLimpio.isBlank()) return

        viewModelScope.launch {
            dao.insertarTecnico(
                Tecnico(nombre = nombreLimpio)
            )
        }
    }
    // HU-20: registrar un técnico vinculado a una cuenta de usuario
    fun agregarTecnicoVinculado(
        nombre: String,
        usuarioId: Long
    ) {
        val nombreLimpio = nombre.trim()

        if (nombreLimpio.isBlank() || usuarioId <= 0) return

        viewModelScope.launch {
            dao.insertarTecnico(
                Tecnico(
                    nombre = nombreLimpio,
                    usuarioId = usuarioId
                )
            )
        }
    }

    fun registrarDisponibilidad(
        tecnicoId: Long,
        fecha: Long,
        disponible: Boolean,
        motivo: String
    ) {
        val calendario = java.util.Calendar.getInstance().apply {
            timeInMillis = fecha
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }

        val fechaNormalizada = calendario.timeInMillis

        viewModelScope.launch {
            dao.guardarDisponibilidad(
                DisponibilidadTecnico(
                    tecnicoId = tecnicoId,
                    fecha = fechaNormalizada,
                    disponible = disponible,
                    motivo = motivo.trim()
                )
            )
        }
    }

    fun obtenerDisponibilidad(tecnicoId: Long) =
        dao.obtenerDisponibilidad(tecnicoId)


}
