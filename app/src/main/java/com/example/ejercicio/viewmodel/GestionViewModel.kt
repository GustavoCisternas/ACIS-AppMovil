package com.example.ejercicio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.model.CatalogoInicial
import com.example.ejercicio.model.CatalogoItem
import com.example.ejercicio.model.Cliente
import com.example.ejercicio.model.Equipo
import com.example.ejercicio.model.Local
import com.example.ejercicio.util.ValidadorGestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Maneja clientes, locales, equipos y catálogos (HU-9, HU-10 y HU-11)
class GestionViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val clienteDao = db.clienteDao()
    private val localDao = db.localDao()
    private val equipoDao = db.equipoDao()
    private val catalogoDao = db.catalogoDao()

    val clientes: StateFlow<List<Cliente>> = clienteDao.obtenerTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Opciones iniciales de los catálogos; si ya existen, se ignoran
        viewModelScope.launch { catalogoDao.insertarVarios(CatalogoInicial.items) }
    }

    // ---------- Consultas ----------
    fun cliente(id: Long): Flow<Cliente?> = clienteDao.obtenerPorId(id)
    fun locales(clienteId: Long): Flow<List<Local>> = localDao.obtenerPorCliente(clienteId)
    fun local(id: Long): Flow<Local?> = localDao.obtenerPorId(id)
    fun equipos(localId: Long): Flow<List<Equipo>> = equipoDao.obtenerPorLocal(localId)
    fun catalogo(categoria: String): Flow<List<CatalogoItem>> =
        catalogoDao.obtenerPorCategoria(categoria)
    fun catalogoActivo(categoria: String): Flow<List<CatalogoItem>> =
        catalogoDao.obtenerActivos(categoria)

    // ---------- Altas ----------
    fun agregarCliente(nombre: String) {
        viewModelScope.launch { clienteDao.insertar(Cliente(nombre = nombre.trim())) }
    }

    fun agregarLocal(clienteId: Long, nombre: String, direccion: String, administrador: String) {
        viewModelScope.launch {
            localDao.insertar(
                Local(
                    clienteId = clienteId,
                    nombre = nombre.trim(),
                    direccion = direccion.trim(),
                    administrador = administrador.trim()
                )
            )
        }
    }

    fun agregarEquipo(
        localId: Long,
        tipo: String,
        marca: String,
        modelo: String,
        ubicacion: String,
        ultimaMantencion: Long?
    ) {
        viewModelScope.launch {
            equipoDao.insertar(
                Equipo(
                    localId = localId,
                    tipo = tipo,
                    marca = marca.trim(),
                    modelo = modelo.trim(),
                    ubicacion = ubicacion,
                    ultimaMantencion = ultimaMantencion
                )
            )
        }
    }

    // ---------- Catálogos ----------
    fun agregarItem(
        categoria: String,
        nombre: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        val limpio = nombre.trim()
        val error = ValidadorGestion.validarNombre(limpio, "El nombre de la opción")
        if (error != null) {
            onError(error)
            return
        }
        viewModelScope.launch {
            if (catalogoDao.contarIguales(categoria, limpio) > 0) {
                onError("Ya existe \"$limpio\" en este catálogo")
            } else {
                catalogoDao.insertar(CatalogoItem(categoria = categoria, nombre = limpio))
                onExito()
            }
        }
    }

    // Se desactiva en vez de borrar, para no romper órdenes y equipos ya registrados
    fun cambiarActivo(item: CatalogoItem, activo: Boolean) {
        viewModelScope.launch { catalogoDao.cambiarActivo(item.id, activo) }
    }
}