package com.example.ejercicio.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.viewmodel.OrdenViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ejercicio.viewmodel.GestionViewModel
import com.example.ejercicio.model.Equipo
import kotlinx.coroutines.flow.flowOf

import com.example.ejercicio.model.Rol
import com.example.ejercicio.util.SesionUsuario


private val AzulDetalle = Color(0xFF163C64)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleOrdenScreen(
    navController: NavHostController,
    idOrden: String,
    viewModel: OrdenViewModel = viewModel()
) {
    val id = idOrden.toLongOrNull() ?: -1L
    val orden by remember(id) { viewModel.obtenerOrden(id) }.collectAsState(initial = null)
    val diagnostico by viewModel.diagnostico.collectAsState()
    val errorDiagnostico by viewModel.errorDiagnostico.collectAsState()
    var mensaje by remember { mutableStateOf("") }

    // HU-19: recuperar historial de postergaciones y cancelaciones
    val historialPlanificacion by remember(id) {
        viewModel.obtenerHistorialPlanificacion(id)
    }.collectAsState(initial = emptyList())


    var accionPlanificacion by remember { mutableStateOf<String?>(null) }
    var motivoPlanificacion by remember { mutableStateOf("") }
    var errorPlanificacion by remember { mutableStateOf<String?>(null) }
    var procesandoPlanificacion by remember { mutableStateOf(false) }


    val actual = orden
    val estado = actual?.estado ?: ""

    val gestion: GestionViewModel = viewModel()

    val flujoEquipos = remember(actual?.localId) {
        actual?.localId?.let { gestion.equipos(it) }
            ?: flowOf(emptyList<Equipo>())
    }

    val equipos by flujoEquipos.collectAsState(initial = emptyList())

    val equipoSeleccionado = equipos.firstOrNull {
        it.id == actual?.equipoId
    }
    // El color del estado cambia con una animación suave
    val colorEstado by animateColorAsState(
        targetValue = when (estado) {
            "Pendiente" -> Color(0xFFB7791F)
            "En proceso" -> Color(0xFF1976D2)
            else -> Color(0xFF228B55)
        },
        label = "colorEstado"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de orden") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulDetalle,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->

        if (actual == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F8FC))
                    .padding(paddingValues)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "OT-%03d".format(actual.id),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulDetalle
                )

                Text(
                    text = "Estado: $estado",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorEstado
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Información del servicio",
                            fontWeight = FontWeight.Bold,
                            color = AzulDetalle,
                            fontSize = 18.sp
                        )
                        Text("Cliente: ${actual.cliente}")
                        Text("Dirección: ${actual.direccion}")
                        Text("Tipo: ${actual.tipo}")
                        Text("Prioridad: ${actual.prioridad}")
                        Text("Técnico: ${actual.tecnico}")
                        // HU-16: información de la asignación
                        actual.asignadoPor?.let { usuario ->
                            Text("Asignado por: $usuario")
                        }

                        actual.fechaAsignacion?.let { fecha ->
                            val formatoAsignacion = SimpleDateFormat(
                                "dd/MM/yyyy HH:mm",
                                Locale.forLanguageTag("es-CL")
                            )

                            Text(
                                "Fecha de asignación: ${
                                    formatoAsignacion.format(Date(fecha))
                                }"
                            )
                        }
                        equipoSeleccionado?.let { equipo ->
                            Text(
                                "Equipo: ${equipo.tipo} - ${equipo.marca} ${equipo.modelo}"
                            )
                        }

                        actual.fechaProgramada?.let { fecha ->
                            val formatoFecha = SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale.forLanguageTag("es-CL")
                            ).apply {
                                timeZone = java.util.TimeZone.getTimeZone("UTC")
                            }

                            Text(
                                "Fecha programada: ${formatoFecha.format(Date(fecha))}"
                            )
                        }

                        Text(
                            "Creada: " + SimpleDateFormat(
                                "dd/MM/yyyy HH:mm",
                                Locale.forLanguageTag("es-CL")
                            ).format(Date(actual.fechaCreacion))
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Descripción del trabajo",
                            fontWeight = FontWeight.Bold,
                            color = AzulDetalle,
                            fontSize = 18.sp
                        )
                        Text(actual.descripcion)
                    }
                }
                // HU-23: mostrar ubicacion del local
                if (SesionUsuario.rolActual == Rol.TECNICO) {
                    MapaLocal(
                        direccion = actual.direccion,
                        nombreLocal = actual.cliente
                    )
                }

                // Aparece solo cuando la OT ya tiene diagnóstico
                AnimatedVisibility(visible = actual.diagnostico.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Diagnóstico",
                                fontWeight = FontWeight.Bold,
                                color = AzulDetalle,
                                fontSize = 18.sp
                            )
                            Text(actual.diagnostico)
                        }
                    }
                }

                // HU-16: permitir asignar una OT creada
                AnimatedVisibility(visible = estado == "Creada") {
                    Button(
                        onClick = {
                            navController.navigate("asignar/${actual.id}")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulDetalle
                        )
                    ) {
                        Text("Asignar técnico")
                    }
                }


                // HU-17: reasignar una orden no ejecutada
                AnimatedVisibility(
                    visible = estado == "Asignada"
                ) {
                    Button(
                        onClick = {
                            navController.navigate(
                                "reasignar/${actual.id}"
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulDetalle
                        )
                    ) {
                        Text("Reasignar técnico")
                    }
                }


                // HU-18: priorizar y reprogramar una orden de trabajo
                AnimatedVisibility(
                    visible = SesionUsuario.rolActual == Rol.JEFE &&
                            estado in listOf("Creada", "Asignada")
                ) {
                    Button(
                        onClick = {
                            navController.navigate(
                                "reprogramar/${actual.id}"
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulDetalle
                        )
                    ) {
                        Text("Priorizar / Reprogramar OT")
                    }
                }

// HU-19: postergar o cancelar una orden con motivo
                AnimatedVisibility(
                    visible = SesionUsuario.rolActual == Rol.JEFE &&
                            estado in listOf("Creada", "Pendiente", "Asignada")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Planificación de la orden",
                            fontWeight = FontWeight.Bold,
                            color = AzulDetalle,
                            fontSize = 18.sp
                        )

                        Button(
                            onClick = {
                                accionPlanificacion = "Postergada"
                                motivoPlanificacion = ""
                                errorPlanificacion = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AzulDetalle
                            )
                        ) {
                            Text("Postergar OT")
                        }

                        OutlinedButton(
                            onClick = {
                                accionPlanificacion = "Cancelada"
                                motivoPlanificacion = ""
                                errorPlanificacion = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancelar OT")
                        }
                    }
                }

                if (accionPlanificacion != null) {
                    AlertDialog(
                        onDismissRequest = {
                            if (!procesandoPlanificacion) {
                                accionPlanificacion = null
                            }
                        },
                        title = {
                            Text(
                                if (accionPlanificacion == "Postergada")
                                    "Postergar orden"
                                else
                                    "Cancelar orden"
                            )
                        },
                        text = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Debes indicar el motivo de esta acción.")

                                OutlinedTextField(
                                    value = motivoPlanificacion,
                                    onValueChange = {
                                        motivoPlanificacion = it
                                        errorPlanificacion = null
                                    },
                                    label = { Text("Motivo obligatorio") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 3,
                                    maxLines = 5,
                                    isError = errorPlanificacion != null
                                )

                                errorPlanificacion?.let {
                                    Text(
                                        text = it,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                enabled = !procesandoPlanificacion,
                                onClick = {
                                    if (motivoPlanificacion.isBlank()) {
                                        errorPlanificacion = "Debes ingresar un motivo"
                                    } else {
                                        procesandoPlanificacion = true

                                        viewModel.postergarOCancelarOrden(
                                            idOrden = actual.id,
                                            accion = accionPlanificacion!!,
                                            motivo = motivoPlanificacion,
                                            onExito = {
                                                procesandoPlanificacion = false
                                                accionPlanificacion = null
                                                mensaje = "Orden actualizada correctamente"
                                            },
                                            onError = { error ->
                                                procesandoPlanificacion = false
                                                errorPlanificacion = error
                                            }
                                        )
                                    }
                                }
                            ) {
                                Text(
                                    if (procesandoPlanificacion)
                                        "Guardando..."
                                    else
                                        "Confirmar"
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                enabled = !procesandoPlanificacion,
                                onClick = { accionPlanificacion = null }
                            ) {
                                Text("Volver")
                            }
                        }
                    )
                }

                // HU-19: historial de postergaciones y cancelaciones
                if (historialPlanificacion.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Historial de planificación",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulDetalle
                            )

                            historialPlanificacion.forEach { registro ->
                                HorizontalDivider()

                                Text(
                                    text = "${registro.estadoAnterior} → ${registro.estadoNuevo}",
                                    fontWeight = FontWeight.SemiBold,
                                    color = AzulDetalle
                                )

                                Text("Motivo: ${registro.motivo}")
                                Text("Responsable: ${registro.realizadoPor}")

                                Text(
                                    text = "Fecha: " + SimpleDateFormat(
                                        "dd/MM/yyyy HH:mm",
                                        Locale.forLanguageTag("es-CL")
                                    ).format(Date(registro.fechaCambio)),
                                    color = Color.Gray,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }


                // HU-16: permitir iniciar una orden después de asignarla
                AnimatedVisibility(
                    visible = SesionUsuario.rolActual == Rol.TECNICO &&
                            estado == "Asignada"
                ) {
                    Button(
                        onClick = {
                            viewModel.cambiarEstado(actual, "En proceso")
                            mensaje = "Trabajo iniciado correctamente"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulDetalle)
                    ) {
                        Text("Iniciar trabajo")
                    }
                }

                // Para finalizar hay que escribir un diagnóstico válido
                AnimatedVisibility(visible = estado == "En proceso") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CampoFormulario(
                            valor = diagnostico,
                            onCambio = viewModel::onDiagnosticoChange,
                            etiqueta = "Diagnóstico del equipo",
                            icono = Icons.Default.Build,
                            error = errorDiagnostico,
                            singleLine = false,
                            minLines = 3
                        )
                        Button(
                            onClick = {
                                viewModel.finalizarOrden(actual) {
                                    mensaje = "Trabajo finalizado correctamente"
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF228B55)
                            )
                        ) {
                            Text("Finalizar trabajo")
                        }
                    }
                }

                OutlinedButton(
                    onClick = { navController.navigate("evidencia/$idOrden") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar evidencia")
                }

                AnimatedVisibility(visible = mensaje.isNotEmpty()) {
                    Text(
                        text = mensaje,
                        color = AzulDetalle,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}