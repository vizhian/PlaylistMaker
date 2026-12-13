package com.practicum.playlistmaker.core.data

interface StorageClientBoolean {
    fun getBoolean(key: String): Boolean
    fun putBoolean(key: String, value: Boolean)
}