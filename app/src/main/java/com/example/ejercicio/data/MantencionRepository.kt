package com.example.ejercicio.data

import com.example.ejercicio.model.OrdenTrabajo
import kotlinx.coroutines.flow.Flow

class MantencionRepository(
    private val ordenDao: OrdenTrabajoDao,
    private val equipoDao: EquipoDao
) {

    // HU-12
    fun historialDelEquipo(equipoId: Long, excluirOrdenId: Long): Flow<List<OrdenTrabajo>> =
        ordenDao.obtenerHistorialEquipo(equipoId, excluirOrdenId)

    // HU-13: si la OT tiene equipo, su última mantención pasa a ser la fecha del cierre
    suspend fun registrarMantencion(equipoId: Long?, fechaCierre: Long) {
        if (equipoId == null) return
        equipoDao.actualizarUltimaMantencion(equipoId, fechaCierre)
    }
}

// Las OT cerradas antes de esta versión no tienen fechaCierre: se usa la de creación
fun OrdenTrabajo.fechaMantencion(): Long = fechaCierre ?: fechaCreacion