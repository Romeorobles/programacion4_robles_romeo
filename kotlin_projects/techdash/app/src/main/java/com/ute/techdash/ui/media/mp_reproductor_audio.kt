// mp página 21 — Radio deportiva: playlist de narraciones/podcasts de la LigaPro
// (los audios son de ejemplo de SoundHelix; se reutiliza ReproductorAudio)
package com.ute.techdash.ui.media

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val mpRadioLigaPro = listOf(
    PistaAudio(1, "Previa del Clásico del Astillero", "Radio Deportiva",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
    PistaAudio(2, "Narración: gol de Octavio Rivero", "Radio Deportiva",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
    PistaAudio(3, "Análisis de la fecha", "Podcast LigaPro",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"),
    PistaAudio(4, "Himno de la hinchada", "Barra Sur",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3")
)

@Composable
fun MpRadioDeportiva(modifier: Modifier = Modifier) {
    val playlist = remember { mpRadioLigaPro }
    Column(modifier) {
        Text("Radio LigaPro", style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 8.dp))
        ReproductorAudio(playlist = playlist)
    }
}
