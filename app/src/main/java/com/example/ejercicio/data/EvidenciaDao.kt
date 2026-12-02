package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.ejercicio.model.Evidencia
import kotlinx.coroutines.flow.Flow

@Dao
interface EvidenciaDao {

    // Guardar una nueva evidencia
    @Insert
    suspend fun insertar(evidencia: Evidencia): Long

    // Obtener todas las evidencias de una orden
    @Query("""
        SELECT * FROM evidencias
        WHERE idOrden = :idOrden
        ORDER BY fechaCreacion DESC
    """)
    fun obtenerPorOrden(idOrden: Long): Flow<List<Evidencia>>

    @Query("SELECT * FROM evidencias WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Long): Evidencia?

    // Eliminar una evidencia por su identificador
    @Query("DELETE FROM evidencias WHERE id = :id")
    suspend fun eliminarPorId(id: Long)
}