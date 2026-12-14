// mp página 20 — Seguir equipos de la LigaPro para recibir push de sus goles
package com.ute.techdash.ui.notificaciones

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ute.techdash.utils.mpEquiposLigaPro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaConfigFCM(vm: MpNotificacionesViewModel = viewModel(factory = MpNotificacionesViewModel.Factory)) {
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Sigue a tus equipos", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Token del dispositivo", fontWeight = FontWeight.SemiBold)
                    when {
                        state.cargando      -> Text("Obteniendo token...")
                        state.token != null -> SelectionContainer { Text(state.token!!,
                            style = MaterialTheme.typography.bodySmall) }
                        else                -> Text("Sin token", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            state.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            Text("Recibirás un push por cada gol de los equipos que sigas",
                style = MaterialTheme.typography.bodySmall)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(mpEquiposLigaPro) { equipo ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(equipo)
                        Switch(checked = equipo in state.siguiendo,
                            onCheckedChange = { vm.alternar(equipo) },
                            enabled = state.token != null)
                    }
                }
            }
        }
    }
}
