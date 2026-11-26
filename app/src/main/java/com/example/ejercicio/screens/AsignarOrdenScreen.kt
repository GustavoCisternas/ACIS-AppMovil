
package com.example.ejercicio.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.viewmodel.OrdenViewModel
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.model.Tecnico
import com.example.ejercicio.util.Fechas
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flatMapLatest

@Composable
fun AsignarOrdenScreen(
    navController: NavHostController,
    idOrden: Long,
    viewModel: OrdenViewModel = viewModel()
) {
    val orden by remember(idOrden) {
        viewModel.obtenerOrden(idOrden)
    }.collectAsState(initial = null)

    val tecnicoDao = remember {
        AppDatabase.getDatabase(
            navController.context.applicationContext
        ).tecnicoDao()
    }

    val flujoDisponibles = remember(orden?.fechaProgramada) {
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

    val tecnicos by flujoDisponibles.collectAsState(
        initial = emptyList()
    )

    var tecnicoSeleccionado by remember {
        mutableStateOf<Long?>(null)
    }

    var errorAsignacion by remember {
        mutableStateOf<String?>(null)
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
            text = "Asignar orden de trabajo",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "OT-%03d".format(idOrden),
            style = MaterialTheme.typography.titleMedium
        )

        if (orden == null) {
            Text("Cargando orden...")
        } else if (orden?.fechaProgramada == null) {
            Text("La orden no tiene fecha programada.")
        } else {
            Text("Técnicos disponibles")

            if (tecnicos.isEmpty()) {
                Text(
                    "No hay técnicos disponibles para esta fecha."
                )
            } else {
                LazyColumn(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(tecnicos, key = { it.id }) { tecnico ->
                        FilterChip(
                            selected =
                                tecnicoSeleccionado == tecnico.id,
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
        }



        errorAsignacion?.let { mensaje ->
            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                val idTecnico = tecnicoSeleccionado

                if (idTecnico != null) {
                    errorAsignacion = null

                    viewModel.asignarOrden(
                        idOrden = idOrden,
                        tecnicoId = idTecnico,
                        onExito = {
                            navController.popBackStack()
                        },
                        onError = { mensaje ->
                            errorAsignacion = mensaje
                        }
                    )
                }
            },
            enabled = tecnicoSeleccionado != null &&
                    orden?.estado == "Creada",
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirmar asignación")
        }


    }
}
