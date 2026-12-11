package com.practicum.playlistmaker.player.ui

import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.BundleCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.creator.Creator
import com.practicum.playlistmaker.core.ui.TrackUi
import com.practicum.playlistmaker.core.ui.initializeToolbar
import com.practicum.playlistmaker.databinding.ActivityAudioPlayerBinding

class AudioPlayerActivity : AppCompatActivity() {
    private val viewModel: AudioPlayerViewModel by viewModels {
        val track = intent.extras?.let {
            BundleCompat.getParcelable(it, TrackUi.EXTRA_TRACK, TrackUi::class.java)
        } ?: error("TrackUi is required")
        AudioPlayerViewModel.getFactory(
            track,
            Creator.provideAudioPlayerInteractor()
        )
    }
    private val dpRadiusTrackArt: RoundedCorners by lazy {
        RoundedCorners(
            TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                8f,
                resources.displayMetrics
            ).toInt()
        )
    }
    private lateinit var binding: ActivityAudioPlayerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityAudioPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.audio_player)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initializeToolbar(R.string.empty_string)

        binding.playButton.setOnClickListener {
            viewModel.playback()
        }

        viewModel.track.observe(this, ::initializeTrackElements)
        viewModel.state.observe(this, ::renderState)
        viewModel.currentPosition.observe(this) {
            binding.currentTrackTime.text = it
        }
        viewModel.message.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_LONG).show()
        }
    }

    override fun onPause() {
        super.onPause()
        if (!isChangingConfigurations) {
            viewModel.pause()
        }
    }

    private fun initializeTrackElements(track: TrackUi) {
        Glide.with(binding.trackArt)
            .load(track.artworkUrl512)
            .placeholder(R.drawable.track_placeholder)
            .transform(dpRadiusTrackArt)
            .into(binding.trackArt)

        binding.trackName.text = track.trackName
        binding.artistName.text = track.artistName

        initializeTrackInfoElement(binding.trackTime, binding.trackTimeValue, track.trackTime)
        initializeTrackInfoElement(
            binding.trackAlbum,
            binding.trackAlbumValue,
            track.collectionName
        )
        initializeTrackInfoElement(binding.trackYear, binding.trackYearValue, track.releaseYear)
        initializeTrackInfoElement(
            binding.trackGenre,
            binding.trackGenreValue,
            track.primaryGenreName
        )
        initializeTrackInfoElement(binding.trackCountry, binding.trackCountryValue, track.country)
    }

    private fun initializeTrackInfoElement(
        viewHeading: TextView,
        viewValue: TextView,
        value: String
    ) {
        if (value.isBlank()) {
            viewHeading.visibility = View.GONE
            viewValue.visibility = View.GONE
        } else {
            viewValue.text = value
        }
    }

    private fun renderState(state: AudioPlayerUiState) {
        when (state) {
            AudioPlayerUiState.NotReady -> {
                binding.playButton.isEnabled = false
                binding.playButton.setImageResource(R.drawable.ic_track_play_button)
            }

            AudioPlayerUiState.Playing -> {
                binding.playButton.isEnabled = true
                binding.playButton.setImageResource(R.drawable.ic_track_pause_button)
            }

            AudioPlayerUiState.Stopped -> {
                binding.playButton.isEnabled = true
                binding.playButton.setImageResource(R.drawable.ic_track_play_button)
            }
        }
    }
}

