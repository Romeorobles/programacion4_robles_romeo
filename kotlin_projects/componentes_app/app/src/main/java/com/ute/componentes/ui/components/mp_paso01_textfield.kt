// mp página 12 — Paso 1: búsqueda e inscripción de jugadores LigaPro
package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun MpPaso01_TextFieldScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("MP Paso 1 · Inscripción LigaPro",
            style = MaterialTheme.typography.titleMedium)
        HorizontalDivider()

        MpDemoBusquedaJugador()
        HorizontalDivider()
        MpDemoFormularioJugador()
    }
}

@Composable
private fun MpDemoBusquedaJugador() {
    var busqueda by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Buscar jugador",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary)

        OutlinedTextField(
            value         = busqueda,
            onValueChange = { busqueda = it },
            placeholder   = { Text("Nombre o equipo...") },
            leadingIcon   = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
            trailingIcon  = {
                if (busqueda.isNotEmpty()) {
                    IconButton(onClick = { busqueda = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            singleLine = true,
            modifier   = Modifier.fillMaxWidth()
        )

        Text(
            text  = if (busqueda.isBlank()) "Escribe para buscar en la plantilla"
            else "Buscando: \"$busqueda\"",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MpDemoFormularioJugador() {
    var nombre  by remember { mutableStateOf("") }
    var equipo  by remember { mutableStateOf("") }
    var dorsal  by remember { mutableStateOf("") }
    var codigo  by remember { mutableStateOf("") }
    var verCod  by remember { mutableStateOf(false) }

    val nombreValido = nombre.trim().length >= 3
    val equipoValido = equipo.trim().length >= 4
    val dorsalValido = dorsal.toIntOrNull()?.let { it in 1..99 } ?: false
    val codigoValido = codigo.length >= 6

    val formularioValido = nombreValido && equipoValido && dorsalValido && codigoValido

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Formulario de inscripción",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary)

        OutlinedTextField(
            value           = nombre,
            onValueChange   = { nombre = it },
            label           = { Text("Nombre del jugador") },
            leadingIcon     = { Icon(Icons.Default.Person, contentDescription = null) },
            isError         = nombre.isNotEmpty() && !nombreValido,
            supportingText  = {
                when {
                    nombre.isNotEmpty() && !nombreValido ->
                        Text("Mínimo 3 caracteres", color = MaterialTheme.colorScheme.error)
                    nombreValido ->
                        Text("✓ Nombre válido", color = MaterialTheme.colorScheme.primary)
                    else -> Text("Requerido")
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine      = true,
            modifier        = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value           = equipo,
            onValueChange   = { equipo = it },
            label           = { Text("Equipo") },
            placeholder     = { Text("Barcelona SC, Emelec, Liga de Quito...") },
            leadingIcon     = { Icon(Icons.Default.Shield, contentDescription = null) },
            isError         = equipo.isNotEmpty() && !equipoValido,
            supportingText  = {
                if (equipo.isNotEmpty() && !equipoValido)
                    Text("Escribe el nombre completo del club",
                        color = MaterialTheme.colorScheme.error)
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine  = true,
            modifier    = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value           = dorsal,
            onValueChange   = { dorsal = it },
            label           = { Text("Dorsal") },
            placeholder     = { Text("1 - 99") },
            leadingIcon     = { Icon(Icons.Default.Numbers, contentDescription = null) },
            isError         = dorsal.isNotEmpty() && !dorsalValido,
            supportingText  = {
                if (dorsal.isNotEmpty() && !dorsalValido)
                    Text("El dorsal va del 1 al 99",
                        color = MaterialTheme.colorScheme.error)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction    = ImeAction.Next
            ),
            singleLine  = true,
            modifier    = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value           = codigo,
            onValueChange   = { codigo = it },
            label           = { Text("Código de la ficha") },
            leadingIcon     = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon    = {
                IconButton(onClick = { verCod = !verCod }) {
                    Icon(
                        imageVector        = if (verCod) Icons.Default.VisibilityOff
                        else Icons.Default.Visibility,
                        contentDescription = if (verCod) "Ocultar código"
                        else "Mostrar código"
                    )
                }
            },
            visualTransformation = if (verCod) VisualTransformation.None
            else PasswordVisualTransformation(),
            isError         = codigo.isNotEmpty() && !codigoValido,
            supportingText  = {
                Text(
                    text  = "${codigo.length}/6 caracteres mínimos",
                    color = if (codigoValido) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction    = ImeAction.Done
            ),
            singleLine  = true,
            modifier    = Modifier.fillMaxWidth()
        )

        Button(
            onClick  = { },
            enabled  = formularioValido,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (formularioValido) "Inscribir jugador ✓" else "Completa todos los campos")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MpPaso01_Preview() {
    MaterialTheme { MpPaso01_TextFieldScreen() }
}
