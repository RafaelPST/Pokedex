package com.example.pokedex.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pokedex.data.model.PokemonDetail
import com.example.pokedex.ui.common.ErrorView
import com.example.pokedex.ui.common.LoadingView
import com.example.pokedex.ui.common.UiState
import com.example.pokedex.ui.common.capitalized
import com.example.pokedex.ui.common.pokedexNumber
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    pokemonId: Int,
    pokemonName: String,
    onBack: () -> Unit,
    viewModel: PokemonDetailViewModel = viewModel(
        key = "detail-$pokemonId",
        factory = PokemonDetailViewModel.factory(pokemonId)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pokemonName.capitalized()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (state is UiState.Success) {
                        IconButton(onClick = viewModel::toggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (val s = state) {
            is UiState.Loading -> LoadingView(modifier, "Carregando detalhes...")
            is UiState.Error -> ErrorView(s.message, onRetry = viewModel::load, modifier = modifier)
            is UiState.Empty -> ErrorView(s.message, onRetry = viewModel::load, modifier = modifier)
            is UiState.Success -> DetailContent(s.data, modifier)
        }
    }
}

@Composable
private fun DetailContent(pokemon: PokemonDetail, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = pokemon.imageUrl,
            contentDescription = pokemon.name.capitalized(),
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        Spacer(Modifier.height(12.dp))
        Text(pokemon.id.pokedexNumber(), color = MaterialTheme.colorScheme.outline)
        Text(
            pokemon.name.capitalized(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        if (pokemon.types.isEmpty()) {
            Text("Tipo não informado", color = MaterialTheme.colorScheme.outline)
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pokemon.types) { type -> TypeChip(type) }
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                InfoItem("Altura", pokemon.heightMeters?.let { String.format(Locale("pt", "BR"), "%.1f m", it) })
                InfoItem("Peso", pokemon.weightKg?.let { String.format(Locale("pt", "BR"), "%.1f kg", it) })
                InfoItem("Exp. base", pokemon.baseExperience?.toString())
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Atributos base",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        pokemon.stats.forEach { stat ->
            StatBar(label = statLabel(stat.name), value = stat.value)
        }
    }
}

@Composable
private fun TypeChip(type: String) {
    Text(
        text = type.capitalized(),
        color = Color.White,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(typeColor(type))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

@Composable
private fun InfoItem(label: String, value: String?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value ?: "—", style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun StatBar(label: String, value: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.width(90.dp), style = MaterialTheme.typography.bodyMedium)
        Text(value.toString(), modifier = Modifier.width(40.dp), fontWeight = FontWeight.Bold)
        LinearProgressIndicator(
            progress = { (value / 255f).coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

private fun statLabel(apiName: String): String = when (apiName) {
    "hp" -> "HP"
    "attack" -> "Ataque"
    "defense" -> "Defesa"
    "special-attack" -> "Atq. Esp."
    "special-defense" -> "Def. Esp."
    "speed" -> "Velocidade"
    else -> apiName.capitalized()
}

private fun typeColor(type: String): Color = when (type) {
    "fire" -> Color(0xFFE25822)
    "water" -> Color(0xFF3B82F6)
    "grass" -> Color(0xFF16A34A)
    "electric" -> Color(0xFFCA8A04)
    "psychic" -> Color(0xFFDB2777)
    "ice" -> Color(0xFF0891B2)
    "dragon" -> Color(0xFF6D28D9)
    "dark" -> Color(0xFF44403C)
    "fairy" -> Color(0xFFDB5C9E)
    "fighting" -> Color(0xFFB91C1C)
    "poison" -> Color(0xFF9333EA)
    "ground" -> Color(0xFFA16207)
    "flying" -> Color(0xFF6366F1)
    "bug" -> Color(0xFF65A30D)
    "rock" -> Color(0xFF78716C)
    "ghost" -> Color(0xFF5B21B6)
    "steel" -> Color(0xFF64748B)
    else -> Color(0xFF6B7280)
}
