package com.ute.techdash.ui.hardware

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ute.techdash.ui.hardware.red.MpBannerConectividad
import com.ute.techdash.ui.hardware.red.MpConectividadRepository
import com.ute.techdash.ui.hardware.sensores.MpCelebracion
import com.ute.techdash.ui.hardware.sensores.MpIluminacion
import com.ute.techdash.ui.hardware.sensores.MpSensoresRepository
import kotlinx.coroutines.flow.catch

// mp página 18 — "Estadio en vivo": red + celebración + iluminación en una sola vista
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpDashboardHardware() {
    val context  = LocalContext.current
    val red      = remember { MpConectividadRepository(context) }
    val sensores = remember { MpSensoresRepository(context) }

    val calidad by remember { red.calidadFlow() }
        .collectAsStateWithLifecycle(initialValue = red.calidadActual())
    val celebracion by remember { sensores.celebracionFlow().catch { emit(MpCelebracion(0f)) } }
        .collectAsStateWithLifecycle(initialValue = null)
    val iluminacion by remember { sensores.iluminacionFlow().catch { emit(MpIluminacion(0f)) } }
        .collectAsStateWithLifecycle(initialValue = null)

    Scaffold(
        topBar = {
            Column {
                MpBannerConectividad(red)
                TopAppBar(title = { Text("Estadio en vivo", fontWeight = FontWeight.Bold) })
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { MpTarjeta(Icons.Default.LiveTv, "Transmisión", calidad.texto) }
            item {
                MpTarjeta(Icons.Default.Celebration, "Hinchada",
                    celebracion?.let { "${it.nivel} (${"%.1f".format(it.intensidad)} m/s²)" } ?: "Cargando...")
            }
            item {
                MpTarjeta(Icons.Default.Lightbulb, "Reflectores",
                    iluminacion?.let { "${it.estado} (${"%.0f".format(it.lux)} lux)" } ?: "Cargando...")
            }
        }
    }
}

@Composable
private fun MpTarjeta(icono: ImageVector, titulo: String, valor: String) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(titulo, fontWeight = FontWeight.SemiBold)
                Text(valor, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
