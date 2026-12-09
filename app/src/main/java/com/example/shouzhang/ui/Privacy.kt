package com.example.shouzhang.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object Privacy {
    private const val PREFS = "shouzhang_privacy"
    private const val KEY_HIDDEN = "hide_amounts"

    var hidden by mutableStateOf(false)
        private set

    fun load(context: Context) {
        hidden = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_HIDDEN, false)
    }

    fun setHidden(context: Context, value: Boolean) {
        hidden = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HIDDEN, value)
            .apply()
    }
}
