// mp página 20 — Canales de notificación de la LigaPro
package com.ute.techdash.notificaciones

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object MpCanalLigaPro {
    const val GOLES        = "mp_canal_goles"
    const val ALINEACIONES = "mp_canal_alineaciones"
    const val RESUMENES    = "mp_canal_resumenes"
}

fun mpCrearCanalesLigaPro(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    listOf(
        NotificationChannel(MpCanalLigaPro.GOLES, "Goles en vivo",
            NotificationManager.IMPORTANCE_HIGH).apply {          // heads-up + sonido
            description = "Aviso inmediato de cada gol de tu equipo"
            enableVibration(true)
            enableLights(true)
            lightColor = android.graphics.Color.YELLOW
        },
        NotificationChannel(MpCanalLigaPro.ALINEACIONES, "Alineaciones",
            NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Once titular antes de cada partido"
        },
        NotificationChannel(MpCanalLigaPro.RESUMENES, "Descarga de resúmenes",
            NotificationManager.IMPORTANCE_LOW).apply {           // sin sonido
            description = "Progreso de descarga de los videos resumen"
        }
    ).forEach(manager::createNotificationChannel)
}
