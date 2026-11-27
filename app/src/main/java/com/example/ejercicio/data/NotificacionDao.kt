
package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.ejercicio.model.Notificacion
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificacionDao {

    // HU-20: guardar una notificacion
    @Insert
    suspend fun insertar(
        notificacion: Notificacion
    ): Long

    // Consultar notificaciones de un usuario
    @Query("""
        SELECT * FROM notificaciones
        WHERE usuarioId = :usuarioId
        ORDER BY fechaCreacion DESC, id DESC
    """)
    fun obtenerPorUsuario(
        usuarioId: Long
    ): Flow<List<Notificacion>>

    // Contar notificaciones sin leer
    @Query("""
        SELECT COUNT(*) FROM notificaciones
        WHERE usuarioId = :usuarioId
        AND leida = 0
    """)
    fun contarNoLeidas(
        usuarioId: Long
    ): Flow<Int>

    // Marcar una notificacion como leida
    @Query("""
        UPDATE notificaciones
        SET leida = 1
        WHERE id = :notificacionId
        AND usuarioId = :usuarioId
    """)
    suspend fun marcarComoLeida(
        notificacionId: Long,
        usuarioId: Long
    ): Int
}
