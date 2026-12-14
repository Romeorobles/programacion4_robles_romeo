package com.ute.techdash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.ute.techdash.ui.TechDashNavGraph
import com.ute.techdash.ui.hardware.red.BannerConectividad
import com.ute.techdash.ui.hardware.red.ConectividadRepository
import com.ute.techdash.ui.theme.TechDashTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TechDashTheme {
                TechDashApp()
            }
        }
    }
}

// Página 21 — Integración final: el banner de red envuelve toda la app
@Composable
fun TechDashApp() {
    val contexto       = LocalContext.current
    val repositorioRed = remember { ConectividadRepository(contexto) }

    Column {
        BannerConectividad(repositorioRed)
        TechDashNavGraph()
    }
}
