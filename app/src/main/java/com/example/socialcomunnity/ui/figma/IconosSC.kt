package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Íconos propios (sol, luna y mundo) que no vienen en el paquete básico de íconos de Material.
 * Se dibujan con trazo, así que toman el color que se les pida con `tint`.
 */
object IconosSC {

    private fun trazo(nombre: String, dibujo: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = nombre,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = dibujo
        ).build()

    /** Modo claro: círculo con ocho rayos. */
    val Sol: ImageVector by lazy {
        trazo("Sol") {
            // círculo central
            moveTo(16f, 12f)
            arcToRelative(4f, 4f, 0f, true, true, -8f, 0f)
            arcToRelative(4f, 4f, 0f, true, true, 8f, 0f)
            close()
            // rayos
            moveTo(12f, 2f); lineTo(12f, 4.5f)
            moveTo(12f, 19.5f); lineTo(12f, 22f)
            moveTo(2f, 12f); lineTo(4.5f, 12f)
            moveTo(19.5f, 12f); lineTo(22f, 12f)
            moveTo(5f, 5f); lineTo(6.8f, 6.8f)
            moveTo(17.2f, 17.2f); lineTo(19f, 19f)
            moveTo(5f, 19f); lineTo(6.8f, 17.2f)
            moveTo(17.2f, 6.8f); lineTo(19f, 5f)
        }
    }

    /** Modo oscuro: luna creciente. */
    val Luna: ImageVector by lazy {
        trazo("Luna") {
            moveTo(21f, 12.79f)
            arcTo(9f, 9f, 0f, true, true, 11.21f, 3f)
            arcTo(7f, 7f, 0f, false, false, 21f, 12.79f)
            close()
        }
    }

    /** Público: globo terráqueo. */
    val Mundo: ImageVector by lazy {
        trazo("Mundo") {
            // contorno
            moveTo(22f, 12f)
            arcToRelative(10f, 10f, 0f, true, true, -20f, 0f)
            arcToRelative(10f, 10f, 0f, true, true, 20f, 0f)
            close()
            // ecuador
            moveTo(2f, 12f); lineTo(22f, 12f)
            // meridiano
            moveTo(12f, 2f)
            arcToRelative(15.3f, 15.3f, 0f, false, true, 4f, 10f)
            arcToRelative(15.3f, 15.3f, 0f, false, true, -4f, 10f)
            arcToRelative(15.3f, 15.3f, 0f, false, true, -4f, -10f)
            arcToRelative(15.3f, 15.3f, 0f, false, true, 4f, -10f)
            close()
        }
    }
}

/** Un ícono pequeño seguido de un texto, del mismo color. */
@Composable
fun TextoConIcono(
    texto: String,
    icono: ImageVector,
    color: Color,
    tamano: Float = 12f,
    peso: FontWeight = FontWeight.Normal,
    tamanoIcono: Dp = 14.dp
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(tamanoIcono))
        Spacer(modifier = Modifier.width(5.dp))
        Text(texto, fontSize = tamano.sp, color = color, fontWeight = peso)
    }
}

/** "Tu información, siempre protegida." con candado, centrado (pantallas de acceso y registro). */
@Composable
fun AvisoProtegido() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Lock,
            contentDescription = null,
            tint = SC.TextoSec,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            "Tu información, siempre protegida.",
            fontSize = 10.sp,
            color = SC.TextoSec,
            textAlign = TextAlign.Center
        )
    }
}
