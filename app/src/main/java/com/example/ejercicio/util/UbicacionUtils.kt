package com.example.ejercicio.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

object UbicacionUtils {

    @SuppressLint("MissingPermission")
    suspend fun obtenerUbicacion(
        context: Context
    ): Location? {

        val permiso = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        if (permiso != PackageManager.PERMISSION_GRANTED) {
            return null
        }

        val manager = context.getSystemService(
            Context.LOCATION_SERVICE
        ) as LocationManager

        if (!manager.isProviderEnabled(
                LocationManager.GPS_PROVIDER
            )
        ) {
            return null
        }

        return withTimeoutOrNull(20000L) {

            suspendCancellableCoroutine<Location?> { continuation ->

                val cancelacion = CancellationSignal()

                continuation.invokeOnCancellation {
                    cancelacion.cancel()
                }

                try {

                    LocationManagerCompat.getCurrentLocation(
                        manager,
                        LocationManager.GPS_PROVIDER,
                        cancelacion,
                        ContextCompat.getMainExecutor(context)
                    ) { ubicacion ->

                        if (continuation.isActive) {
                            continuation.resume(ubicacion)
                        }
                    }

                } catch (e: Exception) {

                    if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }
            }
        }
    }
}