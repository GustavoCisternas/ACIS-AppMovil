package com.example.ejercicio.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ejercicio.viewmodel.AuthViewModel

@Composable
fun ConsentimientoScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    val error by authViewModel.errorConsentimiento.collectAsState()
    var acepta by remember { mutableStateOf(false) }
    val azulACIS = Color(0xFF163C64)

    // HU-5: no se puede omitir el aviso con el botón "atrás"
    BackHandler(enabled = true) { }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FC))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Tratamiento de tus datos personales",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = azulACIS
        )

        Text(
            text = "Antes de continuar, necesitamos que conozcas qué datos registra la app y para qué se usan.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        BloqueAviso(
            titulo = "¿Qué datos se registran?",
            texto = "Fotografías del equipo que intervienes y tu ubicación en el momento del check-in y del check-out."
        )

        BloqueAviso(
            titulo = "¿Para qué se usan?",
            texto = "Para respaldar el servicio realizado y calcular tiempos de atención verificables. No se usan para otros fines."
        )

        BloqueAviso(
            titulo = "¿Cuándo se captura la ubicación?",
            texto = "Solo al presionar Check-in y Check-out. La app no te sigue ni registra tu ubicación en otros momentos."
        )

        BloqueAviso(
            titulo = "¿Quién puede verlos?",
            texto = "La jefatura de mantenimiento. El cliente puede ver las fotografías del trabajo, pero no tu ubicación."
        )

        BloqueAviso(
            titulo = "¿Por cuánto tiempo se conservan?",
            texto = "El plazo lo define la jefatura en Privacidad de datos. Al vencer, las fotos y ubicaciones se eliminan; los estados y tiempos de la orden se conservan."
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { acepta = !acepta }
        ) {
            Checkbox(checked = acepta, onCheckedChange = { acepta = it })
            Text(
                text = "He leído y acepto el tratamiento de mis datos personales en los términos indicados.",
                fontSize = 14.sp
            )
        }

        AnimatedVisibility(visible = error != null) {
            Text(
                text = error ?: "",
                color = Color(0xFFB00020),
                fontSize = 14.sp
            )
        }

        Button(
            onClick = {
                authViewModel.aceptarConsentimiento {
                    navController.navigate("home") {
                        popUpTo("consentimiento") { inclusive = true }
                    }
                }
            },
            enabled = acepta,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = azulACIS)
        ) {
            Text(
                text = "Aceptar y continuar",
                fontSize = 18.sp,
                modifier = Modifier.padding(6.dp)
            )
        }

        TextButton(
            onClick = {
                authViewModel.cerrarSesion()
                navController.navigate("login") {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("No acepto", color = Color.Gray)
        }
    }
}

@Composable
private fun BloqueAviso(titulo: String, texto: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = titulo,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF163C64)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = texto, fontSize = 14.sp)
        }
    }
}