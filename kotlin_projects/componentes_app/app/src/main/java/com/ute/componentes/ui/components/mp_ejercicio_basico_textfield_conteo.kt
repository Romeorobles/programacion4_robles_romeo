package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// mp página 12 — en las fechas pares se juega de local y en las impares de visitante
@Composable
fun MpEjercicioBasicoTextFieldConteo() {
    var fechasTexto by remember { mutableStateOf("") }
    val fechas = fechasTexto.toIntOrNull() ?: 0

    var local = 0
    var visitante = 0
    for (fecha in 1..fechas) {
        if (fecha % 2 == 0) local++ else visitante++
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("LigaPro · Partidos de local y visitante", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = fechasTexto,
            onValueChange = { fechasTexto = it },
            label = { Text("Fechas jugadas en el torneo") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (fechas <= 0) {
            Text(
                text  = "Escribe un número de fechas mayor a 0",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Text("En $fechas fechas: $local de local y $visitante de visitante")
        }
    }
}
