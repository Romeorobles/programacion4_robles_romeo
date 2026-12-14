// Ejercicios básicos de la página 12 (los que van "antes del proyecto")
// EjercicioBasicoTextField y EjercicioBasicoTextFieldConteo ya están en sus propios archivos
package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// ── Ejemplo 3 — FizzBuzz interactivo con for y when ─────────────────────────
// Ejercicio básico: ciclo for + condicional en cascada (when)
@Composable
fun EjercicioBasicoTextFieldFizzBuzz() {
    var limiteTexto by remember { mutableStateOf("") }
    // coerceIn evita generar una lista enorme si el usuario escribe un número gigante
    val limite = (limiteTexto.toIntOrNull() ?: 0).coerceIn(0, 50)

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("FizzBuzz interactivo", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = limiteTexto,
            onValueChange = { limiteTexto = it },
            label = { Text("Hasta qué número (máx. 50)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // El ciclo recorre 1..limite; 'when' decide qué texto corresponde
        // a cada número según sus condiciones (de la más específica a la más general)
        for (numero in 1..limite) {
            val texto = when {
                numero % 15 == 0 -> "FizzBuzz"
                numero % 3  == 0 -> "Fizz"
                numero % 5  == 0 -> "Buzz"
                else              -> numero.toString()
            }
            Text(texto)
        }
    }
}

// ── Card con color condicional ──────────────────────────────────────────────
// Ejercicio básico: Card con color condicional
@Composable
fun EjercicioBasicoCard(promedio: Double) {
    val aprobado = promedio >= 7.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            // containerColor condicional: verde-ish si aprueba, rojo-ish si no
            containerColor = if (aprobado)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Resultado", style = MaterialTheme.typography.labelLarge)
            Text("Promedio: %.2f".format(promedio))
            Text(if (aprobado) "Aprobado ✓" else "Reprobado ✗")
        }
    }
}

// Pantalla para probar la Card con los dos valores del enunciado (8.5 y 5.0)
@Composable
fun EjercicioBasicoCardScreen() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EjercicioBasicoCard(promedio = 8.5)
        EjercicioBasicoCard(promedio = 5.0)
    }
}

// ── LazyColumn: lista de números, par o impar ───────────────────────────────
// Ejercicio básico: lista de números, par o impar
@Composable
fun EjercicioBasicoLazyColumn() {
    val numeros = (1..20).toList()

    LazyColumn(
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(numeros) { numero ->
            // Condicional simple por cada elemento de la lista
            val esPar = numero % 2 == 0
            Text(
                text  = "$numero → ${if (esPar) "Par" else "Impar"}",
                color = if (esPar) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
            )
        }
    }
}

// ── Scaffold mínimo con TopAppBar ───────────────────────────────────────────
// Ejercicio básico: Scaffold mínimo con TopAppBar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EjercicioBasicoScaffold() {
    var nota1 by remember { mutableStateOf("") }
    var nota2 by remember { mutableStateOf("") }
    val promedio = ((nota1.toDoubleOrNull() ?: 0.0) + (nota2.toDoubleOrNull() ?: 0.0)) / 2

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Calculadora de promedio") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)   // obligatorio, ya en este ejemplo simple
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(nota1, { nota1 = it }, label = { Text("Nota 1") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(nota2, { nota2 = it }, label = { Text("Nota 2") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Text(if (promedio >= 7.0) "Aprobado ✓ (${"%.2f".format(promedio)})"
                 else "Reprobado ✗ (${"%.2f".format(promedio)})")
        }
    }
}

// ── NavigationBar que cambia entre suma y resta ─────────────────────────────
// Ejercicio básico: NavigationBar que cambia entre suma y resta
@Composable
fun EjercicioBasicoNavigationBar() {
    var operacion by remember { mutableStateOf("suma") }
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }

    val numA = a.toDoubleOrNull() ?: 0.0
    val numB = b.toDoubleOrNull() ?: 0.0
    // El resultado depende de qué pestaña está activa
    val resultado = if (operacion == "suma") numA + numB else numA - numB

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = operacion == "suma",
                    onClick  = { operacion = "suma" },
                    icon     = { Icon(Icons.Default.Add, contentDescription = "Suma") },
                    label    = { Text("Suma") }
                )
                NavigationBarItem(
                    selected = operacion == "resta",
                    onClick  = { operacion = "resta" },
                    icon     = { Icon(Icons.Default.Remove, contentDescription = "Resta") },
                    label    = { Text("Resta") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(a, { a = it }, label = { Text("Número A") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(b, { b = it }, label = { Text("Número B") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Text("Resultado (${operacion}): $resultado",
                 style = MaterialTheme.typography.titleMedium)
        }
    }
}

// ── AlertDialog con mensaje condicional ─────────────────────────────────────
// Ejercicio básico: AlertDialog con mensaje condicional
@Composable
fun EjercicioBasicoDialog() {
    var edadTexto      by remember { mutableStateOf("") }
    var mostrarDialogo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = edadTexto,
            onValueChange = { edadTexto = it },
            label = { Text("Edad") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        Button(onClick = { mostrarDialogo = true }) {
            Text("Verificar")
        }
    }

    if (mostrarDialogo) {
        val edad = edadTexto.toIntOrNull() ?: 0
        // El texto del diálogo cambia según la condición
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Resultado") },
            text  = {
                Text(if (edad >= 18) "Eres mayor de edad."
                     else "Eres menor de edad.")
            },
            confirmButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("OK") }
            }
        )
    }
}
