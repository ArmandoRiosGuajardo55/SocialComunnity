package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.foundation.clickable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pantalla "Inicio · Tu comunidad". */
@Composable
fun PantallaFeed(
    publicaciones: List<PostUi>,
    siguiendo: Set<String>,
    alAbrirNotificaciones: () -> Unit,
    notificacionesPendientes: Int = 0
) {
    var filtro by remember { mutableStateOf("Para ti") }
    var menuAbierto by remember { mutableStateOf(false) }
    val lista = if (filtro == "Siguiendo") publicaciones.filter { it.autorUid in siguiendo } else publicaciones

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tu comunidad", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
                    Box {
                        Row(
                            modifier = Modifier.clickable { menuAbierto = true },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(filtro, fontSize = 12.sp, color = SC.Naranja, fontWeight = FontWeight.Medium)
                            Icon(
                                Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = SC.Naranja
                            )
                        }
                        DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                            listOf("Para ti", "Siguiendo").forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion) },
                                    onClick = {
                                        filtro = opcion
                                        menuAbierto = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
            if (lista.isEmpty()) {
                item {
                    Text(
                        if (filtro == "Siguiendo") {
                            "Aquí verás las publicaciones de las personas que sigues. Busca personas en «Buscar» y empieza a seguirlas."
                        } else {
                            "Aún no hay publicaciones. ¡Toca «Crear» y sé el primero en compartir algo!"
                        },
                        fontSize = 13.sp,
                        color = SC.TextoSec,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }
            items(lista) { post ->
                TarjetaPublicacion(post)
            }
            item { Column(modifier = Modifier.padding(8.dp)) {} }
        }
    }
}
