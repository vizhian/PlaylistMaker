package com.practicum.playlistmaker.settings.ui

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.practicum.playlistmaker.core.domain.DarkThemeInteractor
import com.practicum.playlistmaker.core.ui.SingleLiveEvent
import com.practicum.playlistmaker.creator.ThemeApplier
import com.practicum.playlistmaker.sharing.domain.SharingInteractor
import com.practicum.playlistmaker.R

class SettingsViewModel(
    private val sharingInteractor: SharingInteractor,
    private val darkThemeInteractor: DarkThemeInteractor,
    private val themeApplier: ThemeApplier,
    private val errorText: String
) : ViewModel() {
    companion object {
        fun getFactory(
            sharingInteractor: SharingInteractor,
            darkThemeInteractor: DarkThemeInteractor,
            themeApplier: ThemeApplier
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    sharingInteractor,
                    darkThemeInteractor,
                    themeApplier,
                    (this[APPLICATION_KEY] as Application).getString(R.string.error_start_activity)
                )
            }
        }
    }

    private val _themeSwitcherIsChecked =
        MutableLiveData(darkThemeInteractor.getDarkTheme())
    val themeSwitcherIsChecked: LiveData<Boolean> get() = _themeSwitcherIsChecked

    private val _message = SingleLiveEvent<String>()
    val message: LiveData<String> get() = _message

    fun shareLinkApp() {
        if (!sharingInteractor.shareLinkApp()) _message.value = errorText
    }

    fun openEmailSupport() {
        if (!sharingInteractor.openEmailSupport()) _message.value = errorText
    }

    fun openUserAgreement() {
        if (!sharingInteractor.openUserAgreement()) _message.value = errorText
    }

    fun themeSwitch(isChecked: Boolean) {
        if (_themeSwitcherIsChecked.value == isChecked) return
        _themeSwitcherIsChecked.value = isChecked
        darkThemeInteractor.putDarkTheme(isChecked)
        themeApplier.applyTheme(isChecked)
    }
}