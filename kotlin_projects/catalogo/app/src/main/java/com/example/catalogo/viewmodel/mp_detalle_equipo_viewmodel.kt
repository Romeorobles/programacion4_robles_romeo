package com.ute.catalogo.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.MpEquipo
import com.ute.catalogo.model.mpEquiposLigaPro
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// mp página 13 — Paso 4: detalle del equipo leyendo el id de la ruta con SavedStateHandle
class MpDetalleEquipoViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val equipoId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow<UiState<Pair<Int, MpEquipo>>>(UiState.Loading)
    val uiState: StateFlow<UiState<Pair<Int, MpEquipo>>> = _uiState.asStateFlow()

    init { cargarDetalle() }

    private fun cargarDetalle() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            delay(400)
            val tabla = mpEquiposLigaPro.sortedByDescending { it.puntos }
            val posicion = tabla.indexOfFirst { it.id == equipoId }
            _uiState.value = if (posicion >= 0) {
                UiState.Success((posicion + 1) to tabla[posicion])
            } else {
                UiState.Error("Equipo #$equipoId no encontrado")
            }
        }
    }
}
