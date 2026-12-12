package com.practicum.playlistmaker.creator

import android.content.Context
import android.media.MediaPlayer
import com.practicum.playlistmaker.player.data.AudioPlayerImpl
import com.practicum.playlistmaker.search.data.RetrofitItunesImpl
import com.practicum.playlistmaker.core.data.DarkThemeRepositoryImpl
import com.practicum.playlistmaker.search.data.SearchHistoryRepositoryImpl
import com.practicum.playlistmaker.search.data.SearchTrackRepositoryImpl
import com.practicum.playlistmaker.core.data.SharedPreferencesImpl
import com.practicum.playlistmaker.player.domain.AudioPlayerInteractor
import com.practicum.playlistmaker.core.domain.DarkThemeInteractor
import com.practicum.playlistmaker.search.domain.SearchHistoryInteractor
import com.practicum.playlistmaker.search.domain.SearchTrackUseCase
import com.practicum.playlistmaker.player.domain.AudioPlayerInteractorImpl
import com.practicum.playlistmaker.core.domain.DarkThemeInteractorImpl
import com.practicum.playlistmaker.player.domain.AudioPlayer
import com.practicum.playlistmaker.search.domain.SearchHistoryInteractorImpl
import com.practicum.playlistmaker.search.domain.SearchTrackUseCaseImpl
import com.practicum.playlistmaker.sharing.data.ExternalNavigatorImpl
import com.practicum.playlistmaker.sharing.domain.SharingInteractor
import com.practicum.playlistmaker.sharing.domain.SharingInteractorImpl
import java.util.concurrent.Executor
import java.util.concurrent.Executors

object Creator {
    private const val PREFS_APP_NAME = "my_app_preferences"
    private const val PREFS_HISTORY_NAME = "search_history_storage"
    private const val SEARCH_URL = "https://itunes.apple.com/"

    private lateinit var appContext: Context
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private fun requireContext(): Context {
        check(::appContext.isInitialized) { "Creator.init() must be called in Application.onCreate()" }
        return appContext
    }

    val darkThemeInteractor: DarkThemeInteractor by lazy {
        DarkThemeInteractorImpl(
            DarkThemeRepositoryImpl(
                SharedPreferencesImpl(
                    requireContext(),
                    PREFS_APP_NAME
                )
            )
        )
    }

    val themeApplier by lazy { ThemeApplier() }

    val searchHistoryInteractor: SearchHistoryInteractor by lazy {
        SearchHistoryInteractorImpl(
            SearchHistoryRepositoryImpl(
                SharedPreferencesImpl(requireContext(), PREFS_HISTORY_NAME)
            )
        )
    }

    private val executor: Executor by lazy { Executors.newCachedThreadPool() }

    val searchTrackUseCase: SearchTrackUseCase by lazy {
        SearchTrackUseCaseImpl(SearchTrackRepositoryImpl(RetrofitItunesImpl(SEARCH_URL)), executor)
    }

    val sharingInteractor: SharingInteractor by lazy {
        SharingInteractorImpl(
            ExternalNavigatorImpl(
                requireContext()
            )
        )
    }

    fun provideAudioPlayerInteractor(): AudioPlayerInteractor =
        AudioPlayerInteractorImpl(provideAudioPlayer())

    private fun provideAudioPlayer(): AudioPlayer = AudioPlayerImpl(MediaPlayer())

}