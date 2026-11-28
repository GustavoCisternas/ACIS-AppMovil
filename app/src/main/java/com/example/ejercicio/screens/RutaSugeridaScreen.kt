
package com.example.ejercicio.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.model.OrdenTrabajo
import com.example.ejercicio.model.Rol
import com.example.ejercicio.util.SesionUsuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun RutaSugeridaScreen(
    onVolver: () -> Unit,
    onAbrirOrden: (OrdenTrabajo) -> Unit
) {
    val context = LocalContext.current

    val database = remember(context) {
        AppDatabase.getDatabase(
            context.applicationContext
        )
    }

    val dao = database.ordenTrabajoDao()

    // Identificar al técnico conectado
    val usuarioId = SesionUsuario.idActual
    val rolActual = SesionUsuario.rolActual

    val tecnicoActual by produceState<String?>(
        initialValue = null,
        key1 = usuarioId,
        key2 = rolActual
    ) {
        value = null

        if (rolActual == Rol.TECNICO && usuarioId != null) {
            value = withContext(Dispatchers.IO) {
                database.tecnicoDao()
                    .obtenerPorUsuarioId(usuarioId)
                    ?.nombre
            }
        }
    }

    // Inicio de la jornada
    val inicioDia = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    // Inicio del día siguiente
    val finDia = remember(inicioDia) {
        Calendar.getInstance().apply {
            timeInMillis = inicioDia
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
    }

    // Consultar únicamente las visitas del técnico
    val visitasFlow = remember(
        dao,
        inicioDia,
        finDia,
        tecnicoActual,
        rolActual
    ) {
        val tecnico = tecnicoActual

        if (
            rolActual != Rol.TECNICO ||
            tecnico.isNullOrBlank()
        ) {
            flowOf(emptyList<OrdenTrabajo>())
        } else {
            dao.obtenerVisitasDelDia(
                inicioDia = inicioDia,
                finDia = finDia,
                tecnico = tecnico
            )
        }
    }

    val visitas by visitasFlow.collectAsState(
        initial = emptyList()
    )

    val formatoFecha = remember {
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(20.dp)
    ) {

        TextButton(onClick = onVolver) {
            Text("← Volver")
        }

        Text(
            text = "Ruta sugerida",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF163A63)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Visitas del día ${
                formatoFecha.format(Date(inicioDia))
            }",
            style = MaterialTheme.typography.bodyLarge
        )

        tecnicoActual?.let {
            Text(
                text = "Técnico: $it",
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE8F0FA)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "${visitas.size} visitas programadas",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF163A63)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Ordenadas por prioridad y horario.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            tecnicoActual.isNullOrBlank() -> {
                Text(
                    text = "No se ha identificado un técnico vinculado a esta cuenta.",
                    color = Color.Gray
                )
            }

            visitas.isEmpty() -> {
                Text(
                    text = "No tienes visitas programadas para hoy.",
                    color = Color.Gray
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(
                        visitas,
                        key = { _, orden -> orden.id }
                    ) { indice, orden ->

                        TarjetaRutaSugerida(
                            posicion = indice + 1,
                            orden = orden,
                            onAbrirOrden = {
                                onAbrirOrden(orden)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaRutaSugerida(
    posicion: Int,
    orden: OrdenTrabajo,
    onAbrirOrden: () -> Unit
) {
    val prioridad = orden.prioridad

    val colorPrioridad = when (
        prioridad.trim().lowercase()
    ) {
        "alta" -> Color(0xFFC62828)
        "media" -> Color(0xFFEF6C00)
        "baja" -> Color(0xFF2E7D32)
        else -> Color.Gray
    }

    val formatoHora = remember {
        SimpleDateFormat(
            "HH:mm",
            Locale.getDefault()
        )
    }

    val horario = orden.fechaProgramada?.let {
        formatoHora.format(Date(it))
    } ?: "Sin horario"

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Parada $posicion",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF163A63)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "OT-%03d".format(orden.id),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Cliente: ${orden.cliente}"
            )

            Text(
                text = "Prioridad: $prioridad",
                color = colorPrioridad,
                fontWeight = FontWeight.Bold
            )

            Text(text = "Horario: $horario")

            Text(text = "Estado: ${orden.estado}")

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onAbrirOrden,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF163A63)
                )
            ) {
                Text("Ver orden de trabajo")
            }
        }
    }
}
