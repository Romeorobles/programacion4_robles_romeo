// mp página 19 — Repositorio de partidos: el ViewModel no conoce Room
package com.ute.techdash.data.db

import kotlinx.coroutines.flow.Flow

class MpPartidosRepository(private val dao: MpPartidosDao) {

    val todos:      Flow<List<MpPartidoEntity>> = dao.todos()
    val porJugar:   Flow<List<MpPartidoEntity>> = dao.porEstado(false)
    val jugados:    Flow<List<MpPartidoEntity>> = dao.porEstado(true)
    val totalGoles: Flow<Int>                   = dao.totalGoles()

    fun buscar(equipo: String) = dao.buscarEquipo(equipo)

    suspend fun programar(local: String, visitante: String, fecha: Int) =
        dao.insertar(MpPartidoEntity(local = local, visitante = visitante, fecha = fecha))

    suspend fun resultado(partido: MpPartidoEntity, gl: Int, gv: Int) =
        dao.registrarResultado(partido.id, gl, gv)

    suspend fun restaurar(partido: MpPartidoEntity) = dao.insertar(partido)

    suspend fun eliminar(partido: MpPartidoEntity) = dao.eliminar(partido)
}
