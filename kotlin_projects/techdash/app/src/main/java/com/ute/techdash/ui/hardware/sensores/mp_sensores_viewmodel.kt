package com.ute.techdash.ui.hardware.sensores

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

// mp página 18 — Cuenta los "goles celebrados" cuando la sacudida supera 25 m/s²
data class MpSensoresState(
    val celebracion:  MpCelebracion? = null,
    val iluminacion:  MpIluminacion? = null,
    val golesGritados: Int           = 0,
    val activo:       Boolean        = false
)

class MpSensoresViewModel(private val repo: MpSensoresRepository) : ViewModel() {

    private val _state = MutableStateFlow(MpSensoresState())
    val state: StateFlow<MpSensoresState> = _state.asStateFlow()

    private var jobs = emptyList<Job>()
    private var ultimoGol = 0L

    fun iniciar() {
        if (_state.value.activo) return
        _state.update { it.copy(activo = true) }
        jobs = listOf(
            viewModelScope.launch {
                repo.celebracionFlow().catch { }.collect { c ->
                    val ahora = System.currentTimeMillis()
                    val esGol = c.intensidad > 25 && ahora - ultimoGol > 1_000   // 1 gol por segundo máx.
                    if (esGol) ultimoGol = ahora
                    _state.update {
                        it.copy(celebracion = c, golesGritados = it.golesGritados + if (esGol) 1 else 0)
                    }
                }
            },
            viewModelScope.launch {
                repo.iluminacionFlow().catch { }.collect { l -> _state.update { it.copy(iluminacion = l) } }
            }
        )
    }

    fun detener() {
        jobs.forEach { it.cancel() }
        jobs = emptyList()
        _state.update { it.copy(activo = false) }
    }

    fun reiniciarGoles() = _state.update { it.copy(golesGritados = 0) }

    override fun onCleared() { super.onCleared(); detener() }

    companion object {
        fun factory(context: Context) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MpSensoresViewModel(MpSensoresRepository(context)) as T
        }
    }
}
