package com.example.ejercicio.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.model.Local
import com.example.ejercicio.viewmodel.GestionViewModel
import kotlinx.coroutines.flow.flowOf

// HU-9: al crear una OT se elige un cliente y uno de sus locales ya registrados
@Composable
fun SelectorLocal(
    navController: NavHostController,
    errorCliente: String?,

    onElegido: (cliente: String, direccion: String, localId: Long) -> Unit,
    onLimpiarSeleccion: () -> Unit,
    gestion: GestionViewModel = viewModel()
) {
    val clientes by gestion.clientes.collectAsState()
    var clienteId by remember { mutableStateOf<Long?>(null) }
    var localId by remember { mutableStateOf<Long?>(null) }
    var direccion by remember { mutableStateOf("") }

    val locales by remember(clienteId) {
        clienteId?.let { gestion.locales(it) } ?: flowOf(emptyList<Local>())
    }.collectAsState(initial = emptyList())

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Cliente", fontWeight = FontWeight.SemiBold)

        if (clientes.isEmpty()) {
            Text("Aún no hay clientes registrados.", color = Color.Gray)
            TextButton(onClick = { navController.navigate("clientes") }) {
                Text("Registrar cliente y local")
            }
        } else {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                clientes.forEach { cliente ->
                    FilterChip(
                        selected = clienteId == cliente.id,
                        onClick = {
                            clienteId = cliente.id
                            localId = null
                            direccion = ""

                            onLimpiarSeleccion()

                        },
                        label = { Text(cliente.nombre) }
                    )
                }
            }
        }

        if (clienteId != null) {
            Text("Local", fontWeight = FontWeight.SemiBold)
            if (locales.isEmpty()) {
                Text("Este cliente aún no tiene locales.", color = Color.Gray)
                TextButton(onClick = { navController.navigate("locales/$clienteId") }) {
                    Text("Agregar un local")
                }
            } else {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    locales.forEach { local ->
                        FilterChip(
                            selected = localId == local.id,
                            onClick = {
                                localId = local.id
                                direccion = local.direccion
                                val nombreCliente =
                                    clientes.firstOrNull { it.id == clienteId }?.nombre ?: ""

                                onElegido(
                                    "$nombreCliente - ${local.nombre}",
                                    local.direccion,
                                    local.id
                                )

                            },
                            label = { Text(local.nombre) }
                        )
                    }
                }
            }
        }

        if (direccion.isNotEmpty()) {
            Text("Dirección: $direccion", color = Color.Gray)
        }
        if (errorCliente != null) {
            Text(
                "Selecciona un cliente y un local",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}