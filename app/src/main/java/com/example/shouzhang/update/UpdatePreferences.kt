package com.example.shouzhang.update

import android.content.Context

const val UPDATE_PREFS_NAME = "shouzhang_update"

/** Local update state stored in the existing SharedPreferences style (no database changes). */
class UpdatePreferences(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(UPDATE_PREFS_NAME, Context.MODE_PRIVATE)

    fun skippedVersion(): String? =
        prefs.getString(KEY_SKIPPED_VERSION, null)?.takeIf { it.isNotBlank() }

    fun setSkippedVersion(version: String?) {
        prefs.edit().apply {
            if (version.isNullOrBlank()) {
                remove(KEY_SKIPPED_VERSION)
            } else {
                putString(KEY_SKIPPED_VERSION, normalizeTag(version))
            }
        }.apply()
    }

    fun lastCheckAt(): Long = prefs.getLong(KEY_LAST_CHECK_AT, 0L)

    fun setLastCheckAt(millis: Long) {
        prefs.edit().putLong(KEY_LAST_CHECK_AT, millis).apply()
    }

    private companion object {
        const val KEY_SKIPPED_VERSION = "skipped_version"
        const val KEY_LAST_CHECK_AT = "last_check_at"
    }
}
