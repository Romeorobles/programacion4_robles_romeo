package com.ute.techdash.ui.hardware.gps

import android.content.Context
import android.location.Location
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// mp página 18 — Estadios de la LigaPro (coordenadas aproximadas)
data class MpEstadio(
    val nombre:  String,
    val equipo:  String,
    val ciudad:  String,
    val latitud: Double,
    val longitud: Double
)

val mpEstadiosLigaPro = listOf(
    MpEstadio("Monumental Banco Pichincha", "Barcelona SC", "Guayaquil", -2.1540, -79.9248),
    MpEstadio("George Capwell",             "Emelec",       "Guayaquil", -2.2054, -79.8925),
    MpEstadio("Rodrigo Paz Delgado",        "Liga de Quito","Quito",     -0.1065, -78.4880),
    MpEstadio("Gonzalo Pozo Ripalda",       "Aucas",        "Quito",     -0.2895, -78.5470),
    MpEstadio("Olímpico Atahualpa",         "El Nacional",  "Quito",     -0.1771, -78.4766)
)

data class MpUbicacionHincha(
    val ubicacion:       UbicacionDato,
    val estadioCercano:  MpEstadio,
    val distanciaKm:     Float
)

// Reutiliza LocationRepository y le agrega el cálculo del estadio más cercano
class MpLocationRepository(context: Context) {

    private val repositorio = LocationRepository(context)

    fun distanciaKm(ub: UbicacionDato, estadio: MpEstadio): Float {
        val resultado = FloatArray(1)
        Location.distanceBetween(ub.latitud, ub.longitud, estadio.latitud, estadio.longitud, resultado)
        return resultado[0] / 1000f
    }

    fun estadioMasCercano(ub: UbicacionDato): Pair<MpEstadio, Float> =
        mpEstadiosLigaPro
            .map { it to distanciaKm(ub, it) }
            .minBy { it.second }

    fun ubicacionHinchaFlow(): Flow<MpUbicacionHincha> =
        repositorio.ubicacionFlow().map { ub ->
            val (estadio, km) = estadioMasCercano(ub)
            MpUbicacionHincha(ub, estadio, km)
        }
}
