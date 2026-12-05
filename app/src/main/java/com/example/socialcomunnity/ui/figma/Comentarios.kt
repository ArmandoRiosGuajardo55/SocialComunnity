package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Hoja que sube desde abajo con los comentarios de una publicación y una caja para escribir.
 *  - [resaltarId]: comentario que se debe mostrar resaltado y al que la lista se desplaza
 *    (se usa cuando se llega desde una notificación).
 *  - Cada comentario de otra persona tiene "Responder": avisa a esa persona con una notificación.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HojaComentarios(post: PostUi, resaltarId: String = "", alCerrar: () -> Unit) {
    val acciones = LocalAcciones.current
    var comentarios by remember { mutableStateOf<List<ComentarioUi>>(emptyList()) }
    var texto by remember { mutableStateOf("") }
    var respondiendoA by remember { mutableStateOf<ComentarioUi?>(null) }
    var yaDesplazado by remember { mutableStateOf(false) }
    val lista = rememberLazyListState()
    val foco = remember { FocusRequester() }

    DisposableEffect(post.id) {
        val dejarDeEscuchar = acciones?.escucharComentarios(post.id) { comentarios = it }
        onDispose { dejarDeEscuchar?.invoke() }
    }

    // Al llegar desde una notificación, baja hasta el comentario indicado (una sola vez)
    LaunchedEffect(comentarios, resaltarId) {
        if (resaltarId.isNotBlank() && !yaDesplazado) {
            val indice = comentarios.indexOfFirst { it.id == resaltarId }
            if (indice >= 0) {
                lista.animateScrollToItem(indice)
                yaDesplazado = true
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = alCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SC.Superficie
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                "Comentarios (${comentarios.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SC.Texto
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (comentarios.isEmpty()) {
                Text(
                    "Todavía no hay comentarios. ¡Sé el primero!",
                    fontSize = 13.sp,
                    color = SC.TextoSec,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 12.dp)
                )
            } else {
                LazyColumn(
                    state = lista,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(comentarios, key = { it.id }) { comentario ->
                        val resaltado = comentario.id == resaltarId
                        val forma = RoundedCornerShape(12.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(forma)
                                .then(
                                    if (resaltado) {
                                        Modifier
                                            .background(SC.Campo)
                                            .border(1.dp, SC.NaranjaSuave, forma)
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Avatar(comentario.autor, 32.dp, comentario.autorUid)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        comentario.autor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = SC.Texto
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(comentario.tiempo, fontSize = 10.sp, color = SC.TextoSec)
                                }
                                Text(comentario.texto, fontSize = 13.sp, color = SC.Texto)
                                if (acciones != null && comentario.autorUid != acciones.uid) {
                                    Text(
                                        "Responder",
                                        fontSize = 11.sp,
                                        color = SC.Naranja,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .clickable {
                                                respondiendoA = comentario
                                                texto = "@${comentario.autor} "
                                                foco.requestFocus()
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            respondiendoA?.let { destino ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Respondiendo a ${destino.autor}",
                        fontSize = 12.sp,
                        color = SC.TextoSec
                    )
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Cancelar respuesta",
                        tint = SC.TextoSec,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable {
                                if (texto == "@${destino.autor} ") texto = ""
                                respondiendoA = null
                            }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { if (it.length <= 500) texto = it },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(foco),
                    placeholder = {
                        Text(
                            if (respondiendoA != null) "Escribe tu respuesta…" else "Escribe un comentario…",
                            color = SC.TextoSec,
                            fontSize = 13.sp
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SC.Naranja,
                        unfocusedBorderColor = SC.Borde,
                        focusedContainerColor = SC.Campo,
                        unfocusedContainerColor = SC.Campo,
                        cursorColor = SC.Naranja,
                        focusedTextColor = SC.Texto,
                        unfocusedTextColor = SC.Texto
                    )
                )
                IconButton(
                    onClick = {
                        if (texto.isNotBlank()) {
                            acciones?.alComentar(post, texto.trim(), respondiendoA?.autorUid ?: "")
                            texto = ""
                            respondiendoA = null
                        }
                    },
                    enabled = texto.isNotBlank()
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Enviar",
                        tint = if (texto.isNotBlank()) SC.Naranja else SC.TextoSec
                    )
                }
            }
        }
    }
}
