package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ejercicio.model.OrdenTrabajo
import kotlinx.coroutines.flow.Flow

@Dao
interface OrdenTrabajoDao {
    // HU-29: registrar una visita no realizada
    @Query("""
    UPDATE ordenes_trabajo
    SET estado = 'No realizada',
        motivoNoRealizada = :motivo,
        comentarioNoRealizada = :comentario,
        fechaNoRealizada = :fecha,
        registradoNoRealizadaPor = :registradoPor
    WHERE id = :ordenId
        AND tecnico = :tecnico COLLATE NOCASE
        AND estado IN ('Asignada', 'Aceptada', 'En proceso')
        AND fechaCheckOut IS NULL
""")
    suspend fun registrarVisitaNoRealizada(
        ordenId: Long,
        tecnico: String,
        motivo: String,
        comentario: String?,
        fecha: Long,
        registradoPor: String
    ): Int
    // HU-28: registrar check-in
    @Query("""
        UPDATE ordenes_trabajo
        SET fechaCheckIn = :fecha,
            latitudCheckIn = :latitud,
            longitudCheckIn = :longitud
        WHERE id = :ordenId
            AND tecnico = :tecnico COLLATE NOCASE
            AND estado IN ('Asignada', 'Aceptada', 'En proceso')
            AND fechaCheckIn IS NULL
            AND fechaCheckOut IS NULL
    """)
    suspend fun registrarCheckIn(
        ordenId: Long,
        tecnico: String,
        fecha: Long,
        latitud: Double,
        longitud: Double
    ): Int

    // HU-28: registrar check-out y calcular duración
    @Query("""
        UPDATE ordenes_trabajo
        SET fechaCheckOut = :fecha,
            latitudCheckOut = :latitud,
            longitudCheckOut = :longitud,
            duracionAtencionMs = :fecha - fechaCheckIn
        WHERE id = :ordenId
            AND tecnico = :tecnico COLLATE NOCASE
            AND estado = 'Completada'
            AND fechaCheckIn IS NOT NULL
            AND fechaCheckOut IS NULL
            AND :fecha >= fechaCheckIn
    """)
    suspend fun registrarCheckOut(
        ordenId: Long,
        tecnico: String,
        fecha: Long,
        latitud: Double,
        longitud: Double
    ): Int

    // HU-27: guardar el registro de intervención
    @Query("""
    UPDATE ordenes_trabajo
    SET diagnostico = :diagnostico,
        actividades = :actividades,
        materiales = :materiales
    WHERE id = :ordenId
        AND estado = 'En proceso'
        AND tecnico = :tecnico COLLATE NOCASE
""")
    suspend fun guardarIntervencion(
        ordenId: Long,
        diagnostico: String,
        actividades: String,
        materiales: String,
        tecnico: String
    ): Int


    @Query("SELECT * FROM ordenes_trabajo ORDER BY fechaCreacion DESC")
    fun obtenerTodas(): Flow<List<OrdenTrabajo>>


    // HU-22: consultar las órdenes programadas para una jornada
    // HU-22: consultar las visitas del técnico conectado
    @Query("""
    SELECT * FROM ordenes_trabajo
    WHERE fechaProgramada >= :inicioDia
      AND fechaProgramada < :finDia
      AND tecnico = :tecnico COLLATE NOCASE
      AND estado IN ('Asignada', 'Aceptada', 'En proceso')
    ORDER BY
      CASE LOWER(TRIM(prioridad))
        WHEN 'alta' THEN 0
        WHEN 'media' THEN 1
        WHEN 'baja' THEN 2
        ELSE 3
      END,
      fechaProgramada ASC,
      id ASC
""")
    fun obtenerVisitasDelDia(
        inicioDia: Long,
        finDia: Long,
        tecnico: String
    ): Flow<List<OrdenTrabajo>>


    @Query("SELECT * FROM ordenes_trabajo WHERE id = :id")
    fun obtenerPorId(id: Long): Flow<OrdenTrabajo?>

    @Insert
    suspend fun insertar(orden: OrdenTrabajo): Long

    // Guarda la orden con el id que asignó Supabase
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarOReemplazar(orden: OrdenTrabajo)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(orden: OrdenTrabajo): Long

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

    // HU-18 y HU-29: actualizar planificación y reactivar visita
    @Query("""
    UPDATE ordenes_trabajo
    SET prioridad = :nuevaPrioridad,
        fechaProgramada = :nuevaFecha,

        fechaCheckIn = CASE
            WHEN estado = 'No realizada' THEN NULL
            ELSE fechaCheckIn
        END,

        latitudCheckIn = CASE
            WHEN estado = 'No realizada' THEN NULL
            ELSE latitudCheckIn
        END,

        longitudCheckIn = CASE
            WHEN estado = 'No realizada' THEN NULL
            ELSE longitudCheckIn
        END,

        fechaCheckOut = CASE
            WHEN estado = 'No realizada' THEN NULL
            ELSE fechaCheckOut
        END,

        latitudCheckOut = CASE
            WHEN estado = 'No realizada' THEN NULL
            ELSE latitudCheckOut
        END,

        longitudCheckOut = CASE
            WHEN estado = 'No realizada' THEN NULL
            ELSE longitudCheckOut
        END,

        duracionAtencionMs = CASE
            WHEN estado = 'No realizada' THEN NULL
            ELSE duracionAtencionMs
        END,

        estado = CASE
            WHEN estado = 'No realizada' THEN 'Asignada'
            ELSE estado
        END

    WHERE id = :ordenId
        AND estado IN ('Creada', 'Asignada', 'No realizada')
        AND (
            estado != 'No realizada'
            OR (
                :nuevaFecha IS NOT NULL
                AND :nuevaFecha IS NOT fechaProgramada
            )
        )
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

    // HU-12: mantenciones anteriores de un equipo (OT cerradas), la más reciente primero
    @Query("""
        SELECT * FROM ordenes_trabajo
        WHERE equipoId = :equipoId
          AND id != :ordenId
          AND estado = 'Completada'
        ORDER BY COALESCE(fechaCierre, fechaCheckOut, fechaCreacion) DESC
    """)
    fun obtenerHistorialEquipo(equipoId: Long, ordenId: Long): Flow<List<OrdenTrabajo>>


}