package com.example.ejercicio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ejercicio.model.OrdenTrabajo
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ejercicio.model.Evidencia
import com.example.ejercicio.model.CatalogoItem
import com.example.ejercicio.model.Cliente
import com.example.ejercicio.model.Equipo
import com.example.ejercicio.model.Local

import com.example.ejercicio.model.Tecnico
import com.example.ejercicio.model.DisponibilidadTecnico
import com.example.ejercicio.model.HistorialReprogramacion


import com.example.ejercicio.model.HistorialReasignacion

import com.example.ejercicio.model.Usuario


import com.example.ejercicio.model.HistorialPostergacionCancelacion

import com.example.ejercicio.model.Notificacion

import com.example.ejercicio.util.ClaveBaseDatos
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory




@Database(
    entities = [
        OrdenTrabajo::class,
        Evidencia::class,
        Cliente::class,
        Local::class,
        Equipo::class,
        CatalogoItem::class,
        Tecnico::class,
        DisponibilidadTecnico::class,
        HistorialReasignacion::class,
        HistorialReprogramacion::class,
        Usuario::class,
        HistorialPostergacionCancelacion::class,
        Notificacion::class

    ],
    version = 17,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase() {

    abstract fun ordenTrabajoDao(): OrdenTrabajoDao
    abstract fun evidenciaDao(): EvidenciaDao

    abstract fun clienteDao(): ClienteDao

    abstract fun localDao(): LocalDao

    abstract fun equipoDao(): EquipoDao

    abstract fun catalogoDao(): CatalogoDao

    abstract fun retencionDao(): RetencionDao

    abstract fun tecnicoDao(): TecnicoDao

    abstract fun historialReasignacionDao(): HistorialReasignacionDao
    abstract fun historialReprogramacionDao(): HistorialReprogramacionDao
    abstract fun usuarioDao(): UsuarioDao

    abstract fun historialPostergacionCancelacionDao(): HistorialPostergacionCancelacionDao


    abstract fun notificacionDao(): NotificacionDao



    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
        CREATE TABLE IF NOT EXISTS `evidencias` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `idOrden` INTEGER NOT NULL,
            `fotoUri` TEXT NOT NULL,
            `observaciones` TEXT NOT NULL,
            `fechaCreacion` INTEGER NOT NULL,
            FOREIGN KEY(`idOrden`)
                REFERENCES `ordenes_trabajo`(`id`)
                ON UPDATE NO ACTION
                ON DELETE CASCADE
        )
        """.trimIndent()
                )

                db.execSQL(
                    """
        CREATE INDEX IF NOT EXISTS `index_evidencias_idOrden`
        ON `evidencias` (`idOrden`)
        """.trimIndent()
                )
            }

        }

        // Versión 2 -> 3: clientes, locales, equipos y catálogos (HU-9, HU-10, HU-11)
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `clientes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nombre` TEXT NOT NULL,
                        `fechaCreacion` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `locales` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `clienteId` INTEGER NOT NULL,
                        `nombre` TEXT NOT NULL,
                        `direccion` TEXT NOT NULL,
                        `administrador` TEXT NOT NULL,
                        FOREIGN KEY(`clienteId`)
                            REFERENCES `clientes`(`id`)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_locales_clienteId` ON `locales` (`clienteId`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `equipos` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `localId` INTEGER NOT NULL,
                        `tipo` TEXT NOT NULL,
                        `marca` TEXT NOT NULL,
                        `modelo` TEXT NOT NULL,
                        `ubicacion` TEXT NOT NULL,
                        `ultimaMantencion` INTEGER,
                        FOREIGN KEY(`localId`)
                            REFERENCES `locales`(`id`)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_equipos_localId` ON `equipos` (`localId`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `catalogo_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `categoria` TEXT NOT NULL,
                        `nombre` TEXT NOT NULL,
                        `activo` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_catalogo_items_categoria_nombre`
                    ON `catalogo_items` (`categoria`, `nombre`)
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN localId INTEGER"
                )
                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN equipoId INTEGER"
                )
                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN fechaProgramada INTEGER"
                )
            }
        }


        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN asignadoPor TEXT"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN fechaAsignacion INTEGER"
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `historial_reasignaciones` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `ordenId` INTEGER NOT NULL,
                `tecnicoAnterior` TEXT NOT NULL,
                `tecnicoNuevo` TEXT NOT NULL,
                `reasignadoPor` TEXT NOT NULL,
                `fechaReasignacion` INTEGER NOT NULL,
                FOREIGN KEY(`ordenId`)
                    REFERENCES `ordenes_trabajo`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE INDEX IF NOT EXISTS
            `index_historial_reasignaciones_ordenId`
            ON `historial_reasignaciones` (`ordenId`)
            """.trimIndent()
                )
            }
        }

        // Todas las ramas se alinean en la versión 10.
        // Hay bases v8 distintas: la de HU-18 tiene historial, la de EP-1 tiene usuarios.
        // Hay bases v9 de EP-1 que pueden no tener historial.
        private fun crearHistorialReprogramaciones(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `historial_reprogramaciones` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `ordenId` INTEGER NOT NULL,
                    `prioridadAnterior` TEXT NOT NULL,
                    `prioridadNueva` TEXT NOT NULL,
                    `fechaAnterior` INTEGER,
                    `fechaNueva` INTEGER,
                    `modificadoPor` TEXT NOT NULL,
                    `fechaModificacion` INTEGER NOT NULL,
                    FOREIGN KEY(`ordenId`) REFERENCES `ordenes_trabajo`(`id`)
                        ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_historial_reprogramaciones_ordenId` " +
                        "ON `historial_reprogramaciones` (`ordenId`)"
            )
        }

        private fun crearUsuarios(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `usuarios` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `nombreUsuario` TEXT NOT NULL,
                    `nombreCompleto` TEXT NOT NULL,
                    `correo` TEXT NOT NULL,
                    `claveHash` TEXT NOT NULL,
                    `sal` TEXT NOT NULL,
                    `rol` TEXT NOT NULL,
                    `activo` INTEGER NOT NULL,
                    `fechaCreacion` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_usuarios_nombreUsuario` " +
                        "ON `usuarios` (`nombreUsuario`)"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_usuarios_correo` " +
                        "ON `usuarios` (`correo`)"
            )
        }

        private fun agregarConsentimientoSiFalta(db: SupportSQLiteDatabase) {
            var existe = false
            db.query("PRAGMA table_info(`usuarios`)").use { cursor ->
                val columnaNombre = cursor.getColumnIndexOrThrow("name")
                while (cursor.moveToNext()) {
                    if (cursor.getString(columnaNombre) == "fechaConsentimiento") {
                        existe = true
                        break
                    }
                }
            }
            if (!existe) {
                db.execSQL("ALTER TABLE `usuarios` ADD COLUMN `fechaConsentimiento` INTEGER")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                crearUsuarios(db)
                crearHistorialReprogramaciones(db)
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                crearUsuarios(db)
                crearHistorialReprogramaciones(db)
                agregarConsentimientoSiFalta(db)
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                crearUsuarios(db)
                crearHistorialReprogramaciones(db)
                agregarConsentimientoSiFalta(db)
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tecnicos ADD COLUMN usuarioId INTEGER"
                )
            }
        }



        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `historial_postergaciones_cancelaciones` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `ordenId` INTEGER NOT NULL,
                `accion` TEXT NOT NULL,
                `estadoAnterior` TEXT NOT NULL,
                `estadoNuevo` TEXT NOT NULL,
                `motivo` TEXT NOT NULL,
                `realizadoPor` TEXT NOT NULL,
                `fechaCambio` INTEGER NOT NULL,
                FOREIGN KEY(`ordenId`)
                    REFERENCES `ordenes_trabajo`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE INDEX IF NOT EXISTS
            `index_historial_postergaciones_cancelaciones_ordenId`
            ON `historial_postergaciones_cancelaciones` (`ordenId`)
            """.trimIndent()
                )
            }
        }


        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
            CREATE TABLE IF NOT EXISTS `notificaciones` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `usuarioId` INTEGER NOT NULL,
                `ordenId` INTEGER NOT NULL,
                `titulo` TEXT NOT NULL,
                `mensaje` TEXT NOT NULL,
                `leida` INTEGER NOT NULL,
                `fechaCreacion` INTEGER NOT NULL
            )
        """.trimIndent())

                db.execSQL("""
            CREATE INDEX IF NOT EXISTS
            `index_notificaciones_usuarioId`
            ON `notificaciones` (`usuarioId`)
        """.trimIndent())
            }
        }

        // HU-27: agregar actividades y materiales
        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN actividades TEXT NOT NULL DEFAULT ''"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN materiales TEXT NOT NULL DEFAULT ''"
                )
            }
        }
        // HU-28: registro de check-in y check-out
        private val MIGRATION_14_15 = object : Migration(14, 15) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN fechaCheckIn INTEGER"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN latitudCheckIn REAL"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN longitudCheckIn REAL"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN fechaCheckOut INTEGER"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN latitudCheckOut REAL"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN longitudCheckOut REAL"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN duracionAtencionMs INTEGER"
                )
            }
        }
        // HU-29: registro de visita no realizada
        private val MIGRATION_15_16 = object : Migration(15, 16) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN motivoNoRealizada TEXT"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN comentarioNoRealizada TEXT"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN fechaNoRealizada INTEGER"
                )

                db.execSQL(
                    "ALTER TABLE ordenes_trabajo ADD COLUMN registradoNoRealizadaPor TEXT"
                )
            }
        }

        // Versión 16 -> 17: fecha de cierre de la OT (HU-12 y HU-13)
        private val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // Solo agrega la columna si todavía no existe
                var existe = false
                db.query("PRAGMA table_info(ordenes_trabajo)").use { cursor ->
                    val indiceNombre = cursor.getColumnIndex("name")
                    while (cursor.moveToNext()) {
                        if (cursor.getString(indiceNombre) == "fechaCierre") {
                            existe = true
                        }
                    }
                }

                if (!existe) {
                    db.execSQL(
                        "ALTER TABLE ordenes_trabajo ADD COLUMN fechaCierre INTEGER"
                    )
                }

                // Las OT ya completadas usan su check-out (o su creación) como fecha de cierre
                db.execSQL(
                    """
                    UPDATE ordenes_trabajo
                    SET fechaCierre = COALESCE(fechaCheckOut, fechaCreacion)
                    WHERE estado = 'Completada' AND fechaCierre IS NULL
                    """
                )
            }
        }

          // HU-8: si queda una base antigua sin cifrar, se borra (SQLCipher no puede abrirla)
          private fun eliminarBaseSinCifrar(context: Context) {
            val archivo = context.getDatabasePath("acis_database")
            if (!archivo.exists()) return
            val cabecera = ByteArray(15)
            archivo.inputStream().use { it.read(cabecera) }
            if (String(cabecera, Charsets.US_ASCII) == "SQLite format 3") {
                context.deleteDatabase("acis_database")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                System.loadLibrary("sqlcipher")
                eliminarBaseSinCifrar(context.applicationContext)
                val factory = SupportOpenHelperFactory(
                    ClaveBaseDatos.obtener(context.applicationContext)
                )

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "acis_database"
                )
                    .openHelperFactory(factory)
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12,
                        MIGRATION_12_13,
                        MIGRATION_13_14,
                        MIGRATION_14_15,
                        MIGRATION_15_16,
                        MIGRATION_16_17
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }


        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `tecnicos` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `nombre` TEXT NOT NULL,
                `activo` INTEGER NOT NULL
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `disponibilidad_tecnicos` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `tecnicoId` INTEGER NOT NULL,
                `fecha` INTEGER NOT NULL,
                `disponible` INTEGER NOT NULL,
                `motivo` TEXT NOT NULL,
                FOREIGN KEY(`tecnicoId`)
                    REFERENCES `tecnicos`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE UNIQUE INDEX IF NOT EXISTS
            `index_disponibilidad_tecnicos_tecnicoId_fecha`
            ON `disponibilidad_tecnicos` (`tecnicoId`, `fecha`)
            """.trimIndent()
                )
            }
        }

    }
}