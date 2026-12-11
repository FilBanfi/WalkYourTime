# ── WalkYourTime 2.0 ProGuard / R8 Rules ─────────────────────────────────────

# Keep App Activities, Services, Receivers, and data models
-keep class com.filbanfi.walkyourtime.App { *; }
-keep class com.filbanfi.walkyourtime.MainActivity { *; }
-keep class com.filbanfi.walkyourtime.SettingsActivity { *; }
-keep class com.filbanfi.walkyourtime.OnboardingActivity { *; }
-keep class com.filbanfi.walkyourtime.BlockedActivity { *; }
-keep class com.filbanfi.walkyourtime.PermissionsRationaleActivity { *; }
-keep class com.filbanfi.walkyourtime.StepCounterService { *; }
-keep class com.filbanfi.walkyourtime.ScreenTimeAccessibilityService { *; }
-keep class com.filbanfi.walkyourtime.NotificationActionReceiver { *; }
-keep class com.filbanfi.walkyourtime.PrefsKeys { *; }
-keep class com.filbanfi.walkyourtime.HealthConnectManager { *; }

# Keep Jetpack Compose & Kotlin annotations
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Health Connect API
-keep class androidx.health.connect.client.HealthConnectClient { *; }
-keep class androidx.health.connect.client.permission.** { *; }
-keep class androidx.health.connect.client.records.** { *; }
-keep class androidx.health.connect.client.request.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory { *; }
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler { *; }

# JSON for Debug Export
-keep class org.json.JSONObject { *; }
-keep class org.json.JSONException { *; }

# General optimizations
-allowaccessmodification
