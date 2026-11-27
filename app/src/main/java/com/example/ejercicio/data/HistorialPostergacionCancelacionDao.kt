package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.ejercicio.model.HistorialPostergacionCancelacion
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialPostergacionCancelacionDao {

    @Insert
    suspend fun insertar(
        historial: HistorialPostergacionCancelacion
    ): Long

    @Query("""
        SELECT * FROM historial_postergaciones_cancelaciones
        WHERE ordenId = :ordenId
        ORDER BY fechaCambio DESC, id DESC
    """)
    fun obtenerPorOrden(
        ordenId: Long
    ): Flow<List<HistorialPostergacionCancelacion>>
}
