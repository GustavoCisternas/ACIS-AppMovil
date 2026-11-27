package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ejercicio.model.Tecnico
import com.example.ejercicio.model.DisponibilidadTecnico
import kotlinx.coroutines.flow.Flow

@Dao
interface TecnicoDao {

    // Obtener todos los técnicos activos
    @Query("SELECT * FROM tecnicos WHERE activo = 1 ORDER BY nombre")
    fun obtenerTecnicos(): Flow<List<Tecnico>>

    // Registrar un nuevo técnico
    @Insert
    suspend fun insertarTecnico(tecnico: Tecnico): Long

    // Registrar o actualizar disponibilidad por fecha
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarDisponibilidad(
        disponibilidad: DisponibilidadTecnico
    )

    // Consultar disponibilidad de un técnico
    @Query("""
        SELECT * FROM disponibilidad_tecnicos
        WHERE tecnicoId = :tecnicoId
        ORDER BY fecha
    """)
    fun obtenerDisponibilidad(
        tecnicoId: Long
    ): Flow<List<DisponibilidadTecnico>>

    // Obtener técnicos disponibles para una fecha

    // Obtener técnicos disponibles durante un día
    @Query("""
        SELECT * FROM tecnicos
        WHERE activo = 1
        AND id NOT IN (
            SELECT tecnicoId
            FROM disponibilidad_tecnicos
            WHERE fecha >= :inicioDia
            AND fecha < :finDia
            AND disponible = 0
        )
        ORDER BY nombre
    """)
    fun obtenerTecnicosDisponibles(
        inicioDia: Long,
        finDia: Long
    ): Flow<List<Tecnico>>
    // HU-20: buscar técnico vinculado a una cuenta
    @Query("""
    SELECT * FROM tecnicos
    WHERE usuarioId = :usuarioId
    LIMIT 1
""")
    suspend fun obtenerPorUsuarioId(
        usuarioId: Long
    ): Tecnico?
}
