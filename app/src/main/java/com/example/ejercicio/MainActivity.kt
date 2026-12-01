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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import com.example.ejercicio.util.SesionInactividad
import kotlinx.coroutines.delay

//nuevos imports
import com.example.ejercicio.screens.ClientesScreen
import com.example.ejercicio.screens.EquiposScreen
import com.example.ejercicio.screens.LocalesScreen
import com.example.ejercicio.screens.CatalogosScreen
import com.example.ejercicio.screens.PrivacidadScreen
import com.example.ejercicio.screens.DisponibilidadScreen
import com.example.ejercicio.util.RetencionDatos

import com.example.ejercicio.util.SesionUsuario
import com.example.ejercicio.screens.AsignarOrdenScreen

import com.example.ejercicio.screens.ReasignarOrdenScreen

import com.example.ejercicio.screens.ReprogramarOrdenScreen

import com.example.ejercicio.screens.GestionUsuariosScreen


import com.example.ejercicio.screens.RutaProtegida
import com.example.ejercicio.model.Rol

import com.example.ejercicio.screens.RegistroScreen
import com.example.ejercicio.screens.RecuperarScreen
import com.example.ejercicio.screens.PerfilScreen
import com.example.ejercicio.screens.ConsentimientoScreen
import com.example.ejercicio.viewmodel.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import com.example.ejercicio.data.OrdenRemota
import com.example.ejercicio.data.OrdenesRemotasRepository

import com.example.ejercicio.screens.NotificacionesScreen
import com.example.ejercicio.screens.RutaSugeridaScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            try {
                val repo = com.example.ejercicio.data.OrdenesRemotasRepository()
                repo.crear(
                    com.example.ejercicio.data.OrdenRemota(
                        cliente = "Prueba", direccion = "Calle 1", tipo = "Preventivo",
                        prioridad = "Alta", tecnico = "tecnico1",
                        descripcion = "Test Supabase",
                        fechaCreacion = System.currentTimeMillis()
                    )
                )
                android.util.Log.d("SUPABASE", "OK: ${repo.listar()}")
            } catch (e: Exception) {
                android.util.Log.e("SUPABASE", "Error", e)
            }
        }
        setContent {
            //FigurasBox()
            //EjercicioDos()
            //HomeScreen()

            val navController = rememberNavController()
            val context = LocalContext.current

            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.factory(context.applicationContext as android.app.Application)
            )

            // HU-6: al abrir la app se eliminan los datos que ya superaron el plazo
            // LaunchedEffect(Unit) {
//     RetencionDatos.purgar(applicationContext)
// }

            LaunchedEffect(Unit) {
                try {
                    val repo = OrdenesRemotasRepository()
                    repo.crear(
                        OrdenRemota(
                            cliente = "Prueba", direccion = "Calle 1", tipo = "Preventivo",
                            prioridad = "Alta", tecnico = "tecnico1",
                            descripcion = "Test Supabase",
                            fechaCreacion = System.currentTimeMillis()
                        )
                    )
                    android.util.Log.d("SUPABASE", "Ordenes: ${repo.listar()}")
                } catch (e: Exception) {
                    android.util.Log.e("SUPABASE", "Error", e)
                }
            }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(1000)
                    val rutaActual = navController.currentDestination?.route

                    if (rutaActual != null && rutaActual != "login" &&
                        SesionInactividad.haExpirado()
                    ) {
                        // HU-16: eliminar el usuario al cerrar la sesión
                        SesionUsuario.cerrarSesion()

                        SesionInactividad.cerradaPorInactividad = true

                        navController.navigate("login") {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }

                }
            }


            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(PointerEventPass.Initial)
                                SesionInactividad.registrarActividad()
                            }
                        }
                    }
            ) {
                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {

                    composable(route = "registro") {
                        RegistroScreen(navController, authViewModel)
                    }

                    composable(route = "recuperar") {
                        RecuperarScreen(navController, authViewModel)
                    }

                    composable(route = "perfil") {
                        PerfilScreen(navController, authViewModel)
                    }

                    composable(route = "consentimiento") {
                        ConsentimientoScreen(navController, authViewModel)
                    }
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
                    // HU-22: Ruta sugerida de visitas
                    composable(route = "ruta_sugerida") {
                        RutaProtegida(
                            navController,
                            listOf(Rol.TECNICO)
                        ) {
                            RutaSugeridaScreen(
                                onVolver = {
                                    navController.popBackStack()
                                },
                                onAbrirOrden = { orden ->
                                    navController.navigate("detalle/${orden.id}")
                                }
                            )
                        }
                    }

                    // HU-20: pantalla de notificaciones
                    composable(route = "notificaciones") {
                        RutaProtegida(
                            navController,
                            listOf(
                                Rol.TECNICO,
                                Rol.JEFE,
                                Rol.ADMINISTRADOR
                            )
                        ) {
                            NotificacionesScreen(navController)
                        }
                    }

                    composable(route = "detalle/{idOrden}") { backStackEntry ->
                        val idOrden = backStackEntry.arguments
                            ?.getString("idOrden") ?: ""

                        DetalleOrdenScreen(
                            navController = navController,
                            idOrden = idOrden
                        )
                    }


                    composable(route = "asignar/{idOrden}") { backStackEntry ->

                        val idOrden = backStackEntry.arguments
                            ?.getString("idOrden")
                            ?.toLongOrNull() ?: 0L

                        AsignarOrdenScreen(
                            navController = navController,
                            idOrden = idOrden
                        )
                    }


                    composable(route = "reasignar/{idOrden}") { backStackEntry ->

                        val idOrden = backStackEntry.arguments
                            ?.getString("idOrden")
                            ?.toLongOrNull() ?: 0L

                        ReasignarOrdenScreen(
                            navController = navController,
                            idOrden = idOrden
                        )
                    }


                    composable(route = "reprogramar/{idOrden}") { backStackEntry ->

                        val idOrden = backStackEntry.arguments
                            ?.getString("idOrden")
                            ?.toLongOrNull() ?: 0L

                        ReprogramarOrdenScreen(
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

                    composable(route = "clientes") {
                        ClientesScreen(navController)
                    }

                    composable(route = "locales/{clienteId}") { backStackEntry ->
                        val clienteId = backStackEntry.arguments
                            ?.getString("clienteId")?.toLongOrNull() ?: 0L
                        LocalesScreen(navController, clienteId)
                    }


                    composable(route = "equipos/{localId}") { backStackEntry ->
                        val localId = backStackEntry.arguments
                            ?.getString("localId")?.toLongOrNull() ?: 0L
                        EquiposScreen(navController, localId)
                    }

                    composable(route = "catalogos") {
                        CatalogosScreen(navController)
                    }
                    composable(route = "usuarios") {
                        RutaProtegida(
                            navController,
                            listOf(Rol.ADMINISTRADOR)
                        ) {
                            GestionUsuariosScreen(navController)
                        }
                    }


                    composable(route = "privacidad") {
                        PrivacidadScreen(navController)
                    }



                    composable(route = "disponibilidad") {
                        DisponibilidadScreen(navController)
                    }




                }
            }


        }
    }
}
