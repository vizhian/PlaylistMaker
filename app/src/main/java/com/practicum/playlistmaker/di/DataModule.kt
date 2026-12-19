package com.practicum.playlistmaker.di

import android.content.Context
import android.content.SharedPreferences
import android.media.MediaPlayer
import com.google.gson.Gson
import com.practicum.playlistmaker.core.data.DarkThemeRepositoryImpl
import com.practicum.playlistmaker.core.data.NetworkClient
import com.practicum.playlistmaker.core.data.SharedPreferencesImpl
import com.practicum.playlistmaker.core.data.StorageClientBoolean
import com.practicum.playlistmaker.core.data.StorageClientString
import com.practicum.playlistmaker.core.domain.DarkThemeRepository
import com.practicum.playlistmaker.player.data.AudioPlayerImpl
import com.practicum.playlistmaker.player.domain.AudioPlayer
import com.practicum.playlistmaker.search.data.ItunesApi
import com.practicum.playlistmaker.search.data.RetrofitItunesImpl
import com.practicum.playlistmaker.search.data.SearchHistoryRepositoryImpl
import com.practicum.playlistmaker.search.data.SearchTrackRepositoryImpl
import com.practicum.playlistmaker.search.data.TrackDto
import com.practicum.playlistmaker.search.domain.SearchHistoryRepository
import com.practicum.playlistmaker.search.domain.SearchTrackRepository
import com.practicum.playlistmaker.sharing.data.ExternalNavigatorImpl
import com.practicum.playlistmaker.sharing.domain.ExternalNavigator
import org.koin.android.ext.koin.androidApplication
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import java.util.concurrent.Executor
import java.util.concurrent.Executors

val dataModule = module {

    //core
    single<DarkThemeRepository> { DarkThemeRepositoryImpl(get(named("App"))) }
    single<StorageClientBoolean>(named("App")) { SharedPreferencesImpl(get(named("App"))) }
    single<SharedPreferences>(named("App")) {
        androidApplication().getSharedPreferences("my_app_preferences", Context.MODE_PRIVATE)
    }

    //player
    factory<AudioPlayer> { AudioPlayerImpl(get()) }
    factory { MediaPlayer() }

    //search
    single<SearchTrackRepository> { SearchTrackRepositoryImpl(get()) }
    single<NetworkClient<List<TrackDto>>> { RetrofitItunesImpl(get()) }
    single<ItunesApi> {
        Retrofit.Builder()
            .baseUrl("https://itunes.apple.com/")
            .addConverterFactory(get())
            .build().create<ItunesApi>()
    }
    factory<Converter.Factory> { GsonConverterFactory.create(get()) }

    single<Executor> { Executors.newCachedThreadPool() }

    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get(named("Search")), get()) }
    single<StorageClientString>(named("Search")) {
        SharedPreferencesImpl(get(named("Search")))
    }
    single<SharedPreferences>(named("Search")) {
        androidApplication().getSharedPreferences("search_history_storage", Context.MODE_PRIVATE)
    }
    factory { Gson() }

    //sharing
    single<ExternalNavigator> {
        ExternalNavigatorImpl(androidApplication())
    }

}