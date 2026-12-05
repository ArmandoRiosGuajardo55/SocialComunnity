package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pantalla "Buscar": personas de la comunidad, publicaciones y videos.
 * Todo se filtra con lo que ya llegó de la nube, y «Seguir» funciona de verdad.
 */
@Composable
fun PantallaBuscar(
    personas: List<PersonaUi>,
    siguiendo: Set<String>,
    publicaciones: List<PostUi>,
    recientes: List<String>,
    alAlternarSeguir: (PersonaUi) -> Unit,
    alAbrirPerfil: (PersonaUi) -> Unit,
    alGuardarBusqueda: (String) -> Unit,
    alQuitarBusqueda: (String) -> Unit,
    alBorrarBusquedas: () -> Unit,
    alAbrirNotificaciones: () -> Unit = {},
    notificacionesPendientes: Int = 0
) {
    var consulta by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todo") }
    val q = consulta.trim()

    fun coincide(texto: String) = q.isBlank() || texto.contains(q, ignoreCase = true)

    val personasFiltradas = personas.filter { coincide(it.nombre) || coincide(it.usuario) }
    // Sin texto escrito se sugieren solo las personas que todavía no sigues
    val sugeridas = if (q.isBlank()) personasFiltradas.filter { it.uid !in siguiendo } else personasFiltradas
    val postsFiltrados = publicaciones.filter { coincide(it.texto) || coincide(it.usuario) }
    val videosFiltrados = postsFiltrados.filter { it.mediaTipo == "video" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SC.Fondo)
    ) {
        CabeceraNaranja(alNotificaciones = alAbrirNotificaciones, pendientes = notificacionesPendientes)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text("Buscar", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
                Text("Encuentra personas, historias e inspiración.", fontSize = 12.sp, color = SC.TextoSec)
            }

            OutlinedTextField(
                value = consulta,
                onValueChange = { consulta = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Personas, publicaciones y videos", color = SC.TextoSec, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = SC.TextoSec) },
                trailingIcon = {
                    if (consulta.isNotEmpty()) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Borrar texto",
                            tint = SC.TextoSec,
                            modifier = Modifier.clickable { consulta = "" }
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    if (q.isNotBlank()) alGuardarBusqueda(q)
                }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SC.Naranja,
                    unfocusedBorderColor = SC.Borde,
                    focusedContainerColor = SC.Superficie,
                    unfocusedContainerColor = SC.Superficie,
                    cursorColor = SC.Naranja,
                    focusedTextColor = SC.Texto,
                    unfocusedTextColor = SC.Texto
                )
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todo", "Personas", "Publicaciones", "Videos").forEach {
                    ChipSC(it, filtro == it) { filtro = it }
                }
            }

            // ---- Búsquedas recientes (se guardan al pulsar la lupa del teclado)
            if (q.isBlank() && filtro == "Todo" && recientes.isNotEmpty()) {
                EncabezadoSeccion("Búsquedas recientes", "Borrar") { alBorrarBusquedas() }
                recientes.forEach { texto ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { consulta = texto }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, null, tint = SC.TextoSec, modifier = Modifier.height(16.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(texto, fontSize = 13.sp, color = SC.Texto, modifier = Modifier.weight(1f))
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Quitar",
                            tint = SC.TextoSec,
                            modifier = Modifier
                                .height(16.dp)
                                .clickable { alQuitarBusqueda(texto) }
                        )
                    }
                }
            }

            // ---- Personas
            if (filtro == "Todo" || filtro == "Personas") {
                EncabezadoSeccion(if (q.isBlank()) "Personas que te pueden gustar" else "Personas")
                val lista = if (filtro == "Todo") sugeridas.take(6) else sugeridas.take(30)
                if (lista.isEmpty()) {
                    Text(
                        when {
                            personas.isEmpty() -> "Aún no hay más personas registradas. ¡Invita a tus amigos!"
                            q.isBlank() -> "Ya sigues a todas las personas disponibles."
                            else -> "No encontramos personas con ese nombre."
                        },
                        fontSize = 12.sp,
                        color = SC.TextoSec
                    )
                }
                lista.forEach { persona ->
                    FilaPersona(
                        persona = persona,
                        sigue = persona.uid in siguiendo,
                        alAbrir = { alAbrirPerfil(persona) },
                        alClic = { alAlternarSeguir(persona) }
                    )
                }
            }

            // ---- Publicaciones
            if (filtro == "Publicaciones" || (filtro == "Todo" && q.isNotBlank())) {
                EncabezadoSeccion("Publicaciones")
                val lista = postsFiltrados.take(if (filtro == "Todo") 5 else 20)
                if (lista.isEmpty()) {
                    Text("No encontramos publicaciones.", fontSize = 12.sp, color = SC.TextoSec)
                }
                lista.forEach { TarjetaPublicacion(it) }
            }

            // ---- Videos
            if (filtro == "Videos") {
                EncabezadoSeccion("Videos")
                val lista = videosFiltrados.take(20)
                if (lista.isEmpty()) {
                    Text("No encontramos videos.", fontSize = 12.sp, color = SC.TextoSec)
                }
                lista.forEach { TarjetaPublicacion(it) }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FilaPersona(persona: PersonaUi, sigue: Boolean, alAbrir: () -> Unit, alClic: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable { alAbrir() },
            verticalAlignment = Alignment.CenterVertically
        ) {
        Avatar(persona.nombre, 40.dp, persona.uid)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                persona.nombre,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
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
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (sigue) SC.NaranjaSuave else SC.Naranja)
                .border(1.dp, SC.Naranja, RoundedCornerShape(16.dp))
                .clickable { alClic() }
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
