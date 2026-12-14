// mp página 19 — ViewModel del perfil del hincha
package com.ute.techdash.ui.ajustes

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ute.techdash.utils.MpPreferenciasRepository
import kotlinx.coroutines.launch

class MpAjustesViewModel(private val repo: MpPreferenciasRepository) : ViewModel() {

    val nombreHincha   = repo.nombreHincha
    val equipoFavorito = repo.equipoFavorito
    val avisosDeGol    = repo.avisosDeGol
    val numeroCamiseta = repo.numeroCamiseta

    fun guardarNombre(nombre: String) { viewModelScope.launch { repo.guardarNombre(nombre) } }
    fun elegirEquipo(equipo: String)  { viewModelScope.launch { repo.guardarEquipo(equipo) } }
    fun cambiarAvisos(activo: Boolean){ viewModelScope.launch { repo.guardarAvisos(activo) } }
    fun cambiarCamiseta(numero: Int)  { viewModelScope.launch { repo.guardarCamiseta(numero) } }
    fun borrarPerfil()                { viewModelScope.launch { repo.borrarTodo() } }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MpAjustesViewModel(MpPreferenciasRepository(context)) as T
        }
    }
}
