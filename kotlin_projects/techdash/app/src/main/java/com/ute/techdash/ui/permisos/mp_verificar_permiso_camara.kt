package com.ute.techdash.ui.permisos

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.ute.techdash.utils.PermisosHelper

// mp página 16 — Envoltorio reutilizable: solo muestra el contenido del estadio
// si la app tiene permiso de ubicación
@Composable
fun MpVerificarPermisoUbicacion(
    contenidoConPermiso: @Composable () -> Unit,
    contenidoSinPermiso: @Composable (onSolicitar: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var concedido by remember {
        mutableStateOf(
            PermisosHelper.tienePermiso(context, android.Manifest.permission.ACCESS_FINE_LOCATION)
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido = it }

    if (concedido) contenidoConPermiso()
    else contenidoSinPermiso { launcher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION) }
}
