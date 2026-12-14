// mp página 12 — Paso 2: tarjeta de jugador LigaPro
package com.ute.componentes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.componentes.models.MpJugador
import com.ute.componentes.models.mpJugadoresLigaPro

@Composable
fun MpTarjetaJugador(
    jugador:   MpJugador,
    onClick:   () -> Unit = {},
    onGol:     () -> Unit = {},
    onTitular: () -> Unit = {}
) {
    ElevatedCard(
        onClick  = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier         = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = jugador.nombre.first().uppercase(),
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = jugador.nombre,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text  = jugador.equipo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                AssistChip(
                    onClick = {},
                    label   = { Text("${jugador.posicion} · ${jugador.goles} goles",
                                    style = MaterialTheme.typography.labelSmall) }
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onTitular) {
                    Icon(
                        imageVector        = if (jugador.titular) Icons.Default.Star
                                             else Icons.Default.StarBorder,
                        contentDescription = if (jugador.titular) "Quitar de titulares"
                                             else "Poner de titular",
                        tint               = if (jugador.titular)
                            MaterialTheme.colorScheme.tertiary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onGol) {
                    Icon(
                        imageVector        = Icons.Default.SportsSoccer,
                        contentDescription = "Sumar gol",
                        tint               = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun MpPaso02_CardScreen() {
    Column(
        modifier            = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("MP Paso 2 · Tarjetas de jugadores",
             style = MaterialTheme.typography.titleMedium)
        HorizontalDivider()

        Text("ElevatedCard — jugador interactivo",
             style = MaterialTheme.typography.labelMedium,
             color = MaterialTheme.colorScheme.primary)

        mpJugadoresLigaPro.take(3).forEach { jugador ->
            MpTarjetaJugador(jugador = jugador)
        }

        HorizontalDivider()
        Text("Variantes con datos de la tabla",
             style = MaterialTheme.typography.labelMedium,
             color = MaterialTheme.colorScheme.primary)

        Card(modifier = Modifier.fillMaxWidth()) {
            Text("Card — Líder: Independiente del Valle", Modifier.padding(16.dp))
        }
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Text("ElevatedCard — Goleador: Andrés Quiñónez (14)", Modifier.padding(16.dp))
        }
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Text("OutlinedCard — Próxima fecha: Clásico del Astillero", Modifier.padding(16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MpPaso02_Preview() {
    MaterialTheme { MpPaso02_CardScreen() }
}
