// mp página 19 — combine + flatMapLatest + stateIn con filtro y búsqueda de partidos
package com.ute.techdash.ui.tareas

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ute.techdash.data.db.MpLigaProDatabase
import com.ute.techdash.data.db.MpPartidoEntity
import com.ute.techdash.data.db.MpPartidosRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MpFiltroPartidos(val texto: String) { TODOS("Todos"), POR_JUGAR("Por jugar"), JUGADOS("Jugados") }

data class MpPartidosUiState(
    val partidos:   List<MpPartidoEntity> = emptyList(),
    val totalGoles: Int                   = 0,
    val busqueda:   String                = "",
    val filtro:     MpFiltroPartidos      = MpFiltroPartidos.TODOS
)

@OptIn(ExperimentalCoroutinesApi::class)
class MpPartidosViewModel(private val repo: MpPartidosRepository) : ViewModel() {

    private val filtro   = MutableStateFlow(MpFiltroPartidos.TODOS)
    private val busqueda = MutableStateFlow("")

    val uiState: StateFlow<MpPartidosUiState> =
        combine(filtro, busqueda, repo.totalGoles) { f, b, g -> Triple(f, b, g) }
            .flatMapLatest { (f, b, goles) ->
                val fuente = when {
                    b.isNotBlank()                  -> repo.buscar(b)
                    f == MpFiltroPartidos.POR_JUGAR -> repo.porJugar
                    f == MpFiltroPartidos.JUGADOS   -> repo.jugados
                    else                            -> repo.todos
                }
                fuente.map { MpPartidosUiState(it, goles, b, f) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MpPartidosUiState())

    fun buscar(texto: String)              { busqueda.value = texto }
    fun filtrar(f: MpFiltroPartidos)       { filtro.value = f }

    fun programar(local: String, visitante: String, fecha: Int) {
        if (local.isBlank() || visitante.isBlank() || local == visitante) return
        viewModelScope.launch { repo.programar(local, visitante, fecha) }
    }

    fun resultado(p: MpPartidoEntity, gl: Int, gv: Int) { viewModelScope.launch { repo.resultado(p, gl, gv) } }
    fun eliminar(p: MpPartidoEntity)  { viewModelScope.launch { repo.eliminar(p) } }
    fun restaurar(p: MpPartidoEntity) { viewModelScope.launch { repo.restaurar(p) } }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MpPartidosViewModel(MpPartidosRepository(MpLigaProDatabase.obtener(context).partidosDao())) as T
        }
    }
}
