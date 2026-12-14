// mp página 20 — Notificaciones de la LigaPro: gol, alineación, descarga y partido con botones
package com.ute.techdash.notificaciones

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ute.techdash.R

@SuppressLint("MissingPermission")   // el permiso se verifica en la pantalla antes de llamar
object MpNotificacionesLigaPro {

    private fun enviar(context: Context, id: Int, builder: NotificationCompat.Builder) =
        NotificationManagerCompat.from(context).notify(id, builder.build())

    fun gol(context: Context, equipo: String, jugador: String, minuto: Int, marcador: String) =
        enviar(context, 100 + minuto,
            NotificationCompat.Builder(context, MpCanalLigaPro.GOLES)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("⚽ ¡GOL de $equipo!")
                .setContentText("$jugador al minuto $minuto' · $marcador")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true))

    fun alineacion(context: Context, equipo: String, titulares: List<String>) =
        enviar(context, 200,
            NotificationCompat.Builder(context, MpCanalLigaPro.ALINEACIONES)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Once titular de $equipo")
                .setContentText("Desliza para ver los 11")
                .setStyle(NotificationCompat.InboxStyle().also { estilo ->
                    titulares.forEachIndexed { i, j -> estilo.addLine("${i + 1}. $j") }
                    estilo.setSummaryText(equipo)
                })
                .setAutoCancel(true))

    fun descargaResumen(context: Context, partido: String, progreso: Int) {
        val lista = progreso >= 100
        enviar(context, 300,
            NotificationCompat.Builder(context, MpCanalLigaPro.RESUMENES)
                .setSmallIcon(R.drawable.ic_download)
                .setContentTitle("Resumen: $partido")
                .setContentText(if (lista) "Listo para ver" else "$progreso%")
                .setProgress(100, progreso, false)
                .setOngoing(!lista)
                .setAutoCancel(lista))
    }

    fun partidoPorEmpezar(context: Context, partidoId: Int, partido: String) {
        fun accion(accion: String, codigo: Int) = PendingIntent.getBroadcast(
            context, codigo,
            Intent(context, MpAccionesPartidoReceiver::class.java).apply {
                this.action = accion
                putExtra("partido_id", partidoId)
                putExtra("notif_id", 400)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        enviar(context, 400,
            NotificationCompat.Builder(context, MpCanalLigaPro.GOLES)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Empieza en 15 minutos")
                .setContentText(partido)
                .addAction(R.drawable.ic_check, "Recordarme", accion("MP_RECORDAR", partidoId * 10))
                .addAction(R.drawable.ic_delete, "Silenciar", accion("MP_SILENCIAR", partidoId * 10 + 1))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true))
    }

    fun cancelar(context: Context, id: Int) = NotificationManagerCompat.from(context).cancel(id)
}
