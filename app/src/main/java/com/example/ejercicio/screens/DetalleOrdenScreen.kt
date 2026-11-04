
package com.example.ejercicio.screens

import androidx.compose.foundation.background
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

private val AzulDetalle = Color(0xFF163C64)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleOrdenScreen(
    navController: NavHostController,
    idOrden: String
) {
    val cliente = when (idOrden) {
        "OT-001" -> "Clínica Central"
        "OT-002" -> "Supermercado Norte"
        "OT-003" -> "Oficinas ACME"
        else -> "Cliente no identificado"
    }

    val equipo = when (idOrden) {
        "OT-001" -> "Aire acondicionado"
        "OT-002" -> "Cámara frigorífica"
        "OT-003" -> "Sistema de ventilación"
        else -> "Equipo no identificado"
    }


    val estado = OrdenesRepository.obtenerEstado(idOrden)

    var mensaje by remember {
        mutableStateOf("")
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de orden") },
                navigationIcon = {
                    TextButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Text("←", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulDetalle,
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = idOrden,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = AzulDetalle
            )

            Text(
                text = "Estado: $estado",
                fontSize = 16.sp,
                color = when (estado) {
                    "Pendiente" -> Color(0xFFB7791F)
                    "En proceso" -> Color(0xFF1976D2)
                    else -> Color(0xFF228B55)
                }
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Información del servicio",
                        fontWeight = FontWeight.Bold,
                        color = AzulDetalle,
                        fontSize = 18.sp
                    )

                    Text("Cliente: $cliente")
                    Text("Equipo: $equipo")
                    Text("Tipo: Mantenimiento preventivo")
                    Text("Fecha: 05/11/2026")
                    Text("Ubicación: Concepción, Chile")
                }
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Descripción del trabajo",
                        fontWeight = FontWeight.Bold,
                        color = AzulDetalle,
                        fontSize = 18.sp
                    )

                    Text(
                        text = "Revisión general del equipo, " +
                                "limpieza y comprobación " +
                                "de su funcionamiento."
                    )
                }
            }

            if (estado == "Pendiente") {
                Button(
                    onClick = {
                        OrdenesRepository.actualizarEstado(idOrden, "En proceso")
                        mensaje = "Trabajo iniciado correctamente"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulDetalle
                    )
                ) {
                    Text("Iniciar trabajo")
                }
            }

            if (estado == "En proceso") {
                Button(
                    onClick = {
                        OrdenesRepository.actualizarEstado(
                            idOrden,
                            "Completada"
                        )
                        mensaje = "Trabajo finalizado correctamente"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF228B55)
                    )
                ) {
                    Text("Finalizar trabajo")
                }
            }


            OutlinedButton(
                onClick = {
                    navController.navigate("evidencia/$idOrden")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar evidencia")
            }

            if (mensaje.isNotEmpty()) {
                Text(
                    text = mensaje,
                    color = AzulDetalle,
                    fontSize = 14.sp
                )
            }
        }
    }
}
