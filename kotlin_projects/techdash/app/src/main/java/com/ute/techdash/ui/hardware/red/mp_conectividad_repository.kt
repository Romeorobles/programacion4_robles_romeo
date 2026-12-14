package com.ute.techdash.ui.hardware.red

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// mp página 18 — Calidad de la transmisión del partido según la red
enum class MpCalidadTransmision(val texto: String) {
    HD("Transmisión en HD (WiFi)"),
    AHORRO("Modo ahorro: solo marcador en vivo (datos)"),
    SIN_SENIAL("Sin señal: marcador pausado")
}

class MpConectividadRepository(context: Context) {

    private val base = ConectividadRepository(context)

    private fun aCalidad(estado: EstadoRed) = when (estado) {
        EstadoRed.CONECTADO_WIFI  -> MpCalidadTransmision.HD
        EstadoRed.CONECTADO_DATOS -> MpCalidadTransmision.AHORRO
        EstadoRed.SIN_CONEXION    -> MpCalidadTransmision.SIN_SENIAL
    }

    fun calidadActual(): MpCalidadTransmision = aCalidad(base.estadoActual())

    fun calidadFlow(): Flow<MpCalidadTransmision> = base.conectividadFlow().map(::aCalidad)
}
