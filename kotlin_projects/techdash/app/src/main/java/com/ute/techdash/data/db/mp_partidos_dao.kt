// mp página 19 — Consultas de partidos de la LigaPro
package com.ute.techdash.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MpPartidosDao {

    @Query("SELECT * FROM mp_partidos ORDER BY fecha DESC, creadoEn DESC")
    fun todos(): Flow<List<MpPartidoEntity>>

    @Query("SELECT * FROM mp_partidos WHERE jugado = :jugado ORDER BY fecha DESC")
    fun porEstado(jugado: Boolean): Flow<List<MpPartidoEntity>>

    @Query("SELECT * FROM mp_partidos WHERE local LIKE '%' || :equipo || '%' OR visitante LIKE '%' || :equipo || '%'")
    fun buscarEquipo(equipo: String): Flow<List<MpPartidoEntity>>

    @Query("SELECT COALESCE(SUM(golesLocal + golesVisitante), 0) FROM mp_partidos WHERE jugado = 1")
    fun totalGoles(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(partido: MpPartidoEntity): Long

    @Query("UPDATE mp_partidos SET golesLocal = :gl, golesVisitante = :gv, jugado = 1 WHERE id = :id")
    suspend fun registrarResultado(id: Int, gl: Int, gv: Int)

    @Delete
    suspend fun eliminar(partido: MpPartidoEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarEquipos(equipos: List<MpEquipoEntity>)
}
