package com.practicum.playlistmaker.search.domain

import com.practicum.playlistmaker.core.domain.Track
import java.util.concurrent.Executor

class SearchTrackUseCaseImpl
    (
    private val searchRepository: SearchTrackRepository,
    private val executor: Executor
) : SearchTrackUseCase {

    override operator fun invoke(term: String, callback: (SearchResult<List<Track>>) -> Unit) {
        executor.execute {
            callback(searchRepository.searchTracks(term))
        }
    }
}
