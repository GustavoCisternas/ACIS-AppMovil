package com.example.ejercicio.util

object ValidadorGestion {

    fun validarNombre(valor: String, sujeto: String = "El nombre"): String? = when {
        valor.isBlank() -> "$sujeto es obligatorio"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        valor.trim().length > 50 -> "Máximo 50 caracteres"
        else -> null
    }

    fun validarDireccion(valor: String): String? = ValidadorOrden.validarDireccion(valor)

    fun validarAdministrador(valor: String): String? =
        validarNombre(valor, "El administrador")

    fun validarMarca(valor: String): String? = when {
        valor.isBlank() -> "La marca es obligatoria"
        valor.trim().length > 30 -> "Máximo 30 caracteres"
        else -> null
    }

    fun validarModelo(valor: String): String? = when {
        valor.isBlank() -> "El modelo es obligatorio"
        valor.trim().length > 30 -> "Máximo 30 caracteres"
        else -> null
    }

    fun validarTipo(valor: String?): String? =
        if (valor.isNullOrBlank()) "Selecciona un tipo de equipo" else null

    // Vacío es válido: significa "sin mantención registrada"
    fun validarUltimaMantencion(valor: String): String? {
        if (valor.isBlank()) return null
        if (!Regex("""\d{2}/\d{2}/\d{4}""").matches(valor.trim())) {
            return "Usa el formato dd/mm/aaaa"
        }
        val fecha = Fechas.parsear(valor) ?: return "La fecha no es válida"
        if (fecha > System.currentTimeMillis()) return "La fecha no puede ser futura"
        return null
    }
}