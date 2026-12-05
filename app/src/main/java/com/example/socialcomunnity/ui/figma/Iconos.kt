package com.example.socialcomunnity.ui.figma

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Íconos propios (los de Material que faltan en el paquete básico), dibujados como vectores. */

private fun icono(nombre: String, trazo: String, relleno: PathFillType = PathFillType.NonZero): ImageVector =
    ImageVector.Builder(
        name = nombre,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(trazo).toNodes(),
        pathFillType = relleno,
        fill = SolidColor(Color.Black)
    ).build()

/** Globo de conversación (contorno), para los comentarios. */
val IconoComentario: ImageVector by lazy {
    icono(
        "Comentario",
        "M20,2H4C2.9,2 2,2.9 2,4v18l4,-4h14c1.1,0 2,-0.9 2,-2V4C22,2.9 21.1,2 20,2zM20,16H5.17L4,17.17V4h16V16z",
        PathFillType.EvenOdd
    )
}

/** Dos barras verticales, para pausar. */
val IconoPausa: ImageVector by lazy {
    icono("Pausa", "M6,19h4V5H6v14zM14,5v14h4V5h-4z")
}
