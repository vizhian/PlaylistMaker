package com.practicum.playlistmaker.di

import com.practicum.playlistmaker.core.domain.DarkThemeInteractor
import com.practicum.playlistmaker.core.domain.DarkThemeInteractorImpl
import com.practicum.playlistmaker.player.domain.AudioPlayerInteractor
import com.practicum.playlistmaker.player.domain.AudioPlayerInteractorImpl
import com.practicum.playlistmaker.search.domain.SearchHistoryInteractor
import com.practicum.playlistmaker.search.domain.SearchHistoryInteractorImpl
import com.practicum.playlistmaker.search.domain.SearchTrackUseCase
import com.practicum.playlistmaker.search.domain.SearchTrackUseCaseImpl
import com.practicum.playlistmaker.sharing.domain.SharingInteractor
import com.practicum.playlistmaker.sharing.domain.SharingInteractorImpl
import org.koin.dsl.module

val domainModule = module {
    //core
    factory<DarkThemeInteractor> { DarkThemeInteractorImpl(get()) }

    //player
    factory<AudioPlayerInteractor> { AudioPlayerInteractorImpl(get()) }

    //search
    factory<SearchTrackUseCase> { SearchTrackUseCaseImpl(get(), get()) }
    factory<SearchHistoryInteractor> { SearchHistoryInteractorImpl(get()) }

    //sharing
    factory<SharingInteractor> { SharingInteractorImpl(get()) }
}