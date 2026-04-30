package com.example.buscalivros.dados.remoto

import com.google.gson.annotations.SerializedName

data class RespostaBusca(
    @SerializedName("numFound") val totalEncontrado: Int,
    @SerializedName("docs")     val livros: List<DadosLivro>
)

data class DadosLivro(
    @SerializedName("key")                val chave: String?,
    @SerializedName("title")              val titulo: String?,
    @SerializedName("author_name")        val nomeAutores: List<String>?,
    @SerializedName("first_publish_year") val anoPublicacao: Int?,
    @SerializedName("cover_i")            val idCapa: Int?
) {
    val autores: String get() = nomeAutores?.joinToString(", ") ?: "Autor desconhecido"
}
