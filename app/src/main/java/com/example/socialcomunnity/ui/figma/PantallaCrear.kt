package com.example.socialcomunnity.ui.figma

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pantalla "Crear publicación".
 *
 * [alPublicar] recibe el texto y el archivo elegido (si hay) y avisa con
 * [alTerminar] cuando acabe: null si salió bien, o el texto del error.
 */
@Composable
fun PantallaCrear(
    nombre: String,
    usuario: String,
    uid: String,
    alPublicar: (texto: String, medio: MedioElegido?, alTerminar: (String?) -> Unit) -> Unit,
    alCancelar: () -> Unit
) {
    val contexto = LocalContext.current
    var texto by remember { mutableStateOf("") }
    var medio by remember { mutableStateOf<MedioElegido?>(null) }
    var subiendo by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val selector = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val tipo = contexto.contentResolver.getType(uri) ?: ""
            medio = MedioElegido(uri, tipo.startsWith("video"))
            error = ""
        }
    }

    val puedePublicar = (texto.isNotBlank() || medio != null) && !subiendo

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SC.Superficie)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Crear publicación", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SC.Texto)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Cancelar",
                fontSize = 13.sp,
                color = SC.TextoSec,
                modifier = Modifier
                    .clickable(enabled = !subiendo) { alCancelar() }
                    .padding(vertical = 8.dp)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (puedePublicar) SC.Naranja else Color(0xFFFFC9A0))
                    .clickable(enabled = puedePublicar) {
                        subiendo = true
                        error = ""
                        alPublicar(texto.trim(), medio) { fallo ->
                            subiendo = false
                            if (fallo != null) error = fallo
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    if (subiendo) "Subiendo…" else "Publicar",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(nombre, 40.dp, uid)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SC.Texto)
                Text("@$usuario", fontSize = 11.sp, color = SC.TextoSec)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(SC.NaranjaSuave)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                TextoConIcono("Público", IconosSC.Mundo, SC.Naranja, 11f, FontWeight.Medium, 13.dp)
            }
        }

        OutlinedTextField(
            value = texto,
            onValueChange = { if (it.length <= 1000) texto = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            enabled = !subiendo,
            placeholder = {
                Text(
                    "¡Qué bien se siente compartir buenos momentos! ¿Qué te ha alegrado el día hoy?",
                    color = SC.TextoSec,
                    fontSize = 14.sp
                )
            },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SC.Naranja,
                unfocusedBorderColor = SC.Borde,
                focusedContainerColor = SC.Campo,
                unfocusedContainerColor = SC.Campo,
                disabledContainerColor = SC.Campo,
                disabledBorderColor = SC.Borde,
                disabledTextColor = SC.TextoSec,
                cursorColor = SC.Naranja,
                focusedTextColor = SC.Texto,
                unfocusedTextColor = SC.Texto
            )
        )

        // Vista previa de la foto o el video elegido
        medio?.let { elegido ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black)
            ) {
                VistaPreviaMedio(elegido, Modifier.fillMaxSize())
                if (elegido.esVideo) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = SC.Naranja)
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable(enabled = !subiendo) { medio = null }
                        .padding(6.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Quitar", tint = Color.White)
                }
            }
        }

        if (subiendo && medio != null) {
            Text(
                "Subiendo tu ${if (medio?.esVideo == true) "video" else "foto"}… los videos pueden tardar un poco.",
                fontSize = 12.sp,
                color = SC.TextoSec
            )
        }
        if (error.isNotBlank()) {
            Text(error, fontSize = 12.sp, color = SC.Error, fontWeight = FontWeight.Medium)
        }

        FilaOpcion(
            icono = Icons.Default.Add,
            titulo = "Añadir foto o video",
            detalle = "Fotos hasta 10 MB y videos hasta 100 MB.",
            alClic = {
                if (!subiendo) {
                    selector.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                    )
                }
            }
        )
        FilaOpcion(Icons.Default.Face, "Etiquetar personas", "Comparte el momento con alguien.")

        Text(
            "Tu publicación será visible para toda la comunidad.",
            fontSize = 11.sp,
            color = SC.TextoSec
        )
    }
}

@Composable
private fun FilaOpcion(
    icono: ImageVector,
    titulo: String,
    detalle: String,
    alClic: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SC.Borde, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable { alClic() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(SC.NaranjaSuave)
                .padding(8.dp)
        ) {
            Icon(icono, contentDescription = null, tint = SC.Naranja)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = SC.Texto)
            Text(detalle, fontSize = 11.sp, color = SC.TextoSec)
        }
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = SC.TextoSec)
    }
}
