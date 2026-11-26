
package com.example.ejercicio.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.viewmodel.OrdenViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ReprogramarOrdenScreen(
    navController: NavHostController,
    idOrden: Long
) {
    val ordenViewModel: OrdenViewModel = viewModel()
    val ordenes by ordenViewModel.ordenes.collectAsState()
    val orden = ordenes.find { it.id == idOrden }
    val context = LocalContext.current

    var nuevaPrioridad by remember(orden?.id) {
        mutableStateOf(orden?.prioridad ?: "Media")
    }
    var nuevaFecha by remember(orden?.id) {
        mutableStateOf(orden?.fechaProgramada)
    }
    var error by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }

    val formatoFecha = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-CL"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = { navController.popBackStack() }) {
            Text("← Volver")
        }

        Text(
            "Priorizar y reprogramar OT",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("OT-${idOrden.toString().padStart(3, '0')}")

        if (orden == null) {
            Text("No se encontró la orden de trabajo")
        } else {
            Text("Estado: ${orden.estado}")
            Text("Prioridad actual: ${orden.prioridad}")
            Text(
                "Fecha actual: " +
                        (orden.fechaProgramada?.let {
                            formatoFecha.format(Date(it))
                        } ?: "Sin fecha")
            )

            HorizontalDivider()

            Text(
                "Nueva prioridad",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Alta", "Media", "Baja").forEach { prioridad ->
                    FilterChip(
                        selected = nuevaPrioridad == prioridad,
                        onClick = {
                            nuevaPrioridad = prioridad
                            error = null
                        },
                        label = { Text(prioridad) }
                    )
                }
            }

            Text(
                "Nueva fecha programada",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedButton(
                onClick = {
                    val calendario = Calendar.getInstance()
                    nuevaFecha?.let {
                        calendario.timeInMillis = it
                    }

                    DatePickerDialog(
                        context,
                        { _, anio, mes, dia ->
                            val seleccion = Calendar.getInstance().apply {
                                set(anio, mes, dia, 12, 0, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            nuevaFecha = seleccion.timeInMillis
                            error = null
                        },
                        calendario.get(Calendar.YEAR),
                        calendario.get(Calendar.MONTH),
                        calendario.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cambiar fecha")
            }

            Text(
                "Fecha seleccionada: " +
                        (nuevaFecha?.let {
                            formatoFecha.format(Date(it))
                        } ?: "Sin fecha")
            )

            error?.let { mensaje ->
                Text(
                    mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }

            val hayCambios =
                nuevaPrioridad != orden.prioridad ||
                        nuevaFecha != orden.fechaProgramada

            Button(
                onClick = {
                    error = null
                    guardando = true

                    ordenViewModel.actualizarPlanificacion(
                        idOrden = idOrden,
                        nuevaPrioridad = nuevaPrioridad,
                        nuevaFecha = nuevaFecha,
                        onExito = {
                            guardando = false
                            navController.popBackStack()
                        },
                        onError = { mensaje ->
                            guardando = false
                            error = mensaje
                        }
                    )
                },
                enabled = !guardando && hayCambios,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (guardando) "Guardando..."
                    else "Guardar cambios"
                )
            }
        }
    }
}
