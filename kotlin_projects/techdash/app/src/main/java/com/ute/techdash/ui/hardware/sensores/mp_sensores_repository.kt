package com.ute.techdash.ui.hardware.sensores

import android.content.Context
import android.hardware.Sensor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// mp página 18 — Sensores aplicados a la hinchada:
// acelerómetro = medidor de celebración, luz = iluminación del estadio
data class MpCelebracion(val intensidad: Float) {
    val nivel get() = when {
        intensidad < 11 -> "Tribuna en silencio"
        intensidad < 15 -> "Aplausos"
        intensidad < 25 -> "¡Se viene el gol!"
        else            -> "¡GOOOL! Estadio temblando"
    }
}

data class MpIluminacion(val lux: Float) {
    val estado get() = when {
        lux < 50    -> "Reflectores apagados"
        lux < 1000  -> "Partido nocturno"
        else        -> "Partido de día"
    }
}

class MpSensoresRepository(context: Context) {

    private val base = SensoresRepository(context)

    fun celebracionFlow(): Flow<MpCelebracion> =
        base.acelerometroFlow().map { MpCelebracion(it.magnitud) }

    fun iluminacionFlow(): Flow<MpIluminacion> =
        base.luzAmbienteFlow().map { MpIluminacion(it.lux) }

    fun tieneAcelerometro() = base.sensorDisponible(Sensor.TYPE_ACCELEROMETER)
    fun tieneSensorLuz()    = base.sensorDisponible(Sensor.TYPE_LIGHT)
}
