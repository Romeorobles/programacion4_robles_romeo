// mp página 20 — Estado de los equipos seguidos (topics FCM)
package com.ute.techdash.ui.notificaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ute.techdash.notificaciones.MpTokenFcmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MpFcmState(
    val token:     String?     = null,
    val cargando:  Boolean     = true,
    val siguiendo: Set<String> = emptySet(),
    val mensaje:   String?     = null
)

class MpNotificacionesViewModel(private val repo: MpTokenFcmRepository) : ViewModel() {

    private val _state = MutableStateFlow(MpFcmState())
    val state: StateFlow<MpFcmState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val token = repo.token()
            _state.update {
                it.copy(token = token, cargando = false,
                    mensaje = if (token == null) "Firebase no configurado (falta google-services.json)" else null)
            }
        }
    }

    fun alternar(equipo: String) {
        val sigue = equipo in _state.value.siguiendo
        viewModelScope.launch {
            val ok = if (sigue) repo.dejarDeSeguir(equipo) else repo.seguirEquipo(equipo)
            _state.update {
                if (!ok) it.copy(mensaje = "No se pudo actualizar $equipo")
                else it.copy(
                    siguiendo = if (sigue) it.siguiendo - equipo else it.siguiendo + equipo,
                    mensaje = if (sigue) "Ya no sigues a $equipo" else "Sigues a $equipo (topic ${repo.topicDe(equipo)})"
                )
            }
        }
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MpNotificacionesViewModel(MpTokenFcmRepository()) as T
        }
    }
}
