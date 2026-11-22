package com.example.ejercicio.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// HU-9: un cliente (ej. una cadena de retail) tiene varios locales
@Entity(tableName = "clientes")
data class Cliente(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val fechaCreacion: Long = System.currentTimeMillis()
)

// HU-9: cada local tiene dirección y administrador
@Entity(
    tableName = "locales",
    foreignKeys = [
        ForeignKey(
            entity = Cliente::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("clienteId")]
)
data class Local(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val clienteId: Long,
    val nombre: String,
    val direccion: String,
    val administrador: String
)

// HU-10: equipos de climatización o refrigeración de cada local
@Entity(
    tableName = "equipos",
    foreignKeys = [
        ForeignKey(
            entity = Local::class,
            parentColumns = ["id"],
            childColumns = ["localId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("localId")]
)
data class Equipo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val localId: Long,
    val tipo: String,                  // viene del catálogo "Tipo de equipo"
    val marca: String,
    val modelo: String,
    val ubicacion: String,             // "Interior" o "Exterior"
    val ultimaMantencion: Long? = null // null = sin mantención registrada
) {
    val esExterior: Boolean get() = ubicacion == Ubicacion.EXTERIOR
}

object Ubicacion {
    const val INTERIOR = "Interior"
    const val EXTERIOR = "Exterior"
    val todas = listOf(INTERIOR, EXTERIOR)
}

// HU-11: catálogos (tipos de OT, tipos de equipo, materiales) en una sola tabla
@Entity(
    tableName = "catalogo_items",
    indices = [Index(value = ["categoria", "nombre"], unique = true)]
)
data class CatalogoItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val categoria: String,
    val nombre: String,
    val activo: Boolean = true
)

object Categorias {
    const val TIPO_OT = "TIPO_OT"
    const val TIPO_EQUIPO = "TIPO_EQUIPO"
    const val MATERIAL = "MATERIAL"

    // Para agregar otro catálogo, basta con una línea más aquí
    val todas = listOf(
        TIPO_OT to "Tipos de OT",
        TIPO_EQUIPO to "Tipos de equipo",
        MATERIAL to "Materiales"
    )
}

// Opciones iniciales (los duplicados se ignoran)
object CatalogoInicial {
    val items = listOf(
        CatalogoItem(categoria = Categorias.TIPO_OT, nombre = "Preventivo"),
        CatalogoItem(categoria = Categorias.TIPO_OT, nombre = "Correctivo"),
        CatalogoItem(categoria = Categorias.TIPO_EQUIPO, nombre = "Split"),
        CatalogoItem(categoria = Categorias.TIPO_EQUIPO, nombre = "Unidad condensadora"),
        CatalogoItem(categoria = Categorias.TIPO_EQUIPO, nombre = "Cámara de frío"),
        CatalogoItem(categoria = Categorias.TIPO_EQUIPO, nombre = "Rooftop"),
        CatalogoItem(categoria = Categorias.MATERIAL, nombre = "Filtro de aire"),
        CatalogoItem(categoria = Categorias.MATERIAL, nombre = "Gas refrigerante"),
        CatalogoItem(categoria = Categorias.MATERIAL, nombre = "Correa"),
        CatalogoItem(categoria = Categorias.MATERIAL, nombre = "Capacitor")
    )
}
