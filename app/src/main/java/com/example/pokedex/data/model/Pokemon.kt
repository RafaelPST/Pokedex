package com.example.pokedex.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PokemonSummary(
    val id: Int,
    val name: String,
    val imageUrl: String? = null
)

data class PokemonStat(
    val name: String,
    val value: Int
)

data class PokemonDetail(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val heightMeters: Double?,
    val weightKg: Double?,
    val baseExperience: Int?,
    val types: List<String>,
    val stats: List<PokemonStat>
) {
    fun toSummary() = PokemonSummary(id = id, name = name, imageUrl = imageUrl)
}
