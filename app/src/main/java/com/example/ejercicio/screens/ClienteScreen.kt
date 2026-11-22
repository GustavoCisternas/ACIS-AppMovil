package com.example.ejercicio.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.util.ValidadorGestion
import com.example.ejercicio.viewmodel.GestionViewModel


// HU-9: registrar clientes
@Composable
fun ClientesScreen(
    navController: NavHostController,
    vm: GestionViewModel = viewModel()
) {
    val clientes by vm.clientes.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { BarraAcis("Clientes", navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = ColorAcis
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar cliente", tint = Color.White)
            }
        }
    ) { padding ->
        if (clientes.isEmpty()) {
            EstadoVacio(
                texto = "Aún no hay clientes. Presiona + para agregar el primero.",
                modifier = Modifier.background(FondoAcis).padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FondoAcis)
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(clientes, key = { it.id }) { cliente ->
                    TarjetaItem(
                        titulo = cliente.nombre,
                        lineas = listOf("Toca para ver sus locales"),
                        onClick = { navController.navigate("locales/${cliente.id}") }
                    )
                }
            }
        }
    }

    if (mostrarDialogo) {
        DialogoCliente(
            onCerrar = { mostrarDialogo = false },
            onGuardar = { vm.agregarCliente(it) }
        )
    }
}

@Composable
private fun DialogoCliente(onCerrar: () -> Unit, onGuardar: (String) -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    DialogoGuardar(
        titulo = "Nuevo cliente",
        onCerrar = onCerrar,
        onGuardar = {
            error = ValidadorGestion.validarNombre(nombre, "El nombre del cliente")
            if (error == null) {
                onGuardar(nombre)
                onCerrar()
            }
        }
    ) {
        CampoFormulario(
            valor = nombre,
            onCambio = {
                nombre = it
                error = ValidadorGestion.validarNombre(it, "El nombre del cliente")
            },
            etiqueta = "Nombre del cliente",
            icono = Icons.Default.Business,
            error = error
        )
    }
}