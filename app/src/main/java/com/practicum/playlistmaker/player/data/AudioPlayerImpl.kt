package com.practicum.playlistmaker.player.data

import android.media.MediaPlayer
import com.practicum.playlistmaker.player.domain.AudioPlayer

class AudioPlayerImpl : AudioPlayer {
    private val player = MediaPlayer()
    private var state = State.DEFAULT

    override fun preparePlayer(
        url: String,
        readyListener: () -> Unit,
        errorListener: (what: Int, extra: Int) -> Unit,
    ) {
        if (state == State.RELEASED) return

        try {
            player.setDataSource(url)
        } catch (_: Exception) {
            state = State.RELEASED
            errorListener(0, 0)
            return
        }

        player.setOnPreparedListener {
            if (playerReleased()) return@setOnPreparedListener
            state = State.PREPARED
            readyListener()
        }

        player.setOnCompletionListener {
            if (playerReleased()) return@setOnCompletionListener
            state = State.PREPARED
            readyListener()
        }

        player.setOnErrorListener { _, what, extra ->
            if (playerReleased()) return@setOnErrorListener true
            releasePlayer()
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

    override fun releasePlayer() {
        if (state == State.RELEASED) return
        state = State.RELEASED
        player.release()
    }

    override fun getCurrentPosition(): Int {
        if (state == State.RELEASED) return -1
        return player.currentPosition
    }

    private fun playerReleased(): Boolean = state == State.RELEASED

    private enum class State {
        DEFAULT,
        PREPARED,
        PLAYING,
        PAUSED,
        RELEASED
    }
}