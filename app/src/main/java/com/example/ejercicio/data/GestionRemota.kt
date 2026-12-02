package com.example.ejercicio.data

import com.example.ejercicio.model.Cliente
import com.example.ejercicio.model.Equipo
import com.example.ejercicio.model.Local
import io.github.jan.supabase.postgrest.from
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

// Descarga desde Supabase lo que este celular todavía no tiene.
// El orden importa: primero clientes, luego locales, luego equipos y órdenes.
object SincronizacionRemota {
    suspend fun descargarTodo(db: AppDatabase) {
        try {
            val gestion = GestionRemotaRepository()
            gestion.listarClientes().forEach { db.clienteDao().insertarSiNoExiste(it.aLocal()) }
            gestion.listarLocales().forEach { db.localDao().insertarSiNoExiste(it.aLocal()) }
            gestion.listarEquipos().forEach { db.equipoDao().insertarSiNoExiste(it.aLocal()) }
            OrdenesRemotasRepository().listar()
                .forEach { db.ordenTrabajoDao().insertarSiNoExiste(it.aLocal()) }
        } catch (e: Exception) {
            // Sin conexión o sin permiso: la app sigue con lo que hay en el celular
            android.util.Log.e("ACIS_SYNC", "No se pudo descargar desde Supabase", e)
        }
    }
}