package com.example.socialcomunnity.ui.figma

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pantalla "Configuración" (se abre desde el engrane del Perfil).
 *
 * - [alGuardarPerfil] guarda nombre y biografía.
 * - [alCambiarContrasena] avisa con [alTerminar]: null si todo salió bien, o el texto del error.
 */
@Composable
fun PantallaConfiguracion(
    uid: String,
    nombreInicial: String,
    bioInicial: String,
    correo: String,
    notificacionesInicial: Boolean,
    privadaInicial: Boolean,
    modoTema: String,
    alCambiarTema: (String) -> Unit,
    alCambiarFoto: (uri: Uri, alTerminar: (String?) -> Unit) -> Unit,
    alGuardarPerfil: (nombre: String, bio: String) -> Unit,
    alCambiarContrasena: (actual: String, nueva: String, alTerminar: (String?) -> Unit) -> Unit,
    alCambiarNotificaciones: (Boolean) -> Unit,
    alCambiarPrivada: (Boolean) -> Unit,
    alCerrarSesion: () -> Unit,
    alVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf(nombreInicial) }
    var bio by remember { mutableStateOf(bioInicial) }
    var subiendoFoto by remember { mutableStateOf(false) }
    var avisoFoto by remember { mutableStateOf("") }
    var avisoFotoEsError by remember { mutableStateOf(false) }
    // La foto elegida se recorta antes de subirla
    var fotoPorRecortar by remember { mutableStateOf<Uri?>(null) }
    val selectorFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) fotoPorRecortar = uri
    }
    fotoPorRecortar?.let { elegida ->
        DialogoRecorte(
            uri = elegida,
            alCancelar = { fotoPorRecortar = null },
            alListo = { recortada ->
                fotoPorRecortar = null
                subiendoFoto = true
                avisoFoto = ""
                alCambiarFoto(recortada) { error ->
                    subiendoFoto = false
                    avisoFotoEsError = error != null
                    avisoFoto = error ?: "Foto actualizada."
                    // El archivo temporal ya no hace falta
                    recortada.path?.let { ruta -> java.io.File(ruta).delete() }
                }
            }
        )
    }
    var avisoPerfil by remember { mutableStateOf("") }
    var avisoPerfilEsError by remember { mutableStateOf(false) }

    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var mostrar by remember { mutableStateOf(false) }
    var avisoClave by remember { mutableStateOf("") }
    var avisoClaveEsError by remember { mutableStateOf(false) }

    var notificaciones by remember { mutableStateOf(notificacionesInicial) }
    var privada by remember { mutableStateOf(privadaInicial) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SC.Fondo)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = alVolver) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = SC.Texto)
            }
            Column {
                Text("Configuración", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
                Text(correo, fontSize = 11.sp, color = SC.TextoSec)
            }
        }

        // ------------------------------------------------ Perfil
        Seccion("Editar perfil") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(nombreInicial, 64.dp, uid)
                Spacer(modifier = Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChipSC(if (subiendoFoto) "Subiendo…" else "Cambiar foto", false) {
                        if (!subiendoFoto) {
                            selectorFoto.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    }
                    Aviso(avisoFoto, avisoFotoEsError)
                }
            }
            CampoSC("Nombre", nombre, { nombre = it; avisoPerfil = "" }, "Tu nombre", Icons.Default.Person)

            Text("Biografía", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = SC.Texto)
            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 120) { bio = it; avisoPerfil = "" } },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cuéntale a la comunidad quién eres", color = SC.TextoSec, fontSize = 13.sp) },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = campoColores()
            )
            Text("${bio.length}/120", fontSize = 10.sp, color = SC.TextoSec)

            Aviso(avisoPerfil, avisoPerfilEsError)
            BotonSC("Guardar cambios", alClic = {
                if (nombre.isBlank()) {
                    avisoPerfil = "El nombre no puede estar vacío."
                    avisoPerfilEsError = true
                } else {
                    alGuardarPerfil(nombre.trim(), bio.trim())
                    avisoPerfil = "Perfil actualizado."
                    avisoPerfilEsError = false
                }
            })
        }

        // ------------------------------------------------ Seguridad
        Seccion("Cambiar contraseña") {
            CampoSC(
                "Contraseña actual", actual, { actual = it; avisoClave = "" }, "••••••••",
                Icons.Default.Lock, esContrasena = true, mostrar = mostrar
            )
            CampoSC(
                "Nueva contraseña", nueva, { nueva = it; avisoClave = "" }, "Mínimo 6 caracteres",
                Icons.Default.Lock, esContrasena = true, mostrar = mostrar
            )
            CampoSC(
                "Confirmar nueva contraseña", confirmar, { confirmar = it; avisoClave = "" }, "Repítela",
                Icons.Default.Lock, esContrasena = true, mostrar = mostrar
            )
            Row(
                modifier = Modifier.clickable { mostrar = !mostrar },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = mostrar,
                    onCheckedChange = { mostrar = it },
                    colors = coloresSwitch()
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mostrar contraseñas", fontSize = 12.sp, color = SC.TextoSec)
            }

            Aviso(avisoClave, avisoClaveEsError)
            BotonSC("Actualizar contraseña", principal = false, alClic = {
                when {
                    actual.isBlank() || nueva.isBlank() || confirmar.isBlank() -> {
                        avisoClave = "Completa los tres campos."
                        avisoClaveEsError = true
                    }
                    nueva != confirmar -> {
                        avisoClave = "La confirmación no coincide."
                        avisoClaveEsError = true
                    }
                    else -> {
                        avisoClave = "Actualizando…"
                        avisoClaveEsError = false
                        alCambiarContrasena(actual, nueva) { error ->
                            if (error == null) {
                                avisoClave = "Contraseña actualizada."
                                avisoClaveEsError = false
                                actual = ""
                                nueva = ""
                                confirmar = ""
                            } else {
                                avisoClave = error
                                avisoClaveEsError = true
                            }
                        }
                    }
                }
            })
        }

        // ------------------------------------------------ Apariencia
        Seccion("Apariencia") {
            Text(
                "Elige cómo quieres ver Social Community.",
                fontSize = 11.sp,
                color = SC.TextoSec
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipSC("Claro", modoTema == "claro", IconosSC.Sol) { alCambiarTema("claro") }
                ChipSC("Oscuro", modoTema == "oscuro", IconosSC.Luna) { alCambiarTema("oscuro") }
                ChipSC("Sistema", modoTema == "sistema") { alCambiarTema("sistema") }
            }
            Text(
                "«Sistema» sigue el modo de tu teléfono.",
                fontSize = 10.sp,
                color = SC.TextoSec
            )
        }

        // ------------------------------------------------ Preferencias
        Seccion("Preferencias") {
            FilaInterruptor(
                titulo = "Notificaciones",
                detalle = "Avisos de me gusta, comentarios y nuevos seguidores.",
                activo = notificaciones
            ) {
                notificaciones = it
                alCambiarNotificaciones(it)
            }
            FilaInterruptor(
                titulo = "Cuenta privada",
                detalle = "Solo quien tú apruebes podrá ver tus publicaciones.",
                activo = privada
            ) {
                privada = it
                alCambiarPrivada(it)
            }
        }

        // ------------------------------------------------ Cuenta
        Seccion("Cuenta") {
            BotonSC("Cerrar sesión", principal = false, alClic = alCerrarSesion)
        }

        Text(
            "Social Community · versión 1.0",
            fontSize = 10.sp,
            color = SC.TextoSec,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SC.Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = SC.Superficie
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(titulo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SC.Texto)
            contenido()
        }
    }
}

@Composable
private fun FilaInterruptor(
    titulo: String,
    detalle: String,
    activo: Boolean,
    alCambiar: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = SC.Texto)
            Text(detalle, fontSize = 11.sp, color = SC.TextoSec)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(checked = activo, onCheckedChange = alCambiar, colors = coloresSwitch())
    }
}

@Composable
private fun Aviso(texto: String, esError: Boolean) {
    if (texto.isNotBlank()) {
        Text(
            texto,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (esError) SC.Error else SC.Exito
        )
    }
}

@Composable
private fun coloresSwitch() = SwitchDefaults.colors(
    checkedThumbColor = Color.White,
    checkedTrackColor = SC.Naranja,
    uncheckedThumbColor = Color.White,
    uncheckedTrackColor = Color(0xFFD0D0D0),
    uncheckedBorderColor = Color.Transparent
)

@Composable
private fun campoColores() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SC.Naranja,
    unfocusedBorderColor = SC.Borde,
    focusedContainerColor = SC.Campo,
    unfocusedContainerColor = SC.Campo,
    cursorColor = SC.Naranja,
    focusedTextColor = SC.Texto,
    unfocusedTextColor = SC.Texto
)
