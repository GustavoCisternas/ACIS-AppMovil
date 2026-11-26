package com.example.ejercicio.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ejercicio.viewmodel.OrdenViewModel


import androidx.compose.ui.platform.LocalContext
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.model.Tecnico
import com.example.ejercicio.util.Fechas
import kotlinx.coroutines.flow.flowOf






@Composable
fun ReasignarOrdenScreen(
    navController: NavHostController,
    idOrden: Long
) {
    val ordenViewModel: OrdenViewModel = viewModel()

    val ordenes by ordenViewModel.ordenes.collectAsState()

    val orden = ordenes.find { it.id == idOrden }

    // HU-17: consultar técnicos disponibles
    val context = LocalContext.current

    val tecnicoDao = remember {
        AppDatabase.getDatabase(context).tecnicoDao()
    }

    val flujoTecnicos = remember(orden?.fechaProgramada) {
        val fecha = orden?.fechaProgramada

        if (fecha == null) {
            flowOf(emptyList<Tecnico>())
        } else {
            val (inicioDia, finDia) =
                Fechas.rangoDiaLocalDesdeUtc(fecha)

            tecnicoDao.obtenerTecnicosDisponibles(
                inicioDia = inicioDia,
                finDia = finDia
            )
        }
    }

    val tecnicos by flujoTecnicos.collectAsState(
        initial = emptyList()
    )

    val tecnicosDisponibles = tecnicos.filter {
        it.nombre.trim() != orden?.tecnico?.trim()
    }

    var tecnicoSeleccionado by remember {
        mutableStateOf<Long?>(null)
    }

    var errorReasignacion by remember {
        mutableStateOf<String?>(null)
    }

    var guardando by remember {
        mutableStateOf(false)
    }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(
            onClick = { navController.popBackStack() }
        ) {
            Text("← Volver")
        }

        Text(
            text = "Reasignar orden de trabajo",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("OT-${idOrden.toString().padStart(3, '0')}")

        if (orden != null) {
            Text(
                text = "Técnico actual: ${orden.tecnico}"
            )

            Text(
                text = "Estado: ${orden.estado}"
            )

            if (orden.estado != "Asignada") {
                Text(
                    text = "Esta orden no permite reasignación",
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            Text("No se encontró la orden")
        }

        if (orden?.estado == "Asignada") {

            Text(
                text = "Nuevo técnico disponible",
                style = MaterialTheme.typography.titleMedium
            )

            if (tecnicosDisponibles.isEmpty()) {
                Text(
                    text = "No hay otros técnicos disponibles para esta fecha",
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                tecnicosDisponibles.forEach { tecnico ->

                    FilterChip(
                        selected = tecnicoSeleccionado == tecnico.id,
                        onClick = {
                            tecnicoSeleccionado = tecnico.id
                        },
                        label = {
                            Text(tecnico.nombre)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Mostrar errores de reasignación
        errorReasignacion?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Confirmar reasignación
        Button(
            onClick = {
                val idTecnico = tecnicoSeleccionado

                if (idTecnico != null && !guardando) {
                    guardando = true
                    errorReasignacion = null

                    ordenViewModel.reasignarOrden(
                        idOrden = idOrden,
                        nuevoTecnicoId = idTecnico,
                        onExito = {
                            guardando = false
                            navController.popBackStack()
                        },
                        onError = { mensaje ->
                            guardando = false
                            errorReasignacion = mensaje
                        }
                    )
                }
            },
            enabled = tecnicoSeleccionado != null &&
                    !guardando &&
                    orden?.estado == "Asignada" &&
                    tecnicosDisponibles.any {
                        it.id == tecnicoSeleccionado
                    },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (guardando) "Guardando..."
                else "Confirmar reasignación"
            )
        }




        Text(
            "Selecciona un nuevo técnico disponible " +
                    "para esta orden de trabajo."
        )
    }
}
