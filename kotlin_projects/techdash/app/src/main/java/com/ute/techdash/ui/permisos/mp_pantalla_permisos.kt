package com.ute.techdash.ui.permisos

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ute.techdash.utils.PermisosHelper

// mp página 16 — Pantalla de bienvenida del hincha: pide los permisos antes de entrar
data class MpPermisoHincha(
    val permiso:     String,
    val nombre:      String,
    val paraQue:     String,
    val icono:       androidx.compose.ui.graphics.vector.ImageVector,
    val obligatorio: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaPermisos(onEntrarAlEstadio: () -> Unit = {}) {
    val context = LocalContext.current

    val permisos = remember {
        listOf(
            MpPermisoHincha(android.Manifest.permission.CAMERA, "Cámara",
                "Foto del once titular y de la hinchada", Icons.Default.CameraAlt, true),
            MpPermisoHincha(android.Manifest.permission.ACCESS_FINE_LOCATION, "Ubicación",
                "Saber qué estadio de la LigaPro tienes cerca", Icons.Default.Stadium, true),
            MpPermisoHincha(android.Manifest.permission.RECORD_AUDIO, "Micrófono",
                "Grabar el canto de la barra", Icons.Default.Mic, false),
            MpPermisoHincha(android.Manifest.permission.READ_MEDIA_IMAGES, "Fotos",
                "Elegir el escudo de tu equipo", Icons.Default.Photo, false)
        )
    }

    var estado by remember {
        mutableStateOf(permisos.associate { it.permiso to PermisosHelper.tienePermiso(context, it.permiso) })
    }
    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { estado = estado + it }

    val listoParaEntrar = permisos.filter { it.obligatorio }.all { estado[it.permiso] == true }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Bienvenido, hincha", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(permisos) { p ->
                    val ok = estado[p.permiso] == true
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(p.icono, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.nombre + if (p.obligatorio) " *" else "",
                                    fontWeight = FontWeight.SemiBold)
                                Text(p.paraQue, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (ok) Icon(Icons.Default.CheckCircle, "Concedido",
                                tint = MaterialTheme.colorScheme.primary)
                            else OutlinedButton(onClick = { lanzador.launch(arrayOf(p.permiso)) }) {
                                Text("Permitir")
                            }
                        }
                    }
                }
            }

            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("* Necesarios para entrar", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    AnimatedVisibility(visible = listoParaEntrar) {
                        Button(onClick = onEntrarAlEstadio,
                            modifier = Modifier.fillMaxWidth().height(50.dp)) {
                            Text("Entrar al estadio →")
                        }
                    }
                }
            }
        }
    }
}
