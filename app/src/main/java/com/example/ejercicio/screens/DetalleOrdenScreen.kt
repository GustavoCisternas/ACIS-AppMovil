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
import com.example.ejercicio.util.rememberPermisoUbicacion
import com.example.ejercicio.model.OrdenTrabajo

import com.example.ejercicio.util.Fechas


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
    var mensaje by remember { mutableStateOf("") }
    // HU-29: registro de visita no realizada
    var mostrarVisitaNoRealizada by remember(id) {
        mutableStateOf(false)
    }

    var motivoNoRealizada by remember(id) {
        mutableStateOf("")
    }

    var comentarioNoRealizada by remember(id) {
        mutableStateOf("")
    }

    var errorNoRealizada by remember(id) {
        mutableStateOf<String?>(null)
    }

    var procesandoNoRealizada by remember(id) {
        mutableStateOf(false)
    }

    val motivosNoRealizada = listOf(
        "Local cerrado",
        "Equipo inaccesible",
        "Clima adverso",
        "Otro"
    )
    // HU-28: control de entrada y salida
    val solicitarPermisoUbicacion = rememberPermisoUbicacion()

    var registrandoVisita by remember(id) {
        mutableStateOf(false)
    }

    var errorVisita by remember(id) {
        mutableStateOf<String?>(null)
    }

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

    // HU-12: mantenciones anteriores del equipo
    val historialEquipo by remember(actual?.equipoId, id) {
        actual?.equipoId?.let { viewModel.historialEquipo(it, id) }
            ?: flowOf(emptyList<OrdenTrabajo>())
    }.collectAsState(initial = emptyList<OrdenTrabajo>())

    val equipoSeleccionado = equipos.firstOrNull {
        it.id == actual?.equipoId
    }
    // El color del estado cambia con una animación suave
    val colorEstado by animateColorAsState(
        targetValue = when (estado) {
            "Pendiente" -> Color(0xFFB7791F)
            "En proceso" -> Color(0xFF1976D2)
            "No realizada" -> Color(0xFFB3261E)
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

                // HU-28: control de entrada y salida del local
                if (SesionUsuario.rolActual == Rol.TECNICO) {

                    val formatoVisita = SimpleDateFormat(
                        "dd/MM/yyyy HH:mm:ss",
                        Locale.forLanguageTag("es-CL")
                    )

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
                                text = "Control de visita",
                                fontWeight = FontWeight.Bold,
                                color = AzulDetalle,
                                fontSize = 18.sp
                            )

                            Text(
                                text = "Registra tu entrada y salida del local.",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )

                            // Registro de entrada
                            Text(
                                text = "Check-in",
                                fontWeight = FontWeight.SemiBold
                            )

                            if (actual.fechaCheckIn != null) {

                                Text(
                                    text = formatoVisita.format(
                                        Date(actual.fechaCheckIn)
                                    ),
                                    color = Color(0xFF228B55)
                                )

                                Text(
                                    text = "Ubicación: ${actual.latitudCheckIn}, " +
                                            "${actual.longitudCheckIn}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )

                            } else {

                                Text("Entrada pendiente")

                                if (
                                    estado in listOf(
                                        "Asignada",
                                        "Aceptada",
                                        "En proceso"
                                    )
                                ) {
                                    Button(
                                        onClick = {
                                            solicitarPermisoUbicacion {
                                                registrandoVisita = true
                                                errorVisita = null

                                                viewModel.registrarCheckIn(
                                                    idOrden = actual.id,
                                                    onExito = {
                                                        registrandoVisita = false
                                                        mensaje = "Check-in registrado correctamente"
                                                    },
                                                    onError = {
                                                        registrandoVisita = false
                                                        errorVisita = it
                                                    }
                                                )
                                            }
                                        },
                                        enabled = !registrandoVisita,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AzulDetalle
                                        )
                                    ) {
                                        Text("Registrar check-in")
                                    }
                                }
                            }

                            HorizontalDivider()

                            // Registro de salida
                            Text(
                                text = "Check-out",
                                fontWeight = FontWeight.SemiBold
                            )

                            if (actual.fechaCheckOut != null) {

                                Text(
                                    text = formatoVisita.format(
                                        Date(actual.fechaCheckOut)
                                    ),
                                    color = Color(0xFF228B55)
                                )

                                Text(
                                    text = "Ubicación: ${actual.latitudCheckOut}, " +
                                            "${actual.longitudCheckOut}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )

                            } else {

                                Text("Salida pendiente")

                                if (
                                    estado == "Completada" &&
                                    actual.fechaCheckIn != null
                                ) {
                                    Button(
                                        onClick = {
                                            solicitarPermisoUbicacion {
                                                registrandoVisita = true
                                                errorVisita = null

                                                viewModel.registrarCheckOut(
                                                    idOrden = actual.id,
                                                    onExito = {
                                                        registrandoVisita = false
                                                        mensaje = "Check-out registrado correctamente"
                                                    },
                                                    onError = {
                                                        registrandoVisita = false
                                                        errorVisita = it
                                                    }
                                                )
                                            }
                                        },
                                        enabled = !registrandoVisita,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF228B55)
                                        )
                                    ) {
                                        Text("Registrar check-out")
                                    }

                                } else {
                                    Text(
                                        text = "Debes registrar el check-in y finalizar el trabajo.",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            // Tiempo total de atención
                            actual.duracionAtencionMs?.let { duracion ->

                                HorizontalDivider()

                                val segundosTotales = duracion / 1000
                                val horas = segundosTotales / 3600
                                val minutos = (segundosTotales % 3600) / 60
                                val segundos = segundosTotales % 60

                                Text(
                                    text = "Tiempo total de atención",
                                    fontWeight = FontWeight.Bold,
                                    color = AzulDetalle
                                )

                                Text(
                                    text = "${horas} h ${minutos} min ${segundos} s",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF228B55)
                                )
                            }

                            if (registrandoVisita) {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    text = "Obteniendo ubicación GPS...",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }

                            errorVisita?.let {
                                Text(
                                    text = it,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // HU-12: historial de mantenciones del equipo
                if (actual.equipoId != null && SesionUsuario.rolActual != Rol.CLIENTE) {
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
                            if (historialEquipo.isEmpty()) {
                                Text(
                                    text = "Este equipo no tiene mantenciones anteriores registradas.",
                                    color = Color.Gray
                                )
                            } else {
                                historialEquipo.forEach { anterior ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${Fechas.formatear(anterior.fechaCierre ?: anterior.fechaCheckOut ?: anterior.fechaCreacion)} · ${anterior.tipo}",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = anterior.diagnostico.ifBlank { "Sin diagnóstico registrado" },
                                            fontSize = 14.sp
                                        )
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }


                // Aparece solo cuando la OT ya tiene diagnóstico
                // HU-29: visualizar visita no realizada
                if (
                    estado == "No realizada" &&
                    actual.motivoNoRealizada != null
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Visita no realizada",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB3261E),
                                fontSize = 16.sp
                            )

                            Text(
                                text = "Motivo",
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = actual.motivoNoRealizada.orEmpty()
                            )

                            HorizontalDivider()

                            Text(
                                text = "Comentario",
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = actual.comentarioNoRealizada
                                    ?.takeIf { it.isNotBlank() }
                                    ?: "Sin comentario"
                            )

                            HorizontalDivider()

                            Text(
                                text = "Fecha del registro",
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = actual.fechaNoRealizada?.let {
                                    SimpleDateFormat(
                                        "dd/MM/yyyy HH:mm:ss",
                                        Locale.getDefault()
                                    ).format(Date(it))
                                } ?: "No disponible"
                            )

                            HorizontalDivider()

                            Text(
                                text = "Registrado por",
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = actual.registradoNoRealizadaPor
                                    ?: "No disponible"
                            )

                            Text(
                                text = "Pendiente de reprogramación por jefatura.",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // HU-27: visualizar intervención registrada
                AnimatedVisibility(
                    visible = estado != "En proceso" &&
                            (
                                    actual.diagnostico.isNotBlank() ||
                                            actual.actividades.isNotBlank() ||
                                            actual.materiales.isNotBlank()
                                    )
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Intervención registrada",
                                fontWeight = FontWeight.Bold,
                                color = AzulDetalle,
                                fontSize = 18.sp
                            )

                            Text(
                                text = "Diagnóstico",
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                actual.diagnostico.ifBlank {
                                    "Sin diagnóstico registrado"
                                }
                            )

                            HorizontalDivider()

                            Text(
                                text = "Actividades realizadas",
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                actual.actividades.ifBlank {
                                    "Sin actividades registradas"
                                }
                            )

                            HorizontalDivider()

                            Text(
                                text = "Materiales utilizados",
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                actual.materiales.ifBlank {
                                    "Sin materiales registrados"
                                }
                            )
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
                            estado in listOf(
                        "Creada",
                        "Asignada",
                        "No realizada"
                    )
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
                // HU-29: registrar visita no realizada
                if (
                    SesionUsuario.rolActual == Rol.TECNICO &&
                    estado in listOf("Asignada", "Aceptada", "En proceso") &&
                    actual.fechaCheckOut == null
                ) {
                    OutlinedButton(
                        onClick = {
                            motivoNoRealizada = ""
                            comentarioNoRealizada = ""
                            errorNoRealizada = null
                            mostrarVisitaNoRealizada = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !procesandoNoRealizada,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFB3261E)
                        )
                    ) {
                        Text("Registrar visita no realizada")
                    }

                    if (mostrarVisitaNoRealizada) {
                        AlertDialog(
                            onDismissRequest = {
                                if (!procesandoNoRealizada) {
                                    mostrarVisitaNoRealizada = false
                                }
                            },
                            title = {
                                Text("Registrar visita no realizada")
                            },
                            text = {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .heightIn(max = 400.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    Text(
                                        "Selecciona el motivo por el cual no pudiste realizar la visita."
                                    )

                                    motivosNoRealizada.forEach { motivo ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = motivoNoRealizada == motivo,
                                                onClick = {
                                                    motivoNoRealizada = motivo
                                                    errorNoRealizada = null
                                                },
                                                enabled = !procesandoNoRealizada
                                            )

                                            Text(motivo)
                                        }
                                    }

                                    OutlinedTextField(
                                        value = comentarioNoRealizada,
                                        onValueChange = {
                                            comentarioNoRealizada = it
                                        },
                                        label = {
                                            Text("Comentario opcional")
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 3,
                                        maxLines = 5,
                                        enabled = !procesandoNoRealizada
                                    )

                                    Text(
                                        text = "La jefatura será informada para reprogramar la orden.",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )

                                    errorNoRealizada?.let {
                                        Text(
                                            text = it,
                                            color = MaterialTheme.colorScheme.error,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(
                                    enabled = !procesandoNoRealizada,
                                    onClick = {
                                        if (motivoNoRealizada.isBlank()) {
                                            errorNoRealizada =
                                                "Debes seleccionar un motivo"
                                        } else {
                                            procesandoNoRealizada = true
                                            errorNoRealizada = null

                                            viewModel.registrarVisitaNoRealizada(
                                                idOrden = actual.id,
                                                motivo = motivoNoRealizada,
                                                comentario = comentarioNoRealizada,
                                                onExito = {
                                                    procesandoNoRealizada = false
                                                    mostrarVisitaNoRealizada = false
                                                    mensaje = "Visita no realizada registrada correctamente"
                                                },
                                                onError = {
                                                    procesandoNoRealizada = false
                                                    errorNoRealizada = it
                                                }
                                            )
                                        }
                                    }
                                ) {
                                    Text(
                                        if (procesandoNoRealizada)
                                            "Registrando..."
                                        else
                                            "Confirmar registro"
                                    )
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    enabled = !procesandoNoRealizada,
                                    onClick = {
                                        mostrarVisitaNoRealizada = false
                                    }
                                ) {
                                    Text("Cancelar")
                                }
                            }
                        )
                    }
                }


                // HU-27: registro de intervención
                if (
                    SesionUsuario.rolActual == Rol.TECNICO &&
                    estado == "En proceso"
                ) {
                    var diagnosticoIntervencion by remember(actual.id) {
                        mutableStateOf(actual.diagnostico)
                    }

                    var actividadesIntervencion by remember(actual.id) {
                        mutableStateOf(actual.actividades)
                    }

                    var materialesIntervencion by remember(actual.id) {
                        mutableStateOf(actual.materiales)
                    }

                    var guardando by remember(actual.id) {
                        mutableStateOf(false)
                    }

                    var errorIntervencion by remember(actual.id) {
                        mutableStateOf<String?>(null)
                    }

                    var cambiosGuardados by remember(actual.id) {
                        mutableStateOf(true)
                    }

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
                                text = "Registro de intervención",
                                fontWeight = FontWeight.Bold,
                                color = AzulDetalle,
                                fontSize = 18.sp
                            )

                            Text(
                                text = "Registra el trabajo realizado en el equipo.",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )

                            OutlinedTextField(
                                value = diagnosticoIntervencion,
                                onValueChange = {
                                    diagnosticoIntervencion = it
                                    cambiosGuardados = false
                                    errorIntervencion = null
                                },
                                label = {
                                    Text("Diagnóstico del equipo")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                enabled = !guardando
                            )

                            OutlinedTextField(
                                value = actividadesIntervencion,
                                onValueChange = {
                                    actividadesIntervencion = it
                                    cambiosGuardados = false
                                    errorIntervencion = null
                                },
                                label = {
                                    Text("Actividades realizadas")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                enabled = !guardando
                            )

                            OutlinedTextField(
                                value = materialesIntervencion,
                                onValueChange = {
                                    materialesIntervencion = it
                                    cambiosGuardados = false
                                    errorIntervencion = null
                                },
                                label = {
                                    Text("Materiales utilizados")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                enabled = !guardando
                            )

                            Text(
                                text = when {
                                    guardando -> "Guardando información..."
                                    cambiosGuardados -> "Cambios guardados"
                                    else -> "Cambios pendientes de guardar"
                                },
                                fontSize = 13.sp,
                                color = if (cambiosGuardados && !guardando)
                                    Color(0xFF228B55)
                                else
                                    Color(0xFFB7791F)
                            )

                            errorIntervencion?.let {
                                Text(
                                    text = it,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 13.sp
                                )
                            }

                            Button(
                                onClick = {
                                    guardando = true
                                    errorIntervencion = null

                                    viewModel.guardarIntervencion(
                                        idOrden = actual.id,
                                        diagnostico = diagnosticoIntervencion,
                                        actividades = actividadesIntervencion,
                                        materiales = materialesIntervencion,
                                        onExito = {
                                            guardando = false
                                            cambiosGuardados = true
                                            mensaje = "Intervención guardada correctamente"
                                        },
                                        onError = {
                                            guardando = false
                                            errorIntervencion = it
                                        }
                                    )
                                },
                                enabled = !guardando,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AzulDetalle
                                )
                            ) {
                                Text("Guardar intervención")
                            }

                            Button(
                                onClick = {
                                    guardando = true
                                    errorIntervencion = null

                                    viewModel.finalizarIntervencion(
                                        idOrden = actual.id,
                                        diagnostico = diagnosticoIntervencion,
                                        actividades = actividadesIntervencion,
                                        materiales = materialesIntervencion,
                                        onExito = {
                                            guardando = false
                                            cambiosGuardados = true
                                            mensaje = "Trabajo finalizado correctamente"
                                        },
                                        onError = {
                                            guardando = false
                                            errorIntervencion = it
                                        }
                                    )
                                },
                                enabled = !guardando,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF228B55)
                                )
                            ) {
                                Text("Finalizar trabajo")
                            }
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