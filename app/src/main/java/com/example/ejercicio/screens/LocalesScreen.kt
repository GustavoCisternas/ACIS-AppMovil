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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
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

// HU-9: locales de un cliente, con dirección y administrador
@Composable
fun LocalesScreen(
    navController: NavHostController,
    clienteId: Long,
    vm: GestionViewModel = viewModel()
) {
    val cliente by remember(clienteId) { vm.cliente(clienteId) }.collectAsState(initial = null)
    val locales by remember(clienteId) { vm.locales(clienteId) }.collectAsState(initial = emptyList())
    var mostrarDialogo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { BarraAcis(cliente?.nombre ?: "Locales", navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = ColorAcis
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar local", tint = Color.White)
            }
        }
    ) { padding ->
        if (locales.isEmpty()) {
            EstadoVacio(
                texto = "Este cliente aún no tiene locales. Presiona + para agregar uno.",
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
                items(locales, key = { it.id }) { local ->
                    TarjetaItem(
                        titulo = local.nombre,
                        lineas = listOf(
                            "Dirección: ${local.direccion}",
                            "Administrador: ${local.administrador}",
                            "Toca para ver sus equipos"
                        ),
                        onClick = { navController.navigate("equipos/${local.id}") }
                    )
                }
            }
        }
    }

    if (mostrarDialogo) {
        DialogoLocal(
            onCerrar = { mostrarDialogo = false },
            onGuardar = { nombre, direccion, administrador ->
                vm.agregarLocal(clienteId, nombre, direccion, administrador)
            }
        )
    }
}

@Composable
private fun DialogoLocal(
    onCerrar: () -> Unit,
    onGuardar: (String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var administrador by remember { mutableStateOf("") }
    var errNombre by remember { mutableStateOf<String?>(null) }
    var errDireccion by remember { mutableStateOf<String?>(null) }
    var errAdmin by remember { mutableStateOf<String?>(null) }

    DialogoGuardar(
        titulo = "Nuevo local",
        onCerrar = onCerrar,
        onGuardar = {
            errNombre = ValidadorGestion.validarNombre(nombre, "El nombre del local")
            errDireccion = ValidadorGestion.validarDireccion(direccion)
            errAdmin = ValidadorGestion.validarAdministrador(administrador)
            if (errNombre == null && errDireccion == null && errAdmin == null) {
                onGuardar(nombre, direccion, administrador)
                onCerrar()
            }
        }
    ) {
        CampoFormulario(
            valor = nombre,
            onCambio = {
                nombre = it
                errNombre = ValidadorGestion.validarNombre(it, "El nombre del local")
            },
            etiqueta = "Nombre del local",
            icono = Icons.Default.Store,
            error = errNombre
        )
        CampoFormulario(
            valor = direccion,
            onCambio = {
                direccion = it
                errDireccion = ValidadorGestion.validarDireccion(it)
            },
            etiqueta = "Dirección",
            icono = Icons.Default.LocationOn,
            error = errDireccion
        )
        CampoFormulario(
            valor = administrador,
            onCambio = {
                administrador = it
                errAdmin = ValidadorGestion.validarAdministrador(it)
            },
            etiqueta = "Administrador",
            icono = Icons.Default.Person,
            error = errAdmin
        )
    }
}