package com.ute.techdash

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ute.techdash.ui.theme.TechDashTheme

// mp página 16 — Ciclo de vida de un partido de la LigaPro.
// Cada método del ciclo de vida se registra en Logcat con el tag "PartidoLigaPro".
// El marcador se guarda con rememberSaveable y en onSaveInstanceState: sobrevive a la rotación.
class MpMainActivityCicloVida : ComponentActivity() {

    private val TAG = "PartidoLigaPro"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.d(TAG, "onCreate — el árbitro pita el inicio (recreada: ${savedInstanceState != null})")

        val ultimoMarcador = savedInstanceState?.getString("marcador")
        Log.d(TAG, "Marcador restaurado: $ultimoMarcador")

        setContent {
            TechDashTheme {
                var golesBarcelona by rememberSaveable { mutableIntStateOf(0) }
                var golesEmelec    by rememberSaveable { mutableIntStateOf(0) }

                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Clásico del Astillero", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Barcelona SC $golesBarcelona - $golesEmelec Emelec",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { golesBarcelona++ }) { Text("Gol de Barcelona SC") }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { golesEmelec++ }) { Text("Gol de Emelec") }
                    Spacer(Modifier.height(16.dp))
                    Text("Rota la pantalla: el marcador no se pierde")
                }
            }
        }
    }

    override fun onStart()   { super.onStart();   Log.d(TAG, "onStart — los equipos salen a la cancha") }
    override fun onResume()  { super.onResume();  Log.d(TAG, "onResume — balón en juego") }
    override fun onPause()   { super.onPause();   Log.d(TAG, "onPause — falta, el juego se detiene") }
    override fun onStop()    { super.onStop();    Log.d(TAG, "onStop — medio tiempo, nadie en la cancha") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy — final del partido") }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("marcador", "Barcelona SC vs Emelec")
        Log.d(TAG, "onSaveInstanceState — se guarda el acta del partido")
    }
}
