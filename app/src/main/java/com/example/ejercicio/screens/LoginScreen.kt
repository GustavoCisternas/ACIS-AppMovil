package com.example.ejercicio.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ejercicio.util.SesionInactividad
import com.example.ejercicio.util.SesionUsuario

@Composable
fun LoginScreen(navController: NavHostController) {

    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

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

        Spacer(modifier = Modifier.height(40.dp))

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

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(

            onClick = {
                // HU-16: registrar quién inició sesión
                SesionUsuario.iniciarSesion(usuario)

                SesionInactividad.cerradaPorInactividad = false
                SesionInactividad.registrarActividad()

                navController.navigate("home")
            },

            modifier = Modifier.fillMaxWidth(),
            enabled = usuario.isNotBlank() &&
                    contrasena.isNotBlank(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = azulACIS
            )
        ) {
            Text(
                text = "Ingresar",
                fontSize = 18.sp,
                modifier = Modifier.padding(6.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Gestión de órdenes de trabajo",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}
