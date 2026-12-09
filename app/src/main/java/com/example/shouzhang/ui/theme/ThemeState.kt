package com.example.shouzhang.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ThemeState {
    private const val PREFS = "shouzhang_theme"
    private const val KEY_OLED = "oled_black"

    var oledBlack by mutableStateOf(false)
        private set

    fun load(context: Context) {
        oledBlack = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_OLED, false)
    }

    fun setOledBlack(context: Context, value: Boolean) {
        oledBlack = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_OLED, value)
            .apply()
    }
}
