package com.practicum.playlistmaker.core.domain

class DarkThemeInteractorImpl(private val repository: DarkThemeRepository): DarkThemeInteractor {
    override fun getDarkTheme(): Boolean {
        return repository.getDarkTheme()
    }
    override fun putDarkTheme(value: Boolean) {
        repository.putDarkTheme(value)
    }
}