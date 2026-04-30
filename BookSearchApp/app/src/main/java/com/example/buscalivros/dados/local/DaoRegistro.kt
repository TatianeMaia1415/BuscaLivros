package com.example.buscalivros.dados.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DaoRegistro {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(registro: RegistroBusca)

    @Query("SELECT * FROM registro_busca ORDER BY momento DESC")
    fun listarTodos(): Flow<List<RegistroBusca>>

    @Query("DELETE FROM registro_busca")
    suspend fun apagarTudo()
}
