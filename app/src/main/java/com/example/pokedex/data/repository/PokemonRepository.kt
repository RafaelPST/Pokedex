package com.example.pokedex.data.repository

import com.example.pokedex.data.model.PokemonDetail
import com.example.pokedex.data.model.PokemonStat
import com.example.pokedex.data.model.PokemonSummary
import com.example.pokedex.data.remote.PokeApiService
import com.example.pokedex.data.remote.PokemonDetailDto

class PokemonRepository(private val api: PokeApiService) {
    suspend fun getPokemonList(limit: Int = 151): List<PokemonSummary> =
        api.getPokemonList(limit = limit).results.mapNotNull { resource ->
            val id = resource.url.trimEnd('/').substringAfterLast('/').toIntOrNull()
                ?: return@mapNotNull null
            PokemonSummary(id = id, name = resource.name, imageUrl = artworkUrl(id))
        }

    suspend fun getPokemonDetail(id: Int): PokemonDetail =
        api.getPokemonDetail(id).toDomain()

    private fun PokemonDetailDto.toDomain() = PokemonDetail(
        id = id,
        name = name,
        imageUrl = sprites?.other?.officialArtwork?.frontDefault ?: sprites?.frontDefault,
        heightMeters = height?.let { it / 10.0 },
        weightKg = weight?.let { it / 10.0 },
        baseExperience = baseExperience,
        types = types.sortedBy { it.slot }.map { it.type.name },
        stats = stats.map { PokemonStat(name = it.stat.name, value = it.baseStat) }
    )

    private fun artworkUrl(id: Int) =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}
