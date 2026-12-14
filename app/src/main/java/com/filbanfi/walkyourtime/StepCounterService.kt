package com.filbanfi.walkyourtime

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.edit
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

/**
 * Foreground Service che mantiene attivo il sensore TYPE_STEP_COUNTER
 * anche quando l'app non è in primo piano.
 */
class StepCounterService : LifecycleService(), SensorEventListener {

    private lateinit var prefs: SharedPreferences
    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null

    private var todaySteps = 0
    private var sensorBaselineSteps = BASELINE_UNSET
    private var hcManager: HealthConnectManager? = null
    private var hcPollingJob: kotlinx.coroutines.Job? = null

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            PrefsKeys.KEY_DYNAMIC_NOTIFICATIONS,
            PrefsKeys.KEY_REMAINING_SCREEN_TIME,
            PrefsKeys.KEY_STEPS_PER_MINUTE -> updateNotification()
            PrefsKeys.KEY_STEP_SOURCE -> setupStepSource()
        }
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val DEFAULT_STEPS_PER_MINUTE = 100
        private const val MIN_SPM = 1
        private const val BASELINE_UNSET = -1
    }

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        hcManager = HealthConnectManager(this)

        loadTodaySteps()
        setupStepSource()
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
    }

    private fun setupStepSource() {
        val source = prefs.getString(PrefsKeys.KEY_STEP_SOURCE, PrefsKeys.STEP_SOURCE_PHONE)
        if (source == PrefsKeys.STEP_SOURCE_HEALTH_CONNECT) {
            unregisterStepSensor()
            startHealthConnectPolling()
        } else {
            stopHealthConnectPolling()
            registerStepSensor()
        }
    }

    private fun startHealthConnectPolling() {
        hcPollingJob?.cancel()
        hcPollingJob = lifecycleScope.launch {
            while (true) {
                handleDayChange()
                val hcSteps = hcManager?.readTodaySteps() ?: 0
                if (hcSteps >= 0) {
                    todaySteps = hcSteps
                    saveTodaySteps()
                    calculateAndPersistRemainingTime()
                    updateNotification()
                }
                delay(15000.milliseconds) // Poll every 15 seconds
            }
        }
    }

    private fun stopHealthConnectPolling() {
        hcPollingJob?.cancel()
        hcPollingJob = null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        startForeground(NOTIFICATION_ID, buildNotification())
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterStepSensor()
        saveTodaySteps()
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    private fun registerStepSensor() {
        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    private fun unregisterStepSensor() {
        try {
            sensorManager.unregisterListener(this)
        } catch (_: Exception) { }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        handleDayChange()
        val sensorTotal = event.values[0].toInt()
        if (sensorBaselineSteps == BASELINE_UNSET || sensorTotal < sensorBaselineSteps) {
            sensorBaselineSteps = sensorTotal
            saveTodaySteps()
        }
        val newStepsToday = sensorTotal - sensorBaselineSteps
        if (newStepsToday >= 0) {
            todaySteps = newStepsToday
            saveTodaySteps()
        }
        calculateAndPersistRemainingTime()
        updateNotification()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun loadTodaySteps() {
        val today = getTodayDate()
        val savedDate = prefs.getString(PrefsKeys.KEY_STEP_COUNTER_DATE, null)
        if (savedDate != today) {
            todaySteps = 0
            sensorBaselineSteps = BASELINE_UNSET
            prefs.edit {
                putString(PrefsKeys.KEY_STEP_COUNTER_DATE, today)
                putInt(PrefsKeys.KEY_TODAY_STEPS, 0)
                putInt(PrefsKeys.KEY_SENSOR_BASELINE, BASELINE_UNSET)
                putLong(PrefsKeys.KEY_EARNED_SCREEN_TIME, 0L)
                putLong(PrefsKeys.KEY_REMAINING_SCREEN_TIME, 0L)
            }
        } else {
            todaySteps = prefs.getInt(PrefsKeys.KEY_TODAY_STEPS, 0)
            sensorBaselineSteps = prefs.getInt(PrefsKeys.KEY_SENSOR_BASELINE, BASELINE_UNSET)
        }
    }

    private fun saveTodaySteps() {
        prefs.edit {
            putString(PrefsKeys.KEY_STEP_COUNTER_DATE, getTodayDate())
            putInt(PrefsKeys.KEY_TODAY_STEPS, todaySteps)
            putInt(PrefsKeys.KEY_SENSOR_BASELINE, sensorBaselineSteps)
        }
    }

    private fun calculateAndPersistRemainingTime() {
        val ratio = prefs.getInt(PrefsKeys.KEY_STEPS_PER_MINUTE, DEFAULT_STEPS_PER_MINUTE)
            .coerceAtLeast(MIN_SPM)
        val earnedScreenMinutes = todaySteps / ratio
        val usedScreenMinutes = ScreenTimeAccessibilityService.getScreenTimeInMinutes(this)
        val remaining = earnedScreenMinutes - usedScreenMinutes
        prefs.edit {
            putLong(PrefsKeys.KEY_REMAINING_SCREEN_TIME, remaining)
            putLong(PrefsKeys.KEY_EARNED_SCREEN_TIME, earnedScreenMinutes.toLong())
        }
    }

    private fun handleDayChange() {
        val today = getTodayDate()
        val savedDate = prefs.getString(PrefsKeys.KEY_STEP_COUNTER_DATE, null)
        if (savedDate != today) {
            todaySteps = 0
            sensorBaselineSteps = BASELINE_UNSET
            prefs.edit {
                putString(PrefsKeys.KEY_STEP_COUNTER_DATE, today)
                putInt(PrefsKeys.KEY_TODAY_STEPS, 0)
                putInt(PrefsKeys.KEY_SENSOR_BASELINE, BASELINE_UNSET)
                putLong(PrefsKeys.KEY_EARNED_SCREEN_TIME, 0L)
                putLong(PrefsKeys.KEY_REMAINING_SCREEN_TIME, 0L)
            }
            calculateAndPersistRemainingTime()
            updateNotification()
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_STOP_SERVICE
        }
        val stopPending = PendingIntent.getBroadcast(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val ratio = prefs.getInt(PrefsKeys.KEY_STEPS_PER_MINUTE, DEFAULT_STEPS_PER_MINUTE).coerceAtLeast(MIN_SPM)
        val earnedMinutes = todaySteps / ratio
        val remainingMinutes = prefs.getLong(PrefsKeys.KEY_REMAINING_SCREEN_TIME, 0L)
        val isDynamicEnabled = prefs.getBoolean(PrefsKeys.KEY_DYNAMIC_NOTIFICATIONS, true)

        val title = getString(R.string.notification_title)
        val content = getString(R.string.notification_text_with_steps, todaySteps, earnedMinutes)

        val builder = NotificationCompat.Builder(this, App.STEP_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setContentIntent(openPending)
            .addAction(0, getString(R.string.stop_action), stopPending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)

        if (Build.VERSION.SDK_INT >= 31) {
            builder.setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        }

        if (Build.VERSION.SDK_INT >= 35 && isDynamicEnabled) {
            val shortText = if (remainingMinutes > 0) "${remainingMinutes}m" else getString(R.string.notification_time_ended)
            try {
                val platformBuilder = Notification.Builder(this, App.STEP_CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(title)
                    .setContentText(content)
                    .setContentIntent(openPending)
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setCategory(Notification.CATEGORY_SERVICE)

                if (Build.VERSION.SDK_INT >= 31) {
                    platformBuilder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
                }

                val action = Notification.Action.Builder(0, getString(R.string.stop_action), stopPending).build()
                platformBuilder.addAction(action)

                // Use simple reflection to avoid KClass/javaClass issues in this environment
                val builderClass = platformBuilder.javaClass

                try {
                    val setPromotedMethod = builderClass.getMethod("setRequestPromotedOngoing", Boolean::class.javaPrimitiveType)
                    setPromotedMethod.invoke(platformBuilder, true)
                } catch (_: Exception) {}

                try {
                    val setShortTextMethod = builderClass.getMethod("setShortCriticalText", CharSequence::class.java)
                    setShortTextMethod.invoke(platformBuilder, shortText)
                } catch (_: Exception) {}

                return platformBuilder.build()
            } catch (_: Exception) { }
        }

        return builder.build()
    }

    private fun updateNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun getTodayDate(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}
