package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ute.catalogo.model.MpEquipo
import com.ute.catalogo.viewmodel.MpEquiposViewModelPaso2
import com.ute.catalogo.viewmodel.UiState

// mp página 13 — Paso 2: los tres estados (cargando, error y éxito) de la tabla
@Composable
fun MpPaso02_UiStateScreen(vm: MpEquiposViewModelPaso2 = viewModel()) {
    val uiState  by vm.uiState.collectAsStateWithLifecycle()
    val busqueda by vm.busqueda.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "MP Paso 2 · UiState de la tabla LigaPro",
            style    = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )

        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick  = { vm.recargar() },
                modifier = Modifier.weight(1f)
            ) { Text("✓ Éxito") }

            OutlinedButton(
                onClick  = { vm.cargarEquipos(simularError = true) },
                modifier = Modifier.weight(1f),
                colors   = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) { Text("✗ Error") }
        }

        MpListaEquiposContent(
            uiState      = uiState,
            busqueda     = busqueda,
            onBusqueda   = { vm.actualizarBusqueda(it) },
            onRecargar   = { vm.recargar() },
            onVerDetalle = { }
        )
    }
}

@Composable
fun MpListaEquiposContent(
    uiState:      UiState<List<MpEquipo>>,
    busqueda:     String,
    onBusqueda:   (String) -> Unit,
    onRecargar:   () -> Unit,
    onVerDetalle: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value         = busqueda,
            onValueChange = onBusqueda,
            placeholder   = { Text("Buscar equipo...") },
            leadingIcon   = { Icon(Icons.Default.Search, null) },
            trailingIcon  = {
                if (busqueda.isNotEmpty())
                    IconButton(onClick = { onBusqueda("") }) {
                        Icon(Icons.Default.Clear, "Limpiar")
                    }
            },
            singleLine = true,
            modifier   = Modifier.fillMaxWidth().padding(16.dp)
        )

        when (val estado = uiState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text("Cargando tabla de posiciones...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            is UiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier            = Modifier.padding(32.dp)
                    ) {
                        Icon(Icons.Default.Warning, null, Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.error)
                        Text(estado.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error)
                        Button(onClick = onRecargar) {
                            Icon(Icons.Default.Refresh, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Reintentar")
                        }
                    }
                }
            }

            is UiState.Success -> {
                LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(estado.data, key = { _, e -> e.id }) { i, equipo ->
                        MpTarjetaEquipo(
                            equipo   = equipo,
                            posicion = i + 1,
                            onClick  = { onVerDetalle(equipo.id) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MpPaso02_Preview() {
    MaterialTheme { MpPaso02_UiStateScreen() }
}
