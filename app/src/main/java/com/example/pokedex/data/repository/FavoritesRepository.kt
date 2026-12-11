package com.example.pokedex.data.repository

import android.content.SharedPreferences
import com.example.pokedex.data.model.PokemonSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class FavoritesRepository(
    private val prefs: SharedPreferences,
    private val json: Json
) {
    private val serializer = ListSerializer(PokemonSummary.serializer())
    private val mutex = Mutex()

    private val _favorites = MutableStateFlow<List<PokemonSummary>?>(null)
    val favorites: StateFlow<List<PokemonSummary>?> = _favorites.asStateFlow()

    suspend fun loadIfNeeded() {
        mutex.withLock {
            if (_favorites.value != null) return
            val raw: String? = withContext(Dispatchers.IO) { prefs.getString(KEY, null) }
            _favorites.value = raw?.let { decode(it) } ?: emptyList()
        }
    }

    suspend fun toggle(pokemon: PokemonSummary) {
        loadIfNeeded()
        mutex.withLock {
            val current = _favorites.value.orEmpty()
            val updated = if (current.any { it.id == pokemon.id }) {
                current.filterNot { it.id == pokemon.id }
            } else {
                current + pokemon
            }
            _favorites.value = updated
            val encoded = json.encodeToString(serializer, updated)
            withContext(Dispatchers.IO) {
                prefs.edit().putString(KEY, encoded).apply()
            }
        }
    }

    private fun decode(raw: String): List<PokemonSummary>? =
        try {
            json.decodeFromString(serializer, raw)
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }

    private companion object {
        const val KEY = "favorites_json"
    }
}
