// 📁 Nuevo archivo → ui/media/PantallaStreaming.kt
package com.ute.techdash.ui.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_SURFACE_VIEW

// Parte 4 — Pantalla completa de streaming
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaStreaming() {
    var modo by remember { mutableStateOf<ModoMedia>("video") }

    // Playlists de ejemplo
    val playlistAudio = remember {
        listOf(
            PistaAudio(
                id       = 1,
                titulo   = "Song 1",
                artista  = "SoundHelix",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
            ),
            PistaAudio(
                id       = 2,
                titulo   = "Song 2",
                artista  = "SoundHelix",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"
            ),
            PistaAudio(
                id       = 3,
                titulo   = "Song 3",
                artista  = "SoundHelix",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Streaming Media", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Selector de modo
            TabRow(selectedTabIndex = if (modo == "video") 0 else 1) {
                Tab(
                    selected = modo == "video",
                    onClick  = { modo = "video" },
                    text     = { Text("Video") },
                    icon     = { Icon(Icons.Default.VideoLibrary, null) }
                )
                Tab(
                    selected = modo == "audio",
                    onClick  = { modo = "audio" },
                    text     = { Text("Audio") },
                    icon     = { Icon(Icons.Default.LibraryMusic, null) }
                )
            }

            when (modo) {
                "video" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Reproductor de video
                        ReproductorVideoUrl(
                            url      = MediaEjemplos.VIDEO_MP4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )

                        Spacer(Modifier.height(16.dp))

                        // Información del video
                        Column(Modifier.padding(16.dp)) {
                            Text("Big Buck Bunny",
                                style      = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold)
                            Text("Pelicula animada de código abierto · Blender Foundation",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(onClick = {}, label = { Text("HD") })
                                AssistChip(onClick = {}, label = { Text("Open Source") })
                            }
                        }
                    }
                }

                "audio" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        ReproductorAudio(
                            playlist = playlistAudio
                        )
                    }
                }
            }
        }
    }
}

// Alias de tipo para el modo de media
private typealias ModoMedia = String

// Manejo de errores en streaming
@Composable
fun ReproductorConManejadorErrores(url: String) {
    val context = LocalContext.current
    var estadoError by remember { mutableStateOf<String?>(null) }
    var intentos    by remember { mutableIntStateOf(0) }

    val reproductor = remember(url, intentos) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(reproductor) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                estadoError = when (error.errorCode) {
                    androidx.media3.common.PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ->
                        "Sin conexión a internet"
                    androidx.media3.common.PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                        "Archivo no encontrado"
                    androidx.media3.common.PlaybackException.ERROR_CODE_TIMEOUT ->
                        "Tiempo de espera agotado"
                    else ->
                        "Error de reproducción: ${error.message}"
                }
            }
        }
        reproductor.addListener(listener)
        onDispose {
            reproductor.removeListener(listener)
            reproductor.release()
        }
    }

    if (estadoError != null) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.ErrorOutline, null,
                modifier = Modifier.size(48.dp),
                tint     = MaterialTheme.colorScheme.error)
            Text(estadoError!!, color = MaterialTheme.colorScheme.error)
            Button(onClick = {
                estadoError = null
                intentos++   // fuerza la recreación del reproductor vía remember(url, intentos)
            }) {
                Icon(Icons.Default.Refresh, null)
                Spacer(Modifier.width(4.dp))
                Text("Reintentar")
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            PlayerSurface(
                player      = reproductor,
                surfaceType = SURFACE_TYPE_SURFACE_VIEW,
                modifier    = Modifier.fillMaxSize()
            )
            ControlesReproductor(reproductor)
        }
    }
}
