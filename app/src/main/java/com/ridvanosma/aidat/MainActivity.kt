package com.ridvanosma.aidat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridvanosma.aidat.ui.AidatApp
import com.ridvanosma.aidat.ui.theme.AidatTheme
import com.ridvanosma.aidat.ui.theme.ThemeMode
import com.ridvanosma.aidat.ui.theme.ThemePreferenceStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val themeStore = ThemePreferenceStore(this)
        setContent {
            val themeMode by themeStore.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            AidatTheme(darkTheme = darkTheme) {
                AidatApp(
                    themeMode = themeMode,
                    onThemeModeChange = themeStore::setThemeMode
                )
            }
        }
    }
}
