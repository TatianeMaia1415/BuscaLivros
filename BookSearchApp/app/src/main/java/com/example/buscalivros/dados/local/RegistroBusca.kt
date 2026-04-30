package com.example.buscalivros.dados.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registro_busca")
data class RegistroBusca(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val termo: String,
    val quantidadeResultados: Int,
    val situacao: String,
    val mensagemErro: String? = null,
    val momento: Long = System.currentTimeMillis()
)
