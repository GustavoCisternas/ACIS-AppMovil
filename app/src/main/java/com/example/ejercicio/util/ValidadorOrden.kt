package com.example.ejercicio.util

import com.example.ejercicio.model.ErroresOrden
import com.example.ejercicio.model.FormularioOrden

object ValidadorOrden {

    fun validarCliente(valor: String): String? = when {
        valor.isBlank() -> "El cliente es obligatorio"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        valor.trim().length > 100 -> "Máximo 100 caracteres"
        else -> null
    }

    fun validarDireccion(valor: String): String? = when {
        valor.isBlank() -> "La dirección es obligatoria"
        valor.trim().length < 5 -> "Ingresa una dirección más completa"
        valor.trim().length > 100 -> "Máximo 100 caracteres"
        else -> null
    }

    fun validarTecnico(valor: String): String? = when {
        valor.isBlank() -> "Debes asignar un técnico"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        else -> null
    }

    fun validarDescripcion(valor: String): String? = when {
        valor.isBlank() -> "La descripción es obligatoria"
        valor.trim().length < 10 -> "Describe el trabajo con al menos 10 caracteres"
        valor.trim().length > 200 -> "Máximo 200 caracteres"
        else -> null
    }

    fun validarDiagnostico(valor: String): String? = when {
        valor.isBlank() -> "El diagnóstico es obligatorio para cerrar la OT"
        valor.trim().length < 10 -> "Detalla el diagnóstico con al menos 10 caracteres"
        else -> null
    }


    fun validarLocal(localId: Long?): String? = when {
        localId == null || localId <= 0L -> "Debes seleccionar un local"
        else -> null
    }

    fun validarEquipo(equipoId: Long?): String? = when {
        equipoId == null || equipoId <= 0L -> "Debes seleccionar un equipo"
        else -> null
    }

    fun validarFechaProgramada(fecha: Long?): String? = when {
        fecha == null -> "Debes seleccionar una fecha para la OT"
        fecha <= 0L -> "La fecha seleccionada no es válida"
        else -> null
    }

    // HU-25: motivo obligatorio al rechazar una OT
    fun validarMotivoRechazo(valor: String): String? = when {
        valor.isBlank() -> "El motivo es obligatorio"
        valor.trim().length < 10 -> "Explica el motivo con al menos 10 caracteres"
        valor.trim().length > 200 -> "Máximo 200 caracteres"
        else -> null
    }


    // Revisa todos los campos de una vez (al presionar "Guardar")

    fun validarTodo(f: FormularioOrden): ErroresOrden = ErroresOrden(
        cliente = validarCliente(f.cliente),
        direccion = validarDireccion(f.direccion),
        tecnico = validarTecnico(f.tecnico),
        descripcion = validarDescripcion(f.descripcion),
        localId = validarLocal(f.localId),
        equipoId = validarEquipo(f.equipoId),
        fechaProgramada = validarFechaProgramada(f.fechaProgramada)
    )

}