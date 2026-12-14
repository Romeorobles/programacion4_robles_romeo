// mp página 21 — LigaPro Play: resúmenes en video + radio deportiva
package com.ute.techdash.ui.media

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaStreaming() {
    var pestania by remember { mutableIntStateOf(0) }
    var resumen  by remember { mutableStateOf(mpResumenesLigaPro.first()) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("LigaPro Play", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = pestania) {
                Tab(pestania == 0, { pestania = 0 }, text = { Text("Resúmenes") },
                    icon = { Icon(Icons.Default.SportsSoccer, null) })
                Tab(pestania == 1, { pestania = 1 }, text = { Text("Radio") },
                    icon = { Icon(Icons.Default.Radio, null) })
            }
            when (pestania) {
                0 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    // key: al cambiar de resumen se crea un reproductor nuevo y se libera el anterior
                    key(resumen.url) { MpReproductorResumen(resumen) }
                    Text(resumen.titulo, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
                    Text("Más resúmenes", Modifier.padding(horizontal = 16.dp),
                        fontWeight = FontWeight.SemiBold)
                    mpResumenesLigaPro.forEach { r ->
                        ListItem(
                            headlineContent = { Text(r.titulo) },
                            leadingContent  = { Icon(Icons.Default.SportsSoccer, null) },
                            trailingContent = { if (r == resumen) AssistChip(onClick = {}, label = { Text("Viendo") }) },
                            modifier = Modifier.clickable { resumen = r }
                        )
                    }
                }
                else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    MpRadioDeportiva()
                }
            }
        }
    }
}
