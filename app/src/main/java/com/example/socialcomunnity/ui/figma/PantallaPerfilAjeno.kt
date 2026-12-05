package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.socialcomunnity.nube.UsuarioNube

/** Perfil de otra persona de la comunidad: su foto, biografía, números y publicaciones. */
@Composable
fun PantallaPerfilAjeno(
    usuario: UsuarioNube?,
    publicaciones: List<PostUi>,
    seguidores: Int,
    siguiendo: Int,
    sigue: Boolean,
    alSeguir: () -> Unit,
    alAbrirSeguidores: () -> Unit,
    alAbrirSiguiendo: () -> Unit,
    alVolver: () -> Unit
) {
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
            IconButton(onClick = alVolver) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = SC.Texto)
            }
            Text("Perfil", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
        }

        if (usuario == null) {
            Text(
                "Este perfil no está disponible.",
                fontSize = 13.sp,
                color = SC.TextoSec,
                modifier = Modifier.padding(24.dp)
            )
        } else {
            val nombre = usuario.nombre.ifBlank { usuario.usuario }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(nombre, 72.dp, usuario.uid)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
                    Text("@${usuario.usuario}", fontSize = 12.sp, color = SC.TextoSec)
                }
            }

            Text(
                if (usuario.bio.isNotBlank()) usuario.bio else "Esta persona aún no escribió su biografía.",
                fontSize = 12.sp,
                color = SC.TextoSec
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Estadistica("${publicaciones.size}", "Publicaciones")
                Estadistica("$seguidores", "Seguidores", alAbrirSeguidores)
                Estadistica("$siguiendo", "Siguiendo", alAbrirSiguiendo)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonSC(
                    texto = if (sigue) "Siguiendo" else "Seguir",
                    alClic = alSeguir,
                    modifier = Modifier.weight(1f),
                    principal = !sigue
                )
                BotonSC(
                    texto = "Compartir",
                    alClic = { compartirPerfil(contexto, nombre, usuario.usuario) },
                    modifier = Modifier.weight(1f),
                    principal = false
                )
            }

            HorizontalDivider(color = SC.Borde)
            Text("Publicaciones", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SC.Texto)

            if (publicaciones.isEmpty()) {
                Text(
                    "Todavía no ha publicado nada.",
                    fontSize = 12.sp,
                    color = SC.TextoSec,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            } else {
                publicaciones.forEach { TarjetaPublicacion(it) }
            }
        }
    }
}
