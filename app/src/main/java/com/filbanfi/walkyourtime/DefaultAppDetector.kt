package com.filbanfi.walkyourtime

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.telecom.TelecomManager

/**
 * Rilevatore dinamico di categorie di app.
 * Invece di liste hardcoded, interroga il sistema per capire cosa fa un'app.
 */
object DefaultAppDetector {

    /** Ritorna tutti i pacchetti che possono fungere da Home (Launcher). */
    fun getAllLaunchers(context: Context): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return queryAllPackages(context, intent)
    }

    /** Ritorna tutti i pacchetti che possono effettuare chiamate (Dialer). */
    fun getAllDialers(context: Context): Set<String> {
        val intent = Intent(Intent.ACTION_DIAL)
        val dialers = queryAllPackages(context, intent).toMutableSet()
        // Fallback per componenti telecom vitali
        dialers.add("com.android.server.telecom")
        dialers.add("com.google.android.dialer")
        dialers.add("com.samsung.android.dialer")
        return dialers
    }

    /** Ritorna i pacchetti legati alle Impostazioni di sistema. */
    fun getSettingsPackages(context: Context): Set<String> {
        val packages = mutableSetOf<String>()
        val intent = Intent(Settings.ACTION_SETTINGS)
        packages.addAll(queryAllPackages(context, intent))
        
        // Google Settings e varianti comuni
        packages.add("com.android.settings")
        packages.add("com.google.android.gms")
        packages.add("com.google.android.as")
        return packages
    }

    /** Ritorna i pacchetti per le utility critiche (Condivisione, Installazione, Permessi). */
    fun getCriticalSystemPackages(context: Context): Set<String> {
        val packages = mutableSetOf<String>()

        // 1. Installatore Pacchetti (permette disinstallazione)
        val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply { type = "application/vnd.android.package-archive" }
        packages.addAll(queryAllPackages(context, installIntent))
        
        // 2. Intent Resolver (Menu "Condividi con" / "Apri con")
        val shareIntent = Intent(Intent.ACTION_CHOOSER)
        packages.addAll(queryAllPackages(context, shareIntent))
        
        // 3. Document Picker / Files app di sistema
        val docsIntent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }
        packages.addAll(queryAllPackages(context, docsIntent))

        // 4. Fallback nomi pacchetti comuni per questi servizi
        packages.addAll(setOf(
            "com.android.packageinstaller", "com.google.android.packageinstaller",
            "com.android.permissioncontroller", "com.google.android.permissioncontroller",
            "com.android.documentsui", "com.google.android.documentsui"
        ))

        return packages
    }

    fun getDefaultLauncher(context: Context): String? {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return queryPrimaryPackage(context, intent)
    }

    fun getDefaultDialer(context: Context): String? {
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        return telecomManager?.defaultDialerPackage
    }

    fun getDefaultSmsApp(context: Context): String? {
        val intent = Intent(Intent.ACTION_SENDTO).apply { data = Uri.parse("smsto:") }
        return queryPrimaryPackage(context, intent)
    }

    fun getCameraPackages(context: Context): Set<String> {
        val packages = mutableSetOf<String>()
        packages.addAll(queryAllPackages(context, Intent(MediaStore.ACTION_IMAGE_CAPTURE)))
        packages.addAll(queryAllPackages(context, Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)))
        return packages
    }

    fun getGalleryPackages(context: Context): Set<String> {
        val packages = mutableSetOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            packages.addAll(queryAllPackages(context, Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_GALLERY)))
        }
        packages.addAll(queryAllPackages(context, Intent(Intent.ACTION_VIEW).apply { type = "image/*" }))
        return packages
    }

    fun getBrowserPackages(context: Context): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER)
        return queryAllPackages(context, intent)
    }

    fun getMessagingPackages(context: Context): Set<String> {
        return setOf(
            "com.whatsapp", "org.telegram.messenger", "jp.naver.line.android",
            "com.tencent.mm", "com.facebook.orca", "com.viber.voip", 
            "com.discord", "com.google.android.apps.dynamite"
        )
    }

    private fun queryPrimaryPackage(context: Context, intent: Intent): String? {
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName
    }

    private fun queryAllPackages(context: Context, intent: Intent): Set<String> {
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.queryIntentActivities(intent, 0)
        }
        return resolveInfos.mapNotNull { it.activityInfo.packageName }.toSet()
    }
}
