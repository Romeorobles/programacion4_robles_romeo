// mp página 20 — Simulador de partido: cada botón dispara una notificación distinta
package com.ute.techdash.ui.notificaciones

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ute.techdash.notificaciones.MpNotificacionesLigaPro
import com.ute.techdash.notificaciones.mpCrearCanalesLigaPro
import com.ute.techdash.utils.PermisosHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaNotificacionesLocales() {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()

    LaunchedEffect(Unit) { mpCrearCanalesLigaPro(context) }

    var permitido by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
            PermisosHelper.tienePermiso(context, android.Manifest.permission.POST_NOTIFICATIONS)
        )
    }
    if (!permitido) SolicitarPermisoNotificaciones { permitido = it }

    var golesLocal by remember { mutableIntStateOf(0) }
    var golesVisit by remember { mutableIntStateOf(0) }
    var minuto     by remember { mutableIntStateOf(10) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Avisos del partido", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Barcelona SC $golesLocal - $golesVisit Emelec · ${minuto}'",
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (!permitido) Text("Activa las notificaciones para recibir los avisos",
                color = MaterialTheme.colorScheme.error)

            MpBotonAviso("Gol de Barcelona SC", Icons.Default.SportsSoccer, permitido) {
                golesLocal++; minuto += 7
                MpNotificacionesLigaPro.gol(context, "Barcelona SC", "Octavio Rivero", minuto,
                    "$golesLocal-$golesVisit")
            }
            MpBotonAviso("Gol de Emelec", Icons.Default.SportsSoccer, permitido) {
                golesVisit++; minuto += 7
                MpNotificacionesLigaPro.gol(context, "Emelec", "Alex Arce", minuto,
                    "$golesLocal-$golesVisit")
            }
            MpBotonAviso("Alineación (InboxStyle)", Icons.Default.Groups, permitido) {
                MpNotificacionesLigaPro.alineacion(context, "Barcelona SC", listOf(
                    "Javier Burrai", "Aníbal Leguizamón", "Luca Sosa", "Mario Pineida",
                    "Leonai Souza", "Bruno Piñatares", "Janner Corozo", "Joao Rojas",
                    "Jesús Pretell", "Octavio Rivero", "Felipe Caicedo"))
            }
            MpBotonAviso("Descargar resumen (progreso)", Icons.Default.Download, permitido) {
                scope.launch {
                    for (p in 0..100 step 10) {
                        MpNotificacionesLigaPro.descargaResumen(context, "Clásico del Astillero", p)
                        delay(400)
                    }
                }
            }
            MpBotonAviso("Partido por empezar (con botones)", Icons.Default.NotificationsActive, permitido) {
                MpNotificacionesLigaPro.partidoPorEmpezar(context, 1, "Liga de Quito vs Independiente del Valle")
            }
            OutlinedButton(onClick = { golesLocal = 0; golesVisit = 0; minuto = 10 },
                modifier = Modifier.fillMaxWidth()) { Text("Reiniciar partido") }
        }
    }
}

@Composable
private fun MpBotonAviso(texto: String, icono: ImageVector, activo: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = activo, modifier = Modifier.fillMaxWidth()) {
        Icon(icono, null); Spacer(Modifier.width(8.dp)); Text(texto)
    }
}
