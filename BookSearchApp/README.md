# 📚 Busca Livros

App Android que busca livros na [Open Library API](https://openlibrary.org/dev/docs/api) e salva um registro de cada busca no banco local com Room.

## O que o app faz

- Busca livros por título, autor ou assunto usando a API pública da Open Library
- Mostra os resultados em lista com título, autor e ano de publicação
- Salva cada busca feita no banco de dados local (com situação: sucesso ou erro)
- O histórico fica salvo mesmo depois de fechar o app e pode ser apagado

## Tecnologias usadas

| Para quê | O que usa |
|---|---|
| Telas | Jetpack Compose + Material 3 |
| Navegação entre telas | Navigation Compose |
| Chamadas à API | Retrofit 2 + OkHttp + Gson |
| Banco local | Android Room |
| Código assíncrono | Kotlin Coroutines + Flow |
| Organização do código | MVVM + Repositório |

## Como o código está organizado

```
TelaInicial.kt                        ← ponto de entrada + navegação
dados/
  remoto/
    ApiLivros.kt                      ← interface do Retrofit
    RespostaLivro.kt                  ← modelos da API
  local/
    BancoDados.kt                     ← banco Room
    DaoRegistro.kt                    ← queries do banco
    RegistroBusca.kt                  ← tabela de registros
  repositorio/
    Repositorio.kt                    ← une API e banco
tela/
  ModeloTela.kt                       ← lógica + estados da tela
  telas/
    TelaBusca.kt                      ← tela de busca
    TelaHistorico.kt                  ← tela de histórico
```

## Como rodar

**Pré-requisitos:** Android Studio Hedgehog ou mais novo, JDK 11, Android SDK 26+

```bash
git clone https://github.com/SEU_USUARIO/BuscaLivros.git
cd BuscaLivros
```

Abra no Android Studio com `File → Open`, espere o Gradle terminar e rode em um emulador ou celular com Android 8+.

O app precisa de internet para funcionar.

## API usada

**Open Library** — gratuita e sem precisar de chave.

`GET https://openlibrary.org/search.json?q=kotlin&limit=20`

## Banco de dados (Room)

Tabela `registro_busca`:

| Campo | Tipo | O que guarda |
|---|---|---|
| `id` | INTEGER | gerado automaticamente |
| `termo` | TEXT | o que foi buscado |
| `quantidadeResultados` | INTEGER | quantos livros vieram |
| `situacao` | TEXT | "SUCESSO" ou "ERRO" |
| `mensagemErro` | TEXT? | mensagem de erro se falhou |
| `momento` | INTEGER | data e hora da busca |
