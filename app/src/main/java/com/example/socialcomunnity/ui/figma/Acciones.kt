package com.example.socialcomunnity.ui.figma

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Lo que una publicación puede hacer con la nube: dar me gusta, comentar y leer comentarios.
 * Se entrega una sola vez desde AppSocialCommunity y todas las tarjetas lo reciben
 * por [LocalAcciones], sin tener que pasarlo pantalla por pantalla.
 */
class AccionesPost(
    val uid: String,
    val alAlternarMeGusta: (PostUi) -> Unit,
    // (publicación, texto, uid de la persona a la que se responde o "" si es un comentario normal)
    val alComentar: (PostUi, String, String) -> Unit,
    val alAbrirPerfil: (String) -> Unit,
    val alEliminar: (PostUi) -> Unit,
    val escucharComentarios: (String, (List<ComentarioUi>) -> Unit) -> () -> Unit
)

val LocalAcciones = staticCompositionLocalOf<AccionesPost?> { null }

/** Foto de perfil de cada cuenta (uid → dirección), para que cualquier Avatar la encuentre solo. */
val LocalFotos = compositionLocalOf<Map<String, String>> { emptyMap() }
