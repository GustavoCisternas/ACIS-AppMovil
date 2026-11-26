package com.example.ejercicio.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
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
import com.example.ejercicio.viewmodel.AuthViewModel

@Composable
fun RecuperarScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    val ui by authViewModel.recuperar.collectAsState()
    val azulACIS = Color(0xFF163C64)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FC))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Recuperar contraseña",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = azulACIS
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Ingresa tu usuario y el correo con el que te registraste, y define una nueva contraseña.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoFormulario(
            valor = ui.usuario,
            onCambio = authViewModel::onRecuperarUsuarioChange,
            etiqueta = "Usuario",
            icono = Icons.Default.Person,
            error = ui.errores.nombreUsuario
        )

        CampoFormulario(
            valor = ui.correo,
            onCambio = authViewModel::onRecuperarCorreoChange,
            etiqueta = "Correo registrado",
            icono = Icons.Default.Email,
            error = ui.errores.correo,
            tipoTeclado = KeyboardType.Email
        )

        CampoFormulario(
            valor = ui.clave,
            onCambio = authViewModel::onRecuperarClaveChange,
            etiqueta = "Nueva contraseña",
            icono = Icons.Default.Lock,
            error = ui.errores.clave,
            esClave = true,
            tipoTeclado = KeyboardType.Password
        )

        CampoFormulario(
            valor = ui.confirmacion,
            onCambio = authViewModel::onRecuperarConfirmacionChange,
            etiqueta = "Repite la nueva contraseña",
            icono = Icons.Default.Lock,
            error = ui.errores.confirmacion,
            esClave = true,
            tipoTeclado = KeyboardType.Password
        )

        AnimatedVisibility(visible = ui.errorGeneral != null) {
            Text(
                text = ui.errorGeneral ?: "",
                color = Color(0xFFB00020),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                authViewModel.recuperarClave {
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !ui.cargando,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = azulACIS)
        ) {
            Text(
                text = if (ui.cargando) "Guardando..." else "Cambiar contraseña",
                fontSize = 18.sp,
                modifier = Modifier.padding(6.dp)
            )
        }

        TextButton(
            onClick = {
                authViewModel.limpiarRecuperar()
                navController.popBackStack()
            }
        ) {
            Text("Volver")
        }
    }
}