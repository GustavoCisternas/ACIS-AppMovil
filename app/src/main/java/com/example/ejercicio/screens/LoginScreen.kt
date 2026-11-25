package com.example.ejercicio.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.example.ejercicio.util.SesionInactividad
import com.example.ejercicio.viewmodel.AuthViewModel
import com.example.ejercicio.util.SesionUsuario

@Composable
fun LoginScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    val ui by authViewModel.login.collectAsState()
    val azulACIS = Color(0xFF163C64)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FC))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "ACIS",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = azulACIS
        )

        Text(
            text = "Servicios Técnicos",
            fontSize = 18.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Iniciar sesión",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = azulACIS
        )

        if (SesionInactividad.cerradaPorInactividad) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Tu sesión se cerró por inactividad. Ingresa nuevamente.",
                fontSize = 14.sp,
                color = Color(0xFFB00020)
            )
        }

        ui.mensaje?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = it, fontSize = 14.sp, color = Color(0xFF2E7D32))
        }

        Spacer(modifier = Modifier.height(20.dp))

        CampoFormulario(
            valor = ui.usuario,
            onCambio = authViewModel::onLoginUsuarioChange,
            etiqueta = "Usuario",
            icono = Icons.Default.Person,
            error = null
        )

        Spacer(modifier = Modifier.height(8.dp))

        CampoFormulario(
            valor = ui.clave,
            onCambio = authViewModel::onLoginClaveChange,
            etiqueta = "Contraseña",
            icono = Icons.Default.Lock,
            error = null,
            esClave = true,
            tipoTeclado = KeyboardType.Password
        )

        // HU-1: error genérico, sin decir qué dato falló
        AnimatedVisibility(
            visible = ui.error != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = ui.error ?: "",
                color = Color(0xFFB00020),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                authViewModel.iniciarSesion {
                    SesionInactividad.cerradaPorInactividad = false
                    SesionInactividad.registrarActividad()

                    val destino =
                        if (SesionUsuario.consentimientoPendiente) "consentimiento" else "home"

                    navController.navigate(destino) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !ui.cargando && ui.usuario.isNotBlank() && ui.clave.isNotBlank(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = azulACIS)
        ) {
            Text(
                text = if (ui.cargando) "Ingresando..." else "Ingresar",
                fontSize = 18.sp,
                modifier = Modifier.padding(6.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = { navController.navigate("registro") }) {
            Text("¿No tienes cuenta? Regístrate")
        }

        TextButton(onClick = { navController.navigate("recuperar") }) {
            Text("¿Olvidaste tu contraseña?")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Gestión de órdenes de trabajo",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}