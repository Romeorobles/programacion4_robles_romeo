// mp página 19 — DataStore con las preferencias del hincha de la LigaPro
package com.ute.techdash.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// DataStore separado del de los ejemplos originales
val Context.mpDataStoreHincha: DataStore<Preferences> by preferencesDataStore(name = "preferencias_hincha")

object MpClavesHincha {
    val NOMBRE_HINCHA     = stringPreferencesKey("nombre_hincha")
    val EQUIPO_FAVORITO   = stringPreferencesKey("equipo_favorito")
    val AVISOS_DE_GOL     = booleanPreferencesKey("avisos_de_gol")
    val NUMERO_CAMISETA   = intPreferencesKey("numero_camiseta")
}

val mpEquiposLigaPro = listOf(
    "Barcelona SC", "Emelec", "Liga de Quito", "Independiente del Valle",
    "Aucas", "El Nacional", "Universidad Católica", "Deportivo Cuenca"
)

class MpPreferenciasRepository(private val context: Context) {

    private val datos = context.mpDataStoreHincha.data.catch { emit(emptyPreferences()) }

    val nombreHincha:   Flow<String>  = datos.map { it[MpClavesHincha.NOMBRE_HINCHA] ?: "" }
    val equipoFavorito: Flow<String>  = datos.map { it[MpClavesHincha.EQUIPO_FAVORITO] ?: "Barcelona SC" }
    val avisosDeGol:    Flow<Boolean> = datos.map { it[MpClavesHincha.AVISOS_DE_GOL] ?: true }
    val numeroCamiseta: Flow<Int>     = datos.map { it[MpClavesHincha.NUMERO_CAMISETA] ?: 10 }

    suspend fun guardarNombre(nombre: String) =
        context.mpDataStoreHincha.edit { it[MpClavesHincha.NOMBRE_HINCHA] = nombre }

    suspend fun guardarEquipo(equipo: String) =
        context.mpDataStoreHincha.edit { it[MpClavesHincha.EQUIPO_FAVORITO] = equipo }

    suspend fun guardarAvisos(activo: Boolean) =
        context.mpDataStoreHincha.edit { it[MpClavesHincha.AVISOS_DE_GOL] = activo }

    suspend fun guardarCamiseta(numero: Int) =
        context.mpDataStoreHincha.edit { it[MpClavesHincha.NUMERO_CAMISETA] = numero.coerceIn(1, 99) }

    suspend fun borrarTodo() = context.mpDataStoreHincha.edit { it.clear() }
}
