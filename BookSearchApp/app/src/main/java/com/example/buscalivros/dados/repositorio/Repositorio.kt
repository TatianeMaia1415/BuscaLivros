package com.example.buscalivros.dados.repositorio

import com.example.buscalivros.dados.local.DaoRegistro
import com.example.buscalivros.dados.local.RegistroBusca
import com.example.buscalivros.dados.remoto.ApiLivros
import com.example.buscalivros.dados.remoto.DadosLivro
import kotlinx.coroutines.flow.Flow

class Repositorio(
    private val api: ApiLivros,
    private val dao: DaoRegistro
) {

    val historico: Flow<List<RegistroBusca>> = dao.listarTodos()

    suspend fun buscarLivros(termo: String): Result<List<DadosLivro>> {
        return try {
            val resposta = api.buscarLivros(termo)
            val livros = resposta.livros

            dao.inserir(
                RegistroBusca(
                    termo = termo,
                    quantidadeResultados = livros.size,
                    situacao = "SUCESSO"
                )
            )

            Result.success(livros)
        } catch (e: Exception) {
            dao.inserir(
                RegistroBusca(
                    termo = termo,
                    quantidadeResultados = 0,
                    situacao = "ERRO",
                    mensagemErro = e.message ?: "Erro desconhecido"
                )
            )

            Result.failure(e)
        }
    }

    suspend fun limparHistorico() = dao.apagarTudo()
}
