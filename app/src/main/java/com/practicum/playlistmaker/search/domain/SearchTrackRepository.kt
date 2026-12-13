package com.practicum.playlistmaker.search.domain

import com.practicum.playlistmaker.core.domain.Track

interface SearchTrackRepository {
    fun searchTracks(term: String): SearchResult<List<Track>>
}