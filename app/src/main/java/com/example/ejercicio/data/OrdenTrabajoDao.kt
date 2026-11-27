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


    // HU-16: asignar una orden de trabajo a un técnico
    @Query("""
        UPDATE ordenes_trabajo
        SET tecnico = :tecnico,
            estado = 'Asignada',
            asignadoPor = :asignadoPor,
            fechaAsignacion = :fechaAsignacion
        WHERE id = :ordenId
          AND estado = 'Creada'
    """)
    suspend fun asignarOrden(
        ordenId: Long,
        tecnico: String,
        asignadoPor: String,
        fechaAsignacion: Long
    ): Int


    @Delete
    suspend fun eliminar(orden: OrdenTrabajo)


    // HU-17: cambiar el técnico de una orden
    // solamente si todavía está asignada
    @Query("""
        UPDATE ordenes_trabajo
        SET tecnico = :tecnicoNuevo
        WHERE id = :ordenId
        AND estado = 'Asignada'
    """)
    suspend fun reasignarTecnico(
        ordenId: Long,
        tecnicoNuevo: String
    ): Int

    // HU-18: actualizar prioridad y fecha programada
    @Query("""
        UPDATE ordenes_trabajo
        SET prioridad = :nuevaPrioridad,
            fechaProgramada = :nuevaFecha
        WHERE id = :ordenId
    """)
    suspend fun actualizarPlanificacion(
        ordenId: Long,
        nuevaPrioridad: String,
        nuevaFecha: Long?
    ): Int


    // HU-19: postergar o cancelar una orden de trabajo
    @Query("""
        UPDATE ordenes_trabajo
        SET estado = :nuevoEstado
        WHERE id = :ordenId
          AND estado IN ('Creada', 'Pendiente', 'Asignada')
    """)
    suspend fun cambiarEstadoPlanificacion(
        ordenId: Long,
        nuevoEstado: String
    ): Int


}