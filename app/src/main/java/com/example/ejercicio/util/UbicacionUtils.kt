package com.example.ejercicio.util

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object UbicacionUtils {

    // Devuelve (latitud, longitud) o null si no se pudo obtener.
    // Hay que llamarla solo cuando el permiso ya está concedido.
    @SuppressLint("MissingPermission")
    suspend fun obtener(context: Context): Pair<Double, Double>? =
        suspendCancellableCoroutine { continuacion ->
            val cliente = LocationServices.getFusedLocationProviderClient(context)
            val cancelacion = CancellationTokenSource()

            cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancelacion.token)
                .addOnSuccessListener { ubicacion ->
                    continuacion.resume(
                        ubicacion?.let { Pair(it.latitude, it.longitude) }
                    )
                }
                .addOnFailureListener { continuacion.resume(null) }

            continuacion.invokeOnCancellation { cancelacion.cancel() }
        }
}