package com.practicum.playlistmaker.sharing.domain

interface SharingInteractor {
    fun shareLinkApp(): Boolean
    fun openEmailSupport(): Boolean
    fun openUserAgreement(): Boolean
}