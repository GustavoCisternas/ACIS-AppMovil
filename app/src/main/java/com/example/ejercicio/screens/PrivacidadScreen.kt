package com.example.ejercicio.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ejercicio.util.PoliticaRetencion
import com.example.ejercicio.util.RetencionDatos
import kotlinx.coroutines.launch

// HU-6: definir por cuánto tiempo se conservan las fotos y ubicaciones
@Composable
fun PrivacidadScreen(navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var dias by remember { mutableStateOf(PoliticaRetencion.dias(context)) }
    var mensaje by remember { mutableStateOf("") }

    Scaffold(topBar = { BarraAcis("Privacidad de datos", navController) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoAcis)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Plazo de retención",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = ColorAcis
            )
            Text(
                "Las fotografías y ubicaciones de las órdenes se eliminan " +
                        "automáticamente cuando superan este plazo. " +
                        "Los estados y tiempos de la orden se conservan.",
                color = Color.Gray
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PoliticaRetencion.OPCIONES.forEach { opcion ->
                    FilterChip(
                        selected = dias == opcion,
                        onClick = {
                            dias = opcion
                            PoliticaRetencion.guardar(context, opcion)
                            mensaje = "Plazo guardado: $opcion días"
                        },
                        label = { Text("$opcion días") }
                    )
                }
            }

            Button(
                onClick = {
                    scope.launch {
                        val cantidad = RetencionDatos.purgar(context)
                        mensaje = if (cantidad == 0) {
                            "No había datos vencidos"
                        } else {
                            "Se eliminaron las fotos y ubicaciones de $cantidad registros"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ColorAcis)
            ) { Text("Aplicar ahora") }

            if (mensaje.isNotEmpty()) {
                Text(mensaje, color = ColorAcis)
            }
        }
    }
}