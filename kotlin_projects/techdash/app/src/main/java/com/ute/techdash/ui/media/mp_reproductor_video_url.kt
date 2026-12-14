// mp página 21 — Reproductor de resúmenes con selector de velocidad (cámara lenta para el VAR)
package com.ute.techdash.ui.media

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_SURFACE_VIEW
import kotlinx.coroutines.delay

data class MpResumen(val titulo: String, val url: String)

val mpResumenesLigaPro = listOf(
    MpResumen("Resumen: Barcelona SC vs Emelec", MediaEjemplos.VIDEO_MP4),
    MpResumen("Resumen: Liga de Quito vs Aucas (HLS)", MediaEjemplos.VIDEO_HLS)
)

@Composable
fun MpReproductorResumen(resumen: MpResumen, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val reproductor = remember(resumen.url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(
                MediaItem.Builder().setUri(resumen.url)
                    .setMediaMetadata(MediaMetadata.Builder().setTitle(resumen.titulo)
                        .setArtist("LigaPro").build())
                    .build()
            )
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(reproductor) { onDispose { reproductor.release() } }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, reproductor) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_PAUSE) reproductor.pause()
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    var reproduciendo by remember { mutableStateOf(true) }
    var posicion      by remember { mutableLongStateOf(0L) }
    var velocidad     by remember { mutableFloatStateOf(1f) }
    var menuAbierto   by remember { mutableStateOf(false) }

    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo = reproductor.isPlaying
            posicion = reproductor.currentPosition
            delay(500)
        }
    }

    Column(modifier) {
        PlayerSurface(
            player = reproductor,
            surfaceType = SURFACE_TYPE_SURFACE_VIEW,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { reproductor.seekTo((reproductor.currentPosition - 10_000).coerceAtLeast(0)) }) {
                Icon(Icons.Default.Replay10, "Retroceder 10 s")
            }
            IconButton(onClick = { if (reproductor.isPlaying) reproductor.pause() else reproductor.play() }) {
                Icon(if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow, null)
            }
            Text("${formatearTiempo(posicion)} · ${velocidad}x", Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium)
            Box {
                TextButton(onClick = { menuAbierto = true }) { Text("VAR ${velocidad}x") }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    listOf(0.25f, 0.5f, 1f, 1.5f, 2f).forEach { v ->
                        DropdownMenuItem(text = { Text("${v}x") }, onClick = {
                            velocidad = v
                            reproductor.setPlaybackSpeed(v)
                            menuAbierto = false
                        })
                    }
                }
            }
        }
    }
}
