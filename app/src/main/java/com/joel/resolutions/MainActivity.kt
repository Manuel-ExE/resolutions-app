package com.joel.resolutions

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.joel.resolutions.data.AppLanguage
import com.joel.resolutions.data.LocalAppLanguage
import com.joel.resolutions.data.ResolutionsDatabase
import com.joel.resolutions.data.UserPreferences
import com.joel.resolutions.data.StreakReminderScheduler
import com.joel.resolutions.ui.ResolutionsApp
import com.joel.resolutions.ui.theme.ResolutionsTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    // Counter + action so repeating the same shortcut while the app is open
    // still raises a new event (state must change for Compose to react).
    private val actionEvent: MutableState<Pair<Int, String?>> = mutableStateOf(0 to null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        actionEvent.value = 1 to launchAction(intent?.action)
        val profile = UserPreferences.load(this)
        applyLanguage(profile.languageCode)
        StreakReminderScheduler.schedule(this, profile)
        AppCompatDelegate.setDefaultNightMode(if (profile.darkTheme) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
        val database = ResolutionsDatabase.get(this)
        val dao = database.resolutionDao()
        val lifeDao = database.lifeReviewDao()
        val todoDao = database.todoDao()
        setContent {
            var isDarkTheme by remember { mutableStateOf(profile.darkTheme) }
            val language = AppLanguage.fromCode(UserPreferences.load(this).languageCode)
            val view = LocalView.current
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDarkTheme
                controller.isAppearanceLightNavigationBars = !isDarkTheme
                @Suppress("DEPRECATION")
                window.statusBarColor = (if (isDarkTheme) Color(0xFF0C2220) else Color(0xFF9DECD9)).toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = (if (isDarkTheme) Color(0xFF131D2A) else Color(0xFFCDE6F6)).toArgb()
            }
            CompositionLocalProvider(LocalAppLanguage provides language) {
                ResolutionsTheme(darkTheme = isDarkTheme, content = {
                    Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
                        ResolutionsApp(
                            dao = dao,
                            lifeDao = lifeDao,
                            todoDao = todoDao,
                            actionEvent = actionEvent.value,
                            onThemeChanged = { enabled -> isDarkTheme = enabled }
                        )
                    }
                })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Shortcuts and notification taps while the activity is already on top
        // land here: raise the action so the UI switches tab or opens the dialog.
        actionEvent.value = (actionEvent.value.first + 1) to launchAction(intent.action)
    }

    companion object {
        private fun launchAction(action: String?): String? = when (action) {
            ACTION_NEW_RESOLUTION -> ACTION_NEW_RESOLUTION
            ACTION_OPEN_GOALS -> ACTION_OPEN_GOALS
            ACTION_OPEN_INSIGHTS -> ACTION_OPEN_INSIGHTS
            else -> null
        }

        const val ACTION_NEW_RESOLUTION = "com.joel.resolutions.action.NEW_RESOLUTION"
        const val ACTION_OPEN_GOALS = "com.joel.resolutions.action.OPEN_GOALS"
        const val ACTION_OPEN_INSIGHTS = "com.joel.resolutions.action.OPEN_INSIGHTS"

        fun applyLanguage(code: String) {
            val languageTag = code.ifBlank { "en" }
            val tags = LocaleListCompat.forLanguageTags(languageTag)
            Locale.setDefault(Locale.forLanguageTag(languageTag))
            AppCompatDelegate.setApplicationLocales(tags)
        }
    }
}
