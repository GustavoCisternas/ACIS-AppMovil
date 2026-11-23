package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.ejercicio.model.HistorialReasignacion
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialReasignacionDao {

    // Guardar una reasignación
    @Insert
    suspend fun insertar(
        historial: HistorialReasignacion
    ): Long

    // Consultar el historial de una orden
    @Query("""
        SELECT * FROM historial_reasignaciones
        WHERE ordenId = :ordenId
        ORDER BY fechaReasignacion DESC, id DESC
    """)
    fun obtenerPorOrden(
        ordenId: Long
    ): Flow<List<HistorialReasignacion>>
}
