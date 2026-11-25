package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.ejercicio.model.HistorialReprogramacion
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialReprogramacionDao {

    // Guardar un cambio de prioridad o fecha
    @Insert
    suspend fun insertar(
        historial: HistorialReprogramacion
    ): Long

    // Consultar historial de una orden
    @Query("""
        SELECT * FROM historial_reprogramaciones
        WHERE ordenId = :ordenId
        ORDER BY fechaModificacion DESC, id DESC
    """)
    fun obtenerPorOrden(
        ordenId: Long
    ): Flow<List<HistorialReprogramacion>>
}
