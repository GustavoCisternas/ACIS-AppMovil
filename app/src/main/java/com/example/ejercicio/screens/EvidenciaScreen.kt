package com.example.ejercicio.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

private val AzulEvidencia = Color(0xFF163C64)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvidenciaScreen(
    navController: NavHostController,
    idOrden: String
) {
    var observaciones by remember { mutableStateOf("") }
    var fotoAgregada by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar evidencia") },
                navigationIcon = {
                    TextButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Text("←", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulEvidencia,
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
                text = "Evidencia de $idOrden",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AzulEvidencia
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Fotografía del mantenimiento",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulEvidencia
                    )

                    Text(
                        text = if (fotoAgregada)
                            "Fotografía agregada (simulación)"
                        else
                            "Sin fotografía seleccionada",
                        color = Color.Gray
                    )

                    OutlinedButton(
                        onClick = {
                            fotoAgregada = true
                            mensaje = "Fotografía simulada agregada"
                        }
                    ) {
                        Text("Agregar fotografía")
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Observaciones del técnico",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulEvidencia
                    )

                    OutlinedTextField(
                        value = observaciones,
                        onValueChange = { observaciones = it },
                        label = {
                            Text("Describa el trabajo realizado")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )
                }
            }

            Button(
                onClick = {
                    mensaje = "Evidencia registrada correctamente (simulación)"
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = observaciones.isNotBlank() && fotoAgregada,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulEvidencia
                )
            ) {
                Text("Guardar evidencia")
            }

            if (mensaje.isNotEmpty()) {
                Text(
                    text = mensaje,
                    color = AzulEvidencia,
                    fontSize = 14.sp
                )
            }
        }
    }
}
