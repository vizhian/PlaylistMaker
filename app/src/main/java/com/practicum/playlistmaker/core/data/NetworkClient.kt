package com.practicum.playlistmaker.core.data

interface NetworkClient <T> {
    fun getByString(string: String): NetworkClientResponse<T>
}