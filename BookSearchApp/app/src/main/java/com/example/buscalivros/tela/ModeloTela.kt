package com.example.buscalivros.tela

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.buscalivros.dados.local.RegistroBusca
import com.example.buscalivros.dados.remoto.DadosLivro
import com.example.buscalivros.dados.repositorio.Repositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class EstadoTela {
    data object Parado   : EstadoTela()
    data object Carregando : EstadoTela()
    data class  Pronto(val livros: List<DadosLivro>) : EstadoTela()
    data class  Erro(val mensagem: String)            : EstadoTela()
}

class ModeloTela(
    private val repositorio: Repositorio
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoTela>(EstadoTela.Parado)
    val estado: StateFlow<EstadoTela> = _estado.asStateFlow()

    private val _termo = MutableStateFlow("")
    val termo: StateFlow<String> = _termo.asStateFlow()

    val historico: StateFlow<List<RegistroBusca>> = repositorio.historico
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun mudarTermo(novo: String) {
        _termo.value = novo
    }

    fun buscar() {
        val termoAtual = _termo.value.trim()
        if (termoAtual.isBlank()) return

        viewModelScope.launch {
            _estado.value = EstadoTela.Carregando

            repositorio.buscarLivros(termoAtual)
                .onSuccess { livros ->
                    _estado.value = if (livros.isEmpty())
                        EstadoTela.Erro("Nenhum livro encontrado para \"$termoAtual\"")
                    else
                        EstadoTela.Pronto(livros)
                }
                .onFailure { erro ->
                    _estado.value = EstadoTela.Erro(
                        erro.message ?: "Falha na conexão com a API"
                    )
                }
        }
    }

    fun limparHistorico() {
        viewModelScope.launch { repositorio.limparHistorico() }
    }

    class Fabrica(private val repositorio: Repositorio) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ModeloTela(repositorio) as T
        }
    }
}
