package com.example.socialcomunnity.ui.figma

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pide el correo y envía el enlace para crear una contraseña nueva. */
@Composable
fun DialogoRecuperar(
    correoInicial: String,
    alEnviar: (correo: String, alTerminar: (String?) -> Unit) -> Unit,
    alCerrar: () -> Unit
) {
    var correo by remember { mutableStateOf(correoInicial) }
    var enviando by remember { mutableStateOf(false) }
    var enviado by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!enviando) alCerrar() },
        containerColor = SC.Superficie,
        title = {
            Text("Recuperar contraseña", color = SC.Texto, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Escribe el correo de tu cuenta y te enviaremos un enlace para crear una contraseña nueva.",
                    fontSize = 13.sp,
                    color = SC.TextoSec
                )
                CampoSC(
                    "Correo electrónico", correo, { correo = it }, "tu@correo.com",
                    Icons.Default.Email, teclado = KeyboardType.Email
                )
                if (mensaje.isNotBlank()) {
                    Text(
                        mensaje,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (enviado) SC.Exito else SC.Error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !enviando && !enviado,
                onClick = {
                    val limpio = correo.trim()
                    if (!Patterns.EMAIL_ADDRESS.matcher(limpio).matches()) {
                        mensaje = "Escribe un correo válido."
                    } else {
                        enviando = true
                        mensaje = ""
                        alEnviar(limpio) { error ->
                            enviando = false
                            if (error == null) {
                                enviado = true
                                mensaje = "Listo. Si ese correo tiene una cuenta, te enviamos el enlace. " +
                                    "Revisa también la carpeta de spam."
                            } else {
                                mensaje = error
                            }
                        }
                    }
                }
            ) {
                Text(if (enviando) "Enviando…" else "Enviar enlace", color = SC.Naranja)
            }
        },
        dismissButton = {
            TextButton(enabled = !enviando, onClick = alCerrar) {
                Text(if (enviado) "Cerrar" else "Cancelar", color = SC.TextoSec)
            }
        }
    )
}
