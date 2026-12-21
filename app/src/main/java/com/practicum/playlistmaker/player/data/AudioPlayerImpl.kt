package com.practicum.playlistmaker.player.data

import android.media.MediaPlayer
import com.practicum.playlistmaker.player.domain.AudioPlayer

class AudioPlayerImpl(private val player: MediaPlayer) : AudioPlayer {
    private var state = State.IDLE

    override fun preparePlayer(
        url: String,
        readyListener: () -> Unit,
        errorListener: (what: Int, extra: Int) -> Unit,
    ) {
        resetPlayer()
        state = State.PREPARING
        try {
            player.setDataSource(url)
        } catch (_: Exception) {
            resetPlayer()
            errorListener(0, 0)
            return
        }

        player.setOnPreparedListener {
            state = State.PREPARED
            readyListener()
        }

        player.setOnCompletionListener {
            state = State.PREPARED
            readyListener()
        }

        player.setOnErrorListener { _, what, extra ->
            resetPlayer()
            errorListener(what, extra)
            return@setOnErrorListener true
        }

        player.prepareAsync()
    }

    override fun play(): Boolean {
        if (state != State.PAUSED && state != State.PREPARED) return false
        player.start()
        state = State.PLAYING
        return true
    }

    override fun pause(): Boolean {
        if (state != State.PLAYING) return false
        player.pause()
        state = State.PAUSED
        return true
    }

    override fun resetPlayer() {
        if (state == State.IDLE) return
        state = State.IDLE
        player.reset()
    }

    override fun getCurrentPosition(): Int {
        if (state == State.IDLE || state == State.PREPARING) return -1
        return player.currentPosition
    }

    private enum class State {
        IDLE,
        PREPARING,
        PREPARED,
        PLAYING,
        PAUSED
    }
}