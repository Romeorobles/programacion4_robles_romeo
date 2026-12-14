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

// mp página 12 — promedio de goles de un equipo en dos jornadas
@Composable
fun MpEjercicioBasicoTextField() {
    var golesJornada1 by remember { mutableStateOf("") }
    var golesJornada2 by remember { mutableStateOf("") }

    val g1 = golesJornada1.toDoubleOrNull() ?: 0.0
    val g2 = golesJornada2.toDoubleOrNull() ?: 0.0
    val promedio = (g1 + g2) / 2

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("LigaPro · Promedio de goles", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = golesJornada1,
            onValueChange = { golesJornada1 = it },
            label = { Text("Goles jornada 1") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = golesJornada2,
            onValueChange = { golesJornada2 = it },
            label = { Text("Goles jornada 2") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Promedio: %.2f goles por partido".format(promedio))
        Text(
            text  = if (promedio >= 2.0) "Equipo goleador ⚽" else "Le falta gol ✗",
            color = if (promedio >= 2.0) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error
        )
    }
}
