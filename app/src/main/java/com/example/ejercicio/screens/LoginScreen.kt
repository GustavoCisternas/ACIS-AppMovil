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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.ejercicio.viewmodel.AuthViewModel

@Composable
fun LoginScreen(navController: NavHostController) {
    val context = LocalContext.current

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.factory(context.applicationContext as android.app.Application)
    )

    val login by authViewModel.login.collectAsState()

    LaunchedEffect(authViewModel) {
        authViewModel.asegurarAdministrador()
    }

    //var usuario by remember { mutableStateOf("") }
    //var contrasena by remember { mutableStateOf("") }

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
            value = login.usuario,
            onValueChange = authViewModel::onLoginUsuarioChange,
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = login.clave,
            onValueChange = authViewModel::onLoginClaveChange,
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
                authViewModel.iniciarSesion { requiereConsentimiento ->
                    SesionInactividad.cerradaPorInactividad = false
                    SesionInactividad.registrarActividad()

                    navController.navigate(
                        if (requiereConsentimiento) "consentimiento" else "home"
                    ) {
                        popUpTo("login") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            },



            modifier = Modifier.fillMaxWidth(),
            enabled = login.usuario.isNotBlank() &&
                    login.clave.isNotBlank() &&
                    !login.cargando,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = azulACIS
            )
        )

        {
            Text(
                text = "Ingresar",
                fontSize = 18.sp,
                modifier = Modifier.padding(6.dp)
            )
        }
        // Mostrar error si el inicio de sesión falla
        login.error?.let { mensaje ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = mensaje,
                color = Color(0xFFB00020),
                fontSize = 14.sp
            )
        }


        TextButton(
            onClick = {
                navController.navigate("registro")
            }
        ) {
            Text("¿No tienes cuenta? Regístrate")
        }

        TextButton(
            onClick = {
                navController.navigate("recuperar")
            }
        ) {
            Text("¿Olvidaste tu contraseña?")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Gestión de órdenes de trabajo",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }

}
