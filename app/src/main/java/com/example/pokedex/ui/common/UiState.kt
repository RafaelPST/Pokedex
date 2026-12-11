package com.example.pokedex.ui.common

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Empty(val message: String) : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
}

fun Throwable.toUserMessage(): String = when (this) {
    is CancellationException -> throw this
    is HttpException -> "O servidor respondeu com erro (código ${code()}). Tente novamente."
    is IOException -> "Não foi possível conectar. Verifique sua internet e tente novamente."
    is SerializationException -> "O servidor enviou uma resposta inesperada."
    else -> "Ocorreu um erro inesperado."
}

fun String.capitalized(): String = replaceFirstChar { it.titlecase() }

fun Int.pokedexNumber(): String = "#" + toString().padStart(3, '0')
