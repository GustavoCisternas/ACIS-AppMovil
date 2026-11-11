package com.example.ejercicio.model

// Lo que el usuario escribe en el formulario de nueva OT
data class FormularioOrden(
    val cliente: String = "",
    val direccion: String = "",
    val tipo: String = "Preventivo",
    val prioridad: String = "Media",
    val tecnico: String = "",
    val descripcion: String = ""
)

// Un mensaje de error por campo (null significa "sin error")
data class ErroresOrden(
    val cliente: String? = null,
    val direccion: String? = null,
    val tecnico: String? = null,
    val descripcion: String? = null
) {
    fun esValido(): Boolean =
        cliente == null && direccion == null && tecnico == null && descripcion == null
}