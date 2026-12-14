// mp página 19 — Perfil del hincha guardado con DataStore (sobrevive al cierre de la app)
package com.ute.techdash.ui.ajustes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ute.techdash.utils.mpEquiposLigaPro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaAjustes() {
    val context = LocalContext.current
    val vm: MpAjustesViewModel = viewModel(factory = MpAjustesViewModel.factory(context))

    val nombre   by vm.nombreHincha.collectAsStateWithLifecycle("")
    val equipo   by vm.equipoFavorito.collectAsStateWithLifecycle("Barcelona SC")
    val avisos   by vm.avisosDeGol.collectAsStateWithLifecycle(true)
    val camiseta by vm.numeroCamiseta.collectAsStateWithLifecycle(10)
    var nombreEdit by remember(nombre) { mutableStateOf(nombre) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Perfil del hincha", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            if (nombre.isBlank()) "Hincha sin nombre" else "$nombre · #$camiseta",
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
                        )
                        Text("Hincha de $equipo", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = nombreEdit, onValueChange = { nombreEdit = it },
                    label = { Text("Nombre del hincha") },
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { vm.guardarNombre(nombreEdit) },
                    enabled = nombreEdit.isNotBlank() && nombreEdit != nombre
                ) { Text("Guardar nombre") }
            }
            item {
                Text("Equipo favorito", fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(mpEquiposLigaPro) { e ->
                        FilterChip(selected = e == equipo, onClick = { vm.elegirEquipo(e) },
                            label = { Text(e) })
                    }
                }
            }
            item {
                Text("Número de camiseta: $camiseta", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = camiseta.toFloat(),
                    onValueChange = { vm.cambiarCamiseta(it.toInt()) },
                    valueRange = 1f..99f
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Avisarme de cada gol")
                    Switch(checked = avisos, onCheckedChange = { vm.cambiarAvisos(it) })
                }
            }
            item {
                OutlinedButton(onClick = { vm.borrarPerfil() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Borrar perfil")
                }
            }
        }
    }
}
