// mp página 12 — Paso 3: plantilla LigaPro con LazyColumn y filtros en LazyRow
package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.componentes.models.MpJugador
import com.ute.componentes.models.mpJugadoresLigaPro

val mpFiltrosPosicion = listOf("Todos", "Titulares", "Arquero", "Defensa", "Mediocampista", "Delantero")

fun mpFiltrarJugadores(jugadores: List<MpJugador>, filtro: String, busqueda: String): List<MpJugador> =
    jugadores
        .filter { j ->
            when (filtro) {
                "Todos"     -> true
                "Titulares" -> j.titular
                else        -> j.posicion == filtro
            }
        }
        .filter { j ->
            busqueda.isBlank() ||
            j.nombre.contains(busqueda, ignoreCase = true) ||
            j.equipo.contains(busqueda, ignoreCase = true)
        }

fun List<MpJugador>.mpToggleTitular(id: Int) =
    map { if (it.id == id) it.copy(titular = !it.titular) else it }

fun List<MpJugador>.mpSumarGol(id: Int) =
    map { if (it.id == id) it.copy(goles = it.goles + 1) else it }

@Composable
fun MpPaso03_LazyColumnScreen() {
    var jugadores by remember { mutableStateOf(mpJugadoresLigaPro) }
    var busqueda  by remember { mutableStateOf("") }
    var filtro    by remember { mutableStateOf("Todos") }

    val filtrados = mpFiltrarJugadores(jugadores, filtro, busqueda)

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "MP Paso 3 · Plantilla LigaPro",
            style    = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )

        OutlinedTextField(
            value         = busqueda,
            onValueChange = { busqueda = it },
            placeholder   = { Text("Buscar jugador o equipo...") },
            leadingIcon   = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon  = {
                if (busqueda.isNotEmpty())
                    IconButton(onClick = { busqueda = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                    }
            },
            singleLine = true,
            modifier   = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding        = PaddingValues(horizontal = 16.dp)
        ) {
            items(mpFiltrosPosicion) { opcion ->
                FilterChip(
                    selected = filtro == opcion,
                    onClick  = { filtro = opcion },
                    label    = { Text(opcion) },
                    leadingIcon = if (filtro == opcion) {{
                        Icon(Icons.Default.Check,
                             contentDescription = null,
                             modifier = Modifier.size(FilterChipDefaults.IconSize))
                    }} else null
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (filtrados.isEmpty()) {
            Box(
                modifier         = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint     = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Ningún jugador coincide",
                         style = MaterialTheme.typography.bodyLarge,
                         color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        "${filtrados.size} jugador(es) · ${filtrados.sumOf { it.goles }} goles",
                        style    = MaterialTheme.typography.labelSmall,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                items(items = filtrados, key = { it.id }) { jugador ->
                    MpTarjetaJugador(
                        jugador   = jugador,
                        onGol     = { jugadores = jugadores.mpSumarGol(jugador.id) },
                        onTitular = { jugadores = jugadores.mpToggleTitular(jugador.id) }
                    )
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MpPaso03_Preview() {
    MaterialTheme { MpPaso03_LazyColumnScreen() }
}
