package com.ute.techdash.ui.multimedia

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ute.techdash.utils.PermisosHelper

// mp página 17 — Álbum del partido: escudo, fotos de la cámara, galería y jugadas en video
sealed class MpItemPartido {
    data class Foto(val uri: Uri)    : MpItemPartido()
    data class Jugada(val uri: Uri)  : MpItemPartido()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPantallaMultimedia() {
    val context = LocalContext.current

    var escudo        by remember { mutableStateOf<Uri?>(null) }
    var album         by remember { mutableStateOf<List<MpItemPartido>>(emptyList()) }
    var seleccionado  by remember { mutableStateOf<MpItemPartido?>(null) }
    var abrirCamara   by remember { mutableStateOf(false) }

    var permisoCamara by remember {
        mutableStateOf(PermisosHelper.tienePermiso(context, android.Manifest.permission.CAMERA))
    }
    val pedirCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permisoCamara = it; if (it) abrirCamara = true }

    val elegirJugada = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { album = album + MpItemPartido.Jugada(it) } }

    if (abrirCamara) {
        MpPantallaCamara(
            onFotoTomada = { album = album + MpItemPartido.Foto(it); abrirCamara = false },
            onCerrar = { abrirCamara = false }
        )
        return
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Álbum del partido", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                MpVisorEscudo(uri = escudo, equipo = "Barcelona SC", modifier = Modifier.size(90.dp))
                Text("VS", style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.align(Alignment.CenterVertically))
                MpVisorEscudo(uri = null, equipo = "Emelec", modifier = Modifier.size(90.dp))
            }

            MpSelectorGaleria(
                onEscudoElegido = { escudo = it },
                onFotosHinchada = { uris -> album = album + uris.map { MpItemPartido.Foto(it) } }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    if (permisoCamara) abrirCamara = true
                    else pedirCamara.launch(android.Manifest.permission.CAMERA)
                }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.CameraAlt, null); Spacer(Modifier.width(4.dp)); Text("Foto")
                }
                OutlinedButton(onClick = {
                    elegirJugada.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.VideoLibrary, null); Spacer(Modifier.width(4.dp)); Text("Jugada")
                }
            }

            Spacer(Modifier.height(8.dp))
            when (val item = seleccionado) {
                is MpItemPartido.Jugada -> MpReproductorJugada(item.uri,
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)))
                is MpItemPartido.Foto   -> AsyncImage(item.uri, null, contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)))
                null -> Text("${album.size} recuerdos del partido",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(album) { item ->
                    Box(
                        Modifier.aspectRatio(1f).clip(RoundedCornerShape(8.dp))
                            .clickable { seleccionado = item },
                        contentAlignment = Alignment.Center
                    ) {
                        when (item) {
                            is MpItemPartido.Foto   -> AsyncImage(item.uri, null,
                                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            is MpItemPartido.Jugada -> Icon(Icons.Default.PlayCircle, "Jugada",
                                Modifier.size(40.dp))
                        }
                    }
                }
            }
        }
    }
}
