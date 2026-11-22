package com.example.ejercicio.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.viewmodel.OrdenViewModel

import androidx.compose.runtime.remember
import com.example.ejercicio.model.Categorias
import com.example.ejercicio.viewmodel.GestionViewModel


import com.example.ejercicio.model.Equipo
import kotlinx.coroutines.flow.flowOf
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.MaterialTheme


import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.model.Tecnico
import java.util.Calendar
import java.util.TimeZone





private val AzulAgregar = Color(0xFF163C64)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarScreen(
    navController: NavHostController,
    viewModel: OrdenViewModel = viewModel()
) {
    val formulario by viewModel.formulario.collectAsState()
    val errores by viewModel.errores.collectAsState()
    val guardando by viewModel.guardando.collectAsState()


    val tecnicoDao = remember {
        AppDatabase.getDatabase(
            navController.context.applicationContext
        ).tecnicoDao()
    }

    val flujoTecnicosDisponibles = remember(formulario.fechaProgramada) {
        formulario.fechaProgramada?.let { fechaUtc ->

            val calendarioUtc = Calendar.getInstance(
                TimeZone.getTimeZone("UTC")
            ).apply {
                timeInMillis = fechaUtc
            }

            val inicioLocal = Calendar.getInstance().apply {
                clear()
                set(
                    calendarioUtc.get(Calendar.YEAR),
                    calendarioUtc.get(Calendar.MONTH),
                    calendarioUtc.get(Calendar.DAY_OF_MONTH)
                )
            }

            val finLocal = (inicioLocal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }

            tecnicoDao.obtenerTecnicosDisponibles(
                inicioDia = inicioLocal.timeInMillis,
                finDia = finLocal.timeInMillis
            )
        } ?: flowOf(emptyList<Tecnico>())
    }

    val tecnicosDisponibles by flujoTecnicosDisponibles.collectAsState(
        initial = emptyList()
    )


    var mostrarCalendario by remember {
        mutableStateOf(false)
    }

    val estadoCalendario = rememberDatePickerState()


    if (mostrarCalendario) {
        DatePickerDialog(
            onDismissRequest = {
                mostrarCalendario = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        estadoCalendario.selectedDateMillis?.let { fecha ->
                            viewModel.onFechaProgramadaChange(fecha)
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
            DatePicker(state = estadoCalendario)
        }
    }


// Los tipos de OT salen del catálogo (solo los activos)
    val gestion: GestionViewModel = viewModel()

    val flujoEquipos = remember(formulario.localId) {
        formulario.localId?.let { gestion.equipos(it) }
            ?: flowOf(emptyList<Equipo>())
    }

    val equipos by flujoEquipos.collectAsState(initial = emptyList())

    val tiposOt by remember { gestion.catalogoActivo(Categorias.TIPO_OT) }
        .collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva orden de trabajo") },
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
                    containerColor = AzulAgregar,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F8FC))
                .padding(paddingValues)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SelectorLocal(
                navController = navController,
                errorCliente = errores.cliente ?: errores.direccion,


                onElegido = { cliente, direccion, localId ->
                    viewModel.onClienteChange(cliente)
                    viewModel.onDireccionChange(direccion)
                    viewModel.onLocalChange(localId)
                },
                onLimpiarSeleccion = {
                    viewModel.limpiarSeleccionLocal()
                }


            )

            Text(
                "Equipo",
                fontWeight = FontWeight.SemiBold
            )

            if (formulario.localId == null) {
                Text(
                    "Primero selecciona un cliente y un local",
                    color = Color.Gray
                )
            } else if (equipos.isEmpty()) {
                Text(
                    "Este local no tiene equipos registrados",
                    color = Color.Gray
                )
            } else {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    equipos.forEach { equipo ->
                        FilterChip(
                            selected = formulario.equipoId == equipo.id,
                            onClick = {
                                viewModel.onEquipoChange(equipo.id)
                            },
                            label = {
                                Text("${equipo.tipo} - ${equipo.marca} ${equipo.modelo}")
                            }
                        )
                    }
                }
            }

            errores.equipoId?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Text(
                "Fecha programada",
                fontWeight = FontWeight.SemiBold
            )

            Button(
                onClick = { mostrarCalendario = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulAgregar
                )
            ) {
                Text(
                    if (formulario.fechaProgramada == null) {
                        "Seleccionar fecha"
                    } else {
                        "Cambiar fecha"
                    }
                )
            }

            formulario.fechaProgramada?.let { fecha ->
                val formato = remember {
                    SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale("es", "CL")
                    ).apply {
                        timeZone = java.util.TimeZone.getTimeZone("UTC")
                    }
                }

                Text(
                    text = "Fecha seleccionada: ${formato.format(Date(fecha))}",
                    color = Color.DarkGray
                )
            }

            errores.fechaProgramada?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }




            Text(
                text = "Técnico asignado",
                fontWeight = FontWeight.SemiBold
            )

            if (formulario.fechaProgramada == null) {
                Text(
                    text = "Primero selecciona una fecha programada",
                    color = Color.Gray
                )
            } else if (tecnicosDisponibles.isEmpty()) {
                Text(
                    text = "No hay técnicos disponibles para esta fecha",
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tecnicosDisponibles.forEach { tecnico ->
                        FilterChip(
                            selected = formulario.tecnico == tecnico.nombre,
                            onClick = {
                                viewModel.onTecnicoChange(tecnico.nombre)
                            },
                            label = {
                                Text(tecnico.nombre)
                            }
                        )
                    }
                }
            }

            errores.tecnico?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error
                )
            }


            CampoFormulario(
                valor = formulario.descripcion,
                onCambio = viewModel::onDescripcionChange,
                etiqueta = "Descripción del trabajo",
                icono = Icons.Default.Description,
                error = errores.descripcion,
                singleLine = false,
                minLines = 3
            )

            Text("Tipo de mantención", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (tiposOt.map { it.nombre }.ifEmpty { listOf("Preventivo", "Correctivo") }).forEach { opcion ->
                    FilterChip(
                        selected = formulario.tipo == opcion,
                        onClick = { viewModel.onTipoChange(opcion) },
                        label = { Text(opcion) }
                    )
                }
            }

            Text("Prioridad", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Alta", "Media", "Baja").forEach { opcion ->
                    FilterChip(
                        selected = formulario.prioridad == opcion,
                        onClick = { viewModel.onPrioridadChange(opcion) },
                        label = { Text(opcion) }
                    )
                }
            }

            Button(
                onClick = { viewModel.guardarOrden { navController.popBackStack() } },
                enabled = !guardando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulAgregar)
            ) {
                if (guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Guardar orden")
                }
            }
        }
    }
}