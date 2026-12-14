package com.ute.techdash.ui.hardware.gps

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// mp página 18 — Estado del hincha camino al estadio
data class MpUbicacionState(
    val actual:     MpUbicacionHincha? = null,
    val siguiendo:  Boolean            = false,
    val error:      String?            = null,
    val recorrido:  List<MpUbicacionHincha> = emptyList()
)

class MpUbicacionViewModel(
    private val repositorio: MpLocationRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MpUbicacionState())
    val state: StateFlow<MpUbicacionState> = _state.asStateFlow()

    private var job: Job? = null

    fun irAlEstadio() {
        if (_state.value.siguiendo) return
        _state.update { it.copy(siguiendo = true, error = null) }
        job = viewModelScope.launch {
            repositorio.ubicacionHinchaFlow()
                .catch { e -> _state.update { it.copy(error = e.message, siguiendo = false) } }
                .collect { ub ->
                    _state.update { it.copy(actual = ub, recorrido = (it.recorrido + ub).takeLast(30)) }
                }
        }
    }

    fun detener() {
        job?.cancel()
        job = null
        _state.update { it.copy(siguiendo = false) }
    }

    override fun onCleared() { super.onCleared(); detener() }

    companion object {
        fun factory(context: Context) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MpUbicacionViewModel(MpLocationRepository(context)) as T
        }
    }
}
