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

// mp página 13 — Paso 2: el mismo ViewModel pero con UiState (Loading / Success / Error)
class MpEquiposViewModelPaso2 : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<MpEquipo>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<MpEquipo>>> = _uiState.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private var todosLosEquipos: List<MpEquipo> = emptyList()

    init { cargarEquipos() }

    fun cargarEquipos(simularError: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            delay(800)

            if (simularError) {
                _uiState.value = UiState.Error("No se pudo conectar con la LigaPro (simulado)")
                return@launch
            }

            try {
                todosLosEquipos = mpEquiposLigaPro.sortedByDescending { it.puntos }
                _uiState.value = UiState.Success(todosLosEquipos)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query
        if (_uiState.value is UiState.Success) {
            _uiState.value = UiState.Success(
                if (query.isBlank()) todosLosEquipos
                else todosLosEquipos.filter {
                    it.nombre.contains(query, ignoreCase = true) ||
                    it.ciudad.contains(query, ignoreCase = true)
                }
            )
        }
    }

    fun recargar() { cargarEquipos() }
}
