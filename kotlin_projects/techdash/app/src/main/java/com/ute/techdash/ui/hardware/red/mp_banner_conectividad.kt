package com.ute.techdash.ui.hardware.red

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// mp página 18 — Banner del marcador en vivo: rojo sin señal, terciario con datos móviles
@Composable
fun MpBannerConectividad(repositorio: MpConectividadRepository) {
    val flujo   = remember(repositorio) { repositorio.calidadFlow() }
    val calidad by flujo.collectAsStateWithLifecycle(initialValue = repositorio.calidadActual())

    AnimatedVisibility(
        visible = calidad != MpCalidadTransmision.HD,
        enter = slideInVertically { -it } + fadeIn(),
        exit  = slideOutVertically { -it } + fadeOut()
    ) {
        val sinSenial = calidad == MpCalidadTransmision.SIN_SENIAL
        Row(
            Modifier.fillMaxWidth()
                .background(
                    if (sinSenial) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.tertiaryContainer
                )
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(if (sinSenial) Icons.Default.WifiOff else Icons.Default.SignalCellularAlt, null,
                Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(calidad.texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}
