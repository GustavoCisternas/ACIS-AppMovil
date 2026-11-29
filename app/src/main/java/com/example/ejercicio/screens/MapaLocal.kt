
package com.example.ejercicio.screens

import android.content.Intent
import android.content.ActivityNotFoundException
import android.location.Geocoder
import android.net.Uri

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import org.maplibre.android.MapLibre
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Point
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

import java.util.Locale

private val AzulMapa = Color(0xFF163C64)

@Composable
fun MapaLocal(
    direccion: String,
    nombreLocal: String
) {
    val context = LocalContext.current

    var coordenadas by remember(direccion) {
        mutableStateOf<LatLng?>(null)
    }

    var cargando by remember(direccion) {
        mutableStateOf(true)
    }

    var error by remember(direccion) {
        mutableStateOf<String?>(null)
    }

    var errorNavegacion by remember(direccion) {
        mutableStateOf<String?>(null)
    }

    // HU-23: convertir direccion en coordenadas
    LaunchedEffect(direccion) {

        cargando = true
        error = null
        coordenadas = null

        if (direccion.isBlank()) {
            error = "El local no tiene una dirección registrada."
            cargando = false
            return@LaunchedEffect
        }

        coordenadas = withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(
                    context,
                    Locale.forLanguageTag("es-CL")
                )

                @Suppress("DEPRECATION")
                val resultados = geocoder.getFromLocationName(
                    direccion,
                    1
                )

                resultados?.firstOrNull()?.let {
                    LatLng(
                        it.latitude,
                        it.longitude
                    )
                }

            } catch (e: java.io.IOException) {
                null
            } catch (e: IllegalArgumentException) {
                null
            }
        }

        if (coordenadas == null) {
            error = "No fue posible localizar la dirección."
        }

        cargando = false
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Ubicación del local",
                color = AzulMapa,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = direccion,
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            val ubicacion = coordenadas

            when {

                cargando -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = AzulMapa
                            )

                            Text("Buscando ubicación...")
                        }
                    }
                }

                ubicacion != null -> {
                    MapaInteractivoLocal(
                        coordenadas = ubicacion,
                        nombreLocal = nombreLocal
                    )
                }

                else -> {
                    Text(
                        text = error
                            ?: "Ubicación no disponible.",
                        color =
                            MaterialTheme.colorScheme.error
                    )
                }
            }

            // HU-23: abrir aplicacion de navegacion
            Button(
                onClick = {

                    errorNavegacion = null

                    val destino = coordenadas?.let {
                        "${it.latitude},${it.longitude}"
                    } ?: direccion

                    val destinoCodificado =
                        Uri.encode(destino)

                    val uriNavegacion = Uri.parse(
                        "google.navigation:q=$destinoCodificado"
                    )

                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        uriNavegacion
                    )

                    try {

                        context.startActivity(intent)

                    } catch (e: ActivityNotFoundException) {

                        val uriAlternativa = Uri.parse(
                            "https://www.google.com/maps/dir/" +
                                    "?api=1&destination=" +
                                    destinoCodificado
                        )

                        try {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    uriAlternativa
                                )
                            )
                        } catch (e: ActivityNotFoundException) {
                            errorNavegacion =
                                "No hay una aplicación de navegación disponible."
                        }
                    }
                },
                enabled = direccion.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AzulMapa
                )
            ) {
                Text("Cómo llegar")
            }

            errorNavegacion?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun MapaInteractivoLocal(
    coordenadas: LatLng,
    nombreLocal: String
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var errorMapa by remember(coordenadas) {
        mutableStateOf(false)
    }

    val mapView = remember(
        context,
        coordenadas,
        nombreLocal
    ) {

        MapLibre.getInstance(context.applicationContext)

        MapView(context).apply {

            onCreate(null)

            addOnDidFailLoadingMapListener {
                errorMapa = true
            }

            getMapAsync { mapa ->

                mapa.setStyle(
                    Style.Builder().fromUri(
                        "https://tiles.openfreemap.org/styles/liberty"
                    )
                ) {

                    mapa.cameraPosition =
                        CameraPosition.Builder()
                            .target(coordenadas)
                            .zoom(16.0)
                            .build()

                    // HU-23: marcador visible del local
                    val fuenteLocal = GeoJsonSource(
                        "ubicacion-local",
                        Point.fromLngLat(
                            coordenadas.longitude,
                            coordenadas.latitude
                        )
                    )

                    it.addSource(fuenteLocal)

                    val marcadorLocal = CircleLayer(
                        "marcador-local",
                        "ubicacion-local"
                    ).withProperties(
                        PropertyFactory.circleRadius(10f),
                        PropertyFactory.circleColor(
                            android.graphics.Color.RED
                        ),
                        PropertyFactory.circleStrokeColor(
                            android.graphics.Color.WHITE
                        ),
                        PropertyFactory.circleStrokeWidth(3f)
                    )

                    it.addLayer(marcadorLocal)
                }
            }
        }
    }

    // Gestionar ciclo de vida del mapa
    DisposableEffect(mapView, lifecycleOwner) {

        val lifecycle = lifecycleOwner.lifecycle
        var iniciado = false
        var reanudado = false
        var destruido = false

        fun sincronizarEstado() {
            val estado = lifecycle.currentState

            if (
                estado.isAtLeast(Lifecycle.State.STARTED)
                && !iniciado
            ) {
                mapView.onStart()
                iniciado = true
            }

            if (
                estado.isAtLeast(Lifecycle.State.RESUMED)
                && !reanudado
            ) {
                mapView.onResume()
                reanudado = true
            }

            if (
                !estado.isAtLeast(Lifecycle.State.RESUMED)
                && reanudado
            ) {
                mapView.onPause()
                reanudado = false
            }

            if (
                !estado.isAtLeast(Lifecycle.State.STARTED)
                && iniciado
            ) {
                mapView.onStop()
                iniciado = false
            }
        }

        fun destruirMapa() {
            if (!destruido) {

                if (reanudado) {
                    mapView.onPause()
                    reanudado = false
                }

                if (iniciado) {
                    mapView.onStop()
                    iniciado = false
                }

                mapView.onDestroy()
                destruido = true
            }
        }

        val observer = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_DESTROY) {
                destruirMapa()
            } else if (!destruido) {
                sincronizarEstado()
            }
        }

        lifecycle.addObserver(observer)

        if (!destruido) {
            sincronizarEstado()
        }

        onDispose {
            lifecycle.removeObserver(observer)
            destruirMapa()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    )

    if (errorMapa) {
        Text(
            text = "No se pudo cargar el mapa. Comprueba tu conexión.",
            color = MaterialTheme.colorScheme.error
        )
    }

    Text(
        text = "© OpenStreetMap contributors · OpenFreeMap",
        fontSize = 10.sp,
        color = Color.Gray
    )
}
