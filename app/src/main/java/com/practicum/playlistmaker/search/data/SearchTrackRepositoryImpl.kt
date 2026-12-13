package com.practicum.playlistmaker.search.data

import com.practicum.playlistmaker.core.data.NetworkClient
import com.practicum.playlistmaker.core.data.NetworkClientResponse
import com.practicum.playlistmaker.search.domain.SearchTrackRepository
import com.practicum.playlistmaker.search.domain.SearchResult
import com.practicum.playlistmaker.core.domain.Track

class SearchTrackRepositoryImpl(private val networkClient: NetworkClient<List<TrackDto>>) : SearchTrackRepository {

    override fun searchTracks(term: String): SearchResult<List<Track>> {
        when (val response = networkClient.getByString(term)) {
            is NetworkClientResponse.Error -> return SearchResult.Error
            is NetworkClientResponse.Success -> {
                val tracks = response.data.map {
                    dtoToTrack(it)
                }
                return SearchResult.Success(tracks)
            }
        }
    }

    private fun dtoToTrack(trackDto: TrackDto): Track {
        return Track(
            trackDto.trackId,
            trackDto.trackName,
            trackDto.artistName,
            trackDto.trackTimeMillis,
            trackDto.artworkUrl100,
            trackDto.collectionName,
            trackDto.releaseDate,
            trackDto.primaryGenreName,
            trackDto.country,
            trackDto.previewUrl
        )
    }
}