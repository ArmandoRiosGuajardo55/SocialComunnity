package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle

/**
 * Pantalla "Notificaciones".
 * Si la persona las desactivó en Configuración ([activadas] = false) se explica en lugar de la lista.
 */
@Composable
fun PantallaNotificacionesSC(
    notificaciones: List<NotiUi>,
    activadas: Boolean,
    alMarcarLeidas: () -> Unit,
    alAbrir: (NotiUi) -> Unit
) {
    val recientes = notificaciones.filter { it.nueva }
    val anteriores = notificaciones.filter { !it.nueva }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SC.Fondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Notificaciones", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
        Text("Todo lo que pasa en tu comunidad.", fontSize = 12.sp, color = SC.TextoSec)

        if (!activadas) {
            Text(
                "Tienes las notificaciones desactivadas. Puedes activarlas en Perfil → Configuración → Preferencias.",
                fontSize = 13.sp,
                color = SC.TextoSec,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        } else if (notificaciones.isEmpty()) {
            Text(
                "Todavía no tienes notificaciones. Aquí aparecerán los me gusta y comentarios de tus publicaciones.",
                fontSize = 13.sp,
                color = SC.TextoSec,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Más recientes", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SC.Texto)
                    if (recientes.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(SC.Naranja),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${recientes.size}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (recientes.isNotEmpty()) {
                    Text(
                        "Marcar como leídas",
                        fontSize = 12.sp,
                        color = SC.Naranja,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { alMarcarLeidas() }
                    )
                }
            }

            if (recientes.isEmpty()) {
                TextoConIcono("Estás al día.", Icons.Default.CheckCircle, SC.TextoSec, 12f)
            }
            recientes.forEach { FilaNotificacion(it, resaltada = true, alAbrir = alAbrir) }

            if (anteriores.isNotEmpty()) {
                Text("Anteriores", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SC.Texto)
                anteriores.forEach { FilaNotificacion(it, resaltada = false, alAbrir = alAbrir) }
            }
        }
    }
}

@Composable
private fun FilaNotificacion(noti: NotiUi, resaltada: Boolean, alAbrir: (NotiUi) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { alAbrir(noti) }
            .border(1.dp, if (resaltada) SC.NaranjaSuave else SC.Borde, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = if (resaltada) SC.Campo else SC.Superficie
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Avatar(noti.nombre, 38.dp, noti.deUid)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${noti.nombre} ${noti.texto}",
                    fontSize = 13.sp,
                    color = SC.Texto
                )
                Text(noti.tiempo, fontSize = 11.sp, color = SC.TextoSec)
            }
            if (resaltada) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SC.Naranja)
                )
            }
        }
    }
}
