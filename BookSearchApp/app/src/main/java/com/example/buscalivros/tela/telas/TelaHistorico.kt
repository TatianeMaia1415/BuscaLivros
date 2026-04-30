package com.example.buscalivros.tela.telas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.buscalivros.dados.local.RegistroBusca
import com.example.buscalivros.tela.ModeloTela
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaHistorico(modeloTela: ModeloTela) {
    val registros by modeloTela.historico.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Limpar histórico?") },
            text  = { Text("Os ${registros.size} registros salvos no banco serão apagados.") },
            confirmButton = {
                TextButton(onClick = {
                    modeloTela.limparHistorico()
                    mostrarDialogo = false
                }) { Text("Apagar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Histórico de buscas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${registros.size} registro(s) no banco local",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            if (registros.isNotEmpty()) {
                IconButton(onClick = { mostrarDialogo = true }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Apagar histórico",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (registros.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Nenhuma busca feita ainda",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(registros, key = { it.id }) { registro ->
                    CartaoRegistro(registro)
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun CartaoRegistro(registro: RegistroBusca) {
    val foiSucesso = registro.situacao == "SUCESSO"
    val cor = if (foiSucesso) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (foiSucesso) Icons.Default.CheckCircle else Icons.Default.Error,
                contentDescription = null,
                tint = cor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "\"${registro.termo}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                if (foiSucesso) {
                    Text(
                        text = "${registro.quantidadeResultados} resultado(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = cor
                    )
                } else {
                    Text(
                        text = registro.mensagemErro ?: "Erro desconhecido",
                        style = MaterialTheme.typography.bodySmall,
                        color = cor
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatarData(registro.momento),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

private fun formatarData(millis: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("pt", "BR"))
    return formato.format(Date(millis))
}
