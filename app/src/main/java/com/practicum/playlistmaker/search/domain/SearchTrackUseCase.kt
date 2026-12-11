package com.practicum.playlistmaker.search.domain

import com.practicum.playlistmaker.core.domain.Track

interface SearchTrackUseCase {
    operator fun invoke(term: String, callback: (SearchResult<List<Track>>) -> Unit)
}