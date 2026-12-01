package com.ute.componentes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ute.componentes.ui.components.*
import com.ute.componentes.ui.components.EjercicioBasicoTextField

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // safeDrawingPadding evita que la barra de estado tape el contenido
                Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                // ◀ CAMBIA AQUÍ para probar cada paso:
                TodosLosEjercicios()   // ← menú con pestañas: todo lo de la página 12
                //EjercicioBasicoTextField()
                // EjercicioTrapecio()
                //CalculadoraCompra()
                //EjercicioBasicoTextFieldConteo()
                //ConteoConBoton()
                // Paso01_TextFieldScreen()
                // Paso02_CardScreen()
                // Paso03_LazyColumnScreen()
                // Paso04_ScaffoldScreen()
                // Paso05_NavBarScreen()
                //Paso06_DialogosScreen()
                }
            }
        }
    }
}

@Composable
fun TodosLosEjercicios() {
    val ejercicios = listOf(
        "Promedio", "Conteo", "Conteo botón", "FizzBuzz", "Trapecio", "Compra",
        "Paso 01", "Card básica", "Paso 02", "Lazy básico", "Paso 03",
        "Scaffold básico", "Paso 04", "NavBar básica", "Paso 05", "Dialog básico", "Paso 06"
    )
    var seleccionado by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = seleccionado) {
            ejercicios.forEachIndexed { i, titulo ->
                Tab(
                    selected = seleccionado == i,
                    onClick = { seleccionado = i },
                    text = { Text(titulo) }
                )
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            when (seleccionado) {
                0  -> EjercicioBasicoTextField()
                1  -> EjercicioBasicoTextFieldConteo()
                2  -> ConteoConBoton()
                3  -> EjercicioBasicoTextFieldFizzBuzz()
                4  -> EjercicioTrapecio()
                5  -> CalculadoraCompra()
                6  -> Paso01_TextFieldScreen()
                7  -> EjercicioBasicoCardScreen()
                8  -> Paso02_CardScreen()
                9  -> EjercicioBasicoLazyColumn()
                10 -> Paso03_LazyColumnScreen()
                11 -> EjercicioBasicoScaffold()
                12 -> Paso04_ScaffoldScreen()
                13 -> EjercicioBasicoNavigationBar()
                14 -> Paso05_NavBarScreen()
                15 -> EjercicioBasicoDialog()
                16 -> Paso06_DialogosScreen()
            }
        }
    }
}
