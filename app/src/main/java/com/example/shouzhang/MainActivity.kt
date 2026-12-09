package com.example.shouzhang

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.shouzhang.ui.Privacy
import com.example.shouzhang.ui.ShouzhangApp
import com.example.shouzhang.ui.theme.ShouzhangTheme
import com.example.shouzhang.ui.theme.ThemeState
import com.example.shouzhang.widget.QuickRecord
import com.example.shouzhang.work.ReminderScheduler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        Privacy.load(this)
        ThemeState.load(this)
        ReminderScheduler.schedule(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ShouzhangTheme {
                ShouzhangApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(QuickRecord.EXTRA_QUICK_RECORD, false) == true) {
            QuickRecord.request()
        }
    }
}
