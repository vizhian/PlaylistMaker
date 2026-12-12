package com.practicum.playlistmaker.sharing.domain

interface ExternalNavigator {
    fun shareLinkApp(): Boolean
    fun openEmailSupport(): Boolean
    fun openUserAgreement(): Boolean
}