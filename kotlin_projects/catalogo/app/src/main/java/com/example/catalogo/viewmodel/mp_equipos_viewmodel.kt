package com.ute.catalogo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.MpEquipo
import com.ute.catalogo.model.mpEquiposLigaPro
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// mp página 13 — Paso 1: ViewModel con StateFlow para la tabla de la LigaPro
class MpEquiposViewModel : ViewModel() {

    private val _equipos = MutableStateFlow<List<MpEquipo>>(emptyList())
    val equipos: StateFlow<List<MpEquipo>> = _equipos.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private var todosLosEquipos: List<MpEquipo> = emptyList()

    init { cargarEquipos() }

    private fun cargarEquipos() {
        viewModelScope.launch {
            _cargando.value = true
            delay(800)
            todosLosEquipos = mpEquiposLigaPro.sortedByDescending { it.puntos }
            _equipos.value = todosLosEquipos
            _cargando.value = false
        }
    }

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query
        _equipos.value = if (query.isBlank()) {
            todosLosEquipos
        } else {
            todosLosEquipos.filter {
                it.nombre.contains(query, ignoreCase = true) ||
                it.ciudad.contains(query, ignoreCase = true)
            }
        }
    }

    fun recargar() { cargarEquipos() }
}
