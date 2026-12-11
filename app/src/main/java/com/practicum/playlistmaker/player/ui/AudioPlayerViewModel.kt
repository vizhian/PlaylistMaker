package com.practicum.playlistmaker.player.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import com.practicum.playlistmaker.core.ui.SingleLiveEvent
import com.practicum.playlistmaker.core.ui.TrackUi
import com.practicum.playlistmaker.player.domain.AudioPlayerInteractor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.time.Duration.Companion.milliseconds

class AudioPlayerViewModel(
    initTrack: TrackUi,
    private val audioPlayerInteractor: AudioPlayerInteractor
) : ViewModel() {

    companion object {
        private val DELAY_UPDATE_CURRENT_POSITION = 200.milliseconds
        private const val DEFAULT_CURRENT_POSITION = "00:00"

        fun getFactory(
            track: TrackUi,
            audioPlayer: AudioPlayerInteractor
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AudioPlayerViewModel(track, audioPlayer)
            }
        }
    }

    private val _track = MutableLiveData<TrackUi>(initTrack)
    val track: LiveData<TrackUi> get() = _track

    private val _state = MutableLiveData(AudioPlayerUiState.NotReady)
    val state: LiveData<AudioPlayerUiState> get() = _state

    private val _message = SingleLiveEvent<String>()
    val message: LiveData<String> get() = _message

    private val _currentPosition =
        MutableLiveData(DEFAULT_CURRENT_POSITION)
    val currentPosition: LiveData<String> get() = _currentPosition

    private var jobUpdateCurrentPosition: Job? = null

    init {
        audioPlayerInteractor.preparePlayer(
            url = initTrack.previewUrl,
            readyListener = {
                _state.postValue(AudioPlayerUiState.Stopped)
            },
            errorListener =
                { what, extra ->
                    _state.postValue(AudioPlayerUiState.NotReady)
                    _message.postValue("Error media player, what $what, extra $extra")
                },
        )
    }

    private val simpleDateFormat by lazy {
        SimpleDateFormat("mm:ss", Locale.ROOT).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    fun playback() {
        when (state.value) {
            AudioPlayerUiState.Playing -> pause()
            AudioPlayerUiState.Stopped -> play()
            AudioPlayerUiState.NotReady -> return
            null -> return
        }
    }

    fun play() {
        if (audioPlayerInteractor.play()) {
            _state.value = AudioPlayerUiState.Playing
            startUpdateCurrentPosition()
        }
    }

    fun pause() {
        if (audioPlayerInteractor.pause()) {
            _state.value = AudioPlayerUiState.Stopped
            stopUpdateCurrentPosition()
        }
    }

    override fun onCleared() {
        audioPlayerInteractor.releasePlayer()
    }

    fun startUpdateCurrentPosition() {
        stopUpdateCurrentPosition()
        jobUpdateCurrentPosition = viewModelScope.launch {
            while (state.value == AudioPlayerUiState.Playing) {
                val currentMs = audioPlayerInteractor.getCurrentPosition()
                if (currentMs < 0) break
                _currentPosition.value = formatCurrentPosition(currentMs)
                delay(DELAY_UPDATE_CURRENT_POSITION)
            }
        }
    }

    private fun formatCurrentPosition(currentMs: Int): String {
        return simpleDateFormat.format(Date(currentMs.toLong()))
    }

    fun stopUpdateCurrentPosition() {
        jobUpdateCurrentPosition?.cancel()
        jobUpdateCurrentPosition = null
    }
}