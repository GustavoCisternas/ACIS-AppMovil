package com.example.ejercicio.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ejercicio.util.guardarFotografia
import com.example.ejercicio.util.rememberPermisoCamara
import com.example.ejercicio.viewmodel.OrdenViewModel
import android.graphics.BitmapFactory
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private val AzulEvidencia = Color(0xFF163C64)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvidenciaScreen(
    navController: NavHostController,
    idOrden: String
) {
    var observaciones by remember { mutableStateOf("") }
    var fotoAgregada by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var guardandoEvidencia by remember {
        mutableStateOf(false)
    }
    val context = LocalContext.current
    val ordenViewModel: OrdenViewModel = viewModel()
    var fotografia by remember {
        mutableStateOf<Bitmap?>(null)
    }

    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotografia = bitmap
            fotoAgregada = true
            mensaje = "Fotografía capturada correctamente"
        } else {
            mensaje = "No se capturó ninguna fotografía"
        }
    }

    // HU-7: se explica y se pide el permiso de cámara antes de abrirla
    val pedirPermisoCamara = rememberPermisoCamara()

    LaunchedEffect(idOrden) {
        val ordenId = idOrden.toLongOrNull()

        if (ordenId != null) {
            val orden = ordenViewModel.obtenerOrden(ordenId).first()

            val ruta = orden?.fotoUri

            if (!ruta.isNullOrBlank()) {
                val imagenGuardada = withContext(Dispatchers.IO) {
                    val archivo = File(ruta)

                    if (archivo.exists()) {
                        BitmapFactory.decodeFile(archivo.absolutePath)
                    } else {
                        null
                    }
                }

                if (imagenGuardada != null) {
                    fotografia = imagenGuardada
                    fotoAgregada = true
                    mensaje = "Fotografía recuperada correctamente"
                } else {
                    mensaje = "No se encontró la fotografía guardada"
                }
            }
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar evidencia") },
                navigationIcon = {
                    TextButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Text("←", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulEvidencia,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F8FC))
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Evidencia de $idOrden",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AzulEvidencia
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Fotografía del mantenimiento",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulEvidencia
                    )

                    Text(
                        text = if (fotografia != null)
                            "Fotografía capturada"
                        else
                            "Sin fotografía seleccionada",
                        color = Color.Gray
                    )

                    fotografia?.let { bitmap ->
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Fotografía del mantenimiento",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            pedirPermisoCamara { camaraLauncher.launch(null) }
                        }
                    ) {
                        Text("Agregar fotografía")
                    }



                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Text(
                                text = "Observaciones del técnico",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulEvidencia
                            )

                            OutlinedTextField(
                                value = observaciones,
                                onValueChange = { observaciones = it },
                                label = {
                                    Text("Describa el trabajo realizado")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 4
                            )
                        }
                    }

                    Button(

                        onClick = {
                            val bitmap = fotografia
                            val ordenId = idOrden.toLongOrNull()

                            if (bitmap == null) {
                                mensaje = "Primero debes tomar una fotografía"
                            } else if (ordenId == null) {
                                mensaje = "Identificador de orden inválido"
                            } else {
                                guardandoEvidencia = true
                                try {
                                    val ruta = guardarFotografia(
                                        context = context,
                                        bitmap = bitmap,
                                        idOrden = ordenId
                                    )



                                    ordenViewModel.guardarEvidencia(
                                        idOrden = ordenId,
                                        rutaFoto = ruta,
                                        observaciones = observaciones,
                                        onExito = {
                                            guardandoEvidencia = false
                                            mensaje = "Evidencia guardada correctamente"
                                            observaciones = ""
                                            fotografia = null
                                            fotoAgregada = false
                                        },
                                        onError = { error ->
                                            guardandoEvidencia = false
                                            mensaje = "Error al guardar evidencia: $error"
                                        }
                                    )


                                } catch (e: Exception) {
                                    guardandoEvidencia = false
                                    mensaje = "Error al guardar evidencia: ${e.message}"
                                }
                            }
                        }
                        ,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = observaciones.isNotBlank() &&
                                fotoAgregada &&
                                !guardandoEvidencia,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulEvidencia
                        )
                    ) {
                        Text("Guardar evidencia")
                    }

                    if (mensaje.isNotEmpty()) {
                        Text(
                            text = mensaje,
                            color = AzulEvidencia,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}