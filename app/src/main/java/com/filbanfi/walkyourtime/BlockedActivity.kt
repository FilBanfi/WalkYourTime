package com.filbanfi.walkyourtime

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import com.filbanfi.walkyourtime.ui.blocked.BlockedScreen
import com.filbanfi.walkyourtime.ui.theme.WalkYourTimeTheme

class BlockedActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_NAME = "walk_prefs"
        private const val KEY_STEPS_PER_MINUTE = "steps_per_minute_ratio"
        private const val DEFAULT_STEPS_PER_MINUTE = 100
    }

    override fun attachBaseContext(newBase: Context) {
        val sp = newBase.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val lang = sp.getString(PrefsKeys.KEY_LANGUAGE, "system") ?: "system"
        super.attachBaseContext(MainActivity.updateLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Disable Back Button / Gestures
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Do nothing to lock the user in
            }
        })

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val stepsPerMinute =
            prefs.getInt(KEY_STEPS_PER_MINUTE, DEFAULT_STEPS_PER_MINUTE)
        val themeMode = prefs.getInt(PrefsKeys.KEY_THEME_MODE, 0)

        setContent {
            WalkYourTimeTheme(themeMode = themeMode) {
                BlockedScreen(
                    blockedMessage = getString(R.string.blocked_message),
                    stepsPerMinute = stepsPerMinute,
                    onBackToApp = { 
                        // Redirect to WalkYourTime Home
                        val intent = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}
