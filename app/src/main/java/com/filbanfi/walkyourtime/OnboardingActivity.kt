package com.filbanfi.walkyourtime

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import com.filbanfi.walkyourtime.ui.onboarding.OnboardingRouter
import com.filbanfi.walkyourtime.ui.theme.WalkYourTimeTheme

class OnboardingActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    companion object {
        private const val PREFS_NAME = "walk_prefs"
        private const val KEY_ONBOARDING_SHOWN = "onboarding_shown"
        private const val PRIVACY_URL = "https://github.com/FilBanfi/WalkYourTime/blob/main/PRIVACY.md"

        fun isAccessibilityEnabled(context: Context): Boolean {
            val expectedService = "${context.packageName}/${ScreenTimeAccessibilityService::class.java.canonicalName}"
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabledServices.contains(expectedService)
        }
    }

    sealed class OnboardingStep {
        data object Welcome : OnboardingStep()
        data object StepsPermission : OnboardingStep()
        data object NotificationsPermission : OnboardingStep()
        data object BatteryPermission : OnboardingStep()
        data object AccessibilityPermission : OnboardingStep()
        data object Privacy : OnboardingStep()
        data object Ready : OnboardingStep()
    }

    private var currentStepState by mutableStateOf<OnboardingStep>(OnboardingStep.Welcome)
    private var showAccessibilityDialog by mutableStateOf(false)

    override fun attachBaseContext(newBase: Context) {
        val sp = newBase.getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)
        val lang = sp.getString(PrefsKeys.KEY_LANGUAGE, "system") ?: "system"
        super.attachBaseContext(MainActivity.updateLocale(newBase, lang))
    }

    private val requestActivityRecognition =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) advance() else toast(R.string.permission_denied)
        }

    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) advance() else toast(R.string.permission_denied)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        if (prefs.getBoolean(KEY_ONBOARDING_SHOWN, false)) {
            goToMainAndFinish()
            return
        }

        val themeMode = prefs.getInt(PrefsKeys.KEY_THEME_MODE, 0)

        setContent {
            WalkYourTimeTheme(themeMode = themeMode) {
                OnboardingRouter(
                    step = currentStepState,
                    onNext = { advance() },
                    onRequestStepsPermission = { handleStepsPermissionRequest() },
                    onRequestNotificationsPermission = { handleNotificationsPermissionRequest() },
                    onRequestBatteryOptimization = { handleBatteryOptimizationRequest() },
                    onRequestAccessibilityPermission = { showAccessibilityDialog = true },
                    onOpenPrivacyPolicy = { openUrl(PRIVACY_URL) },
                    onPrivacyAccepted = { advance() },
                    onFinish = {
                        prefs.edit {
                            putBoolean(KEY_ONBOARDING_SHOWN, true)
                        }
                        goToMainAndFinish()
                    }
                )

                if (showAccessibilityDialog) {
                    com.filbanfi.walkyourtime.ui.onboarding.AccessibilityConsentDialog(
                        onConfirm = {
                            prefs.edit {
                                putBoolean("accessibility_consent_confirmed", true)
                            }
                            showAccessibilityDialog = false
                            openAccessibilitySettings()
                        },
                        onDismiss = {
                            showAccessibilityDialog = false
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkAndAutoAdvance()
    }

    private fun advance() {
        var next = getNext(currentStepState)
        while (shouldSkip(next)) {
            next = getNext(next)
        }
        currentStepState = next
    }

    private fun checkAndAutoAdvance() {
        if (shouldSkip(currentStepState)) {
            advance()
        }
    }

    private fun getNext(current: OnboardingStep): OnboardingStep = when (current) {
        OnboardingStep.Welcome -> OnboardingStep.StepsPermission
        OnboardingStep.StepsPermission -> OnboardingStep.NotificationsPermission
        OnboardingStep.NotificationsPermission -> OnboardingStep.BatteryPermission
        OnboardingStep.BatteryPermission -> OnboardingStep.AccessibilityPermission
        OnboardingStep.AccessibilityPermission -> OnboardingStep.Privacy
        OnboardingStep.Privacy -> OnboardingStep.Ready
        OnboardingStep.Ready -> OnboardingStep.Ready
    }

    private fun shouldSkip(step: OnboardingStep): Boolean = when (step) {
        OnboardingStep.StepsPermission -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        }

        OnboardingStep.NotificationsPermission -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        }

        OnboardingStep.BatteryPermission -> {
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            pm.isIgnoringBatteryOptimizations(packageName)
        }

        OnboardingStep.AccessibilityPermission -> {
            isAccessibilityEnabled(this)
        }

        else -> false
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (e: Exception) {
            toast(R.string.permission_error)
        }
    }

    private fun goToMainAndFinish() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun handleStepsPermissionRequest() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestActivityRecognition.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        } else {
            advance()
        }
    }

    private fun handleNotificationsPermissionRequest() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            advance()
        }
    }

    @SuppressLint("BatteryLife")
    private fun handleBatteryOptimizationRequest() {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = "package:$packageName".toUri()
            }
            startActivity(intent)
        } catch (e: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            } catch (_: Exception) {
                toast(R.string.permission_error)
            }
        }
    }

    private fun openAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun toast(msgRes: Int) {
        android.widget.Toast.makeText(this, msgRes, android.widget.Toast.LENGTH_SHORT).show()
    }
}
