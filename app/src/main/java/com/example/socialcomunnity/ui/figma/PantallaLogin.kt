package com.example.socialcomunnity.ui.figma

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pantalla "Inicio de sesión". */
@Composable
fun PantallaLogin(
    correoInicial: String,
    mensaje: String,
    mensajeEsError: Boolean,
    ocupado: Boolean,
    alIniciarSesion: (correo: String, contrasena: String) -> Unit,
    alRecuperarContrasena: (correo: String, alTerminar: (String?) -> Unit) -> Unit,
    alIrARegistro: () -> Unit
) {
    var correo by remember { mutableStateOf(correoInicial) }
    var contrasena by remember { mutableStateOf("") }
    var mostrar by remember { mutableStateOf(false) }
    var mostrarRecuperar by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SC.Naranja)
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.35f)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LogoSC(110.dp)
                Spacer(modifier = Modifier.height(10.dp))
                EtiquetaMarca()
            }
        }

        Column(
            modifier = Modifier
                .weight(0.65f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(SC.Superficie)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Bienvenido de vuelta", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
            Text("Inicia sesión y conecta con tu comunidad.", fontSize = 12.sp, color = SC.TextoSec)

            CampoSC(
                "Correo electrónico", correo, { correo = it }, "tu@correo.com",
                Icons.Default.Email, teclado = KeyboardType.Email
            )
            CampoSC(
                "Contraseña", contrasena, { contrasena = it }, "••••••••",
                Icons.Default.Lock, esContrasena = true, mostrar = mostrar
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable { mostrar = !mostrar },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = mostrar,
                        onCheckedChange = { mostrar = it },
                        colors = CheckboxDefaults.colors(checkedColor = SC.Naranja, uncheckedColor = SC.TextoSec)
                    )
                    Text("Mostrar contraseña", fontSize = 11.sp, color = SC.TextoSec)
                }
                Text(
                    "¿Olvidaste tu contraseña?",
                    fontSize = 11.sp,
                    color = SC.Naranja,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { mostrarRecuperar = true }
                )
            }

            if (mensaje.isNotBlank()) {
                Text(
                    mensaje,
                    color = if (mensajeEsError) SC.Error else SC.Exito,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            BotonSC(
                texto = if (ocupado) "Entrando…" else "Iniciar sesión",
                flecha = !ocupado,
                habilitado = !ocupado,
                alClic = { alIniciarSesion(correo, contrasena) }
            )

            HorizontalDivider(color = SC.Borde)

            Text(
                "¿Todavía no tienes una cuenta?",
                fontSize = 12.sp,
                color = SC.TextoSec,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            BotonSC(texto = "Regístrate gratis", principal = false, alClic = alIrARegistro)

            AvisoProtegido()
        }
    }

    if (mostrarRecuperar) {
        DialogoRecuperar(
            correoInicial = correo,
            alEnviar = alRecuperarContrasena,
            alCerrar = { mostrarRecuperar = false }
        )
    }
}
