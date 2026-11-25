package com.example.ejercicio.screens

import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ejercicio.model.Rol
import com.example.ejercicio.viewmodel.UsuariosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionUsuariosScreen(navController: NavHostController) {

    val app = LocalContext.current.applicationContext as Application
    val viewModel: UsuariosViewModel = viewModel(factory = UsuariosViewModel.factory(app))

    val usuarios by viewModel.usuarios.collectAsState()
    val form by viewModel.form.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }

    val azul = Color(0xFF163C64)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de usuarios") },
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
                    containerColor = azul,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = azul,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo usuario")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F8FC))
                .padding(padding)
                .padding(16.dp)
        ) {

            AnimatedVisibility(visible = mensaje != null) {
                Text(
                    text = mensaje ?: "",
                    color = azul,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(usuarios, key = { it.id }) { u ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.nombreCompleto, fontWeight = FontWeight.Bold)
                                Text("@${u.nombreUsuario} · ${u.rol}", fontSize = 13.sp, color = Color.Gray)
                                Text(u.correo, fontSize = 13.sp, color = Color.Gray)
                                Text(
                                    text = if (u.activo) "Activo" else "Desactivado",
                                    fontSize = 12.sp,
                                    color = if (u.activo) Color(0xFF2E7D32) else Color(0xFFB00020)
                                )
                            }
                            Switch(
                                checked = u.activo,
                                onCheckedChange = { viewModel.cambiarEstado(u, it) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = {
                viewModel.limpiarFormulario()
                mostrarDialogo = false
            },
            title = { Text("Nuevo usuario") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {

                    CampoFormulario(
                        valor = form.nombreUsuario,
                        onCambio = viewModel::onNombreUsuarioChange,
                        etiqueta = "Usuario",
                        icono = Icons.Default.Person,
                        error = form.errores.nombreUsuario
                    )
                    CampoFormulario(
                        valor = form.nombreCompleto,
                        onCambio = viewModel::onNombreCompletoChange,
                        etiqueta = "Nombre completo",
                        icono = Icons.Default.Badge,
                        error = form.errores.nombreCompleto
                    )
                    CampoFormulario(
                        valor = form.correo,
                        onCambio = viewModel::onCorreoChange,
                        etiqueta = "Correo",
                        icono = Icons.Default.Email,
                        error = form.errores.correo,
                        tipoTeclado = KeyboardType.Email
                    )
                    CampoFormulario(
                        valor = form.clave,
                        onCambio = viewModel::onClaveChange,
                        etiqueta = "Contraseña inicial",
                        icono = Icons.Default.Lock,
                        error = form.errores.clave,
                        esClave = true,
                        tipoTeclado = KeyboardType.Password
                    )

                    Text("Perfil", fontWeight = FontWeight.Bold)

                    Rol.todos.forEach { rol ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = form.rol == rol,
                                onClick = { viewModel.onRolChange(rol) }
                            )
                            Text(rol)
                        }
                    }

                    AnimatedVisibility(visible = form.errorGeneral != null) {
                        Text(
                            text = form.errorGeneral ?: "",
                            color = Color(0xFFB00020),
                            fontSize = 14.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.crear { mostrarDialogo = false } },
                    enabled = !form.cargando
                ) {
                    Text(if (form.cargando) "Creando..." else "Crear")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.limpiarFormulario()
                    mostrarDialogo = false
                }) {
                    Text("Cancelar")
                }
            }
        )
    }
}