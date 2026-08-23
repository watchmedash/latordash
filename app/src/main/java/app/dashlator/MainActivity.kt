package app.dashlator

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Dashlator's single activity.
 *
 * The design draws its own status row — clock, offline chip, battery — as one
 * line, which is not something an app can add to the system status bar. So the
 * system bar is hidden and the app draws that row itself with real values; a
 * swipe from the top still brings the system bar back transiently.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            // Dark icons: the navigation bar sits over the paper ground.
            isAppearanceLightNavigationBars = true
        }

        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val onboarded = prefs.getBoolean(KEY_ONBOARDED, false)

        setContent {
            DashlatorApp(
                startOnboarding = !onboarded,
                onOnboardingComplete = {
                    prefs.edit().putBoolean(KEY_ONBOARDED, true).apply()
                },
                // Confirmed from the sheet, never straight from the back press.
                onExit = { finish() },
            )
        }
    }

    private companion object {
        /**
         * The only thing Dashlator writes anywhere: whether first-run setup has
         * been seen. No history, no phrasebook, no account — the design is
         * explicit that nothing leaves the phone, and this build keeps the rest
         * of its state in memory.
         */
        const val PREFS = "dashlator"
        const val KEY_ONBOARDED = "onboarded"
    }
}
