package com.example.pokedex.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonListResponse(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<NamedResource> = emptyList()
)

@Serializable
data class NamedResource(
    val name: String,
    val url: String
)

@Serializable
data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val height: Int? = null,
    val weight: Int? = null,
    @SerialName("base_experience") val baseExperience: Int? = null,
    val types: List<TypeSlotDto> = emptyList(),
    val stats: List<StatDto> = emptyList(),
    val sprites: SpritesDto? = null
)

@Serializable
data class TypeSlotDto(
    val slot: Int,
    val type: NamedResource
)

@Serializable
data class StatDto(
    @SerialName("base_stat") val baseStat: Int,
    val stat: NamedResource
)

@Serializable
data class SpritesDto(
    @SerialName("front_default") val frontDefault: String? = null,
    val other: OtherSpritesDto? = null
)

@Serializable
data class OtherSpritesDto(
    @SerialName("official-artwork") val officialArtwork: ArtworkDto? = null
)

@Serializable
data class ArtworkDto(
    @SerialName("front_default") val frontDefault: String? = null
)
