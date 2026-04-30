package com.example.buscalivros.dados.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RegistroBusca::class],
    version = 1,
    exportSchema = false
)
abstract class BancoDados : RoomDatabase() {

    abstract fun daoRegistro(): DaoRegistro

    companion object {
        @Volatile
        private var instancia: BancoDados? = null

        fun pegar(contexto: Context): BancoDados {
            return instancia ?: synchronized(this) {
                val novo = Room.databaseBuilder(
                    contexto.applicationContext,
                    BancoDados::class.java,
                    "banco_busca_livros"
                ).build()
                instancia = novo
                novo
            }
        }
    }
}
