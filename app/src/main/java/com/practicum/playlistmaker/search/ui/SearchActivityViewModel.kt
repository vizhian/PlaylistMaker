package com.practicum.playlistmaker.search.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.practicum.playlistmaker.core.ui.SingleLiveEvent
import com.practicum.playlistmaker.search.domain.SearchHistoryInteractor
import com.practicum.playlistmaker.search.domain.SearchTrackUseCase
import com.practicum.playlistmaker.search.domain.SearchResult
import com.practicum.playlistmaker.core.ui.TrackUi
import com.practicum.playlistmaker.core.ui.toUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SearchActivityViewModel(
    private val historyInteractor: SearchHistoryInteractor,
    private val searchTrackUseCase: SearchTrackUseCase
) : ViewModel() {

    companion object {
        fun getFactory(
            historyInteractor: SearchHistoryInteractor,
            searchInteractor: SearchTrackUseCase
        ): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer {
                    SearchActivityViewModel(historyInteractor, searchInteractor)
                }
            }
        }

        private val DELAY_DEBOUNCE = 500.milliseconds
        private val CLICK_THROTTLE_MS  = 500.milliseconds
    }

    private var searchJob: Job? = null
    private var throttleJob: Job? = null
    private var userActionId = 0

    private val _screenState = MutableLiveData<SearchScreenState>(SearchScreenState.Start)
    val screenState: LiveData<SearchScreenState> get() = _screenState
    private val _searchString = MutableLiveData("")
    val searchString: LiveData<String> get() = _searchString
    private val _openTrack = SingleLiveEvent<TrackUi>()
    val openTrack: LiveData<TrackUi> get() = _openTrack

    fun onSearchStringChanged(string: String) {

        if (string == _searchString.value && string.isNotEmpty()) return

        userActionId++

        _searchString.value = string

        stopSearchJob()

        if (string.isEmpty()) {
            if (historyInteractor.tracks.isNotEmpty()) {
                _screenState.value = SearchScreenState.History(historyInteractor.tracks.toUi())
            } else {
                _screenState.value = SearchScreenState.Start
            }
            return
        }

        startSearchJob()
    }

    fun onClickSearchButton() {

        userActionId++

        stopSearchJob()
        searchRequest()
    }

    private fun startSearchJob() {
        searchJob = viewModelScope.launch {
            delay(DELAY_DEBOUNCE)
            searchRequest()
        }
    }

    private fun stopSearchJob() {
        searchJob?.cancel()
        searchJob = null
    }

    private fun searchRequest() {

        val requestId = userActionId

        val searchString = searchString.value
        if (searchString.isNullOrEmpty()) {
            _screenState.value = SearchScreenState.Start
            return
        }

        _screenState.value = SearchScreenState.InProgress

        searchTrackUseCase(searchString) { searchResult ->
            if (requestId != userActionId) return@searchTrackUseCase
            when (searchResult) {
                is SearchResult.Error -> _screenState.postValue(SearchScreenState.Error)
                is SearchResult.Success -> {
                    if (searchResult.data.isEmpty()) {
                        _screenState.postValue(SearchScreenState.Empty)
                    } else {
                        _screenState.postValue(
                            SearchScreenState.Successful(searchResult.data.toUi())
                        )
                    }
                }
            }
        }
    }

    fun throttleOpenTrack(track: TrackUi) {
        if (throttleJob?.isActive == true) return

        userActionId++

        throttleJob = viewModelScope.launch {
            _openTrack.value = track
            historyInteractor.addTrack(track.toDomain())
            delay(CLICK_THROTTLE_MS)
        }
    }

    fun clearTrackHistory() {

        userActionId++

        historyInteractor.clearAll()
        _screenState.value = SearchScreenState.Start
    }
}

