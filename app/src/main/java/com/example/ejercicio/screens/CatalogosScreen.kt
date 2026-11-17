package com.example.ejercicio.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.model.Categorias
import com.example.ejercicio.viewmodel.GestionViewModel

// HU-11: administrar catálogos (agregar opciones y activarlas/desactivarlas)
@Composable
fun CatalogosScreen(
    navController: NavHostController,
    vm: GestionViewModel = viewModel()
) {
    var categoria by remember { mutableStateOf(Categorias.todas.first().first) }
    val items by remember(categoria) { vm.catalogo(categoria) }
        .collectAsState(initial = emptyList())
    var nuevo by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(topBar = { BarraAcis("Catálogos", navController) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoAcis)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Categorias.todas.forEach { (clave, nombre) ->
                    FilterChip(
                        selected = categoria == clave,
                        onClick = {
                            categoria = clave
                            nuevo = ""
                            error = null
                        },
                        label = { Text(nombre) }
                    )
                }
            }

            CampoFormulario(
                valor = nuevo,
                onCambio = {
                    nuevo = it
                    error = null
                },
                etiqueta = "Nueva opción",
                icono = Icons.Default.Category,
                error = error
            )

            Button(
                onClick = {
                    vm.agregarItem(
                        categoria = categoria,
                        nombre = nuevo,
                        onExito = {
                            nuevo = ""
                            error = null
                        },
                        onError = { error = it }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ColorAcis)
            ) { Text("Agregar") }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    item.nombre,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ColorAcis
                                )
                                Text(
                                    if (item.activo) "Activo" else "Inactivo",
                                    color = Color.Gray
                                )
                            }
                            Switch(
                                checked = item.activo,
                                onCheckedChange = { vm.cambiarActivo(item, it) }
                            )
                        }
                    }
                }
            }
        }
    }
}