package com.example.pokedex.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object PokemonListRoute : NavKey

@Serializable
data class PokemonDetailRoute(val id: Int, val name: String) : NavKey

@Serializable
data object FavoritesRoute : NavKey
