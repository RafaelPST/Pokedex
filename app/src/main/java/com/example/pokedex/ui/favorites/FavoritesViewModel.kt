package com.example.pokedex.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokedex.PokedexApp
import com.example.pokedex.data.model.PokemonSummary
import com.example.pokedex.data.repository.FavoritesRepository
import com.example.pokedex.ui.common.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: FavoritesRepository
) : ViewModel() {
    val uiState: StateFlow<UiState<List<PokemonSummary>>> = repository.favorites
        .map { favorites ->
            when {
                favorites == null -> UiState.Loading
                favorites.isEmpty() -> UiState.Empty(
                    "Você ainda não tem favoritos.\nToque no coração na tela de um Pokémon para salvá-lo aqui."
                )
                else -> UiState.Success(favorites.sortedBy { it.id })
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    init {
        viewModelScope.launch { repository.loadIfNeeded() }
    }

    fun remove(pokemon: PokemonSummary) {
        viewModelScope.launch { repository.toggle(pokemon) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PokedexApp
                FavoritesViewModel(app.container.favoritesRepository)
            }
        }
    }
}
