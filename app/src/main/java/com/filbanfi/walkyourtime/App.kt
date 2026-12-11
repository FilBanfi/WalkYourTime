package com.filbanfi.walkyourtime

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.google.android.material.color.DynamicColors

class App : Application() {

    companion object {
        const val STEP_CHANNEL_ID = "step_counter_channel"
    }

    override fun onCreate() {
        super.onCreate()
        val sp = getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)
        val lang = sp.getString(PrefsKeys.KEY_LANGUAGE, "system") ?: "system"
        if (lang != "system") {
            val localeListCompat = LocaleListCompat.forLanguageTags(lang.replace("-r", "-"))
            AppCompatDelegate.setApplicationLocales(localeListCompat)
        } else {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
        }
        DynamicColors.applyToActivitiesIfAvailable(this)
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            STEP_CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT       // Aumentato per favorire la Now Bar
        ).apply {
            description = getString(R.string.notification_channel_desc)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}
