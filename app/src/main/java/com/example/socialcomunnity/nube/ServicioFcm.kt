package com.example.socialcomunnity.nube

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/** Recibe los mensajes push de Firebase, incluso con la app cerrada. */
class ServicioFcm : FirebaseMessagingService() {

    /** Firebase le da a este teléfono un token nuevo: se guarda en la cuenta que tiene la sesión abierta. */
    override fun onNewToken(token: String) {
        Nube.guardarToken(token)
    }

    override fun onMessageReceived(mensaje: RemoteMessage) {
        // Si la app se está viendo, las notificaciones ya aparecen dentro de ella
        if (AppEstado.enPrimerPlano) return

        val datos = mensaje.data
        val cuerpo = datos["cuerpo"] ?: return
        NotificadorSistema.mostrar(
            contexto = applicationContext,
            notiId = datos["notiId"] ?: cuerpo,
            titulo = datos["titulo"] ?: "Social Community",
            cuerpo = cuerpo
        )
    }
}
