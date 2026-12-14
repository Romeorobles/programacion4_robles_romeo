package com.ute.techdash.utils

import android.Manifest
import android.content.Context

// mp página 16 — Helper de permisos para la app del hincha de la LigaPro.
// Reutiliza PermisosHelper y agrupa los permisos por función de la app.
object MpPermisosLigaPro {

    // Cámara para fotografiar la alineación, GPS para ubicar el estadio
    val obligatorios = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    // Micrófono para grabar el canto de la hinchada, fotos para el escudo
    val opcionales = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.READ_MEDIA_IMAGES
    )

    fun puedeIrAlEstadio(context: Context): Boolean =
        PermisosHelper.tieneTodosLosPermisos(context, obligatorios)

    fun pendientes(context: Context): Array<String> =
        PermisosHelper.permisosNecesarios(context, obligatorios + opcionales)

    fun nombreHincha(permiso: String): String = when (permiso) {
        Manifest.permission.CAMERA               -> "Cámara (foto de la alineación)"
        Manifest.permission.ACCESS_FINE_LOCATION -> "Ubicación (estadio más cercano)"
        Manifest.permission.RECORD_AUDIO         -> "Micrófono (canto de la hinchada)"
        Manifest.permission.READ_MEDIA_IMAGES    -> "Fotos (escudo del equipo)"
        else -> permiso.substringAfterLast(".")
    }
}
