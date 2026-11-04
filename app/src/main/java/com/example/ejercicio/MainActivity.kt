package com.example.ejercicio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
//import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ejercicio.screens.AgregarScreen
//import com.example.ejercicio.ejercicios.EjercicioDos
import com.example.ejercicio.screens.LoginScreen
import com.example.ejercicio.screens.OrdenesScreen

//import com.example.ejercicio.ejercicios.FigurasBox
import com.example.ejercicio.screens.HomeScreen
import com.example.ejercicio.screens.DetalleOrdenScreen
import com.example.ejercicio.screens.EvidenciaScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            //FigurasBox()
           //EjercicioDos()
            //HomeScreen()

            val navController = rememberNavController()



            NavHost(
                navController = navController,
                startDestination = "login"
            ) {
                composable(route = "login") {
                    LoginScreen(navController)
                }

                composable(route = "home") {
                    HomeScreen(navController)
                }

                composable(route = "agregar") {
                    AgregarScreen(navController)
                }

                composable(route = "ordenes") {
                    OrdenesScreen(navController)
                }

                composable(route = "detalle/{idOrden}") { backStackEntry ->
                    val idOrden = backStackEntry.arguments
                        ?.getString("idOrden") ?: ""

                    DetalleOrdenScreen(
                        navController = navController,
                        idOrden = idOrden
                    )
                }

                composable(route = "evidencia/{idOrden}") { backStackEntry ->
                    val idOrden = backStackEntry.arguments
                        ?.getString("idOrden") ?: ""

                    EvidenciaScreen(
                        navController = navController,
                        idOrden = idOrden
                    )
                }



            }


        }
    }
}
