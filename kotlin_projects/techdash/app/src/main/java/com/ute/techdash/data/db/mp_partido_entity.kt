// mp página 19 — Tablas Room de la LigaPro: partidos y equipos
package com.ute.techdash.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mp_partidos")
data class MpPartidoEntity(
    @PrimaryKey(autoGenerate = true)
    val id:             Int     = 0,
    val local:          String,
    val visitante:      String,
    val golesLocal:     Int     = 0,
    val golesVisitante: Int     = 0,
    val jugado:         Boolean = false,
    val fecha:          Int     = 1,          // número de fecha del campeonato
    val creadoEn:       Long    = System.currentTimeMillis()
) {
    val resultado get() =
        if (!jugado) "Por jugar" else "$local $golesLocal - $golesVisitante $visitante"
}

@Entity(tableName = "mp_equipos")
data class MpEquipoEntity(
    @PrimaryKey val nombre: String,
    val ciudad:  String,
    val estadio: String
)
