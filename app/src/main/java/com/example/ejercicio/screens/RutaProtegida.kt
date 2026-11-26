package com.example.ejercicio.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import com.example.ejercicio.util.SesionUsuario

// HU-3: solo deja ver la pantalla si el rol de la sesión está permitido
@Composable
fun RutaProtegida(
    navController: NavHostController,
    roles: List<String>,
    contenido: @Composable () -> Unit
) {
    val rol = SesionUsuario.rolActual

    if (rol != null && rol in roles) {
        contenido()
    } else {
        LaunchedEffect(Unit) {
            val destino = if (rol == null) "login" else "home"
            navController.navigate(destino) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}