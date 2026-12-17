package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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

// mp página 12 — área de una cancha (largo × ancho) y cuántos m² de césped toca cambiar
fun mpAreaCancha(largo: String, ancho: String, porcentajeDanado: String): String {
    val l = largo.toDoubleOrNull()
    val a = ancho.toDoubleOrNull()
    val p = porcentajeDanado.toDoubleOrNull()

    return if (l != null && a != null && p != null && l > 0.0 && a > 0.0 && p in 0.0..100.0) {
        val area = l * a
        val cesped = area * p / 100.0
        "Área de la cancha: %.2f m²\nCésped a cambiar: %.2f m²".format(area, cesped)
    } else {
        "Ingrese medidas mayores que cero y un porcentaje entre 0 y 100"
    }
}

@Composable
fun MpEjercicioTrapecio() {
    var largo by remember { mutableStateOf("") }
    var ancho by remember { mutableStateOf("") }
    var danado by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("LigaPro · Área de la cancha", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = largo,
            onValueChange = { largo = it },
            label = { Text("Largo (m)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = ancho,
            onValueChange = { ancho = it },
            label = { Text("Ancho (m)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = danado,
            onValueChange = { danado = it },
            label = { Text("Césped dañado (%)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { resultado = mpAreaCancha(largo, ancho, danado) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
