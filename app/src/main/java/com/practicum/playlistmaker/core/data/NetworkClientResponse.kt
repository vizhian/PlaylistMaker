package com.practicum.playlistmaker.core.data

sealed interface NetworkClientResponse<out T> {
    class Success<T>(val data: T): NetworkClientResponse<T>
    class Error(val message: String? = null): NetworkClientResponse<Nothing>
}