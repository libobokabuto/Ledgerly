package com.example.shouzhang.widget

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object QuickRecord {
    const val EXTRA_QUICK_RECORD = "quick_record"

    var pending by mutableStateOf(false)
        private set

    fun request() {
        pending = true
    }

    fun consume() {
        pending = false
    }
}
