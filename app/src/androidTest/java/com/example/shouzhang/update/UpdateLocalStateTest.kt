package com.example.shouzhang.update

import android.content.Context
import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class UpdateLocalStateTest {
    private val context: Context =
        InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun updatePreferencesPersistSkippedVersionAndLastCheck() {
        val raw = context.getSharedPreferences(UPDATE_PREFS_NAME, Context.MODE_PRIVATE)
        raw.edit().clear().commit()
        try {
            val prefs = UpdatePreferences(context)
            assertNull(prefs.skippedVersion())
            assertEquals(0L, prefs.lastCheckAt())

            prefs.setSkippedVersion("v0.12")
            assertEquals("0.12", prefs.skippedVersion())

            prefs.setLastCheckAt(1_234_567L)
            assertEquals(1_234_567L, prefs.lastCheckAt())

            prefs.setSkippedVersion(null)
            assertNull(prefs.skippedVersion())
        } finally {
            raw.edit().clear().commit()
        }
    }

    @Test
    fun fileProviderExposesApkInAppPrivateUpdatesDirectory() {
        val dir = File(context.filesDir, "updates")
        assertTrue(dir.exists() || dir.mkdirs())
        val file = File(dir, "shouzhang-test.apk")
        file.writeText("test apk")
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            assertEquals("content", uri.scheme)
            assertEquals("${context.packageName}.fileprovider", uri.authority)
            assertTrue(uri.toString().endsWith("/updates/shouzhang-test.apk"))
        } finally {
            file.delete()
        }
    }
}
