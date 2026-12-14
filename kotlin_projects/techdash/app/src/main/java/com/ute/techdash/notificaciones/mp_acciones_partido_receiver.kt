// mp página 20 — Botones de la notificación del partido (sin abrir la app)
package com.ute.techdash.notificaciones

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class MpAccionesPartidoReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val partidoId = intent.getIntExtra("partido_id", -1)
        val notifId   = intent.getIntExtra("notif_id", -1)
        when (intent.action) {
            "MP_RECORDAR"  -> Log.d("LigaPro", "Te recordaremos el partido $partidoId")
            "MP_SILENCIAR" -> Log.d("LigaPro", "Partido $partidoId silenciado")
        }
        MpNotificacionesLigaPro.cancelar(context, notifId)
    }
}
