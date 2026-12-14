package com.ute.catalogo.model

// mp página 13 — equipo de la LigaPro (en lugar de Producto)
data class MpEquipo(
    val id:          Int,
    val nombre:      String,
    val ciudad:      String,
    val estadio:     String,
    val puntos:      Int,
    val golesFavor:  Int,
    val golesContra: Int,
    val enCopa:      Boolean = true
) {
    val diferencia: Int get() = golesFavor - golesContra
}

val mpEquiposLigaPro = listOf(
    MpEquipo(1, "Independiente del Valle", "Sangolquí",  "Banco Guayaquil",       52, 48, 20),
    MpEquipo(2, "Liga de Quito",           "Quito",      "Rodrigo Paz Delgado",   49, 41, 22),
    MpEquipo(3, "Barcelona SC",            "Guayaquil",  "Monumental",            45, 39, 27),
    MpEquipo(4, "Emelec",                  "Guayaquil",  "George Capwell",        40, 33, 29),
    MpEquipo(5, "Aucas",                   "Quito",      "Gonzalo Pozo Ripalda",  37, 30, 28),
    MpEquipo(6, "Universidad Católica",    "Quito",      "Olímpico Atahualpa",    35, 34, 31, enCopa = false),
    MpEquipo(7, "Deportivo Cuenca",        "Cuenca",     "Alejandro Serrano",     30, 25, 33, enCopa = false),
    MpEquipo(8, "El Nacional",             "Quito",      "Olímpico Atahualpa",    24, 21, 40, enCopa = false),
)
