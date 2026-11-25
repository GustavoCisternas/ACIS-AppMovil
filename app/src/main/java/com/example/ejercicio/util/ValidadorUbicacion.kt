package com.example.ejercicio.util

object ValidadorUbicacion {

    // Una coordenada GPS válida: latitud -90..90, longitud -180..180
    fun coordenadasValidas(latitud: Double, longitud: Double): Boolean =
        latitud in -90.0..90.0 &&
                longitud in -180.0..180.0 &&
                !(latitud == 0.0 && longitud == 0.0)
}