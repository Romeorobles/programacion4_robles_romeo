// mp página 19 — Calendario de partidos de la LigaPro guardado en Room
package com.ute.techdash.ui.tareas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ute.techdash.data.db.MpPartidoEntity
import com.ute.techdash.utils.mpEquiposLigaPro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaPartidos() {
    val context = LocalContext.current
    val vm: MpPartidosViewModel = viewModel(factory = MpPartidosViewModel.factory(context))
    val ui by vm.uiState.collectAsStateWithLifecycle()

    var nuevoPartido  by remember { mutableStateOf(false) }
    var conResultado  by remember { mutableStateOf<MpPartidoEntity?>(null) }
    var eliminado     by remember { mutableStateOf<MpPartidoEntity?>(null) }
    val snackbar = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Column {
                    Text("Calendario LigaPro", fontWeight = FontWeight.Bold)
                    Text("${ui.totalGoles} goles en partidos jugados",
                        style = MaterialTheme.typography.labelSmall)
                }
            })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { nuevoPartido = true }) { Icon(Icons.Default.Add, "Programar partido") }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = ui.busqueda, onValueChange = vm::buscar,
                placeholder = { Text("Buscar equipo...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MpFiltroPartidos.entries) { f ->
                    FilterChip(selected = ui.filtro == f, onClick = { vm.filtrar(f) }, label = { Text(f.texto) })
                }
            }
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (ui.partidos.isEmpty()) item { Text("No hay partidos. Programa uno con el botón +") }
                items(ui.partidos, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Fecha ${p.fecha}", style = MaterialTheme.typography.labelSmall)
                                Text("${p.local} vs ${p.visitante}", fontWeight = FontWeight.SemiBold)
                                Text(p.resultado, color = MaterialTheme.colorScheme.primary)
                            }
                            if (!p.jugado) IconButton(onClick = { conResultado = p }) {
                                Icon(Icons.Default.SportsScore, "Registrar resultado")
                            }
                            IconButton(onClick = { eliminado = p; vm.eliminar(p) }) {
                                Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(eliminado) {
        eliminado?.let { p ->
            val r = snackbar.showSnackbar("${p.local} vs ${p.visitante} eliminado", "Deshacer",
                duration = SnackbarDuration.Short)
            if (r == SnackbarResult.ActionPerformed) vm.restaurar(p)
            eliminado = null
        }
    }

    if (nuevoPartido) {
        var local     by remember { mutableStateOf(mpEquiposLigaPro[0]) }
        var visitante by remember { mutableStateOf(mpEquiposLigaPro[1]) }
        var fecha     by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { nuevoPartido = false },
            title = { Text("Programar partido") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Local"); MpSelectorEquipo(local) { local = it }
                    Text("Visitante"); MpSelectorEquipo(visitante) { visitante = it }
                    OutlinedTextField(fecha, { fecha = it.filter(Char::isDigit) },
                        label = { Text("Número de fecha") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.programar(local, visitante, fecha.toIntOrNull() ?: 1); nuevoPartido = false },
                    enabled = local != visitante
                ) { Text("Guardar") }
            },
            dismissButton = { OutlinedButton(onClick = { nuevoPartido = false }) { Text("Cancelar") } }
        )
    }

    conResultado?.let { p ->
        var gl by remember(p) { mutableStateOf("0") }
        var gv by remember(p) { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { conResultado = null },
            title = { Text("Resultado final") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(gl, { gl = it.filter(Char::isDigit) }, Modifier.weight(1f),
                        label = { Text(p.local) }, singleLine = true)
                    OutlinedTextField(gv, { gv = it.filter(Char::isDigit) }, Modifier.weight(1f),
                        label = { Text(p.visitante) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.resultado(p, gl.toIntOrNull() ?: 0, gv.toIntOrNull() ?: 0); conResultado = null
                }) { Text("Guardar") }
            }
        )
    }
}

@Composable
private fun MpSelectorEquipo(actual: String, onElegir: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { abierto = true }) { Text(actual) }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            mpEquiposLigaPro.forEach { e ->
                DropdownMenuItem(text = { Text(e) }, onClick = { onElegir(e); abierto = false })
            }
        }
    }
}
