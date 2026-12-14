package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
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

// mp página 12 — cuenta victorias y derrotas a partir de los goles a favor y en contra
fun mpContarResultados(golesFavor: String, golesContra: String): String {
    val favor = golesFavor.split(",").map { it.trim().toIntOrNull() }
    val contra = golesContra.split(",").map { it.trim().toIntOrNull() }

    if (favor.any { it == null } || contra.any { it == null } || favor.size != contra.size) {
        return "Escribe la misma cantidad de marcadores separados por coma (ej: 2,1,0)"
    }

    var ganados = 0
    var empatados = 0
    var perdidos = 0
    for (i in favor.indices) {
        val gf = favor[i]!!
        val gc = contra[i]!!
        when {
            gf > gc  -> ganados++
            gf == gc -> empatados++
            else     -> perdidos++
        }
    }
    val puntos = ganados * 3 + empatados
    return "PG: $ganados · PE: $empatados · PP: $perdidos → $puntos puntos"
}

@Composable
fun MpConteoConBoton() {
    var golesFavor by remember { mutableStateOf("") }
    var golesContra by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("LigaPro · Tabla de un equipo", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = golesFavor,
            onValueChange = { golesFavor = it },
            label = { Text("Goles a favor (ej: 2,1,0)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = golesContra,
            onValueChange = { golesContra = it },
            label = { Text("Goles en contra (ej: 0,1,3)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { resultado = mpContarResultados(golesFavor, golesContra) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular puntos")
        }

        if (resultado.isNotEmpty()) {
            Text(
                text = resultado,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
