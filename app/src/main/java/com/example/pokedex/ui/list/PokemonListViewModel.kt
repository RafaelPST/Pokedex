package com.example.pokedex.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pokedex.PokedexApp
import com.example.pokedex.data.model.PokemonSummary
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.common.UiState
import com.example.pokedex.ui.common.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonListUiState(
    val query: String = "",
    val content: UiState<List<PokemonSummary>> = UiState.Loading
)

class PokemonListViewModel(
    private val repository: PokemonRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PokemonListUiState())
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    private var allPokemon: List<PokemonSummary>? = null
    private var loadJob: Job? = null

    init {
        loadPokemon()
    }

    fun loadPokemon() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(content = UiState.Loading) }
            try {
                allPokemon = repository.getPokemonList()
                applyFilter()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(content = UiState.Error(e.toUserMessage())) }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        if (allPokemon != null) applyFilter()
    }

    private fun applyFilter() {
        val list = allPokemon.orEmpty()
        val query = _uiState.value.query.trim()
        val filtered = if (query.isEmpty()) {
            list
        } else {
            list.filter { it.name.contains(query, ignoreCase = true) || it.id.toString() == query }
        }
        val content = when {
            filtered.isNotEmpty() -> UiState.Success(filtered)
            query.isNotEmpty() -> UiState.Empty("Nenhum Pokémon encontrado para \"$query\".")
            else -> UiState.Empty("A Pokédex está vazia.")
        }
        _uiState.update { it.copy(content = content) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PokedexApp
                PokemonListViewModel(app.container.pokemonRepository)
            }
        }
    }
}
