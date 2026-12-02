
package com.example.ejercicio.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ejercicio.model.Rol
import com.example.ejercicio.util.SesionUsuario
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.example.ejercicio.data.AppDatabase
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import com.example.ejercicio.data.SincronizacionRemota
import androidx.compose.runtime.LaunchedEffect



private val AzulACIS = Color(0xFF163C64)
private val FondoACIS = Color(0xFFF5F8FC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {

    val rol = SesionUsuario.rolActual ?: ""
    val nombre = SesionUsuario.nombreCompletoActual ?: ""

    // HU-20: contador de notificaciones del usuario conectado
    val usuarioId = SesionUsuario.idActual

    // Al entrar al Home: sube lo pendiente y baja lo nuevo desde Supabase
    val contexto = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(usuarioId) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            SincronizacionRemota.descargarTodo(
                AppDatabase.getDatabase(contexto.applicationContext)
            )
        }
    }

    val noLeidas by produceState(
        initialValue = 0,
        key1 = usuarioId
    ) {
        if (usuarioId == null) {
            value = 0
        } else {
            AppDatabase.getDatabase(
                navController.context.applicationContext
            ).notificacionDao()
                .contarNoLeidas(usuarioId)
                .collect { cantidad ->
                    value = cantidad
                }
        }
    }


    val tituloPanel = when (rol) {
        Rol.ADMINISTRADOR -> "Panel del administrador"
        Rol.JEFE -> "Panel de jefatura"
        Rol.CLIENTE -> "Panel del cliente"
        else -> "Panel del técnico"
    }

    Scaffold(
        topBar = {

            TopAppBar(
                title = {
                    Text(
                        text = "ACIS - $tituloPanel",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (
                        rol == Rol.TECNICO ||
                        rol == Rol.JEFE ||
                        rol == Rol.ADMINISTRADOR
                    ) {
                        IconButton(
                            onClick = {
                                navController.navigate("notificaciones")
                            }
                        ) {
                            BadgedBox(
                                badge = {
                                    if (noLeidas > 0) {
                                        Badge {
                                            Text(
                                                if (noLeidas > 99) "99+"
                                                else noLeidas.toString()
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notificaciones",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulACIS,
                    titleContentColor = Color.White
                )
            )

        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoACIS)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "¡Bienvenido, $nombre!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = AzulACIS
            )

            Text(
                text = rol,
                fontSize = 16.sp,
                color = Color.Gray
            )

            // Estas tarjetas tienen valores fijos; se conectarán a datos reales en EP-9
            if (rol != Rol.ADMINISTRADOR) {
                Text(
                    text = "Resumen de órdenes de trabajo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AzulACIS
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TarjetaResumen("05", "Asignadas", Modifier.weight(1f))
                    TarjetaResumen("02", "En proceso", Modifier.weight(1f))
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TarjetaResumen("03", "Completadas", Modifier.weight(1f))
                    TarjetaResumen("01", "Pendientes", Modifier.weight(1f))
                }
            }

            Text(
                text = "Accesos rápidos",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = AzulACIS
            )

            if (rol != Rol.ADMINISTRADOR) {
                Button(
                    onClick = { navController.navigate("ordenes") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulACIS),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (rol == Rol.JEFE) "Órdenes de trabajo" else "Mis órdenes de trabajo",
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            // HU-22: Acceso a ruta sugerida
            if (rol == Rol.TECNICO) {
                OutlinedButton(
                    onClick = {
                        navController.navigate("ruta_sugerida")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Ruta sugerida",
                        color = AzulACIS,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            if (rol == Rol.ADMINISTRADOR) {
                Button(
                    onClick = { navController.navigate("usuarios") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulACIS),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Gestión de usuarios",
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            if (rol == Rol.JEFE) {
                OutlinedButton(
                    onClick = { navController.navigate("clientes") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clientes, locales y equipos")
                }

                OutlinedButton(
                    onClick = { navController.navigate("disponibilidad") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Disponibilidad de técnicos")
                }
            }

            if (rol == Rol.ADMINISTRADOR || rol == Rol.JEFE) {
                OutlinedButton(
                    onClick = { navController.navigate("catalogos") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Catálogos")
                }

                OutlinedButton(
                    onClick = { navController.navigate("privacidad") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Privacidad de datos")
                }
            }

            OutlinedButton(
                onClick = { navController.navigate("perfil") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mi perfil")
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = {
                    SesionUsuario.cerrarSesion()
                    navController.navigate("login") {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Cerrar sesión", color = Color.Gray)
            }
        }
    }
}

@Composable
fun TarjetaResumen(
    cantidad: String,
    titulo: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = cantidad,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = AzulACIS
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = titulo,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}
