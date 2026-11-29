package com.example.ejercicio.util

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * HU-7: pide un permiso explicando para qué se usa y, si la persona lo niega,
 * explica qué no podrá hacer y cómo habilitarlo.
 *
 * Devuelve una función: se le entrega la acción que necesita el permiso
 * (abrir la cámara, hacer check-in...) y solo se ejecuta si el permiso está concedido.
 */
@Composable
fun rememberPermisoConExplicacion(
    permiso: String,
    titulo: String,
    motivo: String,
    consecuenciaSiSeNiega: String
): (onConcedido: () -> Unit) -> Unit {
    val context = LocalContext.current
    var accionPendiente by remember { mutableStateOf<(() -> Unit)?>(null) }
    var mostrarExplicacion by remember { mutableStateOf(false) }
    var mostrarDenegado by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        val accion = accionPendiente
        accionPendiente = null
        if (concedido) {
            accion?.invoke()
        } else {
            mostrarDenegado = true
        }
    }

    // 1) Antes de pedir el permiso, se explica para qué se usa
    if (mostrarExplicacion) {
        AlertDialog(
            onDismissRequest = {
                mostrarExplicacion = false
                accionPendiente = null
            },
            title = { Text(titulo) },
            text = { Text(motivo) },
            confirmButton = {
                TextButton(onClick = {
                    mostrarExplicacion = false
                    launcher.launch(permiso)
                }) { Text("Continuar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    mostrarExplicacion = false
                    accionPendiente = null
                    mostrarDenegado = true
                }) { Text("Ahora no") }
            }
        )
    }

    // 2) Si se niega: qué no se podrá hacer y cómo habilitarlo
    if (mostrarDenegado) {
        AlertDialog(
            onDismissRequest = { mostrarDenegado = false },
            title = { Text("Permiso no autorizado") },
            text = {
                Text(
                    consecuenciaSiSeNiega +
                            "\n\nPuedes habilitarlo en Ajustes > Aplicaciones > ACIS > Permisos."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDenegado = false
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                    context.startActivity(intent)
                }) { Text("Abrir ajustes") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDenegado = false }) { Text("Cerrar") }
            }
        )
    }

    return { onConcedido ->
        val yaConcedido = ContextCompat.checkSelfPermission(context, permiso) ==
                PackageManager.PERMISSION_GRANTED
        if (yaConcedido) {
            onConcedido()
        } else {
            accionPendiente = onConcedido
            mostrarExplicacion = true
        }
    }
}

// Versión lista para usar al tomar fotos
@Composable
fun rememberPermisoCamara(): (onConcedido: () -> Unit) -> Unit =
    rememberPermisoConExplicacion(
        permiso = Manifest.permission.CAMERA,
        titulo = "Permiso de cámara",
        motivo = "ACIS usa la cámara para tomar las fotos de evidencia del mantenimiento " +
                "y asociarlas a la orden de trabajo.",
        consecuenciaSiSeNiega = "Sin este permiso no podrás registrar la fotografía de la evidencia."
    )

// HU-28: permiso de ubicacion para check-in y check-out
@Composable
fun rememberPermisoUbicacion(): (onConcedido: () -> Unit) -> Unit {

    val context = LocalContext.current

    var accionPendiente by remember {
        mutableStateOf<(() -> Unit)?>(null)
    }

    var mostrarExplicacion by remember {
        mutableStateOf(false)
    }

    var mostrarDenegado by remember {
        mutableStateOf(false)
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->

        val accion = accionPendiente
        accionPendiente = null

        val precisa = permisos[
            Manifest.permission.ACCESS_FINE_LOCATION
        ] == true

        if (precisa) {
            accion?.invoke()
        } else {
            mostrarDenegado = true
        }
    }

    if (mostrarExplicacion) {
        AlertDialog(
            onDismissRequest = {
                mostrarExplicacion = false
                accionPendiente = null
            },
            title = {
                Text("Permiso de ubicación")
            },
            text = {
                Text(
                    "ACIS utiliza tu ubicación únicamente " +
                            "al registrar el check-in y el check-out " +
                            "de una orden de trabajo."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarExplicacion = false

                    launcher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }) {
                    Text("Continuar")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    mostrarExplicacion = false
                    accionPendiente = null
                }) {
                    Text("Ahora no")
                }
            }
        )
    }

    if (mostrarDenegado) {
        AlertDialog(
            onDismissRequest = {
                mostrarDenegado = false
            },
            title = {
                Text("Ubicación precisa no autorizada")
            },
            text = {
                Text(
                    "Para registrar el check-in o check-out " +
                            "debes permitir el acceso a tu ubicación precisa."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDenegado = false

                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts(
                            "package",
                            context.packageName,
                            null
                        )
                    )

                    context.startActivity(intent)
                }) {
                    Text("Abrir ajustes")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    mostrarDenegado = false
                }) {
                    Text("Cerrar")
                }
            }
        )
    }

    return { onConcedido ->

        val permisoConcedido =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (permisoConcedido) {
            onConcedido()
        } else {
            accionPendiente = onConcedido
            mostrarExplicacion = true
        }
    }
}