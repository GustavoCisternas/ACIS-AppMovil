package com.example.ejercicio.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.ejercicio.model.Categorias
import com.example.ejercicio.model.Ubicacion
import com.example.ejercicio.util.Fechas
import com.example.ejercicio.util.ValidadorGestion
import com.example.ejercicio.viewmodel.GestionViewModel

// HU-10: equipos de un local (ubicación interior/exterior y última mantención)
@Composable
fun EquiposScreen(
    navController: NavHostController,
    localId: Long,
    vm: GestionViewModel = viewModel()
) {
    val local by remember(localId) { vm.local(localId) }.collectAsState(initial = null)
    val equipos by remember(localId) { vm.equipos(localId) }.collectAsState(initial = emptyList())
    var mostrarDialogo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { BarraAcis(local?.nombre ?: "Equipos", navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = ColorAcis
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar equipo", tint = Color.White)
            }
        }
    ) { padding ->
        if (equipos.isEmpty()) {
            EstadoVacio(
                texto = "Este local aún no tiene equipos. Presiona + para registrar uno.",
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
                items(equipos, key = { it.id }) { equipo ->
                    TarjetaItem(
                        titulo = equipo.tipo,
                        lineas = listOf(
                            "${equipo.marca} ${equipo.modelo}",
                            if (equipo.esExterior) "Ubicación: Exterior (depende del clima)"
                            else "Ubicación: Interior",
                            "Última mantención: " +
                                    (equipo.ultimaMantencion?.let { Fechas.formatear(it) }
                                        ?: "sin registro")
                        )
                    )
                }
            }
        }
    }

    if (mostrarDialogo) {
        DialogoEquipo(
            vm = vm,
            onCerrar = { mostrarDialogo = false },
            onGuardar = { tipo, marca, modelo, ubicacion, fecha ->
                vm.agregarEquipo(localId, tipo, marca, modelo, ubicacion, fecha)
            }
        )
    }
}

@Composable
private fun DialogoEquipo(
    vm: GestionViewModel,
    onCerrar: () -> Unit,
    onGuardar: (String, String, String, String, Long?) -> Unit
) {
    // Los tipos salen del catálogo (HU-11): solo los que están activos
    val tipos by remember { vm.catalogoActivo(Categorias.TIPO_EQUIPO) }
        .collectAsState(initial = emptyList())

    var tipo by remember { mutableStateOf<String?>(null) }
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf(Ubicacion.INTERIOR) }
    var fecha by remember { mutableStateOf("") }

    var errTipo by remember { mutableStateOf<String?>(null) }
    var errMarca by remember { mutableStateOf<String?>(null) }
    var errModelo by remember { mutableStateOf<String?>(null) }
    var errFecha by remember { mutableStateOf<String?>(null) }

    DialogoGuardar(
        titulo = "Nuevo equipo",
        onCerrar = onCerrar,
        onGuardar = {
            errTipo = ValidadorGestion.validarTipo(tipo)
            errMarca = ValidadorGestion.validarMarca(marca)
            errModelo = ValidadorGestion.validarModelo(modelo)
            errFecha = ValidadorGestion.validarUltimaMantencion(fecha)
            if (errTipo == null && errMarca == null && errModelo == null && errFecha == null) {
                onGuardar(tipo!!, marca, modelo, ubicacion, Fechas.parsear(fecha))
                onCerrar()
            }
        }
    ) {
        Text("Tipo de equipo", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tipos.forEach { item ->
                FilterChip(
                    selected = tipo == item.nombre,
                    onClick = {
                        tipo = item.nombre
                        errTipo = null
                    },
                    label = { Text(item.nombre) }
                )
            }
        }
        if (errTipo != null) {
            Text(
                errTipo!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        CampoFormulario(
            valor = marca,
            onCambio = {
                marca = it
                errMarca = ValidadorGestion.validarMarca(it)
            },
            etiqueta = "Marca",
            icono = Icons.Default.Build,
            error = errMarca
        )
        CampoFormulario(
            valor = modelo,
            onCambio = {
                modelo = it
                errModelo = ValidadorGestion.validarModelo(it)
            },
            etiqueta = "Modelo",
            icono = Icons.Default.Build,
            error = errModelo
        )

        Text("Ubicación", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Ubicacion.todas.forEach { opcion ->
                FilterChip(
                    selected = ubicacion == opcion,
                    onClick = { ubicacion = opcion },
                    label = { Text(opcion) }
                )
            }
        }

        CampoFormulario(
            valor = fecha,
            onCambio = {
                fecha = it
                errFecha = ValidadorGestion.validarUltimaMantencion(it)
            },
            etiqueta = "Última mantención (dd/mm/aaaa, opcional)",
            icono = Icons.Default.CalendarToday,
            error = errFecha
        )
    }
}