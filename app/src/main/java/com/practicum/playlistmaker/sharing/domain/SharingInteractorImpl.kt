package com.practicum.playlistmaker.sharing.domain

class SharingInteractorImpl(private val externalNavigator: ExternalNavigator) : SharingInteractor {
    override fun shareLinkApp() = externalNavigator.shareLinkApp()
    override fun openEmailSupport() = externalNavigator.openEmailSupport()
    override fun openUserAgreement() = externalNavigator.openUserAgreement()
}