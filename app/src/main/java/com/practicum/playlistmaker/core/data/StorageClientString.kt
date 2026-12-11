package com.practicum.playlistmaker.core.data

interface StorageClientString {
    fun getString(key: String): String
    fun putString(key: String, value: String)
}