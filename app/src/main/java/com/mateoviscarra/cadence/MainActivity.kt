package com.mateoviscarra.cadence

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mateoviscarra.cadence.network.AiAnalysisCoordinator
import com.mateoviscarra.cadence.network.AiAnalysisForegroundService
import com.mateoviscarra.cadence.ui.WorkoutApp
import com.mateoviscarra.cadence.ui.theme.ThemeMode
import com.mateoviscarra.cadence.ui.theme.ThemePreferenceStore
import com.mateoviscarra.cadence.ui.theme.WorkoutTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleNotificationIntent(intent)
        
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            val themeStore = remember { ThemePreferenceStore(applicationContext) }
            val themeMode by themeStore.themeMode.collectAsStateWithLifecycle()
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            WorkoutTheme(darkTheme = isDark) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WorkoutApp(themeStore = themeStore)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        AiAnalysisCoordinator.isAppInForeground = true
    }

    override fun onPause() {
        AiAnalysisCoordinator.isAppInForeground = false
        super.onPause()
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(AiAnalysisForegroundService.EXTRA_OPEN_NUTRITION, false) == true) {
            intent.removeExtra(AiAnalysisForegroundService.EXTRA_OPEN_NUTRITION)
            AiAnalysisCoordinator.requestOpenNutrition()
        }
    }
}
