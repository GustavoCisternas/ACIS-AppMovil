package com.example.ejercicio.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ejercicio.viewmodel.AuthViewModel

@Composable
fun PerfilScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    val ui by authViewModel.perfil.collectAsState()
    val azulACIS = Color(0xFF163C64)

    LaunchedEffect(Unit) {
        authViewModel.cargarPerfil()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FC))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Mi perfil",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = azulACIS
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Usuario", fontSize = 12.sp, color = Color.Gray)
                Text(ui.nombreUsuario, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Perfil", fontSize = 12.sp, color = Color.Gray)
                Text(ui.rol, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        CampoFormulario(
            valor = ui.nombreCompleto,
            onCambio = authViewModel::onPerfilNombreChange,
            etiqueta = "Nombre completo",
            icono = Icons.Default.Badge,
            error = ui.errores.nombreCompleto
        )

        CampoFormulario(
            valor = ui.correo,
            onCambio = authViewModel::onPerfilCorreoChange,
            etiqueta = "Correo electrónico",
            icono = Icons.Default.Email,
            error = ui.errores.correo,
            tipoTeclado = KeyboardType.Email
        )

        AnimatedVisibility(visible = ui.errorGeneral != null) {
            Text(
                text = ui.errorGeneral ?: "",
                color = Color(0xFFB00020),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        AnimatedVisibility(visible = ui.mensaje != null) {
            Text(
                text = ui.mensaje ?: "",
                color = Color(0xFF2E7D32),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { authViewModel.guardarPerfil() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !ui.cargando,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = azulACIS)
        ) {
            Text(
                text = if (ui.cargando) "Guardando..." else "Guardar cambios",
                fontSize = 18.sp,
                modifier = Modifier.padding(6.dp)
            )
        }

        TextButton(onClick = { navController.popBackStack() }) {
            Text("Volver")
        }
    }
}