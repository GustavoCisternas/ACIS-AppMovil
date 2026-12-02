package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ejercicio.model.CatalogoItem
import com.example.ejercicio.model.Cliente
import com.example.ejercicio.model.Equipo
import com.example.ejercicio.model.Local
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {
    @Query("SELECT * FROM clientes ORDER BY nombre COLLATE NOCASE")
    fun obtenerTodos(): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE id = :id")
    fun obtenerPorId(id: Long): Flow<Cliente?>

    @Insert
    suspend fun insertar(cliente: Cliente): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(cliente: Cliente): Long
}

@Dao
interface LocalDao {
    @Query("SELECT * FROM locales WHERE clienteId = :clienteId ORDER BY nombre COLLATE NOCASE")
    fun obtenerPorCliente(clienteId: Long): Flow<List<Local>>

    @Query("SELECT * FROM locales WHERE id = :id")
    fun obtenerPorId(id: Long): Flow<Local?>

    @Insert
    suspend fun insertar(local: Local): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(local: Local): Long
}

@Dao
interface EquipoDao {
    @Query("SELECT * FROM equipos WHERE localId = :localId ORDER BY tipo COLLATE NOCASE, marca COLLATE NOCASE")
    fun obtenerPorLocal(localId: Long): Flow<List<Equipo>>


    @Query("""
    SELECT COUNT(*) FROM equipos
    WHERE id = :equipoId AND localId = :localId
""")
    suspend fun contarEquipoEnLocal(
        equipoId: Long,
        localId: Long
    ): Int


    // HU-21: consultar equipo asociado a una orden
    @Query("SELECT * FROM equipos WHERE id = :id LIMIT 1")
    fun obtenerPorId(id: Long): Flow<Equipo?>



    @Insert
    suspend fun insertar(equipo: Equipo): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(equipo: Equipo): Long

    // HU-13: la última mantención solo avanza, nunca retrocede
    @Query("""
        UPDATE equipos
        SET ultimaMantencion = :fecha
        WHERE id = :equipoId
          AND (ultimaMantencion IS NULL OR ultimaMantencion < :fecha)
    """)
    suspend fun actualizarUltimaMantencion(equipoId: Long, fecha: Long): Int
}

@Dao
interface CatalogoDao {
    @Query("SELECT * FROM catalogo_items WHERE categoria = :categoria ORDER BY nombre COLLATE NOCASE")
    fun obtenerPorCategoria(categoria: String): Flow<List<CatalogoItem>>

    @Query("SELECT * FROM catalogo_items WHERE categoria = :categoria AND activo = 1 ORDER BY nombre COLLATE NOCASE")
    fun obtenerActivos(categoria: String): Flow<List<CatalogoItem>>

    @Query("SELECT COUNT(*) FROM catalogo_items WHERE categoria = :categoria AND nombre = :nombre COLLATE NOCASE")
    suspend fun contarIguales(categoria: String, nombre: String): Int

    @Insert
    suspend fun insertar(item: CatalogoItem): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarVarios(items: List<CatalogoItem>)

    @Query("UPDATE catalogo_items SET activo = :activo WHERE id = :id")
    suspend fun cambiarActivo(id: Long, activo: Boolean)
}