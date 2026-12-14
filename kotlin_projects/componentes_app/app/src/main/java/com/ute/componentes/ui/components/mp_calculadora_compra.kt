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

// mp página 12 — compra de entradas al estadio con descuento según el tipo de hincha
fun mpCalcularEntradas(precio: Double, cantidad: Int, tipoHincha: Int): Double {
    val subtotal = precio * cantidad

    val porcentajeHincha = when (tipoHincha) {
        1 -> 0.0
        2 -> 0.10
        3 -> 0.20
        else -> 0.0
    }
    val porcentajeGrupo = if (cantidad >= 10) 0.05 else 0.0

    return subtotal - subtotal * (porcentajeHincha + porcentajeGrupo)
}

@Composable
fun MpCalculadoraCompra() {
    var precioTexto by remember { mutableStateOf("") }
    var cantidadTexto by remember { mutableStateOf("") }
    var tipoTexto by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("LigaPro · Entradas al estadio", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = precioTexto,
            onValueChange = { precioTexto = it },
            label = { Text("Precio de la entrada ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = cantidadTexto,
            onValueChange = { cantidadTexto = it },
            label = { Text("Cantidad de entradas") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tipoTexto,
            onValueChange = { tipoTexto = it },
            label = { Text("Hincha (1 = General, 2 = Socio, 3 = Abonado)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val precio = precioTexto.toDoubleOrNull()
                val cantidad = cantidadTexto.toIntOrNull()
                val tipo = tipoTexto.toIntOrNull()

                when {
                    precio == null || precio <= 0.0 -> {
                        resultado = "Error: Ingrese un precio válido y mayor a 0."
                        esError = true
                    }
                    cantidad == null || cantidad <= 0 -> {
                        resultado = "Error: Ingrese una cantidad de entradas mayor a 0."
                        esError = true
                    }
                    tipo == null || tipo !in 1..3 -> {
                        resultado = "Error: Use 1 (General), 2 (Socio) o 3 (Abonado)."
                        esError = true
                    }
                    else -> {
                        val subtotal = precio * cantidad
                        val total = mpCalcularEntradas(precio, cantidad, tipo)
                        resultado = buildString {
                            appendLine("Subtotal: $%.2f".format(subtotal))
                            appendLine("Descuento: $%.2f".format(subtotal - total))
                            append("Total a pagar: $%.2f".format(total))
                        }
                        esError = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Comprar entradas")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = if (esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    }
}
