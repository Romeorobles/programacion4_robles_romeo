package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.catalogo.model.MpEquipo
import com.ute.catalogo.model.mpEquiposLigaPro

// mp página 13 — tarjeta de un equipo en la tabla de posiciones
@Composable
fun MpTarjetaEquipo(
    equipo:   MpEquipo,
    posicion: Int,
    onClick:  () -> Unit = {}
) {
    ElevatedCard(
        onClick  = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$posicion.",
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier   = Modifier.width(32.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(equipo.nombre, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall)
                Text("${equipo.ciudad} · ${equipo.estadio}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("GF ${equipo.golesFavor} · GC ${equipo.golesContra} · DG ${equipo.diferencia}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${equipo.puntos} pts",
                    style      = MaterialTheme.typography.titleMedium,
                    color      = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                if (equipo.enCopa) {
                    AssistChip(
                        onClick = {},
                        label   = { Text("Copa", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MpTarjetaEquipo_Preview() {
    MaterialTheme { MpTarjetaEquipo(equipo = mpEquiposLigaPro.first(), posicion = 1) }
}
