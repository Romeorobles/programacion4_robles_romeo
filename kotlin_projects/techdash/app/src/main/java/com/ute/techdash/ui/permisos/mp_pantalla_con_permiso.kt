package com.ute.techdash.ui.permisos

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NoPhotography
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ute.techdash.utils.PermisosHelper

// mp página 16 — Permiso de cámara para fotografiar la alineación de Barcelona SC
@Composable
fun MpPantallaConPermiso() {
    val context = LocalContext.current

    var puedeFotografiar by remember {
        mutableStateOf(PermisosHelper.tienePermiso(context, android.Manifest.permission.CAMERA))
    }
    var mostrarExplicacion by remember { mutableStateOf(false) }

    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        puedeFotografiar = concedido
        if (!concedido) mostrarExplicacion = true
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (puedeFotografiar) {
            Icon(Icons.Default.SportsSoccer, null, Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            Text("Listo para fotografiar la alineación ⚽")
            Text("Barcelona SC vs Emelec — Estadio Monumental",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Icon(Icons.Default.NoPhotography, null, Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(16.dp))
            Text("Para subir la foto de la alineación necesitamos la cámara",
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { lanzador.launch(android.Manifest.permission.CAMERA) }) {
                Text("Permitir cámara")
            }
        }

        if (mostrarExplicacion) {
            AlertDialog(
                onDismissRequest = { mostrarExplicacion = false },
                title = { Text("Sin cámara no hay alineación") },
                text  = { Text("Activa la cámara en los ajustes para compartir la foto del once titular.") },
                confirmButton = {
                    Button(onClick = {
                        mostrarExplicacion = false
                        context.startActivity(
                            android.content.Intent(
                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    }) { Text("Ir a ajustes") }
                },
                dismissButton = {
                    OutlinedButton(onClick = { mostrarExplicacion = false }) { Text("Ahora no") }
                }
            )
        }
    }
}
