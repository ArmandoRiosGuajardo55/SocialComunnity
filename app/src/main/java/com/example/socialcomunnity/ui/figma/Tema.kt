package com.example.socialcomunnity.ui.figma

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Paleta de Social Community, tomada del diseño de Figma.
 * Los colores cambian solos entre modo claro y oscuro según [oscuro];
 * como es un estado de Compose, toda la interfaz se redibuja al cambiarlo.
 */
object SC {
    var oscuro by mutableStateOf(false)

    // Iguales en ambos modos
    val Naranja = Color(0xFFFF7900)
    val NaranjaOscuro = Color(0xFFFF6200)

    // Cambian según el modo
    val NaranjaSuave: Color get() = if (oscuro) Color(0xFF3B2514) else Color(0xFFFFF1E6)
    val Fondo: Color get() = if (oscuro) Color(0xFF121212) else Color(0xFFF7F7F7)
    val Superficie: Color get() = if (oscuro) Color(0xFF1E1E1E) else Color(0xFFFFFFFF)
    val Campo: Color get() = if (oscuro) Color(0xFF2A2A2A) else Color(0xFFFFF7F1)
    val Texto: Color get() = if (oscuro) Color(0xFFF2F2F2) else Color(0xFF222222)
    val TextoSec: Color get() = if (oscuro) Color(0xFFA8A8A8) else Color(0xFF777777)
    val Borde: Color get() = if (oscuro) Color(0xFF383838) else Color(0xFFEAEAEA)
    val Error: Color get() = if (oscuro) Color(0xFFFF6B5E) else Color(0xFFD93025)
    val Exito: Color get() = if (oscuro) Color(0xFF66BB6A) else Color(0xFF2E7D32)
}
