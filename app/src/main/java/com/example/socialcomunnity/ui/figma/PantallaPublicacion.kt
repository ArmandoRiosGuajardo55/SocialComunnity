package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Muestra una sola publicación (por ejemplo, al tocar una notificación de "me gusta"). */
@Composable
fun PantallaPublicacion(post: PostUi?, alVolver: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SC.Fondo)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = alVolver) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = SC.Texto)
            }
            Text("Publicación", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
        }
        if (post == null) {
            Text(
                "Esta publicación no está disponible.",
                fontSize = 13.sp,
                color = SC.TextoSec,
                modifier = Modifier.padding(24.dp)
            )
        } else {
            TarjetaPublicacion(post)
        }
    }
}
