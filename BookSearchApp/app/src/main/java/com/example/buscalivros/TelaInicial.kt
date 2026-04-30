package com.example.buscalivros

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.buscalivros.dados.local.BancoDados
import com.example.buscalivros.dados.remoto.ApiLivros
import com.example.buscalivros.dados.repositorio.Repositorio
import com.example.buscalivros.tela.ModeloTela
import com.example.buscalivros.tela.telas.TelaBusca
import com.example.buscalivros.tela.telas.TelaHistorico

sealed class Pagina(val rota: String, val nome: String, val icone: ImageVector) {
    object Busca     : Pagina("busca",     "Buscar",    Icons.Default.Search)
    object Historico : Pagina("historico", "Histórico", Icons.Default.History)
}

val paginas = listOf(Pagina.Busca, Pagina.Historico)

class TelaInicial : ComponentActivity() {

    private val api by lazy { ApiLivros.criar() }
    private val banco by lazy { BancoDados.pegar(this) }
    private val repositorio by lazy { Repositorio(api, banco.daoRegistro()) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                AplicativoBuscaLivros(repositorio)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AplicativoBuscaLivros(repositorio: Repositorio) {
    val navController = rememberNavController()
    val modeloTela: ModeloTela = viewModel(
        factory = ModeloTela.Fabrica(repositorio)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📚 Busca Livros") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                val entrada by navController.currentBackStackEntryAsState()
                val destinoAtual = entrada?.destination

                paginas.forEach { pagina ->
                    NavigationBarItem(
                        icon     = { Icon(pagina.icone, contentDescription = pagina.nome) },
                        label    = { Text(pagina.nome) },
                        selected = destinoAtual?.hierarchy?.any { it.route == pagina.rota } == true,
                        onClick  = {
                            navController.navigate(pagina.rota) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingInterno ->
        NavHost(
            navController    = navController,
            startDestination = Pagina.Busca.rota,
            modifier         = Modifier.padding(paddingInterno)
        ) {
            composable(Pagina.Busca.rota)     { TelaBusca(modeloTela) }
            composable(Pagina.Historico.rota) { TelaHistorico(modeloTela) }
        }
    }
}
