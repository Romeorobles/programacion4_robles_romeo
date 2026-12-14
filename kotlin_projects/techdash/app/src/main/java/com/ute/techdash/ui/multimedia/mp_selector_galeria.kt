package com.ute.techdash.ui.multimedia

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// mp página 17 — PhotoPicker para elegir el escudo del equipo y las fotos de la hinchada
@Composable
fun MpSelectorGaleria(
    onEscudoElegido:   (Uri) -> Unit,
    onFotosHinchada:   (List<Uri>) -> Unit
) {
    val elegirEscudo = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(onEscudoElegido) }

    val elegirHinchada = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 11)   // un once completo
    ) { uris -> if (uris.isNotEmpty()) onFotosHinchada(uris) }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(
            onClick = {
                elegirEscudo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Shield, null)
            Spacer(Modifier.width(8.dp))
            Text("Elegir escudo del equipo")
        }
        Button(
            onClick = {
                elegirHinchada.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Collections, null)
            Spacer(Modifier.width(8.dp))
            Text("Fotos y videos de la hinchada (hasta 11)")
        }
    }
}
