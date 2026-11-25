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


import com.example.ejercicio.model.HistorialReasignacion

import com.example.ejercicio.model.Usuario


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
        Usuario::class


    ],
    version = 12,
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

    abstract fun usuarioDao(): UsuarioDao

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

        // Versión 7 -> 8: usuarios y roles (EP-1)
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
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
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_usuarios_nombreUsuario` ON `usuarios` (`nombreUsuario`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_usuarios_correo` ON `usuarios` (`correo`)"
                )
            }
        }

        // Versión 8 -> 9: consentimiento de datos personales (HU-5)
        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `usuarios` ADD COLUMN `fechaConsentimiento` INTEGER"
                )
            }
        }

        // Versión 9 -> 10: fecha de cierre de la OT (HU-12 y HU-13)
        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `ordenes_trabajo` ADD COLUMN `fechaCierre` INTEGER"
                )
            }
        }

        // Versión 10 -> 11: respuesta del técnico a la OT (HU-24/25)
        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `ordenes_trabajo` ADD COLUMN `motivoRechazo` TEXT")
                db.execSQL("ALTER TABLE `ordenes_trabajo` ADD COLUMN `fechaRespuesta` INTEGER")
            }
        }

        // Versión 11 -> 12: check-in y check-out con ubicación (HU-26/28)
        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `ordenes_trabajo` ADD COLUMN `checkInFecha` INTEGER")
                db.execSQL("ALTER TABLE `ordenes_trabajo` ADD COLUMN `checkInLatitud` REAL")
                db.execSQL("ALTER TABLE `ordenes_trabajo` ADD COLUMN `checkInLongitud` REAL")
                db.execSQL("ALTER TABLE `ordenes_trabajo` ADD COLUMN `checkOutFecha` INTEGER")
                db.execSQL("ALTER TABLE `ordenes_trabajo` ADD COLUMN `checkOutLatitud` REAL")
                db.execSQL("ALTER TABLE `ordenes_trabajo` ADD COLUMN `checkOutLongitud` REAL")
            }
        }


        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "acis_database"
                )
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
                        MIGRATION_11_12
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