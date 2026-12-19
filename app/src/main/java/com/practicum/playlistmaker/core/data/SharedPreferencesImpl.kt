package com.practicum.playlistmaker.core.data

import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit

class SharedPreferencesImpl(private val sharedPreferences: SharedPreferences) : StorageClientBoolean,
    StorageClientString {

    override fun getBoolean(key: String): Boolean {
        try {
            return sharedPreferences.getBoolean(key, false)
        } catch (e: ClassCastException) {
            Log.w("SharedPreferencesImpl", "error getBoolean", e)
            return false
        }
    }

    override fun putBoolean(key: String, value: Boolean) {
        sharedPreferences.edit { putBoolean(key, value) }
    }

    override fun getString(key: String): String {
        try {
            return sharedPreferences.getString(key, "")?:""
        } catch (e: ClassCastException) {
            Log.w("SharedPreferencesImpl", "error getString", e)
            sharedPreferences.edit { remove(key) }
            return ""
        }
    }

    override fun putString(key: String, value: String) {
        sharedPreferences.edit { putString(key, value) }
    }
}