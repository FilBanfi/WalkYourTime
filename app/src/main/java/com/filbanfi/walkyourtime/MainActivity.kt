package com.filbanfi.walkyourtime

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.filbanfi.walkyourtime.ui.main.WalkYourTimeApp
import com.filbanfi.walkyourtime.ui.settings.ExpressiveInfoDialog
import com.filbanfi.walkyourtime.ui.theme.WalkYourTimeTheme
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    // Stato osservabile per Compose
    private var todaySteps by mutableIntStateOf(0)
    private var remainingMinutes by mutableLongStateOf(0L)
    private var stepsPerMinuteRatio by mutableIntStateOf(DEFAULT_STEPS_PER_MINUTE)
    private var isBlockingEnabled by mutableStateOf(true)
    private var themeMode by mutableIntStateOf(0)
    private var appLanguage by mutableStateOf("system")
    private var tutorialStep by mutableIntStateOf(6) // 0=Not started, 6=Finished
    private var dynamicNotifications by mutableStateOf(true)

    private var showAnniversaryDialog by mutableStateOf(false)
    private var anniversaryTitle by mutableStateOf("")
    private var anniversaryMessage by mutableStateOf("")

    companion object {
        private const val DEFAULT_STEPS_PER_MINUTE = 100
        private const val MIN_SPM = 1
        private const val MAX_SPM = 300

        fun updateLocale(context: Context, languageCode: String): Context {
            if (languageCode == "system" || languageCode.isEmpty()) {
                return context
            }
            val tag = languageCode.replace("-r", "-")
            val locale = Locale.forLanguageTag(tag)
            Locale.setDefault(locale)
            val config = Configuration(context.resources.configuration)
            config.setLocale(locale)

            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)

            return context.createConfigurationContext(config)
        }
    }

    private val activityRecognitionPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) startStepCounterService()
        }

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
        when (key) {
            PrefsKeys.KEY_TODAY_STEPS -> todaySteps = sp.getInt(PrefsKeys.KEY_TODAY_STEPS, 0)
            PrefsKeys.KEY_REMAINING_SCREEN_TIME -> remainingMinutes = sp.getLong(PrefsKeys.KEY_REMAINING_SCREEN_TIME, 0L)
            PrefsKeys.KEY_THEME_MODE -> themeMode = sp.getInt(PrefsKeys.KEY_THEME_MODE, 0)
            PrefsKeys.KEY_BLOCKING_ENABLED -> isBlockingEnabled = sp.getBoolean(PrefsKeys.KEY_BLOCKING_ENABLED, true)
            PrefsKeys.KEY_DYNAMIC_NOTIFICATIONS -> dynamicNotifications = sp.getBoolean(PrefsKeys.KEY_DYNAMIC_NOTIFICATIONS, true)
            PrefsKeys.KEY_TUTORIAL_STEP -> tutorialStep = sp.getInt(PrefsKeys.KEY_TUTORIAL_STEP, 6)
            PrefsKeys.KEY_LANGUAGE -> {
                val newLang = sp.getString(PrefsKeys.KEY_LANGUAGE, "system") ?: "system"
                if (newLang != appLanguage) {
                    recreate()
                }
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val sp = newBase.getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)
        val lang = sp.getString(PrefsKeys.KEY_LANGUAGE, "system") ?: "system"
        super.attachBaseContext(updateLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)

        if (!prefs.getBoolean(PrefsKeys.KEY_ONBOARDING_SHOWN, false)) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        if (!prefs.getBoolean(PrefsKeys.KEY_SETUP_COMPLETE, false)) {
            prefs.edit { putBoolean(PrefsKeys.KEY_SETUP_COMPLETE, true) }
        }

        stepsPerMinuteRatio = prefs.getInt(PrefsKeys.KEY_STEPS_PER_MINUTE, DEFAULT_STEPS_PER_MINUTE)
        isBlockingEnabled = prefs.getBoolean(PrefsKeys.KEY_BLOCKING_ENABLED, true)
        loadAndValidateTodayData()
        themeMode = prefs.getInt(PrefsKeys.KEY_THEME_MODE, 0)
        appLanguage = prefs.getString(PrefsKeys.KEY_LANGUAGE, "system") ?: "system"
        
        // Tutorial temporarily disabled / commented out
        tutorialStep = 6

        dynamicNotifications = prefs.getBoolean(PrefsKeys.KEY_DYNAMIC_NOTIFICATIONS, true)

        checkAnniversaries()
        checkPermissionAndStartService()
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)

        setContent {
            WalkYourTimeTheme(themeMode = themeMode) {
                WalkYourTimeApp(
                    todaySteps = todaySteps,
                    remainingMinutes = remainingMinutes,
                    stepsPerMinuteRatio = stepsPerMinuteRatio,
                    isBlockingEnabled = isBlockingEnabled,
                    onStepsPerMinuteChange = { newRatio ->
                        val ratio = newRatio.coerceIn(MIN_SPM, MAX_SPM)
                        stepsPerMinuteRatio = ratio
                        prefs.edit { putInt(PrefsKeys.KEY_STEPS_PER_MINUTE, ratio) }
                        recalculateRemainingTime()
                    },
                    onToggleBlocking = {
                        isBlockingEnabled = !isBlockingEnabled
                        prefs.edit { putBoolean(PrefsKeys.KEY_BLOCKING_ENABLED, isBlockingEnabled) }
                    },
                    onOpenSettings = {
                        startActivity(Intent(this, SettingsActivity::class.java))
                    },
                    tutorialStep = tutorialStep,
                    onTutorialNext = {
                        if (tutorialStep == 1) {
                            tutorialStep = 2
                            prefs.edit { putInt(PrefsKeys.KEY_TUTORIAL_STEP, 2) }
                        } else if (tutorialStep == 2) {
                            // Step 2 apre le impostazioni
                            prefs.edit { putInt(PrefsKeys.KEY_TUTORIAL_STEP, 3) }
                            tutorialStep = 3
                            startActivity(Intent(this, SettingsActivity::class.java))
                        }
                    },
                    onTutorialSkip = {
                        prefs.edit {
                            putBoolean(PrefsKeys.KEY_SETUP_COMPLETE, true)
                            putInt(PrefsKeys.KEY_TUTORIAL_STEP, 6)
                        }
                        tutorialStep = 6
                    }
                )

                if (showAnniversaryDialog) {
                    ExpressiveInfoDialog(
                        title = anniversaryTitle,
                        message = anniversaryMessage,
                        onDismiss = { showAnniversaryDialog = false }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadAndValidateTodayData()
        isBlockingEnabled = prefs.getBoolean(PrefsKeys.KEY_BLOCKING_ENABLED, true)
        themeMode = prefs.getInt(PrefsKeys.KEY_THEME_MODE, 0)
        
        // Ricarica tutorialStep: se l'utente torna in Home dopo essere stato in Settings,
        // o se il tutorial è completato (step 6), sincronizziamo lo stato.
        tutorialStep = prefs.getInt(PrefsKeys.KEY_TUTORIAL_STEP, 1)
    }

    private fun loadAndValidateTodayData() {
        val today = getTodayDate()
        val savedDate = prefs.getString(PrefsKeys.KEY_STEP_COUNTER_DATE, null)
        if (savedDate != today) {
            todaySteps = 0
            remainingMinutes = 0L
        } else {
            todaySteps = prefs.getInt(PrefsKeys.KEY_TODAY_STEPS, 0)
            remainingMinutes = prefs.getLong(PrefsKeys.KEY_REMAINING_SCREEN_TIME, 0L)
        }
    }

    private fun getTodayDate(): String =
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())

    override fun onDestroy() {
        super.onDestroy()
        if (::prefs.isInitialized) {
            prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
        }
    }

    private fun checkPermissionAndStartService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val permission = Manifest.permission.ACTIVITY_RECOGNITION
            if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
                startStepCounterService()
            } else {
                activityRecognitionPermissionLauncher.launch(permission)
            }
        } else {
            startStepCounterService()
        }
    }

    private fun startStepCounterService() {
        val intent = Intent(this, StepCounterService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun checkAnniversaries() {
        val calendar = Calendar.getInstance()
        val month = calendar.get(Calendar.MONTH) // 0-indexed
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val year = calendar.get(Calendar.YEAR)

        // Beta: Sept 20, 2025
        if (month == Calendar.SEPTEMBER && day == 20) {
            val diff = year - 2025
            if (diff >= 1) {
                anniversaryTitle = getString(R.string.anniversary_beta_title)
                anniversaryMessage = getString(R.string.anniversary_beta_message, diff)
                showAnniversaryDialog = true
            }
        }

        // Stable: Mar 27, 2026
        if (month == Calendar.MARCH && day == 27) {
            val diff = year - 2026
            if (diff >= 1) {
                anniversaryTitle = getString(R.string.anniversary_stable_title)
                anniversaryMessage = getString(R.string.anniversary_stable_message, diff)
                showAnniversaryDialog = true
            }
        }
    }

    private fun recalculateRemainingTime() {
        val ratio = stepsPerMinuteRatio.coerceAtLeast(MIN_SPM)
        val earnedScreenMinutes = todaySteps / ratio
        val usedScreenMinutes = ScreenTimeAccessibilityService.getScreenTimeInMinutes(this)
        val newRemaining = earnedScreenMinutes - usedScreenMinutes
        remainingMinutes = newRemaining
        prefs.edit {
            putLong(PrefsKeys.KEY_REMAINING_SCREEN_TIME, newRemaining)
            putLong(PrefsKeys.KEY_EARNED_SCREEN_TIME, earnedScreenMinutes.toLong())
        }
    }
}
