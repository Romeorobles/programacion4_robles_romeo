// viewmodel/DetalleViewModel.kt
package com.ute.catalogo.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.Producto
import com.ute.catalogo.model.productosDeMuestra
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel de detalle (Paso 4)
class DetalleViewModel(
    // SavedStateHandle: Navigation lo llena con los argumentos de la ruta
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productoId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow<UiState<Producto>>(UiState.Loading)
    val uiState: StateFlow<UiState<Producto>> = _uiState.asStateFlow()

    init { cargarDetalle() }

    private fun cargarDetalle() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            delay(400)
            val producto = productosDeMuestra.find { it.id == productoId }
            _uiState.value = if (producto != null) {
                UiState.Success(producto)
            } else {
                UiState.Error("Producto #$productoId no encontrado")
            }
        }
    }
}
