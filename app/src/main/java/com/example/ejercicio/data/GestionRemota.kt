package com.example.ejercicio.data

import com.example.ejercicio.model.Cliente
import com.example.ejercicio.model.Equipo
import com.example.ejercicio.model.Local
import io.github.jan.supabase.postgrest.from
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Clientes ----------
@Serializable
data class ClienteRemoto(
    val id: Long,
    val nombre: String? = null,
    @SerialName("fecha_creacion") val fechaCreacion: Long? = null
)

@Serializable
data class ClienteNuevoRemoto(
    val nombre: String,
    @SerialName("fecha_creacion") val fechaCreacion: Long
)

fun ClienteRemoto.aLocal() = Cliente(
    id = id,
    nombre = nombre ?: "",
    fechaCreacion = fechaCreacion ?: System.currentTimeMillis()
)

// ---------- Locales ----------
@Serializable
data class LocalRemoto(
    val id: Long,
    @SerialName("cliente_id") val clienteId: Long,
    val nombre: String? = null,
    val direccion: String? = null,
    val administrador: String? = null
)

@Serializable
data class LocalNuevoRemoto(
    @SerialName("cliente_id") val clienteId: Long,
    val nombre: String,
    val direccion: String,
    val administrador: String
)

fun LocalRemoto.aLocal() = Local(
    id = id,
    clienteId = clienteId,
    nombre = nombre ?: "",
    direccion = direccion ?: "",
    administrador = administrador ?: ""
)

// ---------- Equipos ----------
@Serializable
data class EquipoRemoto(
    val id: Long,
    @SerialName("local_id") val localId: Long,
    val tipo: String? = null,
    val marca: String? = null,
    val modelo: String? = null,
    val ubicacion: String? = null,
    @SerialName("ultima_mantencion") val ultimaMantencion: Long? = null
)

@Serializable
data class EquipoNuevoRemoto(
    @SerialName("local_id") val localId: Long,
    val tipo: String,
    val marca: String,
    val modelo: String,
    val ubicacion: String,
    @SerialName("ultima_mantencion") val ultimaMantencion: Long?
)

fun EquipoRemoto.aLocal() = Equipo(
    id = id,
    localId = localId,
    tipo = tipo ?: "",
    marca = marca ?: "",
    modelo = modelo ?: "",
    ubicacion = ubicacion ?: "Interior",
    ultimaMantencion = ultimaMantencion
)

// ---------- Acceso a Supabase ----------
class GestionRemotaRepository {
    private val clientes get() = SupabaseProvider.client.from("clientes")
    private val locales get() = SupabaseProvider.client.from("locales")
    private val equipos get() = SupabaseProvider.client.from("equipos")

    suspend fun listarClientes(): List<ClienteRemoto> =
        clientes.select().decodeList<ClienteRemoto>()

    suspend fun listarLocales(): List<LocalRemoto> =
        locales.select().decodeList<LocalRemoto>()

    suspend fun listarEquipos(): List<EquipoRemoto> =
        equipos.select().decodeList<EquipoRemoto>()

    suspend fun crearCliente(nuevo: ClienteNuevoRemoto): ClienteRemoto =
        clientes.insert(nuevo) { select() }.decodeSingle<ClienteRemoto>()

    suspend fun crearLocal(nuevo: LocalNuevoRemoto): LocalRemoto =
        locales.insert(nuevo) { select() }.decodeSingle<LocalRemoto>()

    suspend fun crearEquipo(nuevo: EquipoNuevoRemoto): EquipoRemoto =
        equipos.insert(nuevo) { select() }.decodeSingle<EquipoRemoto>()
}

// Sincronización con Supabase.
// Orden importante: primero se suben los cambios pendientes, y luego se baja
// lo nuevo, saltándose las órdenes con cambios locales sin subir.
object SincronizacionRemota {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun descargarTodo(db: AppDatabase) {
        // 1) Reintenta subir lo que quedó pendiente (por ejemplo, por falta de señal)
        subirPendientes(db)
        subirEvidenciasPendientes(db)

        // 2) Baja lo que hay en Supabase
        try {
            val gestion = GestionRemotaRepository()
            gestion.listarClientes().forEach { db.clienteDao().insertarSiNoExiste(it.aLocal()) }
            gestion.listarLocales().forEach { db.localDao().insertarSiNoExiste(it.aLocal()) }
            gestion.listarEquipos().forEach { db.equipoDao().insertarSiNoExiste(it.aLocal()) }

            val dao = db.ordenTrabajoDao()
            OrdenesRemotasRepository().listar().forEach { remota ->
                val local = remota.aLocal()

                // No se pisa una orden con cambios locales sin subir
                if (local.id in OrdenesPendientes.obtener()) return@forEach

                val existente = dao.obtenerPorId(local.id).first()
                if (existente == null) {
                    dao.insertarSiNoExiste(local)
                } else {
                    // fotoUri es solo del celular: se conserva la local
                    val actualizada = local.copy(fotoUri = existente.fotoUri)
                    if (actualizada != existente) dao.actualizar(actualizada)
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sin conexión o sin permiso: la app sigue con lo que hay en el celular
            android.util.Log.e("ACIS_SYNC", "No se pudo descargar desde Supabase", e)
        }
    }

    // Sube el estado actual de una orden. Se marca como pendiente ANTES de subir,
    // y solo se quita de la lista cuando Supabase la recibió.
    fun subirOrden(db: AppDatabase, idOrden: Long) {
        OrdenesPendientes.agregar(idOrden)
        scope.launch {
            try {
                val orden = db.ordenTrabajoDao().obtenerPorId(idOrden).first()
                if (orden == null) {
                    OrdenesPendientes.quitar(idOrden)
                    return@launch
                }
                OrdenesRemotasRepository().actualizar(orden)
                OrdenesPendientes.quitar(idOrden)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                // Queda en la lista de pendientes para reintentar
                android.util.Log.e("ACIS_SYNC", "Orden $idOrden queda pendiente de subir", e)
            }
        }
    }

    // Reintenta subir todas las órdenes pendientes
    suspend fun subirPendientes(db: AppDatabase) {
        OrdenesPendientes.obtener().forEach { id ->
            try {
                val orden = db.ordenTrabajoDao().obtenerPorId(id).first()
                if (orden == null) {
                    OrdenesPendientes.quitar(id)
                } else {
                    OrdenesRemotasRepository().actualizar(orden)
                    OrdenesPendientes.quitar(id)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("ACIS_SYNC", "Sigue pendiente la orden $id", e)
            }
        }
    }

    // Sube una evidencia; si no hay conexión queda pendiente
    fun subirEvidencia(db: AppDatabase, idLocal: Long) {
        EvidenciasPendientes.agregar(idLocal)
        scope.launch { intentarSubirEvidencia(db, idLocal) }
    }

    private suspend fun intentarSubirEvidencia(db: AppDatabase, idLocal: Long) {
        try {
            val evidencia = db.evidenciaDao().buscarPorId(idLocal)
            val archivo = evidencia?.let { File(it.fotoUri) }

            // Si ya no existe (por ejemplo, la foto se eliminó), no hay nada que subir
            if (evidencia == null || evidencia.fotoUri.isBlank() || archivo?.exists() != true) {
                EvidenciasPendientes.quitar(idLocal)
                return
            }

            EvidenciasRemotasRepository().subir(
                idOrden = evidencia.idOrden,
                archivo = archivo,
                observaciones = evidencia.observaciones,
                fechaCreacion = evidencia.fechaCreacion
            )
            EvidenciasPendientes.quitar(idLocal)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.e("ACIS_SYNC", "Evidencia $idLocal queda pendiente", e)
        }
    }

    suspend fun subirEvidenciasPendientes(db: AppDatabase) {
        EvidenciasPendientes.obtener().forEach { intentarSubirEvidencia(db, it) }
    }
}