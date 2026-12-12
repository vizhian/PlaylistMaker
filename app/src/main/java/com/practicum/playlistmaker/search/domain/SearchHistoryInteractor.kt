package com.practicum.playlistmaker.search.domain

import com.practicum.playlistmaker.core.domain.Track
import kotlin.collections.List

interface SearchHistoryInteractor {
    val tracks: List<Track>
    fun addTrack(track: Track)
    fun clearAll()
}