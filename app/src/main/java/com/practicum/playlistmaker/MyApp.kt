package com.practicum.playlistmaker

import android.app.Application
import com.practicum.playlistmaker.core.domain.DarkThemeInteractor
import com.practicum.playlistmaker.core.ui.ThemeApplier
import com.practicum.playlistmaker.di.dataModule
import com.practicum.playlistmaker.di.domainModule
import com.practicum.playlistmaker.di.uiModule
import org.koin.android.ext.android.getKoin
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin


class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MyApp)
            modules(dataModule, domainModule, uiModule)
        }
        val themeApplier: ThemeApplier = getKoin().get()
        val darkThemeInteractor: DarkThemeInteractor = getKoin().get()
        themeApplier.applyTheme(darkThemeInteractor.getDarkTheme())
    }
}