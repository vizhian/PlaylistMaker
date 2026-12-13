package com.practicum.playlistmaker.player.domain

class AudioPlayerInteractorImpl(val audioPlayer: AudioPlayer) : AudioPlayerInteractor {

    override fun preparePlayer(
        url: String,
        readyListener: () -> Unit,
        errorListener: (what: Int, extra: Int) -> Unit,
    ) {
        audioPlayer.preparePlayer(url, readyListener, errorListener)
    }

    override fun play() = audioPlayer.play()
    override fun pause() = audioPlayer.pause()
    override fun releasePlayer() = audioPlayer.releasePlayer()
    override fun getCurrentPosition() = audioPlayer.getCurrentPosition()
}