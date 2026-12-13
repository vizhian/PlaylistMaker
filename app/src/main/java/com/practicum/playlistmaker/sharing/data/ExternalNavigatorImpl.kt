package com.practicum.playlistmaker.sharing.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.sharing.domain.ExternalNavigator

class ExternalNavigatorImpl(private val appContext: Context) : ExternalNavigator {
    private fun safelyStartActivity(intent: Intent): Boolean =
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }

    override fun shareLinkApp(): Boolean {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, appContext.getString(R.string.app_web_address))
        return safelyStartActivity(
            Intent.createChooser(
                intent,
                appContext.getString(R.string.share_app)
            )
        )
    }

    override fun openEmailSupport(): Boolean {
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = "mailto:".toUri()
        intent.putExtra(
            Intent.EXTRA_EMAIL,
            arrayOf(appContext.getString(R.string.app_support_email))
        )
        intent.putExtra(
            Intent.EXTRA_SUBJECT,
            appContext.getString(R.string.app_support_email_subject)
        )
        intent.putExtra(Intent.EXTRA_TEXT, appContext.getString(R.string.app_support_email_body))
        return safelyStartActivity(intent)
    }

    override fun openUserAgreement(): Boolean {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = appContext.getString(R.string.app_user_agreement).toUri()
        return safelyStartActivity(intent)
    }
}