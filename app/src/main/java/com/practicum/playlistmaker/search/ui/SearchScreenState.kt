package com.practicum.playlistmaker.search.ui

import com.practicum.playlistmaker.core.ui.TrackUi

sealed class SearchScreenState {
    object Start : SearchScreenState()
    object InProgress : SearchScreenState()
    class Successful(val trackList: List<TrackUi>) : SearchScreenState()
    object Empty : SearchScreenState()
    object Error : SearchScreenState()
    class History(val trackList: List<TrackUi>) : SearchScreenState()
}