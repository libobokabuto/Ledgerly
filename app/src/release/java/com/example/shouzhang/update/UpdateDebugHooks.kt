package com.example.shouzhang.update

import android.content.Context

/** Release builds have no debug mock update source. */
object UpdateDebugHooks {
    @Suppress("UNUSED_PARAMETER")
    fun provider(context: Context): UpdateMockProvider? = null
}
