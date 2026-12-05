package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Lista de cuentas: quién te sigue ("Seguidores") o a quién sigues ("Siguiendo"). */
@Composable
fun PantallaListaPersonas(
    titulo: String,
    personas: List<PersonaUi>,
    siguiendo: Set<String>,
    miUid: String,
    vacio: String,
    alAbrirPerfil: (PersonaUi) -> Unit,
    alAlternarSeguir: (PersonaUi) -> Unit,
    alVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SC.Fondo)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = alVolver) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = SC.Texto)
            }
            Text(
                "$titulo (${personas.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SC.Texto
            )
        }

        if (personas.isEmpty()) {
            Text(
                vacio,
                fontSize = 13.sp,
                color = SC.TextoSec,
                modifier = Modifier.padding(24.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(personas, key = { it.uid }) { persona ->
                    val sigue = persona.uid in siguiendo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { alAbrirPerfil(persona) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Avatar(persona.nombre, 44.dp, persona.uid)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    persona.nombre,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = SC.Texto,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${persona.usuario} · ${persona.detalle}",
                                    fontSize = 11.sp,
                                    color = SC.TextoSec,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        // En tu propia fila no hay botón de seguir
                        if (persona.uid != miUid) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (sigue) SC.NaranjaSuave else SC.Naranja)
                                    .border(1.dp, SC.Naranja, RoundedCornerShape(16.dp))
                                    .clickable { alAlternarSeguir(persona) }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    if (sigue) "Siguiendo" else "Seguir",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sigue) SC.Naranja else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
