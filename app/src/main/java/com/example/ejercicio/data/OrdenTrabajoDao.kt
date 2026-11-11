package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.ejercicio.model.OrdenTrabajo
import kotlinx.coroutines.flow.Flow

@Dao
interface OrdenTrabajoDao {

    @Query("SELECT * FROM ordenes_trabajo ORDER BY fechaCreacion DESC")
    fun obtenerTodas(): Flow<List<OrdenTrabajo>>

    @Query("SELECT * FROM ordenes_trabajo WHERE id = :id")
    fun obtenerPorId(id: Long): Flow<OrdenTrabajo?>

    @Insert
    suspend fun insertar(orden: OrdenTrabajo): Long

    @Update
    suspend fun actualizar(orden: OrdenTrabajo)

    @Delete
    suspend fun eliminar(orden: OrdenTrabajo)
}