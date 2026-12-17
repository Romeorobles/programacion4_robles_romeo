// mp página 12 — Paso 4: plantilla LigaPro dentro de un Scaffold con TopAppBar y FAB
package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.componentes.models.mpJugadoresLigaPro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPaso04_ScaffoldScreen() {
    var jugadores  by remember { mutableStateOf(mpJugadoresLigaPro) }
    var busqueda   by remember { mutableStateOf("") }
    var filtro     by remember { mutableStateOf("Todos") }
    var mostrarFab by remember { mutableStateOf(false) }

    val filtrados = mpFiltrarJugadores(jugadores, filtro, busqueda)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Plantilla (${jugadores.size})", fontWeight = FontWeight.Bold)
                },
                actions = {
                    IconButton(onClick = {
                        filtro = if (filtro == "Titulares") "Todos" else "Titulares"
                    }) {
                        Icon(
                            imageVector        = if (filtro == "Titulares")
                                Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Ver titulares",
                            tint               = if (filtro == "Titulares")
                                MaterialTheme.colorScheme.tertiary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarFab = true }) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Fichar jugador")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value         = busqueda,
                onValueChange = { busqueda = it },
                placeholder   = { Text("Buscar jugador...") },
                leadingIcon   = { Icon(Icons.Default.Search, null) },
                trailingIcon  = {
                    if (busqueda.isNotEmpty())
                        IconButton(onClick = { busqueda = "" }) {
                            Icon(Icons.Default.Clear, "Limpiar")
                        }
                },
                singleLine = true,
                modifier   = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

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
                            Icon(Icons.Default.Check, null,
                                 Modifier.size(FilterChipDefaults.IconSize))
                        }} else null
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            LazyColumn(
                contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("${filtrados.size} resultado(s)",
                         style    = MaterialTheme.typography.labelSmall,
                         color    = MaterialTheme.colorScheme.onSurfaceVariant,
                         modifier = Modifier.padding(bottom = 4.dp))
                }
                items(filtrados, key = { it.id }) { jugador ->
                    MpTarjetaJugador(
                        jugador   = jugador,
                        onGol     = { jugadores = jugadores.mpSumarGol(jugador.id) },
                        onTitular = { jugadores = jugadores.mpToggleTitular(jugador.id) }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (mostrarFab) {
        AlertDialog(
            onDismissRequest = { mostrarFab = false },
            title   = { Text("Fichar jugador") },
            text    = { Text("El formulario de fichaje se conecta en el MP Paso 6.") },
            confirmButton = {
                TextButton(onClick = { mostrarFab = false }) { Text("OK") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MpPaso04_Preview() {
    MaterialTheme { MpPaso04_ScaffoldScreen() }
}
