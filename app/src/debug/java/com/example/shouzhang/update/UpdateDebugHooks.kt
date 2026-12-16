package com.example.shouzhang.update

import android.content.Context

/** Debug builds provide the local mock update source. */
object UpdateDebugHooks {
    fun provider(context: Context): UpdateMockProvider? =
        DebugUpdateMockProvider(context)
}
