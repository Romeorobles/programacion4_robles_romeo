package com.ute.techdash.ui.hardware.gps

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ute.techdash.ui.permisos.MpVerificarPermisoUbicacion

// mp página 18 — ¿Qué estadio de la LigaPro tengo más cerca?
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaGPS() {
    val context = LocalContext.current
    val vm: MpUbicacionViewModel = viewModel(factory = MpUbicacionViewModel.factory(context))
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Estadio más cercano", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MpVerificarPermisoUbicacion(
                contenidoSinPermiso = { pedir ->
                    Card(colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Sin ubicación no sabemos qué estadio tienes cerca")
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = pedir) { Text("Permitir ubicación") }
                        }
                    }
                },
                contenidoConPermiso = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Stadium, null, Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                val actual = state.actual
                                if (actual == null) {
                                    Text(if (state.siguiendo) "Buscando tu ubicación..."
                                         else "Pulsa \"Buscar estadio\"")
                                } else {
                                    Column {
                                        Text(actual.estadioCercano.nombre, fontWeight = FontWeight.Bold)
                                        Text("${actual.estadioCercano.equipo} · ${actual.estadioCercano.ciudad}")
                                        Text("A ${"%.1f".format(actual.distanciaKm)} km · tú: ${actual.ubicacion.coordenadas}",
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                        Button(
                            onClick = { if (state.siguiendo) vm.detener() else vm.irAlEstadio() },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (state.siguiendo) "Detener" else "Buscar estadio") }

                        Text("Distancia a todos los estadios", fontWeight = FontWeight.SemiBold)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(mpEstadiosLigaPro) { estadio ->
                                val km = state.actual?.let {
                                    MpLocationRepository(context).distanciaKm(it.ubicacion, estadio)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${estadio.equipo} — ${estadio.nombre}",
                                        style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    Text(km?.let { "${"%.0f".format(it)} km" } ?: "—",
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}
