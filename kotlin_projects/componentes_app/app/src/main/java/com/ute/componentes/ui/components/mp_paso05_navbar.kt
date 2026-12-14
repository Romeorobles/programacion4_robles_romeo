// mp página 12 — Paso 5: NavigationBar con Plantilla, Titulares y Goleadores
package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.componentes.models.MpJugador
import com.ute.componentes.models.mpJugadoresLigaPro

val mpDestinosLigaPro = listOf(
    DestinoNav("plantilla",  "Plantilla",  Icons.Filled.Groups,       Icons.Outlined.Groups),
    DestinoNav("titulares",  "Titulares",  Icons.Filled.Star,         Icons.Outlined.StarBorder),
    DestinoNav("goleadores", "Goleadores", Icons.Filled.EmojiEvents,  Icons.Outlined.EmojiEvents),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPaso05_NavBarScreen() {
    var destinoActual by remember { mutableStateOf("plantilla") }
    var jugadores     by remember { mutableStateOf(mpJugadoresLigaPro) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("LigaPro", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                mpDestinosLigaPro.forEach { destino ->
                    val seleccionado = destinoActual == destino.ruta
                    NavigationBarItem(
                        selected = seleccionado,
                        onClick  = { destinoActual = destino.ruta },
                        icon     = {
                            Icon(
                                imageVector        = if (seleccionado) destino.iconoActivo
                                                     else destino.iconoInactivo,
                                contentDescription = destino.etiqueta
                            )
                        },
                        label = { Text(destino.etiqueta) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (destinoActual == "plantilla") {
                FloatingActionButton(onClick = { }) {
                    Icon(Icons.Default.PersonAdd, "Fichar jugador")
                }
            }
        }
    ) { paddingValues ->
        when (destinoActual) {
            "plantilla"  -> MpPlantillaContent(
                jugadores = jugadores,
                onGol     = { id -> jugadores = jugadores.mpSumarGol(id) },
                onTitular = { id -> jugadores = jugadores.mpToggleTitular(id) },
                modifier  = Modifier.padding(paddingValues)
            )
            "titulares"  -> MpTitularesContent(
                titulares = jugadores.filter { it.titular },
                modifier  = Modifier.padding(paddingValues)
            )
            "goleadores" -> MpGoleadoresContent(
                jugadores = jugadores,
                modifier  = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
private fun MpPlantillaContent(
    jugadores: List<MpJugador>,
    onGol:     (Int) -> Unit,
    onTitular: (Int) -> Unit,
    modifier:  Modifier = Modifier
) {
    LazyColumn(
        modifier            = modifier,
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(jugadores, key = { it.id }) { jugador ->
            MpTarjetaJugador(
                jugador   = jugador,
                onGol     = { onGol(jugador.id) },
                onTitular = { onTitular(jugador.id) }
            )
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun MpTitularesContent(
    titulares: List<MpJugador>,
    modifier:  Modifier = Modifier
) {
    if (titulares.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.StarBorder, null,
                     Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Text("Sin titulares aún",
                     style = MaterialTheme.typography.bodyLarge,
                     color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Toca la estrella de un jugador",
                     style = MaterialTheme.typography.bodySmall,
                     color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            modifier            = modifier,
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(titulares, key = { it.id }) { jugador ->
                MpTarjetaJugador(jugador = jugador)
            }
        }
    }
}

@Composable
fun MpGoleadoresContent(
    jugadores: List<MpJugador>,
    modifier:  Modifier = Modifier
) {
    val tabla = jugadores.filter { it.goles > 0 }.sortedByDescending { it.goles }

    LazyColumn(
        modifier            = modifier,
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Tabla de goleadores",
                 style      = MaterialTheme.typography.titleMedium,
                 fontWeight = FontWeight.Bold)
        }
        itemsIndexed(tabla, key = { _, j -> j.id }) { posicion, jugador ->
            ListItem(
                leadingContent  = { Text("${posicion + 1}.", fontWeight = FontWeight.Bold) },
                headlineContent = { Text(jugador.nombre) },
                supportingContent = { Text(jugador.equipo) },
                trailingContent = { Text("${jugador.goles} ⚽", fontWeight = FontWeight.SemiBold) }
            )
            HorizontalDivider()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MpPaso05_Preview() {
    MaterialTheme { MpPaso05_NavBarScreen() }
}
