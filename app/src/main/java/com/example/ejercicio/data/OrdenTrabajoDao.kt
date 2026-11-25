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

    @Query("SELECT * FROM ordenes_trabajo WHERE LOWER(tecnico) = LOWER(:nombre) ORDER BY fechaCreacion DESC")
    fun obtenerPorTecnico(nombre: String): Flow<List<OrdenTrabajo>>

    @Query(
        """
        SELECT o.* FROM ordenes_trabajo o
        INNER JOIN locales l ON o.localId = l.id
        WHERE LOWER(l.administrador) = LOWER(:nombre)
        ORDER BY o.fechaCreacion DESC
        """
    )
    fun obtenerPorAdministradorLocal(nombre: String): Flow<List<OrdenTrabajo>>

    @Query("SELECT * FROM ordenes_trabajo WHERE id = :id")
    fun obtenerPorId(id: Long): Flow<OrdenTrabajo?>

    // HU-12: mantenciones anteriores de un equipo (sin contar la orden que se está viendo)
    @Query(
        """
        SELECT * FROM ordenes_trabajo
        WHERE equipoId = :equipoId
          AND id != :excluirOrdenId
          AND estado IN ('Completada', 'Cerrada', 'Validada')
        ORDER BY COALESCE(fechaCierre, fechaCreacion) DESC
        """
    )
    fun obtenerHistorialEquipo(equipoId: Long, excluirOrdenId: Long): Flow<List<OrdenTrabajo>>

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

}