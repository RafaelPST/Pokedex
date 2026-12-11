package com.example.pokedex.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pokedex.data.model.PokemonSummary
import com.example.pokedex.ui.common.EmptyView
import com.example.pokedex.ui.common.ErrorView
import com.example.pokedex.ui.common.LoadingView
import com.example.pokedex.ui.common.PokemonRow
import com.example.pokedex.ui.common.UiState
import com.example.pokedex.ui.common.capitalized

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onPokemonClick: (PokemonSummary) -> Unit,
    onBack: () -> Unit,
    viewModel: FavoritesViewModel = viewModel(factory = FavoritesViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favoritos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (val s = state) {
            is UiState.Loading -> LoadingView(modifier, "Carregando favoritos...")
            is UiState.Empty -> EmptyView(s.message, modifier)
            is UiState.Error -> ErrorView(s.message, onRetry = {}, modifier = modifier)
            is UiState.Success -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(s.data, key = { it.id }) { pokemon ->
                    PokemonRow(
                        pokemon = pokemon,
                        onClick = { onPokemonClick(pokemon) },
                        trailing = {
                            IconButton(onClick = { viewModel.remove(pokemon) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Remover ${pokemon.name.capitalized()}"
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
