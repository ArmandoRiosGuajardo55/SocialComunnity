package com.example.socialcomunnity.ui.figma

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.widget.Toast

/** Abre el menú de compartir de Android con el contenido de la publicación. */
fun compartirPublicacion(contexto: Context, post: PostUi) {
    val mensaje = buildString {
        append(post.usuario)
        if (post.texto.isNotBlank()) append(": ").append(post.texto.trim())
        if (post.mediaUrl.isNotBlank()) append("\n\n").append(post.mediaUrl)
        append("\n\nCompartido desde Social Community")
    }

    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Publicación de ${post.usuario}")
        putExtra(Intent.EXTRA_TEXT, mensaje)
    }
    val selector = Intent.createChooser(envio, "Compartir publicación")

    // Si el contexto no es una pantalla (Activity), Android exige abrirlo como tarea nueva
    if (!contexto.esActividad()) selector.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    try {
        contexto.startActivity(selector)
    } catch (e: Exception) {
        Toast.makeText(contexto, "No hay una app para compartir.", Toast.LENGTH_SHORT).show()
    }
}

/** Abre el menú de compartir de Android con el nombre y el @usuario de una cuenta. */
fun compartirPerfil(contexto: Context, nombre: String, usuario: String) {
    val arroba = usuario.trim().let { if (it.startsWith("@")) it else "@$it" }
    val mensaje = "Mira el perfil de $nombre ($arroba) en Social Community."

    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Perfil de $nombre")
        putExtra(Intent.EXTRA_TEXT, mensaje)
    }
    val selector = Intent.createChooser(envio, "Compartir perfil")
    if (!contexto.esActividad()) selector.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    try {
        contexto.startActivity(selector)
    } catch (e: Exception) {
        Toast.makeText(contexto, "No hay una app para compartir.", Toast.LENGTH_SHORT).show()
    }
}

/** Copia un texto al portapapeles. */
fun copiarTexto(contexto: Context, texto: String) {
    val portapapeles = contexto.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    portapapeles.setPrimaryClip(ClipData.newPlainText("Publicación", texto))
    // Desde Android 13 el sistema ya muestra su propio aviso de "copiado"
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(contexto, "Texto copiado.", Toast.LENGTH_SHORT).show()
    }
}

private fun Context.esActividad(): Boolean {
    var actual: Context = this
    while (actual is ContextWrapper) {
        if (actual is android.app.Activity) return true
        actual = actual.baseContext
    }
    return false
}
