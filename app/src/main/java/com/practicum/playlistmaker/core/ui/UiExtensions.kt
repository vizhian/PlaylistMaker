package com.practicum.playlistmaker.core.ui

import android.content.Context
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity

fun AppCompatActivity.initializeToolbar(
    @StringRes titleId: Int,
    buttonBack: ImageButton,
    title: TextView
) {
    buttonBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
    title.text = getString(titleId)
}

fun Context.initializePlaceHolderIconText(
    iconView: ImageView,
    textView: TextView,
    @DrawableRes iconId: Int,
    @StringRes textId: Int
) {
    iconView.setImageResource(iconId)
    textView.text = getString(textId)
}