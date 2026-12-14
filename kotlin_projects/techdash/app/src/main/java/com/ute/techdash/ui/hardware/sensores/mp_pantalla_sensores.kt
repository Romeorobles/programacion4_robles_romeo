package com.ute.techdash.ui.hardware.sensores

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// mp página 18 — Sacude el celular para gritar el gol
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaSensores() {
    val context = LocalContext.current
    val vm: MpSensoresViewModel = viewModel(factory = MpSensoresViewModel.factory(context))
    val state by vm.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        vm.iniciar()
        onDispose { vm.detener() }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Medidor de hinchada", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("${state.golesGritados}", style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("goles gritados (sacude el celular)")
            OutlinedButton(onClick = { vm.reiniciarGoles() }) { Text("Nuevo partido") }

            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Celebration, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Celebración", fontWeight = FontWeight.SemiBold)
                        val c = state.celebracion
                        Text(c?.let { "${it.nivel} · ${"%.1f".format(it.intensidad)} m/s²" } ?: "Sin datos")
                        LinearProgressIndicator(
                            progress = { ((c?.intensidad ?: 0f) / 30f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        )
                    }
                }
            }

            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Iluminación del estadio", fontWeight = FontWeight.SemiBold)
                        Text(state.iluminacion?.let { "${it.estado} · ${"%.0f".format(it.lux)} lux" }
                            ?: "Sin sensor de luz o sin datos")
                    }
                }
            }
        }
    }
}
