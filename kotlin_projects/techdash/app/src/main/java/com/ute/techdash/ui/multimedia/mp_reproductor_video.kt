package com.ute.techdash.ui.multimedia

import android.net.Uri
import android.view.TextureView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

// mp página 17 — Reproductor de la jugada del gol con botón "Repetir jugada" (-5 s)
@Composable
fun MpReproductorJugada(
    uri:      Uri,
    jugada:   String = "Gol de Barcelona SC",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reproductor = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(reproductor) { onDispose { reproductor.release() } }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_PAUSE) reproductor.pause()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var reproduciendo by remember { mutableStateOf(true) }
    var progreso      by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo = reproductor.isPlaying
            progreso = if (reproductor.duration > 0)
                reproductor.currentPosition.toFloat() / reproductor.duration else 0f
            kotlinx.coroutines.delay(500)
        }
    }

    Box(modifier.background(Color.Black)) {
        AndroidView(
            factory = { ctx -> TextureView(ctx).also { reproductor.setVideoTextureView(it) } },
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp)
                .clip(RoundedCornerShape(12.dp)).background(Color(0xAA0B3D91)).padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SportsSoccer, null, tint = Color.Yellow)
                Spacer(Modifier.width(6.dp))
                Text(jugada, color = Color.White, style = MaterialTheme.typography.labelLarge)
            }
            LinearProgressIndicator(progress = { progreso }, modifier = Modifier.fillMaxWidth(),
                color = Color.Yellow)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = {
                    reproductor.seekTo((reproductor.currentPosition - 5_000).coerceAtLeast(0))
                }) { Text("Repetir jugada", color = Color.White) }
                IconButton(onClick = {
                    if (reproductor.isPlaying) reproductor.pause() else reproductor.play()
                }) {
                    Icon(if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                        null, tint = Color.White)
                }
            }
        }
    }
}
