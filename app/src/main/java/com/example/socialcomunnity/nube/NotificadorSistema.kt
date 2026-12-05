package com.example.socialcomunnity.nube

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.socialcomunnity.MainActivity
import com.example.socialcomunnity.R

/** Estado general de la app que necesitan las notificaciones del sistema. */
object AppEstado {
    /** true mientras la app se está viendo en pantalla. */
    @Volatile
    var enPrimerPlano: Boolean = false

    /** Se activa al tocar una notificación del sistema: la app abre la pantalla de notificaciones. */
    var abrirNotificaciones by mutableStateOf(false)
}

/** Muestra avisos en la barra de notificaciones de Android (me gusta, comentarios, respuestas, seguidores). */
object NotificadorSistema {
    const val CANAL = "interacciones"
    const val EXTRA_ABRIR = "abrir_notificaciones"

    fun crearCanal(contexto: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(CANAL, "Interacciones", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Me gusta, comentarios, respuestas y nuevos seguidores"
        }
        contexto.getSystemService(NotificationManager::class.java)?.createNotificationChannel(canal)
    }

    /**
     * [notiId] es el id de la notificación en Firestore: si el mismo aviso llega por dos caminos
     * (en vivo y por mensaje push), el segundo reemplaza al primero y no aparece repetido.
     */
    @SuppressLint("MissingPermission")
    fun mostrar(contexto: Context, notiId: String, titulo: String, cuerpo: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        crearCanal(contexto)

        val abrir = Intent(contexto, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ABRIR, true)
        }
        val pendiente = PendingIntent.getActivity(
            contexto, 0, abrir,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val aviso = NotificationCompat.Builder(contexto, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(0xFFFF7F1D.toInt())
            .setContentTitle(titulo)
            .setContentText(cuerpo)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cuerpo))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendiente)
            .build()

        NotificationManagerCompat.from(contexto).notify(notiId, 1, aviso)
    }
}
