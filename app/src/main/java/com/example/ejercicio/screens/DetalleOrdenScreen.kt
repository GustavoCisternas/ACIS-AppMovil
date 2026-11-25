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
import com.example.ejercicio.util.SesionUsuario
import kotlinx.coroutines.flow.flowOf
import com.example.ejercicio.data.fechaMantencion
import com.example.ejercicio.model.OrdenTrabajo
import com.example.ejercicio.util.Fechas
import androidx.compose.ui.platform.LocalContext
import com.example.ejercicio.util.UbicacionUtils
import com.example.ejercicio.util.rememberPermisoUbicacion
import kotlinx.coroutines.launch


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
    var mostrarRechazo by remember { mutableStateOf(false) }
    var motivo by remember { mutableStateOf("") }
    var errorMotivo by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pedirUbicacion = rememberPermisoUbicacion()
    var obteniendoUbicacion by remember { mutableStateOf(false) }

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

    // HU-12: mantenciones anteriores del mismo equipo
    val flujoHistorial = remember(actual?.equipoId, actual?.id) {
        val equipoId = actual?.equipoId
        if (equipoId != null && actual != null)
            viewModel.historialEquipo(equipoId, actual.id)
        else
            flowOf(emptyList<OrdenTrabajo>())
    }
    val historial by flujoHistorial.collectAsState(initial = emptyList())

    // El color del estado cambia con una animación suave
    val colorEstado by animateColorAsState(
        targetValue = when (estado) {
            "Pendiente" -> Color(0xFFB7791F)
            "En proceso" -> Color(0xFF1976D2)
            "Asignada" -> Color(0xFF6A1B9A)
            "Aceptada" -> Color(0xFF00838F)
            "Rechazada" -> Color(0xFFB00020)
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

                        actual.checkInFecha?.let { fecha ->
                            Text(
                                "Check-in: ${Fechas.formatear(fecha)} · " +
                                        "%.5f, %.5f".format(
                                            actual.checkInLatitud ?: 0.0,
                                            actual.checkInLongitud ?: 0.0
                                        )
                            )
                        }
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

                // HU-12: historial del equipo (solo jefe y técnico)
                if ((SesionUsuario.esJefe || SesionUsuario.esTecnico) && actual.equipoId != null) {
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
                                text = "Mantenciones anteriores del equipo",
                                fontWeight = FontWeight.Bold,
                                color = AzulDetalle,
                                fontSize = 18.sp
                            )

                            equipoSeleccionado?.let { equipo ->
                                Text(
                                    "Última mantención: " +
                                            (equipo.ultimaMantencion
                                                ?.let { Fechas.formatear(it) } ?: "Sin registro")
                                )
                            }

                            if (historial.isEmpty()) {
                                Text(
                                    "Este equipo no tiene mantenciones anteriores registradas.",
                                    color = Color.Gray
                                )
                            } else {
                                historial.forEach { anterior ->
                                    Column {
                                        Text(
                                            "${Fechas.formatear(anterior.fechaMantencion())} · ${anterior.tipo}",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            if (anterior.diagnostico.isBlank())
                                                "Sin diagnóstico registrado"
                                            else anterior.diagnostico,
                                            fontSize = 14.sp,
                                            color = Color.DarkGray
                                        )
                                    }
                                }
                            }
                        }
                    }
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
                // HU-16: asignar una OT creada (o una que el técnico rechazó)
                AnimatedVisibility(
                    visible = SesionUsuario.esJefe && (estado == "Creada" || estado == "Rechazada")
                ) {
                    Button(
                        onClick = {
                            navController.navigate("asignar/${actual.id}")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulDetalle)
                    ) {
                        Text("Asignar técnico")
                    }
                }


                // HU-17: reasignar una orden no ejecutada
                AnimatedVisibility(
                    visible = SesionUsuario.esJefe && estado == "Asignada"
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



                // HU-24 / HU-25: el técnico responde a la asignación
                AnimatedVisibility(visible = SesionUsuario.esTecnico && estado == "Asignada") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                viewModel.aceptarOrden(
                                    idOrden = actual.id,
                                    onExito = { mensaje = "Orden aceptada" },
                                    onError = { mensaje = it }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF228B55))
                        ) { Text("Aceptar orden") }

                        OutlinedButton(
                            onClick = { mostrarRechazo = true },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Rechazar orden") }
                    }
                }

                // HU-26: check-in con ubicación. Solo en una orden aceptada
                AnimatedVisibility(visible = SesionUsuario.esTecnico && estado == "Aceptada") {
                    Button(
                        onClick = {
                            pedirUbicacion {
                                scope.launch {
                                    obteniendoUbicacion = true
                                    val ubicacion = UbicacionUtils.obtener(context)
                                    obteniendoUbicacion = false
                                    if (ubicacion == null) {
                                        mensaje = "No se pudo obtener la ubicación. Activa el GPS e inténtalo de nuevo."
                                    } else {
                                        viewModel.registrarCheckIn(
                                            idOrden = actual.id,
                                            latitud = ubicacion.first,
                                            longitud = ubicacion.second,
                                            onExito = { mensaje = "Check-in registrado" },
                                            onError = { mensaje = it }
                                        )
                                    }
                                }
                            }
                        },
                        enabled = !obteniendoUbicacion,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulDetalle)
                    ) {
                        Text(if (obteniendoUbicacion) "Obteniendo ubicación..." else "Registrar check-in")
                    }
                }

                // Motivo del rechazo, visible para quien revisa la orden
                if (estado == "Rechazada" && !actual.motivoRechazo.isNullOrBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "Motivo del rechazo",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB00020),
                                fontSize = 18.sp
                            )
                            Text(actual.motivoRechazo ?: "")
                        }
                    }
                }

                // Para finalizar hay que escribir un diagnóstico válido
                AnimatedVisibility(visible = SesionUsuario.esTecnico && estado == "En proceso") {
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

                if (SesionUsuario.esTecnico) {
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

    // HU-25: diálogo para rechazar con motivo
    if (mostrarRechazo && actual != null) {
        AlertDialog(
            onDismissRequest = { mostrarRechazo = false },
            title = { Text("Rechazar orden") },
            text = {
                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it; errorMotivo = null },
                    label = { Text("Motivo del rechazo") },
                    isError = errorMotivo != null,
                    supportingText = { errorMotivo?.let { Text(it) } },
                    minLines = 3
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.rechazarOrden(
                        idOrden = actual.id,
                        motivo = motivo,
                        onExito = {
                            mostrarRechazo = false
                            motivo = ""
                            mensaje = "Orden rechazada"
                        },
                        onError = { errorMotivo = it }
                    )
                }) { Text("Rechazar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarRechazo = false }) { Text("Cancelar") }
            }
        )
    }
}



