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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pantalla "Perfil". */
@Composable
fun PantallaPerfil(
    nombre: String,
    usuario: String,
    uid: String,
    bio: String,
    seguidores: Int,
    siguiendo: Int,
    misPublicaciones: List<PostUi>,
    alAbrirConfiguracion: () -> Unit,
    alAbrirSeguidores: () -> Unit,
    alAbrirSiguiendo: () -> Unit
) {
    var pestana by remember { mutableStateOf(0) }
    val contexto = LocalContext.current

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
            Avatar(nombre, 72.dp, uid)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
                Text("@$usuario", fontSize = 12.sp, color = SC.TextoSec)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(SC.NaranjaSuave)
                        .clickable { alAbrirConfiguracion() }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Edit, null, tint = SC.Naranja, modifier = Modifier.height(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar perfil", fontSize = 11.sp, color = SC.Naranja, fontWeight = FontWeight.Medium)
                }
            }
            IconButton(onClick = { compartirPerfil(contexto, nombre, usuario) }) {
                Icon(Icons.Default.Share, contentDescription = "Compartir perfil", tint = SC.Texto)
            }
            IconButton(onClick = alAbrirConfiguracion) {
                Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = SC.Texto)
            }
        }

        Text(
            if (bio.isNotBlank()) bio else "Aún no tienes biografía. Agrégala en Configuración.",
            fontSize = 12.sp,
            color = SC.TextoSec
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Estadistica("${misPublicaciones.size}", "Publicaciones")
            Estadistica("$seguidores", "Seguidores", alAbrirSeguidores)
            Estadistica("$siguiendo", "Siguiendo", alAbrirSiguiendo)
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            PestanaPerfil("Publicaciones", pestana == 0, Modifier.weight(1f)) { pestana = 0 }
            PestanaPerfil("Guardados", pestana == 1, Modifier.weight(1f)) { pestana = 1 }
        }
        HorizontalDivider(color = SC.Borde)

        if (pestana == 0) {
            if (misPublicaciones.isEmpty()) {
                Text(
                    "Todavía no has publicado nada. ¡Toca «Crear» para empezar!",
                    fontSize = 12.sp,
                    color = SC.TextoSec,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            } else {
                misPublicaciones.forEach { TarjetaPublicacion(it) }
            }
        } else {
            Text(
                "Aquí aparecerán las publicaciones que guardes.",
                fontSize = 12.sp,
                color = SC.TextoSec,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }
    }
}

@Composable
fun Estadistica(valor: String, etiqueta: String, alClic: (() -> Unit)? = null) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .then(if (alClic != null) Modifier.clickable { alClic() } else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(valor, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
        Text(etiqueta, fontSize = 11.sp, color = SC.TextoSec)
    }
}

@Composable
private fun PestanaPerfil(texto: String, activa: Boolean, modifier: Modifier, alClic: () -> Unit) {
    Column(
        modifier = modifier
            .clickable { alClic() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            texto,
            fontSize = 13.sp,
            fontWeight = if (activa) FontWeight.Bold else FontWeight.Normal,
            color = if (activa) SC.Naranja else SC.TextoSec
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (activa) SC.Naranja else androidx.compose.ui.graphics.Color.Transparent)
        )
    }
}
