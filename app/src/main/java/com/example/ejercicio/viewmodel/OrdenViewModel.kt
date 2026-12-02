package com.example.ejercicio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ejercicio.data.AppDatabase
import com.example.ejercicio.model.ErroresOrden
import com.example.ejercicio.model.FormularioOrden
import com.example.ejercicio.model.OrdenTrabajo
import com.example.ejercicio.util.ValidadorOrden
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import com.example.ejercicio.model.Evidencia
import java.util.Calendar

import androidx.room.withTransaction
import com.example.ejercicio.data.OrdenNuevaRemota
import com.example.ejercicio.data.OrdenesRemotasRepository
import com.example.ejercicio.data.SincronizacionRemota
import com.example.ejercicio.data.aLocal
import com.example.ejercicio.model.HistorialReasignacion
import com.example.ejercicio.util.SesionUsuario
import com.example.ejercicio.util.Fechas

import com.example.ejercicio.model.HistorialReprogramacion

import com.example.ejercicio.model.HistorialPostergacionCancelacion
import com.example.ejercicio.model.Rol

import com.example.ejercicio.util.UbicacionUtils
import com.example.ejercicio.model.Notificacion
import com.example.ejercicio.util.HoraConfiableUtils


class OrdenViewModel(application: Application) : AndroidViewModel(application) {


    private val database = AppDatabase.getDatabase(application)

    private val historialReasignacionDao =
        database.historialReasignacionDao()

    private val tecnicoDao = database.tecnicoDao()


    private val dao = AppDatabase.getDatabase(application).ordenTrabajoDao()
    private val evidenciaDao =
        AppDatabase.getDatabase(application).evidenciaDao()

    // Lista de órdenes: viene de la base de datos y se actualiza sola
    val ordenes: StateFlow<List<OrdenTrabajo>> = dao.obtenerTodas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---------- Formulario de nueva OT ----------
    private val _formulario = MutableStateFlow(FormularioOrden())
    val formulario: StateFlow<FormularioOrden> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(ErroresOrden())
    val errores: StateFlow<ErroresOrden> = _errores.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    fun onClienteChange(valor: String) {
        _formulario.update { it.copy(cliente = valor) }
        _errores.update { it.copy(cliente = ValidadorOrden.validarCliente(valor)) }
    }

    fun onDireccionChange(valor: String) {
        _formulario.update { it.copy(direccion = valor) }
        _errores.update { it.copy(direccion = ValidadorOrden.validarDireccion(valor)) }
    }

    fun onLocalChange(localId: Long?) {
        _formulario.update {
            it.copy(
                localId = localId,
                equipoId = null
            )
        }

        _errores.update {
            it.copy(
                localId = ValidadorOrden.validarLocal(localId),
                equipoId = null
            )
        }
    }

    fun onEquipoChange(equipoId: Long?) {
        _formulario.update {
            it.copy(equipoId = equipoId)
        }

        _errores.update {
            it.copy(
                equipoId = ValidadorOrden.validarEquipo(equipoId)
            )
        }
    }

    fun onFechaProgramadaChange(fecha: Long?) {
        _formulario.update {
            it.copy(
                fechaProgramada = fecha,
                tecnico = ""
            )
        }

        _errores.update {
            it.copy(
                fechaProgramada =
                    ValidadorOrden.validarFechaProgramada(fecha),
                tecnico = null
            )
        }
    }

    fun limpiarSeleccionLocal() {
        _formulario.update {
            it.copy(
                cliente = "",
                direccion = "",
                localId = null,
                equipoId = null
            )
        }

        _errores.update {
            it.copy(
                cliente = null,
                direccion = null,
                localId = null,
                equipoId = null
            )
        }
    }

    fun onTecnicoChange(valor: String) {
        _formulario.update { it.copy(tecnico = valor) }
        _errores.update { it.copy(tecnico = ValidadorOrden.validarTecnico(valor)) }
    }

    fun onDescripcionChange(valor: String) {
        _formulario.update { it.copy(descripcion = valor) }
        _errores.update { it.copy(descripcion = ValidadorOrden.validarDescripcion(valor)) }
    }

    fun onTipoChange(valor: String) {
        _formulario.update { it.copy(tipo = valor) }
    }

    fun onPrioridadChange(valor: String) {
        _formulario.update { it.copy(prioridad = valor) }
    }

    // Valida todo; si está correcto, guarda en la base de datos
    fun guardarOrden(onExito: () -> Unit) {
        val resultado = ValidadorOrden.validarTodo(_formulario.value)
        _errores.value = resultado
        if (!resultado.esValido()) return

        viewModelScope.launch {
            _guardando.value = true
            val f = _formulario.value

            val localId = f.localId
            val equipoId = f.equipoId

            if (localId == null || equipoId == null) {
                _guardando.value = false
                return@launch
            }

            val equipoValido = AppDatabase.getDatabase(
                getApplication()
            ).equipoDao().contarEquipoEnLocal(
                equipoId = equipoId,
                localId = localId
            ) > 0

            if (!equipoValido) {
                _errores.update {
                    it.copy(
                        equipoId = "El equipo no pertenece al local seleccionado"
                    )
                }
                _guardando.value = false
                return@launch
            }

            // HU-15: comprobar disponibilidad antes de guardar
            val fechaProgramada = f.fechaProgramada

            if (fechaProgramada == null) {
                _errores.update {
                    it.copy(
                        fechaProgramada = "Selecciona una fecha programada"
                    )
                }
                _guardando.value = false
                return@launch
            }

            // Convertir la fecha del DatePicker (UTC)
            // al inicio del día en hora local
            val calendarioUtc = Calendar.getInstance(
                java.util.TimeZone.getTimeZone("UTC")
            ).apply {
                timeInMillis = fechaProgramada
            }

            val inicioLocal = Calendar.getInstance().apply {
                clear()
                set(
                    calendarioUtc.get(Calendar.YEAR),
                    calendarioUtc.get(Calendar.MONTH),
                    calendarioUtc.get(Calendar.DAY_OF_MONTH)
                )
            }

            val finLocal = (inicioLocal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }

            val tecnicosDisponibles = AppDatabase.getDatabase(
                getApplication()
            ).tecnicoDao().obtenerTecnicosDisponibles(
                inicioDia = inicioLocal.timeInMillis,
                finDia = finLocal.timeInMillis
            ).first()

            // Solo se permite guardar con un técnico disponible
            val tecnicoValido = tecnicosDisponibles.any {
                it.nombre == f.tecnico.trim()
            }

            if (!tecnicoValido) {
                _errores.update {
                    it.copy(
                        tecnico = "El técnico no está disponible para la fecha seleccionada"
                    )
                }
                _guardando.value = false
                return@launch
            }

            val remota = try {
                OrdenesRemotasRepository().crear(
                    OrdenNuevaRemota(
                        cliente = f.cliente.trim(),
                        direccion = f.direccion.trim(),
                        tipo = f.tipo,
                        prioridad = f.prioridad,
                        estado = "Creada",
                        tecnico = f.tecnico.trim(),
                        descripcion = f.descripcion.trim(),
                        fechaCreacion = System.currentTimeMillis(),
                        localId = f.localId,
                        equipoId = f.equipoId,
                        fechaProgramada = f.fechaProgramada
                    )
                )
            } catch (e: Exception) {
                android.util.Log.e("ACIS_ORDEN", "No se pudo crear en Supabase", e)
                _errores.update {
                    it.copy(descripcion = "No se pudo guardar la orden en el servidor. Revisa tu conexión.")
                }
                _guardando.value = false
                return@launch
            }

            dao.insertarOReemplazar(remota.aLocal())
            _formulario.value = FormularioOrden()
            _errores.value = ErroresOrden()
            _guardando.value = false
            onExito()
        }

    }

    // Descarga desde Supabase lo que este celular todavía no tiene
    fun sincronizarOrdenes() {
        viewModelScope.launch {
            SincronizacionRemota.descargarTodo(database)
        }
    }

    // Sube a Supabase el estado actual de una orden
    private fun subirOrden(idOrden: Long) {
        SincronizacionRemota.subirOrden(database, idOrden)
    }

    // ---------- Detalle de una OT ----------
    fun obtenerOrden(id: Long): Flow<OrdenTrabajo?> = dao.obtenerPorId(id)

    fun cambiarEstado(orden: OrdenTrabajo, nuevoEstado: String) {
        viewModelScope.launch {
            dao.actualizar(orden.copy(estado = nuevoEstado))
            subirOrden(orden.id)
        }
    }

    // HU-29: registrar una visita no realizada
    fun registrarVisitaNoRealizada(
        idOrden: Long,
        motivo: String,
        comentario: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                check(SesionUsuario.rolActual == Rol.TECNICO) {
                    "Solo un técnico puede registrar una visita no realizada"
                }

                val usuarioId = SesionUsuario.idActual
                    ?: error("No hay una sesión activa")

                val tecnico = tecnicoDao
                    .obtenerPorUsuarioId(usuarioId)
                    ?: error("No se encontró el técnico asociado")

                val motivoLimpio = motivo.trim()
                val comentarioLimpio = comentario.trim()

                require(motivoLimpio in listOf(
                    "Local cerrado",
                    "Equipo inaccesible",
                    "Clima adverso",
                    "Otro"
                )) {
                    "Debes seleccionar un motivo válido"
                }

                require(comentarioLimpio.length <= 500) {
                    "El comentario no puede superar los 500 caracteres"
                }

                database.withTransaction {

                    val orden = dao.obtenerPorId(idOrden).first()
                        ?: error("No se encontró la orden de trabajo")

                    check(
                        orden.tecnico.equals(
                            tecnico.nombre,
                            ignoreCase = true
                        )
                    ) {
                        "Esta orden no está asignada a tu usuario"
                    }

                    check(
                        orden.estado in listOf(
                            "Asignada",
                            "Aceptada",
                            "En proceso"
                        )
                    ) {
                        "La orden no permite registrar una visita no realizada"
                    }

                    val jefaturas = database.usuarioDao()
                        .obtenerTodos()
                        .first()
                        .filter {
                            it.rol == Rol.JEFE && it.activo
                        }

                    check(jefaturas.isNotEmpty()) {
                        "No existe una jefatura activa para informar"
                    }

                    val fecha = System.currentTimeMillis()

                    val filasActualizadas =
                        dao.registrarVisitaNoRealizada(
                            ordenId = idOrden,
                            tecnico = tecnico.nombre,
                            motivo = motivoLimpio,
                            comentario = comentarioLimpio.ifBlank {
                                null
                            },
                            fecha = fecha,
                            registradoPor = tecnico.nombre
                        )

                    check(filasActualizadas == 1) {
                        "No se pudo registrar la visita no realizada"
                    }

                    val codigoOrden = "OT-%03d".format(idOrden)

                    val mensajeNotificacion = buildString {
                        append("El técnico ${tecnico.nombre} ")
                        append("informó que no pudo realizar ")
                        append("la visita de la orden $codigoOrden.")
                        append("\nMotivo: $motivoLimpio.")

                        if (comentarioLimpio.isNotBlank()) {
                            append("\nComentario: $comentarioLimpio")
                        }

                        append("\nSe requiere revisar y reprogramar la orden.")
                    }

                    jefaturas.forEach { jefe ->
                        database.notificacionDao().insertar(
                            Notificacion(
                                usuarioId = jefe.id,
                                ordenId = idOrden,
                                titulo = "Visita no realizada",
                                mensaje = mensajeNotificacion
                            )
                        )
                    }
                }

                subirOrden(idOrden)
                onExito()

            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(
                    e.message
                        ?: "Error al registrar la visita no realizada"
                )
            }
        }
    }

    // HU-28: registrar entrada al local
    fun registrarCheckIn(
        idOrden: Long,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        registrarControlVisita(
            idOrden = idOrden,
            esSalida = false,
            onExito = onExito,
            onError = onError
        )
    }

    // HU-28: registrar salida del local
    fun registrarCheckOut(
        idOrden: Long,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        registrarControlVisita(
            idOrden = idOrden,
            esSalida = true,
            onExito = onExito,
            onError = onError
        )
    }

    // HU-28: obtener ubicación y guardar registro
    private fun registrarControlVisita(
        idOrden: Long,
        esSalida: Boolean,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                check(SesionUsuario.rolActual == Rol.TECNICO) {
                    "Solo un técnico puede realizar este registro"
                }

                val usuarioId = SesionUsuario.idActual
                    ?: error("Debes iniciar sesión nuevamente")

                val tecnico = tecnicoDao
                    .obtenerPorUsuarioId(usuarioId)
                    ?: error("No se encontró el técnico asociado")

                val orden = dao.obtenerPorId(idOrden).first()
                    ?: error("No se encontró la orden de trabajo")

                check(
                    orden.tecnico.equals(
                        tecnico.nombre,
                        ignoreCase = true
                    )
                ) {
                    "Esta orden no está asignada a tu usuario"
                }

                if (esSalida) {
                    check(orden.estado == "Completada") {
                        "Debes finalizar el trabajo antes del check-out"
                    }

                    check(orden.fechaCheckIn != null) {
                        "Debes registrar primero el check-in"
                    }

                    check(orden.fechaCheckOut == null) {
                        "El check-out ya fue registrado"
                    }
                } else {
                    check(
                        orden.estado in listOf(
                            "Asignada",
                            "Aceptada",
                            "En proceso"
                        )
                    ) {
                        "Esta orden no permite registrar check-in"
                    }

                    check(orden.fechaCheckIn == null) {
                        "El check-in ya fue registrado"
                    }
                }

                val ubicacion = UbicacionUtils.obtenerUbicacion(
                    getApplication<Application>()
                ) ?: error(
                    "No se pudo obtener tu ubicación. " +
                            "Verifica que el GPS esté activado."
                )

                check(
                    SesionUsuario.idActual == usuarioId &&
                            SesionUsuario.rolActual == Rol.TECNICO
                ) {
                    "La sesión ha cambiado. Inicia sesión nuevamente"
                }

                // HU-30: obtener y validar la hora del servidor
                val fecha = HoraConfiableUtils.obtenerHoraConfiable()

                check(
                    SesionUsuario.idActual == usuarioId &&
                            SesionUsuario.rolActual == Rol.TECNICO
                ) {
                    "La sesión ha cambiado. Inicia sesión nuevamente"
                }

                val filasActualizadas = if (esSalida) {
                    dao.registrarCheckOut(
                        ordenId = idOrden,
                        tecnico = tecnico.nombre,
                        fecha = fecha,
                        latitud = ubicacion.latitude,
                        longitud = ubicacion.longitude
                    )
                } else {
                    dao.registrarCheckIn(
                        ordenId = idOrden,
                        tecnico = tecnico.nombre,
                        fecha = fecha,
                        latitud = ubicacion.latitude,
                        longitud = ubicacion.longitude
                    )
                }

                check(filasActualizadas == 1) {
                    "No se pudo realizar el registro. " +
                            "Verifica el estado de la orden."
                }

                subirOrden(idOrden)
                onExito()

            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(
                    e.message ?: "Error al registrar la ubicación"
                )
            }
        }
    }

    // HU-27: guardar diagnóstico, actividades y materiales
    fun guardarIntervencion(
        idOrden: Long,
        diagnostico: String,
        actividades: String,
        materiales: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                check(SesionUsuario.rolActual == Rol.TECNICO) {
                    "Solo un técnico puede registrar la intervención"
                }

                val usuarioId = SesionUsuario.idActual
                    ?: error("Debes iniciar sesión nuevamente")

                val tecnico = tecnicoDao
                    .obtenerPorUsuarioId(usuarioId)
                    ?: error("No se encontró el técnico asociado")

                val filasActualizadas = dao.guardarIntervencion(
                    ordenId = idOrden,
                    diagnostico = diagnostico,
                    actividades = actividades,
                    materiales = materiales,
                    tecnico = tecnico.nombre
                )

                check(filasActualizadas == 1) {
                    "No se pudo guardar la intervención"
                }

                subirOrden(idOrden)
                onExito()

            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(
                    e.message ?: "Error al guardar la intervención"
                )
            }
        }
    }

    // HU-27: guardar intervención y finalizar la OT
    fun finalizarIntervencion(
        idOrden: Long,
        diagnostico: String,
        actividades: String,
        materiales: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                check(SesionUsuario.rolActual == Rol.TECNICO) {
                    "Solo un técnico puede finalizar la orden"
                }

                val usuarioId = SesionUsuario.idActual
                    ?: error("No hay una sesión activa")

                val tecnico = tecnicoDao
                    .obtenerPorUsuarioId(usuarioId)
                    ?: error("No se encontró el técnico asociado")

                val errorValidacion =
                    ValidadorOrden.validarDiagnostico(diagnostico)

                require(errorValidacion == null) {
                    errorValidacion ?: "Diagnóstico no válido"
                }

                database.withTransaction {
                    // HU-28: verificar check-in antes de finalizar
                    val ordenActual = dao.obtenerPorId(idOrden).first()
                        ?: error("No se encontró la orden de trabajo")

                    check(ordenActual.fechaCheckIn != null) {
                        "Debes registrar el check-in antes de finalizar el trabajo"
                    }

                    val filasActualizadas =
                        dao.guardarIntervencion(
                            ordenId = idOrden,
                            diagnostico = diagnostico.trim(),
                            actividades = actividades.trim(),
                            materiales = materiales.trim(),
                            tecnico = tecnico.nombre
                        )

                    check(filasActualizadas == 1) {
                        "No se pudo guardar la intervención"
                    }

                    val ordenActualizada =
                        dao.obtenerPorId(idOrden).first()
                            ?: error("No se encontró la orden")

                    // HU-13: se cierra la OT y se actualiza el equipo en la misma transacción
                    val ahora = System.currentTimeMillis()

                    dao.actualizar(
                        ordenActualizada.copy(
                            estado = "Completada",
                            fechaCierre = ahora
                        )
                    )

                    ordenActualizada.equipoId?.let { equipoId ->
                        database.equipoDao()
                            .actualizarUltimaMantencion(equipoId, ahora)
                    }
                }

                subirOrden(idOrden)
                onExito()

            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(
                    e.message ?: "Error al finalizar la orden"
                )
            }
        }
    }

    // ---------- Diagnóstico para cerrar la OT ----------
    private val _diagnostico = MutableStateFlow("")
    val diagnostico: StateFlow<String> = _diagnostico.asStateFlow()

    private val _errorDiagnostico = MutableStateFlow<String?>(null)
    val errorDiagnostico: StateFlow<String?> = _errorDiagnostico.asStateFlow()

    fun onDiagnosticoChange(valor: String) {
        _diagnostico.value = valor
        _errorDiagnostico.value = ValidadorOrden.validarDiagnostico(valor)
    }

    // No deja cerrar la OT si el diagnóstico no es válido
    fun finalizarOrden(orden: OrdenTrabajo, onExito: () -> Unit) {
        val error = ValidadorOrden.validarDiagnostico(_diagnostico.value)
        _errorDiagnostico.value = error
        if (error != null) return

        viewModelScope.launch {
            dao.actualizar(
                orden.copy(
                    estado = "Completada",
                    diagnostico = _diagnostico.value.trim()
                )
            )
            subirOrden(orden.id)
            _diagnostico.value = ""
            onExito()
        }
    }

    // HU-12: mantenciones anteriores del equipo de esta OT
    fun historialEquipo(equipoId: Long, ordenId: Long): Flow<List<OrdenTrabajo>> =
        dao.obtenerHistorialEquipo(equipoId, ordenId)

    // Guarda la ruta de la fotografía en la orden de trabajo
    fun guardarFotoOrden(
        idOrden: Long,
        rutaFoto: String,
        onExito: () -> Unit
    ) {
        viewModelScope.launch {
            val orden = dao.obtenerPorId(idOrden).first()

            if (orden != null) {
                dao.actualizar(
                    orden.copy(fotoUri = rutaFoto)
                )
                onExito()
            }
        }
    }

    // Obtener todas las evidencias de una orden
    fun obtenerEvidencias(idOrden: Long): Flow<List<Evidencia>> {
        return evidenciaDao.obtenerPorOrden(idOrden)
    }

    // Guardar una nueva evidencia con fotografía y observaciones
    fun guardarEvidencia(
        idOrden: Long,
        rutaFoto: String,
        observaciones: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val orden = dao.obtenerPorId(idOrden).first()

                if (orden == null) {
                    onError("No se encontró la orden de trabajo")
                    return@launch
                }

                // 1) Siempre se guarda primero en el celular
                val idLocal = evidenciaDao.insertar(
                    Evidencia(
                        idOrden = idOrden,
                        fotoUri = rutaFoto,
                        observaciones = observaciones.trim()
                    )
                )

                // 2) Se sube a Supabase; sin conexión queda pendiente
                SincronizacionRemota.subirEvidencia(database, idLocal)
                onExito()

            } catch (e: Exception) {
                onError(e.message ?: "Error desconocido al guardar")
            }
        }
    }

    // HU-16: asignar una orden a un técnico disponible
    fun asignarOrden(
        idOrden: Long,
        tecnicoId: Long,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val orden = dao.obtenerPorId(idOrden).first()

                if (orden == null) {
                    onError("No se encontró la orden de trabajo")
                    return@launch
                }

                if (orden.estado != "Creada") {
                    onError("Esta orden ya no permite asignación")
                    return@launch
                }

                val fecha = orden.fechaProgramada

                if (fecha == null) {
                    onError("La orden no tiene fecha programada")
                    return@launch
                }

                val (inicioDia, finDia) =
                    com.example.ejercicio.util.Fechas
                        .rangoDiaLocalDesdeUtc(fecha)

                val tecnicoDao = AppDatabase
                    .getDatabase(getApplication())
                    .tecnicoDao()

                val disponibles =
                    tecnicoDao.obtenerTecnicosDisponibles(
                        inicioDia = inicioDia,
                        finDia = finDia
                    ).first()

                val tecnico = disponibles.find {
                    it.id == tecnicoId
                }

                if (tecnico == null) {
                    onError(
                        "El técnico ya no está disponible para esta fecha"
                    )
                    return@launch
                }

                val responsable =
                    com.example.ejercicio.util.SesionUsuario
                        .usuarioActual

                if (responsable.isNullOrBlank()) {
                    onError("No hay una sesión activa")
                    return@launch
                }

                val filasActualizadas = dao.asignarOrden(
                    ordenId = idOrden,
                    tecnico = tecnico.nombre,
                    asignadoPor = responsable,
                    fechaAsignacion = System.currentTimeMillis()
                )

                if (filasActualizadas > 0) {
                    subirOrden(idOrden)

                    // HU-20: notificar al técnico asignado
                    val usuarioTecnicoId = tecnico.usuarioId

                    if (usuarioTecnicoId != null) {
                        try {
                            database.notificacionDao().insertar(
                                com.example.ejercicio.model.Notificacion(
                                    usuarioId = usuarioTecnicoId,
                                    ordenId = idOrden,
                                    titulo = "Nueva orden asignada",
                                    mensaje = "Se te ha asignado la orden OT-%03d."
                                        .format(idOrden)
                                )
                            )
                        } catch (e: Exception) {
                            android.util.Log.e(
                                "HU20",
                                "No se pudo guardar la notificación",
                                e
                            )
                        }
                    }

                    onExito()

                } else {
                    onError("No se pudo asignar la orden")
                }

            } catch (e: Exception) {
                onError(
                    e.message ?: "Error al asignar la orden"
                )
            }
        }
    }

    // HU-17: reasignar una orden y guardar su historial
    fun reasignarOrden(
        idOrden: Long,
        nuevoTecnicoId: Long,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                database.withTransaction {
                    val orden = dao.obtenerPorId(idOrden).first()
                        ?: error("No se encontró la orden de trabajo")

                    check(orden.estado == "Asignada") {
                        "Solo se pueden reasignar órdenes que aún no se ejecutan"
                    }

                    val fecha = orden.fechaProgramada
                        ?: error("La orden no tiene fecha programada")

                    val (inicioDia, finDia) =
                        Fechas.rangoDiaLocalDesdeUtc(fecha)

                    val disponibles = tecnicoDao
                        .obtenerTecnicosDisponibles(inicioDia, finDia)
                        .first()

                    val nuevoTecnico = disponibles.find {
                        it.id == nuevoTecnicoId
                    } ?: error(
                        "El técnico seleccionado no está disponible"
                    )

                    check(
                        orden.tecnico.trim() != nuevoTecnico.nombre.trim()
                    ) {
                        "La orden ya está asignada a este técnico"
                    }

                    val usuario = SesionUsuario.usuarioActual
                        ?.takeIf { it.isNotBlank() }
                        ?: error("Debes iniciar sesión nuevamente")

                    val filasActualizadas = dao.reasignarTecnico(
                        ordenId = idOrden,
                        tecnicoNuevo = nuevoTecnico.nombre
                    )

                    check(filasActualizadas == 1) {
                        "No se pudo actualizar la orden"
                    }

                    historialReasignacionDao.insertar(
                        HistorialReasignacion(
                            ordenId = idOrden,
                            tecnicoAnterior = orden.tecnico,
                            tecnicoNuevo = nuevoTecnico.nombre,
                            reasignadoPor = usuario
                        )
                    )
                }

                subirOrden(idOrden)
                onExito()

            } catch (e: Exception) {
                onError(
                    e.message ?: "Error desconocido al reasignar la orden"
                )
            }
        }
    }

    // HU-18: actualizar prioridad y fecha, guardando historial
    fun actualizarPlanificacion(
        idOrden: Long,
        nuevaPrioridad: String,
        nuevaFecha: Long?,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                database.withTransaction {

                    // HU-29: validar permisos de jefatura
                    check(SesionUsuario.rolActual == Rol.JEFE) {
                        "Solo jefatura puede reprogramar una orden"
                    }

                    val orden = dao.obtenerPorId(idOrden).first()
                        ?: error("No se encontró la orden de trabajo")

                    check(
                        orden.estado in listOf(
                            "Creada",
                            "Asignada",
                            "No realizada"
                        )
                    ) {
                        "Esta orden no permite reprogramación"
                    }

                    // HU-29: exigir una nueva fecha para visitas no realizadas
                    if (orden.estado == "No realizada") {
                        require(
                            nuevaFecha != null &&
                                    nuevaFecha != orden.fechaProgramada
                        ) {
                            "Debes seleccionar una nueva fecha para reprogramar la visita"
                        }
                    }

                    require(nuevaPrioridad in listOf(
                        "Alta", "Media", "Baja"
                    )) {
                        "La prioridad seleccionada no es válida"
                    }

                    check(
                        orden.prioridad != nuevaPrioridad ||
                                orden.fechaProgramada != nuevaFecha
                    ) {
                        "No se realizaron cambios en la planificación"
                    }

                    if (
                        nuevaFecha != null &&
                        nuevaFecha != orden.fechaProgramada &&
                        !orden.tecnico.isNullOrBlank()
                    ) {
                        val (inicioDia, finDia) =
                            Fechas.rangoDiaLocalDesdeUtc(nuevaFecha)

                        val tecnicosDisponibles = tecnicoDao
                            .obtenerTecnicosDisponibles(
                                inicioDia = inicioDia,
                                finDia = finDia
                            )
                            .first()

                        check(
                            tecnicosDisponibles.any {
                                it.nombre.trim() == orden.tecnico.trim()
                            }
                        ) {
                            "El técnico asignado no está disponible para la nueva fecha"
                        }
                    }

                    val filasActualizadas =
                        dao.actualizarPlanificacion(
                            ordenId = idOrden,
                            nuevaPrioridad = nuevaPrioridad,
                            nuevaFecha = nuevaFecha
                        )

                    check(filasActualizadas == 1) {
                        "No se pudo actualizar la orden"
                    }

                    val usuario = SesionUsuario.usuarioActual
                        ?.takeIf { it.isNotBlank() }
                        ?: error("Debes iniciar sesión nuevamente")

                    database.historialReprogramacionDao().insertar(
                        HistorialReprogramacion(
                            ordenId = idOrden,
                            prioridadAnterior = orden.prioridad,
                            prioridadNueva = nuevaPrioridad,
                            fechaAnterior = orden.fechaProgramada,
                            fechaNueva = nuevaFecha,
                            modificadoPor = usuario
                        )
                    )
                }

                subirOrden(idOrden)
                onExito()

            } catch (e: Exception) {
                onError(
                    e.message ?: "Error al actualizar la planificación"
                )
            }
        }
    }

    // HU-19: postergar o cancelar una orden con motivo
    fun postergarOCancelarOrden(
        idOrden: Long,
        accion: String,
        motivo: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                database.withTransaction {

                    check(SesionUsuario.rolActual == Rol.JEFE) {
                        "Solo jefatura puede realizar esta acción"
                    }

                    val motivoLimpio = motivo.trim()

                    require(motivoLimpio.isNotBlank()) {
                        "Debes indicar el motivo"
                    }

                    require(accion in listOf("Postergada", "Cancelada")) {
                        "La acción seleccionada no es válida"
                    }

                    val orden = dao.obtenerPorId(idOrden).first()
                        ?: error("No se encontró la orden de trabajo")

                    check(
                        orden.estado in listOf(
                            "Creada", "Pendiente", "Asignada"
                        )
                    ) {
                        "Esta orden ya no permite postergación o cancelación"
                    }

                    val usuario = SesionUsuario.usuarioActual
                        ?.takeIf { it.isNotBlank() }
                        ?: error("Debes iniciar sesión nuevamente")

                    val filasActualizadas =
                        dao.cambiarEstadoPlanificacion(
                            ordenId = idOrden,
                            nuevoEstado = accion
                        )

                    check(filasActualizadas == 1) {
                        "No se pudo actualizar la orden"
                    }

                    database.historialPostergacionCancelacionDao()
                        .insertar(
                            HistorialPostergacionCancelacion(
                                ordenId = idOrden,
                                accion = accion,
                                estadoAnterior = orden.estado,
                                estadoNuevo = accion,
                                motivo = motivoLimpio,
                                realizadoPor = usuario
                            )
                        )
                }

                subirOrden(idOrden)
                onExito()

            } catch (e: Exception) {
                onError(
                    e.message ?: "Error al actualizar la orden"
                )
            }
        }
    }

    // HU-19: consultar historial de postergaciones y cancelaciones
    fun obtenerHistorialPlanificacion(
        idOrden: Long
    ): Flow<List<HistorialPostergacionCancelacion>> {
        return database.historialPostergacionCancelacionDao()
            .obtenerPorOrden(idOrden)
    }

}