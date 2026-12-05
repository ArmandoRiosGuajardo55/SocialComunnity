package com.example.socialcomunnity.nube

import android.content.ContentResolver
import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okio.BufferedSink
import okio.source
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Subida de fotos y videos a Cloudinary, y vista previa de lo que el usuario eligió. */
object Medios {

    // Límites del plan gratuito de Cloudinary
    private const val LIMITE_IMAGEN = 10L * 1024 * 1024
    private const val LIMITE_VIDEO = 100L * 1024 * 1024

    val cliente: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.MINUTES)
        .readTimeout(2, TimeUnit.MINUTES)
        .build()

    private val principal = Handler(Looper.getMainLooper())

    /**
     * Sube el archivo. [alTerminar] recibe (url, null) si salió bien
     * o (null, textoDelError) si falló. Siempre se llama en el hilo principal.
     */
    fun subir(
        contexto: Context,
        uri: Uri,
        esVideo: Boolean,
        alTerminar: (url: String?, error: String?) -> Unit
    ) {
        if (!ConfigCloudinary.configurado) {
            alTerminar(null, "Falta configurar Cloudinary (archivo nube/ConfigCloudinary.kt).")
            return
        }

        val resolver = contexto.contentResolver
        val (nombre, tamano) = datosArchivo(resolver, uri)
        val limite = if (esVideo) LIMITE_VIDEO else LIMITE_IMAGEN
        if (tamano > limite) {
            alTerminar(
                null,
                if (esVideo) "El video pesa demasiado (máximo 100 MB)." else "La foto pesa demasiado (máximo 10 MB)."
            )
            return
        }

        val tipo = resolver.getType(uri) ?: if (esVideo) "video/mp4" else "image/jpeg"
        val recurso = if (esVideo) "video" else "image"
        val cuerpo = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("upload_preset", ConfigCloudinary.PRESET)
            .addFormDataPart("file", nombre, CuerpoDesdeUri(resolver, uri, tipo, tamano))
            .build()
        val peticion = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/${ConfigCloudinary.NOMBRE_NUBE}/$recurso/upload")
            .post(cuerpo)
            .build()

        cliente.newCall(peticion).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                principal.post { alTerminar(null, "No se pudo subir el archivo. Revisa tu internet.") }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { r ->
                    val texto = r.body?.string() ?: ""
                    try {
                        val json = JSONObject(texto)
                        if (r.isSuccessful) {
                            val url = json.getString("secure_url")
                            principal.post { alTerminar(url, null) }
                        } else {
                            val detalle = json.optJSONObject("error")?.optString("message")
                                ?: "código ${r.code}"
                            principal.post { alTerminar(null, "Cloudinary rechazó el archivo: $detalle") }
                        }
                    } catch (e: Exception) {
                        principal.post { alTerminar(null, "Respuesta inesperada del servidor.") }
                    }
                }
            }
        })
    }

    /** Imagen pequeña para mostrar lo que se eligió: la foto, o el primer cuadro del video. */
    fun miniatura(contexto: Context, uri: Uri, esVideo: Boolean): ImageBitmap? = try {
        if (esVideo) {
            val lector = MediaMetadataRetriever()
            try {
                lector.setDataSource(contexto, uri)
                lector.getFrameAtTime(0)?.asImageBitmap()
            } finally {
                lector.release()
            }
        } else {
            val resolver = contexto.contentResolver
            val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }
            var reduccion = 1
            while (medidas.outWidth / reduccion > 1200) reduccion *= 2
            val opciones = BitmapFactory.Options().apply { inSampleSize = reduccion }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
                ?.asImageBitmap()
        }
    } catch (e: Exception) {
        null
    }

    private fun datosArchivo(resolver: ContentResolver, uri: Uri): Pair<String, Long> {
        var nombre = "archivo"
        var tamano = -1L
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val colNombre = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (colNombre >= 0) nombre = cursor.getString(colNombre) ?: nombre
                val colTamano = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (colTamano >= 0 && !cursor.isNull(colTamano)) tamano = cursor.getLong(colTamano)
            }
        }
        return nombre to tamano
    }

    /** Envía el archivo leyéndolo poco a poco, para no cargar un video entero en memoria. */
    private class CuerpoDesdeUri(
        private val resolver: ContentResolver,
        private val uri: Uri,
        private val tipo: String,
        private val tamano: Long
    ) : RequestBody() {
        override fun contentType() = tipo.toMediaTypeOrNull()

        override fun contentLength(): Long = tamano

        override fun writeTo(sink: BufferedSink) {
            resolver.openInputStream(uri)?.use { sink.writeAll(it.source()) }
        }
    }
}
