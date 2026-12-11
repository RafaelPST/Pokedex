package com.example.pokedex.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokedex.PokedexApp
import com.example.pokedex.data.model.PokemonDetail
import com.example.pokedex.data.repository.FavoritesRepository
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.common.UiState
import com.example.pokedex.ui.common.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    private val pokemonId: Int,
    private val pokemonRepository: PokemonRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<PokemonDetail>>(UiState.Loading)
    val uiState: StateFlow<UiState<PokemonDetail>> = _uiState.asStateFlow()

    val isFavorite: StateFlow<Boolean> = favoritesRepository.favorites
        .map { list -> list.orEmpty().any { it.id == pokemonId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        viewModelScope.launch { favoritesRepository.loadIfNeeded() }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = try {
                UiState.Success(pokemonRepository.getPokemonDetail(pokemonId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }

    fun toggleFavorite() {
        val detail = (_uiState.value as? UiState.Success<PokemonDetail>)?.data ?: return
        viewModelScope.launch { favoritesRepository.toggle(detail.toSummary()) }
    }

    companion object {
        fun factory(pokemonId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PokedexApp
                PokemonDetailViewModel(
                    pokemonId = pokemonId,
                    pokemonRepository = app.container.pokemonRepository,
                    favoritesRepository = app.container.favoritesRepository
                )
            }
        }
    }
}
