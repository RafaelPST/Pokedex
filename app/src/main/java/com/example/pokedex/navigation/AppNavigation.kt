package com.example.pokedex.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.pokedex.ui.detail.PokemonDetailScreen
import com.example.pokedex.ui.favorites.FavoritesScreen
import com.example.pokedex.ui.list.PokemonListScreen

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(PokemonListRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<PokemonListRoute> {
                PokemonListScreen(
                    onPokemonClick = { backStack.add(PokemonDetailRoute(it.id, it.name)) },
                    onFavoritesClick = { backStack.add(FavoritesRoute) }
                )
            }
            entry<PokemonDetailRoute> { route ->
                PokemonDetailScreen(
                    pokemonId = route.id,
                    pokemonName = route.name,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
            entry<FavoritesRoute> {
                FavoritesScreen(
                    onPokemonClick = { backStack.add(PokemonDetailRoute(it.id, it.name)) },
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
