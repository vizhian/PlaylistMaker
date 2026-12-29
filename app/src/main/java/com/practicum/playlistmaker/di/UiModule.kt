package com.practicum.playlistmaker.di

import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.core.ui.ThemeApplier
import com.practicum.playlistmaker.core.ui.TrackUi
import com.practicum.playlistmaker.medialibrary.ui.FavouritesViewModel
import com.practicum.playlistmaker.medialibrary.ui.PlaylistsViewModel
import com.practicum.playlistmaker.player.ui.AudioPlayerViewModel
import com.practicum.playlistmaker.search.ui.SearchActivityViewModel
import com.practicum.playlistmaker.settings.ui.SettingsViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module


val uiModule = module {
    //media library
    viewModel { FavouritesViewModel() }
    viewModel { PlaylistsViewModel() }

    //player
    viewModel { (track: TrackUi) -> AudioPlayerViewModel(track, get()) }

    //search
    viewModel { SearchActivityViewModel(get(), get()) }

    //settings
    viewModel {
        SettingsViewModel(
            get(),
            get(),
            get(),
            androidApplication().getString(R.string.error_start_activity)
        )
    }
    single { ThemeApplier() }
}