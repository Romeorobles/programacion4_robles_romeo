package com.ute.techdash.ui.multimedia

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest

// mp página 17 — Escudo circular del equipo; si no hay imagen muestra un escudo genérico
@Composable
fun MpVisorEscudo(
    uri:    Uri?,
    equipo: String,
    modifier: Modifier = Modifier.size(120.dp)
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (uri == null) {
            Box(
                modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Shield, "Sin escudo", Modifier.size(56.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(uri).crossfade(true).build(),
                contentDescription = "Escudo de $equipo",
                contentScale = ContentScale.Crop,
                modifier = modifier.clip(CircleShape)
            )
        }
        Text(equipo, style = MaterialTheme.typography.titleMedium)
    }
}
