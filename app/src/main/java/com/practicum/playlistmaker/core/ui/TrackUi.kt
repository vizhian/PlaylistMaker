package com.practicum.playlistmaker.core.ui

import android.os.Parcelable
import com.practicum.playlistmaker.core.domain.Track
import kotlinx.parcelize.Parcelize
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

@Parcelize
data class TrackUi(
    val trackId: String,
    val trackName: String,
    val artistName: String,
    val trackTimeMillis: Int,
    val artworkUrl100: String,
    val collectionName: String,
    val releaseDate: String,
    val primaryGenreName: String,
    val country: String,
    val previewUrl: String,
    val trackTime: String = formatIntToMMSS(trackTimeMillis),
    val releaseYear: String = parseReleaseYear(releaseDate),
    val artworkUrl512: String = formatArtworkUrl512(artworkUrl100)
) : Parcelable {
    companion object {
        private val timeFormatter = SimpleDateFormat("mm:ss", Locale.getDefault())
        fun formatIntToMMSS(trackTimeMillis: Int): String {
            synchronized(timeFormatter) {
                return timeFormatter.format(trackTimeMillis)
            }
        }

        fun parseReleaseYear(date: String) = runCatching {
            Instant.parse(date).atZone(ZoneId.of("UTC")).year.toString()
        }.getOrDefault("")

        fun formatArtworkUrl512(artworkUrl: String) = artworkUrl.substringBeforeLast("/") + "/" +
                artworkUrl.substringAfterLast("/").replace("100x100bb", "512x512bb")

        const val EXTRA_TRACK = "track"
    }

    fun toDomain(): Track {
        return Track(
            trackId = trackId,
            trackName = trackName,
            artistName = artistName,
            trackTimeMillis = trackTimeMillis,
            artworkUrl100 = artworkUrl100,
            collectionName = collectionName,
            releaseDate = releaseDate,
            primaryGenreName = primaryGenreName,
            country = country,
            previewUrl = previewUrl
        )
    }
}

fun Track.toUi(): TrackUi = TrackUi(
    trackId = trackId,
    trackName = trackName,
    artistName = artistName,
    trackTimeMillis = trackTimeMillis,
    artworkUrl100 = artworkUrl100,
    collectionName = collectionName,
    releaseDate = releaseDate,
    primaryGenreName = primaryGenreName,
    country = country,
    previewUrl = previewUrl
)

fun List<Track>.toUi(): List<TrackUi> = map { it.toUi() }
fun List<TrackUi>.toDomain(): List<Track> = map { it.toDomain() }