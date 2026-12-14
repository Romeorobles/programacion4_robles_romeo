package com.ute.techdash.ui.hardware

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

// mp página 18 — Menú del hincha (hardware)
private data class MpOpcionMenu(val ruta: String, val titulo: String, val detalle: String, val icono: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaMenu(navController: NavController) {
    val opciones = listOf(
        MpOpcionMenu("mp_gps",      "Estadio cercano", "GPS y distancia a cada estadio", Icons.Default.Stadium),
        MpOpcionMenu("mp_sensores", "Hinchada",        "Sacude y grita el gol",          Icons.Default.Celebration),
        MpOpcionMenu("mp_hardware", "En vivo",         "Red, hinchada y reflectores",    Icons.Default.LiveTv)
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("LigaPro — Hardware", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.SportsSoccer, null, Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary)
            Text("Vive el partido con tu celular", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(opciones) { o ->
                    ElevatedCard(onClick = { navController.navigate(o.ruta) }) {
                        Column(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(o.icono, null, Modifier.size(36.dp))
                            Text(o.titulo, fontWeight = FontWeight.SemiBold)
                            Text(o.detalle, style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}
