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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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

/**
 * Pantalla "Registro". No sabe nada de base de datos: avisa con [alCrearCuenta]
 * y quien la use decide qué hacer con los datos.
 */
@Composable
fun PantallaRegistro(
    mensaje: String,
    ocupado: Boolean,
    alCrearCuenta: (nombre: String, correo: String, contrasena: String, nacimiento: String, acepta: Boolean) -> Unit,
    alIrALogin: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mostrar by remember { mutableStateOf(false) }
    var nacimiento by remember { mutableStateOf("") }
    var acepta by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SC.Naranja)
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LogoSC(84.dp)
                Spacer(modifier = Modifier.height(8.dp))
                EtiquetaMarca()
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(SC.Superficie)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Crea tu cuenta", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SC.Texto)
            Text("Únete y conecta con tu comunidad.", fontSize = 12.sp, color = SC.TextoSec)

            CampoSC("Nombre completo", nombre, { nombre = it }, "Tu nombre", Icons.Default.Person)
            CampoSC(
                "Correo electrónico", correo, { correo = it }, "tu@correo.com",
                Icons.Default.Email, teclado = KeyboardType.Email
            )
            CampoSC(
                "Contraseña", contrasena, { contrasena = it }, "Mínimo 6 caracteres",
                Icons.Default.Lock, esContrasena = true, mostrar = mostrar
            )
            Row(
                modifier = Modifier.clickable { mostrar = !mostrar },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = mostrar,
                    onCheckedChange = { mostrar = it },
                    colors = CheckboxDefaults.colors(checkedColor = SC.Naranja, uncheckedColor = SC.TextoSec)
                )
                Text("Mostrar contraseña", fontSize = 12.sp, color = SC.TextoSec)
            }
            CampoFechaSC(
                "Fecha de nacimiento", nacimiento, { nacimiento = it },
                "Toca para elegir tu fecha", Icons.Default.DateRange
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = acepta,
                    onCheckedChange = { acepta = it },
                    colors = CheckboxDefaults.colors(checkedColor = SC.Naranja, uncheckedColor = SC.TextoSec)
                )
                Text(
                    "Acepto los Términos y condiciones y la Política de privacidad",
                    fontSize = 11.sp,
                    color = SC.TextoSec
                )
            }

            if (mensaje.isNotBlank()) {
                Text(mensaje, color = SC.Error, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }

            BotonSC(
                texto = if (ocupado) "Creando cuenta…" else "Crear cuenta",
                flecha = !ocupado,
                habilitado = !ocupado,
                alClic = { alCrearCuenta(nombre, correo, contrasena, nacimiento, acepta) }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { alIrALogin() }
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("¿Ya tienes una cuenta? ", fontSize = 12.sp, color = SC.TextoSec)
                Text("Inicia sesión", fontSize = 12.sp, color = SC.Naranja, fontWeight = FontWeight.Bold)
            }
            AvisoProtegido()
        }
    }
}
