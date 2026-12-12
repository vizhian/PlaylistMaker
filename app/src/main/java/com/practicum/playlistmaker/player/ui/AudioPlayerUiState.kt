package com.practicum.playlistmaker.player.ui

sealed interface AudioPlayerUiState {
    val currentPosition: String
    data class NotReady(override val currentPosition: String) : AudioPlayerUiState
    data class Playing(override val currentPosition: String) : AudioPlayerUiState
    data class Stopped(override val currentPosition: String) : AudioPlayerUiState
}
