package com.practicum.playlistmaker.core.domain

interface DarkThemeRepository {
    fun getDarkTheme(): Boolean
    fun putDarkTheme(value: Boolean)
}