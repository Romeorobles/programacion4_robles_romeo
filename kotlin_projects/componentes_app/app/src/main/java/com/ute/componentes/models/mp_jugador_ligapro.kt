package com.ute.componentes.models

// mp página 12 — modelo de jugador de la LigaPro
data class MpJugador(
    val id:       Int,
    val nombre:   String,
    val equipo:   String,
    val posicion: String,
    val goles:    Int,
    val titular:  Boolean = false
)

val mpJugadoresLigaPro = listOf(
    MpJugador(1, "Andrés Quiñónez", "Barcelona SC",            "Delantero",       14, titular = true),
    MpJugador(2, "Kevin Arroyo",    "Emelec",                  "Mediocampista",    6),
    MpJugador(3, "Bryan Cabezas",   "Liga de Quito",           "Delantero",       11, titular = true),
    MpJugador(4, "Jhon Mina",       "Independiente del Valle", "Defensa",          2),
    MpJugador(5, "Carlos Preciado", "Aucas",                   "Mediocampista",    5),
    MpJugador(6, "Luis Caicedo",    "Universidad Católica",    "Delantero",        9),
    MpJugador(7, "Diego Vera",      "Deportivo Cuenca",        "Arquero",          0, titular = true),
    MpJugador(8, "Joao Ortiz",      "El Nacional",             "Defensa",          1),
)
