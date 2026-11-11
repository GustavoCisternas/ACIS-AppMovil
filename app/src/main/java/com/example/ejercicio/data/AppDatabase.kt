package com.example.ejercicio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ejercicio.model.OrdenTrabajo
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ejercicio.model.Evidencia

@Database(
    entities = [
        OrdenTrabajo::class,
        Evidencia::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun ordenTrabajoDao(): OrdenTrabajoDao
    abstract fun evidenciaDao(): EvidenciaDao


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

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "acis_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}