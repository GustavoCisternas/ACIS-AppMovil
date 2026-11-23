
package com.example.ejercicio.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.viewmodel.DisponibilidadViewModel
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisponibilidadScreen(
    navController: NavHostController,
    viewModel: DisponibilidadViewModel = viewModel()
) {
    val tecnicos by viewModel.tecnicos.collectAsState()

    var nombreNuevo by remember { mutableStateOf("") }
    var tecnicoSeleccionadoId by remember {
        mutableStateOf<Long?>(null)
    }
    var fechaSeleccionada by remember {
        mutableStateOf<Long?>(null)
    }
    var disponible by remember { mutableStateOf(true) }
    var motivo by remember { mutableStateOf("") }
    var mostrarCalendario by remember {
        mutableStateOf(false)
    }

    // Registros guardados del técnico seleccionado
    val flujoDisponibilidad = remember(tecnicoSeleccionadoId) {
        tecnicoSeleccionadoId?.let {
            viewModel.obtenerDisponibilidad(it)
        } ?: flowOf(emptyList())
    }

    val registros by flujoDisponibilidad.collectAsState(
        initial = emptyList()
    )

    val registroDelDia = registros.firstOrNull {
        it.fecha == fechaSeleccionada
    }

    // Calendario Material 3
    val datePickerState = rememberDatePickerState()

    if (mostrarCalendario) {
        DatePickerDialog(
            onDismissRequest = {
                mostrarCalendario = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                                fechaUtc ->

                            // DatePicker utiliza fechas UTC.
                            // Convertimos el día seleccionado
                            // a medianoche en hora local.
                            val utc = Calendar.getInstance(
                                TimeZone.getTimeZone("UTC")
                            ).apply {
                                timeInMillis = fechaUtc
                            }

                            val local = Calendar.getInstance().apply {
                                clear()
                                set(
                                    utc.get(Calendar.YEAR),
                                    utc.get(Calendar.MONTH),
                                    utc.get(Calendar.DAY_OF_MONTH)
                                )
                            }

                            fechaSeleccionada = local.timeInMillis
                        }
                        mostrarCalendario = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarCalendario = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            TextButton(
                onClick = {
                    navController.popBackStack()
                }
            ) {
                Text("← Volver")
            }
        }

        item {
            Text(
                text = "Disponibilidad de técnicos",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            OutlinedTextField(
                value = nombreNuevo,
                onValueChange = { nombreNuevo = it },
                label = { Text("Nombre del técnico") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            Button(
                onClick = {
                    viewModel.agregarTecnico(nombreNuevo)
                    nombreNuevo = ""
                },
                enabled = nombreNuevo.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar técnico")
            }
        }

        item {
            Text(
                text = "Técnicos registrados",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (tecnicos.isEmpty()) {
            item {
                Text("Todavía no hay técnicos registrados.")
            }
        } else {
            items(tecnicos, key = { it.id }) { tecnico ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            tecnicoSeleccionadoId = tecnico.id
                            fechaSeleccionada = null
                            disponible = true
                            motivo = ""
                        },
                    colors = CardDefaults.elevatedCardColors(
                        containerColor =
                            if (tecnicoSeleccionadoId == tecnico.id)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = tecnico.nombre +
                                if (tecnicoSeleccionadoId == tecnico.id)
                                    " ✓"
                                else "",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        if (tecnicoSeleccionadoId != null) {

            item {
                HorizontalDivider()
            }

            item {
                Text(
                    text = "Registrar jornada o ausencia",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            item {
                OutlinedButton(
                    onClick = {
                        mostrarCalendario = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val fechaTexto = fechaSeleccionada?.let {
                        SimpleDateFormat(
                            "dd/MM/yyyy",
                            Locale.forLanguageTag("es-CL")
                        ).format(Date(it))
                    } ?: "Seleccionar fecha"

                    Text(fechaTexto)
                }
            }

            if (fechaSeleccionada != null) {

                item {
                    Text(
                        text = "Disponibilidad",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                item {
                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = disponible,
                            onClick = { disponible = true },
                            label = { Text("Disponible") }
                        )

                        FilterChip(
                            selected = !disponible,
                            onClick = { disponible = false },
                            label = { Text("No disponible") }
                        )
                    }
                }

                if (!disponible) {
                    item {
                        OutlinedTextField(
                            value = motivo,
                            onValueChange = { motivo = it },
                            label = {
                                Text("Motivo de ausencia")
                            },
                            placeholder = {
                                Text("Vacaciones, descanso, licencia...")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            tecnicoSeleccionadoId?.let { id ->
                                fechaSeleccionada?.let { fecha ->
                                    viewModel.registrarDisponibilidad(
                                        tecnicoId = id,
                                        fecha = fecha,
                                        disponible = disponible,
                                        motivo = if (disponible) "" else motivo
                                    )
                                }
                            }
                        },
                        enabled = disponible || motivo.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar disponibilidad")
                    }
                }

                if (registroDelDia != null) {
                    item {
                        Text(
                            text = if (registroDelDia.disponible)
                                "Registro guardado: Disponible"
                            else
                                "Registro guardado: No disponible",
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (registroDelDia.motivo.isNotBlank()) {
                            Text(
                                text = "Motivo: ${registroDelDia.motivo}"
                            )
                        }
                    }
                }
            }
        }
    }
}
