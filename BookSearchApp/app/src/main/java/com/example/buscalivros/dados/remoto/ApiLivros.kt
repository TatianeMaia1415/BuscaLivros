package com.example.buscalivros.dados.remoto

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiLivros {

    @GET("search.json")
    suspend fun buscarLivros(
        @Query("q")      termo: String,
        @Query("limit")  limite: Int = 20,
        @Query("fields") campos: String = "key,title,author_name,first_publish_year,cover_i"
    ): RespostaBusca

    companion object {
        private const val URL_BASE = "https://openlibrary.org/"

        fun criar(): ApiLivros {
            val log = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val cliente = OkHttpClient.Builder()
                .addInterceptor(log)
                .build()

            return Retrofit.Builder()
                .baseUrl(URL_BASE)
                .client(cliente)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiLivros::class.java)
        }
    }
}
