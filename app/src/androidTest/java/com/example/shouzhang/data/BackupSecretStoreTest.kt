package com.example.shouzhang.data

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupSecretStoreTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        BackupSecretStore.clear(context)
    }

    @After
    fun tearDown() {
        BackupSecretStore.clear(context)
    }

    @Test
    fun savedPasswordRoundTripsAndPlaintextIsNotInPreferences() {
        val password = "super-secret-backup-2026"
        assertNull(BackupSecretStore.getPassword(context))

        BackupSecretStore.setPassword(context, password)
        assertTrue(BackupSecretStore.hasPassword(context))
        assertEquals(password, BackupSecretStore.getPassword(context))

        val prefs = context.getSharedPreferences(
            "shouzhang_auto_backup_secure",
            Context.MODE_PRIVATE
        )
        val stored = prefs.all.values.joinToString("|") { it.toString() }
        assertFalse(stored.contains(password))

        BackupSecretStore.clear(context)
        assertFalse(BackupSecretStore.hasPassword(context))
        assertNull(BackupSecretStore.getPassword(context))
    }
}
