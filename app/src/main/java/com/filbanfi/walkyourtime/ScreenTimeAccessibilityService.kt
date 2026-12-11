package com.filbanfi.walkyourtime

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Intent
import android.content.SharedPreferences
import android.view.accessibility.AccessibilityEvent
import java.util.concurrent.TimeUnit

@SuppressLint("AccessibilityPolicy")
class ScreenTimeAccessibilityService : AccessibilityService() {

    private lateinit var screenPrefs: SharedPreferences
    private lateinit var walkPrefs: SharedPreferences

    private var currentApp: String? = null
    private var lastWindowChangeTime: Long = 0
    private var todayScreenTime: Long = 0
    private var lastSavedDate: String = ""
    private var lastBlockedActivityTime: Long = 0

    private var checkTimer: android.os.Handler? = null
    private val checkInterval = 2_000L

    private val dynamicWhitelist = mutableSetOf<String>()
    private var lastWhitelistRefresh: Long = 0
    private val whitelistRefreshInterval = TimeUnit.MINUTES.toMillis(5)

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key?.startsWith("allow_") == true) {
            refreshWhitelistIfNeeded(force = true)
        }
    }

    companion object {
        private val ALWAYS_WHITELISTED_PREFIXES = listOf(
            // Core System & Google
            "android",
            "com.android.systemui",
            "com.android.settings",
            "com.android.packageinstaller",
            "com.android.permissioncontroller",
            "com.google.android.packageinstaller",
            "com.google.android.permissioncontroller",
            "com.google.android.settings",
            "com.google.android.gms",
            "com.google.android.as",
            
            // Manufacturers Infrastructure
            "com.samsung.android",
            "com.sec.android",
            "com.miui",
            "com.xiaomi",
            "com.coloros",
            "com.oppo",
            "com.vivo",
            "com.oneplus",
            "com.huawei",
            "com.asus",
            "com.motorola",
            "com.sonymobile",
            "com.lge",
            
            // Keyboards & Input
            "com.samsung.android.honeyboard",
            "com.sec.android.inputmethod",
            "com.google.android.inputmethod",
            "com.touchtype.swiftkey",
            
            // This App
            "com.filbanfi.walkyourtime"
        )

        private val ALWAYS_WHITELISTED_EXACT = setOf(
            "android",
            "com.samsung.android.controlpanel",
            "com.sec.android.app.launcher"
        )

        fun getTodayScreenTime(context: android.content.Context): Long {
            val prefs = context.getSharedPreferences(PrefsKeys.SCREEN_TIME_PREFS, MODE_PRIVATE)
            val today = todayString()
            val savedDate = prefs.getString(PrefsKeys.KEY_LAST_DATE, today) ?: today
            return if (savedDate == today) prefs.getLong(PrefsKeys.KEY_SCREEN_TIME, 0L) else 0L
        }

        fun getScreenTimeInMinutes(context: android.content.Context): Long =
            TimeUnit.MILLISECONDS.toMinutes(getTodayScreenTime(context))

        private fun todayString(): String =
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(java.util.Date())
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        screenPrefs = getSharedPreferences(PrefsKeys.SCREEN_TIME_PREFS, MODE_PRIVATE)
        walkPrefs = getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)
        walkPrefs.registerOnSharedPreferenceChangeListener(prefsListener)

        val today = todayString()
        lastSavedDate = screenPrefs.getString(PrefsKeys.KEY_LAST_DATE, today) ?: today
        checkDayChangeIfNeeded()
        todayScreenTime = screenPrefs.getLong(PrefsKeys.KEY_SCREEN_TIME, 0L)
        currentApp = screenPrefs.getString(PrefsKeys.KEY_CURRENT_APP, null)
        lastWindowChangeTime = System.currentTimeMillis()

        refreshWhitelistIfNeeded(force = true)
        startPeriodicCheck()
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        walkPrefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
        checkTimer?.removeCallbacksAndMessages(null)
        saveData()
    }

    private fun checkDayChangeIfNeeded() {
        val today = todayString()
        if (lastSavedDate != today) {
            todayScreenTime = 0L
            lastSavedDate = today
            walkPrefs.edit()
                .putLong(PrefsKeys.KEY_EARNED_SCREEN_TIME, 0L)
                .putLong(PrefsKeys.KEY_REMAINING_SCREEN_TIME, 0L)
                .apply()
            screenPrefs.edit()
                .putLong(PrefsKeys.KEY_SCREEN_TIME, 0L)
                .putString(PrefsKeys.KEY_LAST_DATE, today)
                .apply()
        }
    }

    private fun refreshWhitelistIfNeeded(force: Boolean = false) {
        val now = System.currentTimeMillis()
        if (force || now - lastWhitelistRefresh > whitelistRefreshInterval) {
            dynamicWhitelist.clear()
            
            // 1. App di sistema dinamiche (Launcher, Dialer, Impostazioni)
            dynamicWhitelist.addAll(DefaultAppDetector.getAllLaunchers(this))
            dynamicWhitelist.addAll(DefaultAppDetector.getAllDialers(this))
            dynamicWhitelist.addAll(DefaultAppDetector.getSettingsPackages(this))

            // 2. Utility di sistema critiche (Condivisione, Installatore, Files)
            dynamicWhitelist.addAll(DefaultAppDetector.getCriticalSystemPackages(this))

            // 3. Preferenze utente
            if (walkPrefs.getBoolean(PrefsKeys.KEY_ALLOW_CAMERA, false)) {
                dynamicWhitelist.addAll(DefaultAppDetector.getCameraPackages(this))
            }
            if (walkPrefs.getBoolean(PrefsKeys.KEY_ALLOW_GALLERY, false)) {
                dynamicWhitelist.addAll(DefaultAppDetector.getGalleryPackages(this))
            }
            if (walkPrefs.getBoolean(PrefsKeys.KEY_ALLOW_MESSAGING, false)) {
                dynamicWhitelist.addAll(DefaultAppDetector.getMessagingPackages(this))
            }
            if (walkPrefs.getBoolean(PrefsKeys.KEY_ALLOW_BROWSER, false)) {
                dynamicWhitelist.addAll(DefaultAppDetector.getBrowserPackages(this))
            }
            lastWhitelistRefresh = now
        }
    }

    private fun isWhitelisted(packageName: String?): Boolean {
        if (packageName == null || packageName.isEmpty()) return true
        if (packageName == this.packageName) return true

        // Controllo prefissi (Infrastruttura produttori e sistema)
        if (ALWAYS_WHITELISTED_PREFIXES.any { packageName.startsWith(it) }) return true
        if (ALWAYS_WHITELISTED_EXACT.contains(packageName)) return true

        // Controllo dinamico IME (Tastiere terze parti)
        if (isInputMethod(packageName)) return true

        refreshWhitelistIfNeeded()
        return dynamicWhitelist.contains(packageName)
    }

    private fun isInputMethod(packageName: String): Boolean {
        val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        return imm?.enabledInputMethodList?.any { it.packageName == packageName } ?: false
    }

    private fun startPeriodicCheck() {
        checkTimer = android.os.Handler(android.os.Looper.getMainLooper())
        checkTimer?.postDelayed(object : Runnable {
            override fun run() {
                updateTodayScreenTimeRealTime()
                checkAndBlockIfNeeded()
                checkTimer?.postDelayed(this, checkInterval)
            }
        }, checkInterval)
    }

    private fun updateTodayScreenTimeRealTime() {
        checkDayChangeIfNeeded()
        val now = System.currentTimeMillis()
        if (currentApp != null && !isWhitelisted(currentApp) && lastWindowChangeTime > 0L) {
            val elapsed = now - lastWindowChangeTime
            if (elapsed > 0) {
                todayScreenTime += elapsed
                lastWindowChangeTime = now // Aggiorna baseline per il prossimo tick
                saveData()
            }
        }
    }

    private fun checkAndBlockIfNeeded() {
        if (!isBlockingEnabled() || !isSetupComplete()) return
        if (calculateRemainingMinutes() > 0) return

        val activePackage = currentApp
        if (!isWhitelisted(activePackage)) {
            openBlockedActivity()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val packageName = event.packageName?.toString() ?: return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                checkDayChangeIfNeeded()
                val now = System.currentTimeMillis()

                // Tracciamento tempo immediato su cambio finestra
                if (currentApp != null && !isWhitelisted(currentApp) && lastWindowChangeTime > 0L) {
                    val elapsed = now - lastWindowChangeTime
                    if (elapsed in 1..TimeUnit.MINUTES.toMillis(10)) {
                        todayScreenTime += elapsed
                    }
                }

                currentApp = packageName
                lastWindowChangeTime = now
                saveData()

                // Blocco immediato su cambio finestra usando calcolo real-time
                if (isBlockingEnabled() && isSetupComplete() && calculateRemainingMinutes() <= 0 && !isWhitelisted(packageName)) {
                    openBlockedActivity()
                }
            }
        }
    }

    private fun openBlockedActivity() {
        val now = System.currentTimeMillis()
        if (now - lastBlockedActivityTime < 1_500L) return
        lastBlockedActivityTime = now

        try {
            val intent = Intent(this, BlockedActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("blocked_package", currentApp)
            }
            startActivity(intent)
        } catch (e: Exception) {
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }

    private fun isBlockingEnabled(): Boolean = walkPrefs.getBoolean(PrefsKeys.KEY_BLOCKING_ENABLED, true)

    private fun isSetupComplete(): Boolean = walkPrefs.getBoolean(PrefsKeys.KEY_SETUP_COMPLETE, false)

    private fun calculateRemainingMinutes(): Long {
        checkDayChangeIfNeeded()
        val earned = walkPrefs.getLong(PrefsKeys.KEY_EARNED_SCREEN_TIME, 0L)
        val used = TimeUnit.MILLISECONDS.toMinutes(todayScreenTime)
        return maxOf(0L, earned - used)
    }

    private fun saveData() {
        checkDayChangeIfNeeded()
        screenPrefs.edit().apply {
            putLong(PrefsKeys.KEY_SCREEN_TIME, todayScreenTime)
            putString(PrefsKeys.KEY_LAST_DATE, lastSavedDate)
            putString(PrefsKeys.KEY_CURRENT_APP, currentApp)
            apply()
        }
    }
}
