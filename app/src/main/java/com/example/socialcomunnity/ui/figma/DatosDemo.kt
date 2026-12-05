package com.example.socialcomunnity.ui.figma

/** Modelo de publicación que usan las pantallas (solo para mostrar). */
data class PostUi(
    val usuario: String,
    val fecha: String,
    val texto: String,
    val conImagen: Boolean = false,
    val likes: Int = 0,
    val comentarios: Int = 0,
    val compartidos: Int = 0,
    val id: String = "",
    val autorUid: String = "",
    val mediaUrl: String = "",
    val mediaTipo: String = "", // "imagen" o "video"
    val meGusta: Boolean = false // si la cuenta actual ya le dio me gusta
)

data class NotiUi(
    val nombre: String,
    val texto: String,
    val tiempo: String,
    val nueva: Boolean,
    val id: String = "",
    val deUid: String = "",
    val tipo: String = "",          // "like", "comentario", "respuesta" o "seguidor"
    val postId: String = "",        // publicación a la que se refiere
    val comentarioId: String = ""   // comentario exacto (si aplica)
)

data class ComentarioUi(
    val id: String,
    val autorUid: String,
    val autor: String,
    val texto: String,
    val tiempo: String
)

data class PersonaUi(
    val nombre: String,
    val usuario: String,
    val detalle: String,
    val uid: String = ""
)

data class VideoUi(
    val titulo: String,
    val autor: String,
    val duracion: String
)

/** Datos de ejemplo mientras la app no tiene contenido real. */
object Demo {
    val publicaciones = listOf(
        PostUi(
            usuario = "John Doe",
            fecha = "Hace 2 h",
            texto = "¡Qué partidazo! Así se vive el fútbol con la comunidad. ¿Quién fue tu jugador del partido?",
            conImagen = true,
            likes = 128,
            comentarios = 24,
            compartidos = 8
        ),
        PostUi(
            usuario = "Lucía Martínez",
            fecha = "Hace 3 h",
            texto = "¡El tercer gol fue increíble!",
            likes = 54,
            comentarios = 6,
            compartidos = 2
        ),
        PostUi(
            usuario = "Diego Ruiz",
            fecha = "Ayer",
            texto = "Tarde de fútbol entre amigos. ¡Gracias por venir!",
            likes = 31,
            comentarios = 4,
            compartidos = 1
        )
    )

    val notificaciones = listOf(
        NotiUi("Lucía Martínez", "y 12 personas más indicaron que les gusta tu publicación.", "Hace 5 min", true),
        NotiUi("Carlos García", "comentó: «¡Qué gran partido!»", "Hace 18 min", true),
        NotiUi("Ana López", "comenzó a seguirte.", "Hace 1 h", true),
        NotiUi("Diego Ruiz", "compartió tu publicación de fútbol.", "Ayer · 19:42", false),
        NotiUi("Sofía Torres", "te mencionó en un comentario.", "Ayer · 16:08", false),
        NotiUi("Marcos Pérez", "indicó que le gusta tu publicación.", "Hace 2 días", false)
    )

    val personas = listOf(
        PersonaUi("Lucía Martínez", "@luciam", "Vida diaria"),
        PersonaUi("Diego Ruiz", "@diegoruiz", "Fútbol"),
        PersonaUi("Sofía Torres", "@sofiat", "Viajes"),
        PersonaUi("Carlos García", "@carlosg", "Fútbol")
    )

    val videos = listOf(
        VideoUi("Un café, una pausa", "Lucía Martínez · Vida diaria", "0:48"),
        VideoUi("Escapada a la costa", "Sofía Torres · Viajes", "1:10")
    )

    val intereses = listOf(
        VideoUi("Pequeños rituales", "Vida diaria · Lucía Martínez", "0:48"),
        VideoUi("Un respiro junto al mar", "Viajes · Sofía Torres", "1:10")
    )

    val busquedasRecientes = listOf("Fútbol entre amigos", "Lucía Martínez")
}
