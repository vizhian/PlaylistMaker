package com.practicum.playlistmaker.core.domain

interface DarkThemeInteractor {
    fun getDarkTheme(): Boolean
    fun putDarkTheme(value: Boolean)
}