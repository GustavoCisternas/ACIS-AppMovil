package com.example.ejercicio.data

import androidx.room.Dao
import androidx.room.Query
import com.example.ejercicio.model.Evidencia

@Dao
interface RetencionDao {

    // Evidencias con foto cuya fecha ya superó el plazo
    @Query("SELECT * FROM evidencias WHERE fotoUri != '' AND fechaCreacion < :limite")
    suspend fun evidenciasVencidas(limite: Long): List<Evidencia>

    // La evidencia se conserva (observaciones), pero sin la foto
    @Query("UPDATE evidencias SET fotoUri = '' WHERE id = :id")
    suspend fun anonimizarEvidencia(id: Long)

    // Rutas de fotos guardadas directamente en órdenes vencidas
    @Query("SELECT fotoUri FROM ordenes_trabajo WHERE fotoUri IS NOT NULL AND fotoUri != '' AND fechaCreacion < :limite")
    suspend fun fotosDeOrdenesVencidas(limite: Long): List<String>

    // Quita foto y ubicación de las órdenes vencidas; estado y tiempos no se tocan
    @Query("UPDATE ordenes_trabajo SET fotoUri = NULL, latitud = NULL, longitud = NULL WHERE fechaCreacion < :limite AND (fotoUri IS NOT NULL OR latitud IS NOT NULL OR longitud IS NOT NULL)")
    suspend fun anonimizarOrdenes(limite: Long): Int
}