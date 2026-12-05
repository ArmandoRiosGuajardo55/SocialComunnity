package com.example.socialcomunnity.ui.figma

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

/**
 * Pantalla para recortar la foto de perfil: la foto se mueve y se acerca (arrastrar y pellizcar)
 * detrás de un círculo, que es como se verá la foto de perfil. Al confirmar, entrega la foto
 * recortada (cuadrada) como un archivo temporal listo para subir.
 */
@Composable
fun DialogoRecorte(uri: Uri, alCancelar: () -> Unit, alListo: (Uri) -> Unit) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()

    var fallo by remember(uri) { mutableStateOf(false) }
    val foto by produceState<Bitmap?>(initialValue = null, key1 = uri) {
        val cargada = withContext(Dispatchers.IO) { decodificarFoto(contexto, uri) }
        value = cargada
        if (cargada == null) fallo = true
    }
    val imagen = remember(foto) { foto?.asImageBitmap() }

    var vista by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember { mutableStateOf(1f) }
    var desplazamiento by remember { mutableStateOf(Offset.Zero) }
    var guardando by remember { mutableStateOf(false) }

    // Tamaño del círculo (y del cuadrado que se guarda), en píxeles de pantalla
    fun ladoPx(): Float = minOf(vista.width * 0.88f, vista.height * 0.62f)

    // Con zoom 1 la foto justo cubre el círculo
    fun escalaBase(f: Bitmap): Float = ladoPx() / minOf(f.width, f.height)

    // Evita que quede espacio vacío dentro del círculo
    fun limitar(valor: Offset, z: Float, f: Bitmap): Offset {
        val escala = escalaBase(f) * z
        val maxX = maxOf(0f, (f.width * escala - ladoPx()) / 2f)
        val maxY = maxOf(0f, (f.height * escala - ladoPx()) / 2f)
        return Offset(valor.x.coerceIn(-maxX, maxX), valor.y.coerceIn(-maxY, maxY))
    }

    fun recortar() {
        val f = foto ?: return
        val lado = ladoPx()
        if (lado <= 0f || guardando) return
        guardando = true
        val escala = escalaBase(f) * zoom
        val movimiento = desplazamiento
        alcance.launch {
            val resultado = withContext(Dispatchers.IO) {
                try {
                    // Zona de la foto original que queda dentro del círculo
                    val tam = minOf((lado / escala).roundToInt(), minOf(f.width, f.height)).coerceAtLeast(1)
                    val izq = (f.width / 2f + (-lado / 2f - movimiento.x) / escala).roundToInt()
                        .coerceIn(0, f.width - tam)
                    val arr = (f.height / 2f + (-lado / 2f - movimiento.y) / escala).roundToInt()
                        .coerceIn(0, f.height - tam)
                    var recorte = Bitmap.createBitmap(f, izq, arr, tam, tam)
                    if (tam > 800) recorte = Bitmap.createScaledBitmap(recorte, 800, 800, true)
                    val archivo = File(contexto.cacheDir, "foto_perfil_${System.currentTimeMillis()}.jpg")
                    FileOutputStream(archivo).use { recorte.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                    Uri.fromFile(archivo)
                } catch (e: Exception) {
                    null
                }
            }
            guardando = false
            if (resultado != null) alListo(resultado) else fallo = true
        }
    }

    Dialog(
        onDismissRequest = { if (!guardando) alCancelar() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { vista = it }
                    .pointerInput(Unit) {
                        detectTransformGestures { centroide, desplazar, cambio, _ ->
                            val f = foto ?: return@detectTransformGestures
                            if (guardando) return@detectTransformGestures
                            val nuevoZoom = (zoom * cambio).coerceIn(1f, 6f)
                            val centro = Offset(vista.width / 2f, vista.height / 2f)
                            val punto = centroide - centro
                            // El zoom se hace alrededor de los dedos
                            val destino = (desplazamiento - punto) * (nuevoZoom / zoom) + punto + desplazar
                            zoom = nuevoZoom
                            desplazamiento = limitar(destino, nuevoZoom, f)
                        }
                    }
            ) {
                val f = foto
                val lado = ladoPx()
                if (f != null && imagen != null && lado > 0f) {
                    val escala = escalaBase(f) * zoom
                    val ancho = f.width * escala
                    val alto = f.height * escala
                    drawImage(
                        image = imagen,
                        dstOffset = IntOffset(
                            (size.width / 2f + desplazamiento.x - ancho / 2f).roundToInt(),
                            (size.height / 2f + desplazamiento.y - alto / 2f).roundToInt()
                        ),
                        dstSize = IntSize(ancho.roundToInt(), alto.roundToInt())
                    )
                }
                if (lado > 0f) {
                    // Se oscurece todo lo que queda fuera del círculo
                    val hueco = Path().apply { addOval(Rect(center = center, radius = lado / 2f)) }
                    val tapa = Path().apply {
                        fillType = PathFillType.EvenOdd
                        addRect(Rect(0f, 0f, size.width, size.height))
                        addPath(hueco)
                    }
                    drawPath(tapa, Color.Black.copy(alpha = 0.65f))
                    drawCircle(
                        color = Color.White,
                        radius = lado / 2f,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 20.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Ajusta tu foto", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Arrastra y pellizca para moverla y hacer zoom",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }

            when {
                fallo -> Text(
                    "No se pudo abrir la foto.",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
                foto == null || guardando -> CircularProgressIndicator(
                    color = SC.Naranja,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(enabled = !guardando, onClick = alCancelar) {
                    Text("Cancelar", color = Color.White)
                }
                Button(
                    enabled = foto != null && !guardando,
                    onClick = { recortar() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SC.Naranja,
                        contentColor = Color.White
                    )
                ) {
                    Text("Usar foto", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/** Abre la foto sin cargarla enorme en memoria y la endereza según cómo se tomó. */
private fun decodificarFoto(contexto: Context, uri: Uri, maximo: Int = 2048): Bitmap? {
    return try {
        val resolver = contexto.contentResolver

        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }
        if (medidas.outWidth <= 0 || medidas.outHeight <= 0) return null

        var reduccion = 1
        while (maxOf(medidas.outWidth, medidas.outHeight) / reduccion > maximo) reduccion *= 2

        val opciones = BitmapFactory.Options().apply { inSampleSize = reduccion }
        val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
            ?: return null

        val grados = resolver.openInputStream(uri)?.use { entrada ->
            when (
                ExifInterface(entrada).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        if (grados == 0f) {
            bitmap
        } else {
            Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height,
                Matrix().apply { postRotate(grados) }, true
            )
        }
    } catch (e: Exception) {
        null
    }
}
