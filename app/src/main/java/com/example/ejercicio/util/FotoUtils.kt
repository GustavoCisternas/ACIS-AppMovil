package com.example.ejercicio.util

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream

fun guardarFotografia(
    context: Context,
    bitmap: Bitmap,
    idOrden: Long
): String {
    val carpeta = File(context.filesDir, "evidencias")

    if (!carpeta.exists()) {
        carpeta.mkdirs()
    }

    val archivo = File(
        carpeta,
        "orden_${idOrden}_${System.currentTimeMillis()}.jpg"
    )

    FileOutputStream(archivo).use { salida ->
        bitmap.compress(
            Bitmap.CompressFormat.JPEG,
            90,
            salida
        )
    }

    return archivo.absolutePath
}
