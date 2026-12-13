package com.practicum.playlistmaker.player.domain

interface AudioPlayer {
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

