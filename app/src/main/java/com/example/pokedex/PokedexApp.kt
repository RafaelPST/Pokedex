package com.example.pokedex

import android.app.Application
import android.content.Context
import com.example.pokedex.data.remote.PokeApiService
import com.example.pokedex.data.repository.FavoritesRepository
import com.example.pokedex.data.repository.PokemonRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class PokedexApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(context: Context) {
    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://pokeapi.co/api/v2/")
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val api: PokeApiService = retrofit.create(PokeApiService::class.java)

    val pokemonRepository = PokemonRepository(api)

    val favoritesRepository = FavoritesRepository(
        prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE),
        json = json
    )
}
