package com.filbanfi.walkyourtime

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.core.content.edit
import androidx.core.net.toUri
import com.filbanfi.walkyourtime.ui.settings.SettingsScreen
import com.filbanfi.walkyourtime.ui.settings.ExpressiveInfoDialog
import com.filbanfi.walkyourtime.ui.theme.WalkYourTimeTheme
import java.util.*

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: android.content.SharedPreferences
    private var allowCamera by mutableStateOf(false)
    private var allowGallery by mutableStateOf(false)
    private var allowMessaging by mutableStateOf(false)
    private var allowBrowser by mutableStateOf(false)
    private var themeMode by mutableIntStateOf(0)
    private var appLanguage by mutableStateOf("system")
    private var dynamicNotifications by mutableStateOf(true)
    private var isBlockingEnabled by mutableStateOf(true)
    private var tutorialStep by mutableIntStateOf(6)

    private var infoDialogTitle by mutableStateOf("")
    private var infoDialogMessage by mutableStateOf("")
    private var showInfoDialog by mutableStateOf(false)

    companion object {
        private const val PRIVACY_URL = "https://github.com/FilBanfi/WalkYourTime/blob/main/PRIVACY.md"
        private const val LICENSE_URL = "https://github.com/FilBanfi/WalkYourTime/blob/main/LICENSE"
        private const val AUTHENTICITY_URL = "https://github.com/FilBanfi/WalkYourTime/blob/main/AUTHENTICITY.md"
    }

    private var stepSource by mutableStateOf(PrefsKeys.STEP_SOURCE_PHONE)
    private lateinit var hcManager: HealthConnectManager
    private val requestPermissionActivityContract = androidx.health.connect.client.PermissionController.createRequestPermissionResultContract()
    private val requestPermissionsLauncher = registerForActivityResult(requestPermissionActivityContract) { granted ->
        if (granted.containsAll(hcManager.requiredPermissions)) {
            stepSource = PrefsKeys.STEP_SOURCE_HEALTH_CONNECT
            prefs.edit { putString(PrefsKeys.KEY_STEP_SOURCE, PrefsKeys.STEP_SOURCE_HEALTH_CONNECT) }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val sp = newBase.getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)
        val lang = sp.getString(PrefsKeys.KEY_LANGUAGE, "system") ?: "system"
        super.attachBaseContext(MainActivity.updateLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)
        hcManager = HealthConnectManager(this)
        
        stepSource = prefs.getString(PrefsKeys.KEY_STEP_SOURCE, PrefsKeys.STEP_SOURCE_PHONE) ?: PrefsKeys.STEP_SOURCE_PHONE
        allowCamera = prefs.getBoolean(PrefsKeys.KEY_ALLOW_CAMERA, false)
        allowGallery = prefs.getBoolean(PrefsKeys.KEY_ALLOW_GALLERY, false)
        allowMessaging = prefs.getBoolean(PrefsKeys.KEY_ALLOW_MESSAGING, false)
        allowBrowser = prefs.getBoolean(PrefsKeys.KEY_ALLOW_BROWSER, false)
        themeMode = prefs.getInt(PrefsKeys.KEY_THEME_MODE, 0)
        appLanguage = prefs.getString(PrefsKeys.KEY_LANGUAGE, "system") ?: "system"
        dynamicNotifications = prefs.getBoolean(PrefsKeys.KEY_DYNAMIC_NOTIFICATIONS, true)
        isBlockingEnabled = prefs.getBoolean(PrefsKeys.KEY_BLOCKING_ENABLED, true)
        
        // Tutorial temporarily disabled / commented out
        tutorialStep = 6

        setContent {
            WalkYourTimeTheme(themeMode = themeMode) {
                SettingsScreen(
                    allowCamera = allowCamera,
                    onAllowCameraChange = { 
                        allowCamera = it
                        prefs.edit { putBoolean(PrefsKeys.KEY_ALLOW_CAMERA, it) }
                    },
                    allowGallery = allowGallery,
                    onAllowGalleryChange = {
                        allowGallery = it
                        prefs.edit { putBoolean(PrefsKeys.KEY_ALLOW_GALLERY, it) }
                    },
                    allowMessaging = allowMessaging,
                    onAllowMessagingChange = {
                        allowMessaging = it
                        prefs.edit { putBoolean(PrefsKeys.KEY_ALLOW_MESSAGING, it) }
                    },
                    allowBrowser = allowBrowser,
                    onAllowBrowserChange = {
                        allowBrowser = it
                        prefs.edit { putBoolean(PrefsKeys.KEY_ALLOW_BROWSER, it) }
                    },
                    themeMode = themeMode,
                    onThemeModeChange = {
                        themeMode = it
                        prefs.edit { putInt(PrefsKeys.KEY_THEME_MODE, it) }
                    },
                    appLanguage = appLanguage,
                    onLanguageChange = { newLang ->
                        appLanguage = newLang
                        prefs.edit { putString(PrefsKeys.KEY_LANGUAGE, newLang) }
                        val localeListCompat = if (newLang == "system") {
                            androidx.core.os.LocaleListCompat.getEmptyLocaleList()
                        } else {
                            androidx.core.os.LocaleListCompat.forLanguageTags(newLang.replace("-r", "-"))
                        }
                        androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(localeListCompat)
                        recreate()
                    },
                    dynamicNotifications = dynamicNotifications,
                    onDynamicNotificationsChange = {
                        dynamicNotifications = it
                        prefs.edit { putBoolean(PrefsKeys.KEY_DYNAMIC_NOTIFICATIONS, it) }
                    },
                    stepSource = stepSource,
                    onStepSourceChange = { newSource ->
                        stepSource = newSource
                        prefs.edit { putString(PrefsKeys.KEY_STEP_SOURCE, newSource) }
                    },
                    onRequestHealthConnectPermissions = {
                        requestPermissionsLauncher.launch(hcManager.requiredPermissions)
                    },
                    onOpenHealthConnectSettings = {
                        try {
                            val intent = Intent("androidx.health.ACTION_HEALTH_CONNECT_SETTINGS")
                            startActivity(intent)
                        } catch (e: Exception) {
                            try {
                                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = "package:${HealthConnectManager.HEALTH_CONNECT_PACKAGE}".toUri()
                                }
                                startActivity(intent)
                            } catch (_: Exception) {}
                        }
                    },
                    onShowAppInfo = { showDialog(R.string.app_info_title, R.string.app_info_message) },
                    onShowSupport = { showDialog(R.string.support_title, R.string.support_message_placeholder) },
                    onShowThanks = { showDialog(R.string.thanks_dialog_title, R.string.thanks_dialog_message) },
                    onOpenPrivacyPolicy = { openUrl(PRIVACY_URL) },
                    onOpenLicense = { openUrl(LICENSE_URL) },
                    onOpenAuthenticityPage = { openUrl(AUTHENTICITY_URL) },
                    onOpenGarminConnect = { showDialog(R.string.connect_garmin_connect, R.string.integration_coming_soon) },
                    onOpenHuaweiHealth = { showDialog(R.string.connect_huawei_health, R.string.integration_coming_soon) },
                    isBlockingEnabled = isBlockingEnabled,
                    onToggleBlocking = {
                        isBlockingEnabled = it
                        prefs.edit { putBoolean(PrefsKeys.KEY_BLOCKING_ENABLED, it) }
                    },
                    tutorialStep = tutorialStep,
                    onTutorialNext = {
                        if (tutorialStep == 5) {
                            // Step 5 finito (ultimo step delle impostazioni): salviamo completamento e chiudiamo
                            prefs.edit {
                                putBoolean(PrefsKeys.KEY_SETUP_COMPLETE, true)
                                putInt(PrefsKeys.KEY_TUTORIAL_STEP, 6)
                            }
                            tutorialStep = 6
                            finish()
                        } else if (tutorialStep in 3..4) {
                            tutorialStep++
                            prefs.edit { putInt(PrefsKeys.KEY_TUTORIAL_STEP, tutorialStep) }
                        }
                    },
                    onTutorialSkip = {
                        prefs.edit {
                            putBoolean(PrefsKeys.KEY_SETUP_COMPLETE, true)
                            putInt(PrefsKeys.KEY_TUTORIAL_STEP, 6)
                        }
                        tutorialStep = 6
                        finish()
                    }
                )

                if (showInfoDialog) {
                    ExpressiveInfoDialog(
                        title = infoDialogTitle,
                        message = infoDialogMessage,
                        onDismiss = { showInfoDialog = false }
                    )
                }
            }
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, R.string.permission_error, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDialog(titleRes: Int, messageRes: Int) {
        infoDialogTitle = getString(titleRes)
        infoDialogMessage = getString(messageRes)
        showInfoDialog = true
    }
}
