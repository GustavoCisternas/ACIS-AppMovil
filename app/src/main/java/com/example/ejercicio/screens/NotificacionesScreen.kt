
package com.example.ejercicio.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.util.SesionUsuario
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
fun NotificacionesScreen(
    navController: NavHostController
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    val dao = remember {
        AppDatabase.getDatabase(context.applicationContext)
            .notificacionDao()
    }

    val usuarioId = SesionUsuario.idActual

    val flujo = remember(usuarioId) {
        if (usuarioId != null) {
            dao.obtenerPorUsuario(usuarioId)
        } else {
            flowOf(emptyList())
        }
    }

    val notificaciones by flujo.collectAsState(
        initial = emptyList()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(
            onClick = { navController.popBackStack() }
        ) {
            Text("Volver")
        }

        Text(
            text = "Mis notificaciones",
            style = MaterialTheme.typography.headlineSmall
        )

        if (notificaciones.isEmpty()) {
            Text("No tienes notificaciones registradas.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notificaciones, key = { it.id }) { notificacion ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = notificacion.titulo,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(notificacion.mensaje)

                            Text(
                                if (notificacion.leida)
                                    "Leída"
                                else
                                    "Pendiente de lectura"
                            )

                            if (!notificacion.leida) {
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            usuarioId?.let { id ->
                                                dao.marcarComoLeida(
                                                    notificacionId = notificacion.id,
                                                    usuarioId = id
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Text("Marcar como leída")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
