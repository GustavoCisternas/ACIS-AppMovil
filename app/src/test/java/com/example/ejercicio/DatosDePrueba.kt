package com.example.ejercicio

import com.example.ejercicio.model.Rol
import com.example.ejercicio.model.Usuario
import com.example.ejercicio.util.Seguridad

// Crea un usuario de prueba con la contraseña ya convertida en hash
fun usuarioDePrueba(
    id: Long = 1,
    nombreUsuario: String = "juan",
    nombreCompleto: String = "Juan Pérez",
    correo: String = "juan@acis.cl",
    clave: String = "Clave123",
    rol: String = Rol.TECNICO,
    activo: Boolean = true,
    fechaConsentimiento: Long? = null
): Usuario {
    val sal = Seguridad.generarSal()
    return Usuario(
        id = id,
        nombreUsuario = nombreUsuario,
        nombreCompleto = nombreCompleto,
        correo = correo,
        claveHash = Seguridad.hash(clave, sal),
        sal = sal,
        rol = rol,
        activo = activo,
        fechaConsentimiento = fechaConsentimiento
    )
}