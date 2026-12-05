package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pantalla "Videos": los videos que ha subido la comunidad, del más nuevo al más viejo. */
@Composable
fun PantallaVideos(
    videos: List<PostUi>,
    alAbrirNotificaciones: () -> Unit,
    notificacionesPendientes: Int = 0
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SC.Fondo)
    ) {
        CabeceraNaranja(alNotificaciones = alAbrirNotificaciones, pendientes = notificacionesPendientes)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text("Videos", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
                    Text("Momentos que nos conectan.", fontSize = 12.sp, color = SC.TextoSec)
                }
            }
            if (videos.isEmpty()) {
                item {
                    Text(
                        "Aún no hay videos. Toca «Crear» y sube el primero.",
                        fontSize = 13.sp,
                        color = SC.TextoSec,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }
            items(videos) { video ->
                TarjetaPublicacion(video)
            }
        }
    }
}
