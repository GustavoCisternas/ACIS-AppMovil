package com.example.ejercicio.util

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// HU-8: clave aleatoria de la base de datos, protegida por el Android Keystore
object ClaveBaseDatos {

    private const val ALIAS = "acis_clave_bd"
    private const val PREFS = "acis_seguridad"
    private const val CLAVE_CIFRADA = "clave_bd_cifrada"
    private const val IV = "clave_bd_iv"
    private const val TRANSFORMACION = "AES/GCM/NoPadding"

    fun obtener(context: Context): ByteArray {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cifrada = prefs.getString(CLAVE_CIFRADA, null)
        val iv = prefs.getString(IV, null)

        if (cifrada != null && iv != null) {
            val cipher = Cipher.getInstance(TRANSFORMACION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                claveKeystore(),
                GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP))
            )
            return cipher.doFinal(Base64.decode(cifrada, Base64.NO_WRAP))
        }

        val nueva = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.ENCRYPT_MODE, claveKeystore())
        val cifradaNueva = cipher.doFinal(nueva)

        prefs.edit()
            .putString(CLAVE_CIFRADA, Base64.encodeToString(cifradaNueva, Base64.NO_WRAP))
            .putString(IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()

        return nueva
    }

    private fun claveKeystore(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(ALIAS, null) as? SecretKey)?.let { return it }

        val generador = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )
        generador.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generador.generateKey()
    }
}