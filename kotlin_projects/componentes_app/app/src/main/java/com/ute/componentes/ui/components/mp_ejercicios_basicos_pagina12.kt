// mp página 12 — ejercicios básicos con el tema LigaPro
package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ute.componentes.models.mpJugadoresLigaPro

@Composable
fun MpEjercicioBasicoTextFieldFizzBuzz() {
    var minutosTexto by remember { mutableStateOf("") }
    val minutos = (minutosTexto.toIntOrNull() ?: 0).coerceIn(0, 90)

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("LigaPro · Minuto a minuto", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = minutosTexto,
            onValueChange = { minutosTexto = it },
            label = { Text("Minutos jugados (máx. 90)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        for (minuto in 1..minutos) {
            val texto = when {
                minuto % 15 == 0 -> "$minuto' ¡GOLAZO!"
                minuto % 3  == 0 -> "$minuto' Tiro de esquina"
                minuto % 5  == 0 -> "$minuto' Tarjeta amarilla"
                else             -> "$minuto'"
            }
            Text(texto)
        }
    }
}

@Composable
fun MpEjercicioBasicoCard(equipo: String, puntos: Int) {
    val clasifica = puntos >= 40
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (clasifica)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(equipo, style = MaterialTheme.typography.labelLarge)
            Text("Puntos: $puntos")
            Text(if (clasifica) "Clasifica a la Libertadores ✓" else "No clasifica ✗")
        }
    }
}

@Composable
fun MpEjercicioBasicoCardScreen() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MpEjercicioBasicoCard(equipo = "Independiente del Valle", puntos = 52)
        MpEjercicioBasicoCard(equipo = "El Nacional", puntos = 28)
    }
}

@Composable
fun MpEjercicioBasicoLazyColumn() {
    LazyColumn(
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(mpJugadoresLigaPro) { jugador ->
            val goleador = jugador.goles >= 10
            Text(
                text  = "${jugador.nombre} (${jugador.equipo}) → ${jugador.goles} goles",
                color = if (goleador) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpEjercicioBasicoScaffold() {
    var goles by remember { mutableStateOf("") }
    var partidos by remember { mutableStateOf("") }
    val g = goles.toDoubleOrNull() ?: 0.0
    val p = partidos.toDoubleOrNull() ?: 0.0
    val promedio = if (p > 0) g / p else 0.0

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("LigaPro · Promedio de gol") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(goles, { goles = it }, label = { Text("Goles") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(partidos, { partidos = it }, label = { Text("Partidos jugados") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Text(if (promedio >= 0.5) "Delantero efectivo ✓ (${"%.2f".format(promedio)})"
                 else "Le falta gol ✗ (${"%.2f".format(promedio)})")
        }
    }
}

@Composable
fun MpEjercicioBasicoNavigationBar() {
    var vista by remember { mutableStateOf("diferencia") }
    var favor by remember { mutableStateOf("") }
    var contra by remember { mutableStateOf("") }

    val gf = favor.toIntOrNull() ?: 0
    val gc = contra.toIntOrNull() ?: 0
    val resultado = if (vista == "diferencia") gf - gc else gf + gc

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = vista == "diferencia",
                    onClick  = { vista = "diferencia" },
                    icon     = { Icon(Icons.Default.Remove, contentDescription = "Diferencia") },
                    label    = { Text("Diferencia") }
                )
                NavigationBarItem(
                    selected = vista == "total",
                    onClick  = { vista = "total" },
                    icon     = { Icon(Icons.Default.Add, contentDescription = "Total") },
                    label    = { Text("Total goles") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(favor, { favor = it }, label = { Text("Goles a favor") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(contra, { contra = it }, label = { Text("Goles en contra") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Text("Resultado ($vista): $resultado",
                 style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun MpEjercicioBasicoDialog() {
    var amarillasTexto by remember { mutableStateOf("") }
    var mostrarDialogo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = amarillasTexto,
            onValueChange = { amarillasTexto = it },
            label = { Text("Tarjetas amarillas acumuladas") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        Button(onClick = { mostrarDialogo = true }) {
            Text("Verificar")
        }
    }

    if (mostrarDialogo) {
        val amarillas = amarillasTexto.toIntOrNull() ?: 0
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Comisión disciplinaria") },
            text  = {
                Text(if (amarillas >= 5) "Suspendido para la próxima fecha."
                     else "Habilitado para jugar (${5 - amarillas} amarilla(s) para suspensión).")
            },
            confirmButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("OK") }
            }
        )
    }
}
