// mp página 20 — Servicio FCM de la LigaPro.
// Android entrega MESSAGING_EVENT a UN solo servicio: el registrado en el manifest es
// MiFirebaseMessagingService. Para usar este, cambia su <service> en AndroidManifest.xml.
package com.ute.techdash.notificaciones

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MpLigaProMessagingService : FirebaseMessagingService() {

    // Payload data esperado: { "tipo": "gol", "equipo": "Emelec", "jugador": "...", "minuto": "67", "marcador": "1-1" }
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val d = message.data
        mpCrearCanalesLigaPro(this)
        when (d["tipo"]) {
            "gol" -> MpNotificacionesLigaPro.gol(
                this,
                equipo   = d["equipo"] ?: "Tu equipo",
                jugador  = d["jugador"] ?: "Jugador",
                minuto   = d["minuto"]?.toIntOrNull() ?: 0,
                marcador = d["marcador"] ?: ""
            )
            "alineacion" -> MpNotificacionesLigaPro.alineacion(
                this, d["equipo"] ?: "Tu equipo", d["titulares"]?.split(",") ?: emptyList()
            )
            else -> Log.d("LigaPro", "Mensaje FCM sin tipo: ${message.notification?.title}")
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("LigaPro", "Nuevo token del hincha: $token")
    }
}
