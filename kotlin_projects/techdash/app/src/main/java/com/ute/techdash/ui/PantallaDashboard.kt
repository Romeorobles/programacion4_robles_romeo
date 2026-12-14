package com.ute.techdash.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ute.techdash.MainActivityCicloVida
import com.ute.techdash.MpMainActivityCicloVida

private data class Destino(
    val ruta: String,
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDashboard(navController: NavController) {
    val context = LocalContext.current
    val destinos = listOf(
        // ── Página 16 ──
        Destino("ciclo_vida",         "Ciclo de vida", "Logs en Logcat (CicloVida)", Icons.Default.Loop),
        Destino("permiso_camara",     "Permiso",       "Cámara con racional",        Icons.Default.VerifiedUser),
        Destino("permisos_multiples", "Multiples",     "Varios permisos a la vez",   Icons.Default.Security),
        Destino("permisos",           "Permisos",      "Pantalla completa",          Icons.Default.Security),
        // ── Página 17 ──
        Destino("camara",             "Cámara",        "CameraX a pantalla completa", Icons.Default.CameraAlt),
        Destino("galeria",            "Galería",       "PhotoPicker + Coil",         Icons.Default.PhotoLibrary),
        Destino("multimedia",         "Multimedia",    "Cámara, galería y video",    Icons.Default.PermMedia),
        // ── Página 18 ──
        Destino("gps",                "GPS",           "Coordenadas en vivo",        Icons.Default.LocationOn),
        Destino("sensores",           "Sensores",      "Acelerómetro y luz",         Icons.Default.Sensors),
        Destino("hardware",           "Hardware",      "Dashboard unificado",        Icons.Default.Dashboard),
        Destino("menu",               "Menú",          "Menú del módulo hardware",   Icons.Default.Menu),
        // ── Página 19 ──
        Destino("ajustes",            "Ajustes",       "Tema, nombre y fuente",      Icons.Default.Settings),
        Destino("tareas",             "Tareas",        "Lista de tareas con Room",   Icons.Default.CheckBox),
        // ── Página 20 ──
        Destino("notificaciones",     "Notificaciones", "Locales con canales",       Icons.Default.Notifications),
        Destino("config_fcm",         "Push FCM",      "Token y topics",             Icons.Default.Send),
        // ── Página 21 ──
        Destino("streaming",          "Streaming",     "Video y audio online",       Icons.Default.PlayCircle),
        // ── mp LigaPro ──
        Destino("mp_ciclo_vida",         "mp Partido",       "Ciclo de vida (LigaPro)",  Icons.Default.SportsSoccer),
        Destino("mp_permiso_camara",     "mp Alineación",    "Permiso de cámara",        Icons.Default.SportsSoccer),
        Destino("mp_permisos_multiples", "mp Hincha",        "Permisos del hincha",      Icons.Default.SportsSoccer),
        Destino("mp_permisos",           "mp Bienvenida",    "Entrar al estadio",        Icons.Default.SportsSoccer),
        Destino("mp_multimedia",         "mp Álbum",         "Fotos y jugadas",          Icons.Default.SportsSoccer),
        Destino("mp_gps",                "mp Estadio",       "Estadio más cercano",      Icons.Default.SportsSoccer),
        Destino("mp_sensores",           "mp Hinchada",      "Sacude y grita el gol",    Icons.Default.SportsSoccer),
        Destino("mp_hardware",           "mp En vivo",       "Red, hinchada, luz",       Icons.Default.SportsSoccer),
        Destino("mp_menu",               "mp Menú",          "Menú LigaPro",             Icons.Default.SportsSoccer),
        Destino("mp_ajustes",            "mp Perfil",        "Perfil con DataStore",     Icons.Default.SportsSoccer),
        Destino("mp_partidos",           "mp Calendario",    "Partidos con Room",        Icons.Default.SportsSoccer),
        Destino("mp_notificaciones",     "mp Avisos",        "Goles y alineación",       Icons.Default.SportsSoccer),
        Destino("mp_config_fcm",         "mp Seguir",        "Topics por equipo",        Icons.Default.SportsSoccer),
        Destino("mp_streaming",          "mp LigaPro Play",  "Resúmenes y radio",        Icons.Default.SportsSoccer)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TechDash", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Memory,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Módulos del curso",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                "Páginas 16 a 21",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement   = Arrangement.spacedBy(12.dp)
            ) {
                items(destinos) { d ->
                    ElevatedCard(
                        onClick = {
                            // El ciclo de vida se observa en su propia Activity (página 16)
                            if (d.ruta == "ciclo_vida")
                                context.startActivity(Intent(context, MainActivityCicloVida::class.java))
                            else if (d.ruta == "mp_ciclo_vida")
                                context.startActivity(Intent(context, MpMainActivityCicloVida::class.java))
                            else
                                navController.navigate(d.ruta)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        d.icono,
                                        contentDescription = null,
                                        modifier = Modifier.size(26.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                            Text(d.titulo, fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.titleSmall)
                            Text(d.descripcion,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}
