package com.ute.techdash.ui

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.techdash.ui.ajustes.PantallaAjustes
import com.ute.techdash.ui.hardware.DashboardHardware
import com.ute.techdash.ui.hardware.PantallaMenu
import com.ute.techdash.ui.hardware.gps.PantallaGPS
import com.ute.techdash.ui.hardware.sensores.PantallaSensores
import com.ute.techdash.ui.media.PantallaStreaming
import com.ute.techdash.ui.multimedia.PantallaCamara
import com.ute.techdash.ui.multimedia.PantallaMultimedia
import com.ute.techdash.ui.multimedia.SelectorGaleria
import com.ute.techdash.ui.multimedia.VisorImagen
import com.ute.techdash.ui.notificaciones.PantallaConfigFCM
import com.ute.techdash.ui.notificaciones.PantallaNotificacionesLocales
import com.ute.techdash.ui.permisos.PantallaConPermiso
import com.ute.techdash.ui.permisos.PantallaPermisos
import com.ute.techdash.ui.permisos.SolicitarPermisosMultiples
import com.ute.techdash.ui.tareas.PantallaTareas
import com.ute.techdash.ui.ajustes.MpPantallaAjustes
import com.ute.techdash.ui.hardware.MpDashboardHardware
import com.ute.techdash.ui.hardware.MpPantallaMenu
import com.ute.techdash.ui.hardware.gps.MpPantallaGPS
import com.ute.techdash.ui.hardware.sensores.MpPantallaSensores
import com.ute.techdash.ui.media.MpPantallaStreaming
import com.ute.techdash.ui.multimedia.MpPantallaMultimedia
import com.ute.techdash.ui.notificaciones.MpPantallaConfigFCM
import com.ute.techdash.ui.notificaciones.MpPantallaNotificacionesLocales
import com.ute.techdash.ui.permisos.MpPantallaConPermiso
import com.ute.techdash.ui.permisos.MpPantallaPermisos
import com.ute.techdash.ui.permisos.MpSolicitarPermisosMultiples
import com.ute.techdash.ui.tareas.MpPantallaPartidos

@Composable
fun TechDashNavGraph() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "dashboard") {
        composable("dashboard") { PantallaDashboard(navController) }

        // ── Página 16 — permisos ──
        composable("permiso_camara")     { PantallaConPermiso() }
        composable("permisos_multiples") { SolicitarPermisosMultiples() }
        composable("permisos") {
            PantallaPermisos(
                onTodosConcedidos = { /* en páginas siguientes aquí irá navController.navigate("dashboard") */ }
            )
        }

        // ── Página 17 — cámara y galería ──
        composable("camara") {
            PantallaCamara(
                onFotoTomada = { uri -> Log.d("TechDash", "Foto guardada: $uri") },
                onCerrar     = { navController.popBackStack() }
            )
        }
        composable("galeria") {
            var uriActual by remember { mutableStateOf<Uri?>(null) }
            Column {
                SelectorGaleria(onImagenSeleccionada = { uriActual = it })
                uriActual?.let {
                    VisorImagen(uri = it, modifier = Modifier.fillMaxWidth().height(300.dp))
                }
            }
        }
        composable("multimedia") { PantallaMultimedia() }

        // ── Página 18 — hardware ──
        composable("gps")       { PantallaGPS() }
        composable("sensores")  { PantallaSensores() }
        composable("hardware")  { DashboardHardware() }
        composable("menu")      { PantallaMenu(navController) }

        // ── Página 19 — persistencia ──
        composable("ajustes")   { PantallaAjustes() }
        composable("tareas")    { PantallaTareas() }

        // ── Página 20 — notificaciones ──
        composable("notificaciones") { PantallaNotificacionesLocales() }
        composable("config_fcm")     { PantallaConfigFCM() }

        // ── Página 21 — streaming ──
        composable("streaming") { PantallaStreaming() }

        // ── mp (LigaPro) ──
        composable("mp_permiso_camara")     { MpPantallaConPermiso() }
        composable("mp_permisos_multiples") { MpSolicitarPermisosMultiples() }
        composable("mp_permisos")           { MpPantallaPermisos(onEntrarAlEstadio = { navController.navigate("mp_menu") }) }
        composable("mp_multimedia")         { MpPantallaMultimedia() }
        composable("mp_gps")                { MpPantallaGPS() }
        composable("mp_sensores")           { MpPantallaSensores() }
        composable("mp_hardware")           { MpDashboardHardware() }
        composable("mp_menu")               { MpPantallaMenu(navController) }
        composable("mp_ajustes")            { MpPantallaAjustes() }
        composable("mp_partidos")           { MpPantallaPartidos() }
        composable("mp_notificaciones")     { MpPantallaNotificacionesLocales() }
        composable("mp_config_fcm")         { MpPantallaConfigFCM() }
        composable("mp_streaming")          { MpPantallaStreaming() }
    }
}
