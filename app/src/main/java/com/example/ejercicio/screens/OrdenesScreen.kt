
package com.example.ejercicio.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.model.OrdenTrabajo
import com.example.ejercicio.viewmodel.OrdenViewModel
import com.example.ejercicio.util.SesionUsuario
import com.example.ejercicio.model.Rol
import com.example.ejercicio.data.AppDatabase
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val AzulOrdenes = Color(0xFF163C64)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdenesScreen(
    navController: NavHostController,
    viewModel: OrdenViewModel = viewModel()
) {

    val ordenes by viewModel.ordenes.collectAsState()
    var busqueda by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.sincronizarOrdenes()
    }

// HU-20: identificar al usuario conectado
    val rolActual = SesionUsuario.rolActual
    val usuarioId = SesionUsuario.idActual

// Buscar el técnico vinculado a la cuenta
    val tecnicoActual by produceState<String?>(
        initialValue = null,
        key1 = usuarioId,
        key2 = rolActual
    ) {
        value = null

        if (rolActual == Rol.TECNICO && usuarioId != null) {
            value = withContext(Dispatchers.IO) {
                AppDatabase.getDatabase(
                    navController.context.applicationContext
                ).tecnicoDao()
                    .obtenerPorUsuarioId(usuarioId)
                    ?.nombre
            }
        }
    }

// Primero restringir las órdenes según el rol
    val ordenesPermitidas = when (rolActual) {
        Rol.ADMINISTRADOR, Rol.JEFE -> ordenes

        Rol.TECNICO -> {
            if (tecnicoActual == null) {
                emptyList()
            } else {
                ordenes.filter {
                    it.tecnico.equals(
                        tecnicoActual,
                        ignoreCase = true
                    )
                }
            }
        }

        else -> emptyList()
    }

// Después aplicar la búsqueda

// HU-21: ordenar por fecha programada y prioridad
    val filtradas = ordenesPermitidas
        .filter {
            codigoOrden(it).contains(busqueda, ignoreCase = true) ||
                    it.cliente.contains(busqueda, ignoreCase = true) ||
                    it.tecnico.contains(busqueda, ignoreCase = true)
        }
        .sortedWith(
            compareBy<OrdenTrabajo> {
                it.fechaProgramada ?: Long.MAX_VALUE
            }.thenBy {
                when (it.prioridad.trim().lowercase()) {
                    "alta" -> 0
                    "media" -> 1
                    "baja" -> 2
                    else -> 3
                }
            }.thenBy {
                it.id
            }
        )



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis órdenes de trabajo") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulOrdenes,
                    titleContentColor = Color.White
                )
            )
        },

        floatingActionButton = {
            if (rolActual == Rol.JEFE ||
                rolActual == Rol.ADMINISTRADOR
            ) {
                FloatingActionButton(
                    onClick = { navController.navigate("agregar") },
                    containerColor = AzulOrdenes,
                    contentColor = Color.White
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Nueva orden"
                    )
                }
            }
        }

    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F8FC))
                .padding(paddingValues)
        ) {

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar por código, cliente o técnico") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            )

            if (filtradas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (ordenes.isEmpty())
                            "Aún no hay órdenes de trabajo.\nPresiona + para crear la primera."
                        else
                            "No hay resultados para tu búsqueda.",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtradas, key = { it.id }) { orden ->
                        TarjetaOrden(
                            orden = orden,
                            onClick = { navController.navigate("detalle/${orden.id}") }
                        )
                    }
                }
            }
        }
    }
}

private fun codigoOrden(orden: OrdenTrabajo): String = "OT-%03d".format(orden.id)

@Composable
private fun TarjetaOrden(orden: OrdenTrabajo, onClick: () -> Unit) {


    // HU-21: obtener información del local y equipo
    val context = androidx.compose.ui.platform.LocalContext.current

    val database = remember(context) {
        AppDatabase.getDatabase(context.applicationContext)
    }

    val local by remember(database, orden.localId) {
        orden.localId?.let { database.localDao().obtenerPorId(it) }
            ?: kotlinx.coroutines.flow.flowOf(null)
    }.collectAsState(initial = null)

    val equipo by remember(database, orden.equipoId) {
        orden.equipoId?.let { database.equipoDao().obtenerPorId(it) }
            ?: kotlinx.coroutines.flow.flowOf(null)
    }.collectAsState(initial = null)


    // El color del estado cambia con una animación suave
    val colorEstado by animateColorAsState(
        targetValue = when (orden.estado) {
            "Pendiente" -> Color(0xFFB7791F)
            "En proceso" -> Color(0xFF1976D2)
            "No realizada" -> Color(0xFFB3261E)
            else -> Color(0xFF228B55)
        },
        label = "colorEstado"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = codigoOrden(orden),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AzulOrdenes
            )
            Text(text = "Cliente: ${orden.cliente}", fontSize = 15.sp)

            Text(
                text = "Local: ${local?.nombre ?: "No especificado"}",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Text(
                text = "Equipo: " +
                        (equipo?.let {
                            "${it.tipo} - ${it.marca} ${it.modelo}"
                        } ?: "No especificado"),
                fontSize = 14.sp,
                color = Color.DarkGray
            )


            Text(
                text = "Fecha programada: " +
                        (orden.fechaProgramada?.let {
                            java.text.SimpleDateFormat(
                                "dd/MM/yyyy",
                                java.util.Locale("es", "CL")
                            ).format(java.util.Date(it))
                        } ?: "Sin programar"),
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Text(
                text = "${orden.tipo} · Prioridad ${orden.prioridad}",
                fontSize = 14.sp,
                color = Color.DarkGray
            )
            Text(
                text = "Estado: ${orden.estado}",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorEstado
            )
            Text(
                text = "Ver detalle →",
                fontSize = 14.sp,
                color = AzulOrdenes,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}