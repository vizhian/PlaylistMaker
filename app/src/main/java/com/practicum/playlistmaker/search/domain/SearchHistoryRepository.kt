package com.practicum.playlistmaker.search.domain
import com.practicum.playlistmaker.core.domain.Track

interface SearchHistoryRepository {
    fun getTracks(): List<Track>
    fun putTracks(tracks: List<Track>)
}