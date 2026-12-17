package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.ute.catalogo.model.mpEquiposLigaPro
import com.ute.catalogo.viewmodel.MpEquiposViewModelPaso2

// mp página 13 — Paso 3: Navigation Compose con tabla, ciudades y perfil del hincha
sealed class MpRuta(val path: String) {
    object Tabla    : MpRuta("tabla")
    object Detalle  : MpRuta("tabla/{id}") {
        fun conId(id: Int) = "tabla/$id"
    }
    object Ciudades : MpRuta("ciudades")
    object Hincha   : MpRuta("hincha")
}

data class MpItemNav(
    val ruta:          MpRuta,
    val etiqueta:      String,
    val iconoActivo:   androidx.compose.ui.graphics.vector.ImageVector,
    val iconoInactivo: androidx.compose.ui.graphics.vector.ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpPaso03_NavigationScreen() {
    val navController  = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual     = backStackEntry?.destination?.route

    val itemsNav = listOf(
        MpItemNav(MpRuta.Tabla,    "Tabla",    Icons.Filled.Star,          Icons.Outlined.Star),
        MpItemNav(MpRuta.Ciudades, "Ciudades", Icons.Filled.Place,         Icons.Outlined.Place),
        MpItemNav(MpRuta.Hincha,   "Hincha",   Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    )
    val rutasNav = itemsNav.map { it.ruta.path }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (rutaActual) {
                            MpRuta.Tabla.path    -> "LigaPro · Tabla"
                            MpRuta.Ciudades.path -> "LigaPro · Ciudades"
                            MpRuta.Hincha.path   -> "Mi perfil de hincha"
                            else                 -> "Detalle del equipo"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (rutaActual !in rutasNav) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, "Volver")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            if (rutaActual in rutasNav) {
                NavigationBar {
                    itemsNav.forEach { item ->
                        val destino = item.ruta.path
                        val sel = rutaActual == destino
                        NavigationBarItem(
                            selected = sel,
                            onClick  = {
                                navController.navigate(destino) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            },
                            icon  = {
                                Icon(if (sel) item.iconoActivo else item.iconoInactivo,
                                     item.etiqueta)
                            },
                            label = { Text(item.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController    = navController,
            startDestination = MpRuta.Tabla.path,
            modifier         = Modifier.padding(paddingValues)
        ) {
            composable(MpRuta.Tabla.path) {
                val vm: MpEquiposViewModelPaso2 = viewModel()
                val uiState  by vm.uiState.collectAsStateWithLifecycle()
                val busqueda by vm.busqueda.collectAsStateWithLifecycle()

                MpListaEquiposContent(
                    uiState      = uiState,
                    busqueda     = busqueda,
                    onBusqueda   = { vm.actualizarBusqueda(it) },
                    onRecargar   = { vm.recargar() },
                    onVerDetalle = { id -> navController.navigate(MpRuta.Detalle.conId(id)) }
                )
            }

            composable(
                route     = MpRuta.Detalle.path,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) {
                MpPantallaDetalleEquipo(onVolver = { navController.popBackStack() })
            }

            composable(MpRuta.Ciudades.path) {
                MpPantallaCiudades()
            }

            composable(MpRuta.Hincha.path) {
                MpPantallaHincha()
            }
        }
    }
}

@Composable
fun MpPantallaCiudades() {
    val porCiudad = mpEquiposLigaPro.groupBy { it.ciudad }

    LazyColumn(
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(porCiudad.keys.toList()) { ciudad ->
            val equipos = porCiudad.getValue(ciudad)
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(ciudad, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Text("${equipos.size} equipo(s): ${equipos.joinToString { it.nombre }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun MpPantallaHincha() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.AccountCircle, null, Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary)
            Text("Romeo Robles", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            Text("Hincha de la LigaPro ⚽", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MpPaso03_Preview() {
    MaterialTheme { MpPaso03_NavigationScreen() }
}
