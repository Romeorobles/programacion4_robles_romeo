// mp página 12 — Paso 6: diálogos y snackbar para fichar y dar de baja jugadores
package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ute.componentes.models.MpJugador
import com.ute.componentes.models.mpJugadoresLigaPro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPaso06_DialogosScreen() {
    var jugadores      by remember { mutableStateOf(mpJugadoresLigaPro) }
    var busqueda       by remember { mutableStateOf("") }
    var filtro         by remember { mutableStateOf("Todos") }
    var destinoActual  by remember { mutableStateOf("plantilla") }

    var mostrarFichaje  by remember { mutableStateOf(false) }
    var jugadorABaja    by remember { mutableStateOf<MpJugador?>(null) }

    var mensajeSnack     by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(mensajeSnack) {
        mensajeSnack?.let {
            snackbarHostState.showSnackbar(it)
            mensajeSnack = null
        }
    }

    val filtrados = mpFiltrarJugadores(jugadores, filtro, busqueda)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plantilla (${jugadores.size})", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {
                        filtro = if (filtro == "Titulares") "Todos" else "Titulares"
                    }) {
                        Icon(
                            imageVector = if (filtro == "Titulares")
                                Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Ver titulares",
                            tint = if (filtro == "Titulares")
                                MaterialTheme.colorScheme.tertiary
                            else
                                MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                mpDestinosLigaPro.forEach { destino ->
                    val sel = destinoActual == destino.ruta
                    NavigationBarItem(
                        selected = sel,
                        onClick  = { destinoActual = destino.ruta },
                        icon     = {
                            Icon(if (sel) destino.iconoActivo else destino.iconoInactivo,
                                 destino.etiqueta)
                        },
                        label = { Text(destino.etiqueta) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (destinoActual == "plantilla") {
                FloatingActionButton(onClick = { mostrarFichaje = true }) {
                    Icon(Icons.Default.PersonAdd, "Fichar jugador")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        when (destinoActual) {
            "plantilla"  -> MpContenidoPlantilla(
                jugadores  = filtrados,
                busqueda   = busqueda,
                filtro     = filtro,
                onBusqueda = { busqueda = it },
                onFiltro   = { filtro = it },
                onGol      = { j ->
                    jugadores    = jugadores.mpSumarGol(j.id)
                    mensajeSnack = "⚽ ¡Gol de ${j.nombre}!"
                },
                onTitular  = { id -> jugadores = jugadores.mpToggleTitular(id) },
                onBaja     = { j -> jugadorABaja = j },
                modifier   = Modifier.padding(paddingValues)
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

    if (mostrarFichaje) {
        MpDialogFichaje(
            onDismiss = { mostrarFichaje = false },
            onGuardar = { nuevo ->
                jugadores      = jugadores + nuevo
                mostrarFichaje = false
                mensajeSnack   = "✅ ${nuevo.nombre} fichado por ${nuevo.equipo}"
            }
        )
    }

    jugadorABaja?.let { jugador ->
        AlertDialog(
            onDismissRequest = { jugadorABaja = null },
            icon    = {
                Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
            },
            title   = { Text("Dar de baja") },
            text    = {
                Text("¿Seguro que quieres dar de baja a ${jugador.nombre} de ${jugador.equipo}? " +
                     "Sus ${jugador.goles} goles se pierden de la tabla.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        jugadores    = jugadores.filter { it.id != jugador.id }
                        mensajeSnack = "🗑 ${jugador.nombre} dado de baja"
                        jugadorABaja = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Dar de baja") }
            },
            dismissButton = {
                OutlinedButton(onClick = { jugadorABaja = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun MpContenidoPlantilla(
    jugadores:  List<MpJugador>,
    busqueda:   String,
    filtro:     String,
    onBusqueda: (String) -> Unit,
    onFiltro:   (String) -> Unit,
    onGol:      (MpJugador) -> Unit,
    onTitular:  (Int) -> Unit,
    onBaja:     (MpJugador) -> Unit,
    modifier:   Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value         = busqueda,
            onValueChange = onBusqueda,
            placeholder   = { Text("Buscar jugador...") },
            leadingIcon   = { Icon(Icons.Default.Search, null) },
            trailingIcon  = {
                if (busqueda.isNotEmpty())
                    IconButton(onClick = { onBusqueda("") }) {
                        Icon(Icons.Default.Clear, "Limpiar")
                    }
            },
            singleLine = true,
            modifier   = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding        = PaddingValues(horizontal = 16.dp)
        ) {
            items(mpFiltrosPosicion) { opcion ->
                FilterChip(
                    selected    = filtro == opcion,
                    onClick     = { onFiltro(opcion) },
                    label       = { Text(opcion) },
                    leadingIcon = if (filtro == opcion) {{
                        Icon(Icons.Default.Check, null,
                             Modifier.size(FilterChipDefaults.IconSize))
                    }} else null
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        if (jugadores.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SearchOff, null, Modifier.size(56.dp),
                         tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("Sin resultados",
                         style = MaterialTheme.typography.bodyLarge,
                         color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(jugadores, key = { it.id }) { jugador ->
                    Column {
                        MpTarjetaJugador(
                            jugador   = jugador,
                            onGol     = { onGol(jugador) },
                            onTitular = { onTitular(jugador.id) }
                        )
                        TextButton(
                            onClick  = { onBaja(jugador) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Delete, null,
                                 tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(4.dp))
                            Text("Dar de baja", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                item { Spacer(Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
private fun MpDialogFichaje(
    onDismiss: () -> Unit,
    onGuardar: (MpJugador) -> Unit
) {
    var nombre   by remember { mutableStateOf("") }
    var equipo   by remember { mutableStateOf("") }
    var posicion by remember { mutableStateOf("Delantero") }

    val nombreValido = nombre.trim().length >= 3
    val equipoValido = equipo.trim().length >= 4
    val valido       = nombreValido && equipoValido

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier            = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Fichar jugador",
                     style      = MaterialTheme.typography.titleLarge,
                     fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value           = nombre,
                    onValueChange   = { nombre = it },
                    label           = { Text("Nombre") },
                    leadingIcon     = { Icon(Icons.Default.Person, null) },
                    isError         = nombre.isNotEmpty() && !nombreValido,
                    singleLine      = true,
                    modifier        = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value           = equipo,
                    onValueChange   = { equipo = it },
                    label           = { Text("Equipo") },
                    leadingIcon     = { Icon(Icons.Default.Shield, null) },
                    isError         = equipo.isNotEmpty() && !equipoValido,
                    singleLine      = true,
                    modifier        = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction    = ImeAction.Done
                    )
                )

                Text("Posición", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(mpFiltrosPosicion.drop(2)) { opcion ->
                        FilterChip(
                            selected = posicion == opcion,
                            onClick  = { posicion = opcion },
                            label    = { Text(opcion) }
                        )
                    }
                }

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onGuardar(
                                MpJugador(
                                    id       = System.currentTimeMillis().toInt(),
                                    nombre   = nombre.trim(),
                                    equipo   = equipo.trim(),
                                    posicion = posicion,
                                    goles    = 0
                                )
                            )
                        },
                        enabled = valido
                    ) { Text("Fichar") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MpPaso06_Preview() {
    MaterialTheme { MpPaso06_DialogosScreen() }
}
