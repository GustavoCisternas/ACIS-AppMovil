
package com.example.ejercicio.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.verticalScroll

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ejercicio.OrdenesRepository

private val AzulOrdenes = Color(0xFF163C64)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdenesScreen(navController: NavHostController) {

    var busqueda by remember { mutableStateOf("") }

    val ordenes = listOf(
        Triple("OT-001", "Clínica Central", "Pendiente"),
        Triple("OT-002", "Supermercado Norte", "En proceso"),
        Triple("OT-003", "Oficinas ACME", "Completada")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis órdenes de trabajo") },
                navigationIcon = {
                    TextButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Text("←", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulOrdenes,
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar orden de trabajo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            ordenes.filter {
                it.first.contains(busqueda, ignoreCase = true) ||
                        it.second.contains(busqueda, ignoreCase = true)
            }.forEach { orden ->



                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            navController.navigate("detalle/${orden.first}")
                        },
                    shape = RoundedCornerShape(12.dp),


                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = orden.first,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulOrdenes
                        )

                        Text(
                            text = "Cliente: ${orden.second}",
                            fontSize = 15.sp
                        )


                        val estadoActual = OrdenesRepository.obtenerEstado(orden.first)

                        Text(
                            text = "Estado: $estadoActual",
                            fontSize = 14.sp,
                            color = when (estadoActual) {
                                "Pendiente" -> Color(0xFFB7791F)
                                "En proceso" -> Color(0xFF1976D2)
                                else -> Color(0xFF228B55)
                            }
                        )


                        Text(
                            text = "Ver detalle →",
                            fontSize = 14.sp,
                            color = AzulOrdenes,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
