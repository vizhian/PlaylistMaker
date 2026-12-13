package com.practicum.playlistmaker.player.domain

interface AudioPlayerInteractor {
    fun preparePlayer(
        url: String,
        readyListener: () -> Unit,
        errorListener: (what: Int, extra: Int) -> Unit,
    )
    fun play(): Boolean
    fun pause(): Boolean
    fun releasePlayer()
    fun getCurrentPosition(): Int
}