// mp página 19 — Base de datos Room de la LigaPro (singleton, separada de app_database)
package com.ute.techdash.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MpPartidoEntity::class, MpEquipoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MpLigaProDatabase : RoomDatabase() {
    abstract fun partidosDao(): MpPartidosDao

    companion object {
        @Volatile private var INSTANCIA: MpLigaProDatabase? = null

        fun obtener(context: Context): MpLigaProDatabase =
            INSTANCIA ?: synchronized(this) {
                INSTANCIA ?: Room.databaseBuilder(
                    context.applicationContext,
                    MpLigaProDatabase::class.java,
                    "ligapro_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCIA = it }
            }
    }
}
