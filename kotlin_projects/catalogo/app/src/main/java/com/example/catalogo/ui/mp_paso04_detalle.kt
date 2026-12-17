package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ute.catalogo.model.MpEquipo
import com.ute.catalogo.model.mpEquiposLigaPro
import com.ute.catalogo.viewmodel.MpDetalleEquipoViewModel
import com.ute.catalogo.viewmodel.UiState

// mp página 13 — Paso 4: detalle del equipo con su propio ViewModel
@Composable
fun MpPantallaDetalleEquipo(
    onVolver: () -> Unit = {},
    vm:       MpDetalleEquipoViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (val estado = uiState) {
            is UiState.Loading -> CircularProgressIndicator()

            is UiState.Error -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.Warning, null, Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.error)
                Text(estado.message, color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onVolver) { Text("Volver") }
            }

            is UiState.Success -> MpContenidoDetalleEquipo(
                posicion = estado.data.first,
                equipo   = estado.data.second,
                onVolver = onVolver
            )
        }
    }
}

@Composable
private fun MpContenidoDetalleEquipo(posicion: Int, equipo: MpEquipo, onVolver: () -> Unit) {
    Column(
        modifier            = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape    = RoundedCornerShape(16.dp),
            color    = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(100.dp).align(Alignment.CenterHorizontally)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    "$posicion°",
                    style      = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Text(
            equipo.nombre,
            style      = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier   = Modifier.align(Alignment.CenterHorizontally)
        )

        HorizontalDivider()

        MpFilaDetalle("Ciudad",          equipo.ciudad)
        MpFilaDetalle("Estadio",         equipo.estadio)
        MpFilaDetalle("Puntos",          "${equipo.puntos}")
        MpFilaDetalle("Goles a favor",   "${equipo.golesFavor}")
        MpFilaDetalle("Goles en contra", "${equipo.golesContra}")
        MpFilaDetalle("Diferencia",      "${equipo.diferencia}")
        MpFilaDetalle("Copa",            if (equipo.enCopa) "Clasificado ✓" else "Sin copa")

        Spacer(Modifier.height(8.dp))

        Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.ArrowBack, null)
            Spacer(Modifier.width(8.dp))
            Text("Volver a la tabla")
        }
    }
}

@Composable
private fun MpFilaDetalle(etiqueta: String, valor: String) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor,
            style      = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true)
@Composable
fun MpPaso04_Preview() {
    MaterialTheme {
        MpContenidoDetalleEquipo(posicion = 1, equipo = mpEquiposLigaPro.first(), onVolver = {})
    }
}
