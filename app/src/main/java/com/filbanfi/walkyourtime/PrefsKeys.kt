package com.filbanfi.walkyourtime

/**
 * Single source of truth per tutti i nomi dei file SharedPreferences
 * e le relative chiavi. Usare sempre queste costanti, mai stringhe hardcoded.
 */
object PrefsKeys {

    // ─── File names ────────────────────────────────────────────────────────────

    /** Preferenze principali dell'app (passi, blocco, onboarding, ratio). */
    const val WALK_PREFS = "walk_prefs"

    /** Preferenze dedicate al tracciamento del tempo schermo. */
    const val SCREEN_TIME_PREFS = "screen_time_prefs"

    // ─── walk_prefs ────────────────────────────────────────────────────────────

    /** Flag: l'onboarding è già stato mostrato. */
    const val KEY_ONBOARDING_SHOWN = "onboarding_shown"

    /** Flag: la configurazione iniziale è terminata (abilita il blocco). */
    const val KEY_SETUP_COMPLETE = "setup_complete"

    /** Il passo attuale del tutorial (0-5, 6=finito). */
    const val KEY_TUTORIAL_STEP = "tutorial_step_index"

    /** Numero di passi necessari per guadagnare 1 minuto di schermo. */
    const val KEY_STEPS_PER_MINUTE = "steps_per_minute_ratio"

    /** Data (yyyy-MM-dd) dell'ultimo reset del contatore passi. */
    const val KEY_STEP_COUNTER_DATE = "step_counter_date"

    /** Passi totali accumulati oggi. */
    const val KEY_TODAY_STEPS = "today_steps"

    /**
     * Baseline del sensore TYPE_STEP_COUNTER al momento del primo evento.
     * Valore -1 = baseline non ancora inizializzata.
     */
    const val KEY_SENSOR_BASELINE = "sensor_baseline"

    /** Flag: il blocco schermo è attivo. */
    const val KEY_BLOCKING_ENABLED = "blockingenabled"

    /** Minuti di schermo residui (calcolati da MainActivity, letti dal Service). */
    const val KEY_REMAINING_SCREEN_TIME = "remaining_screen_time"

    /** Minuti di schermo guadagnati oggi (passi / ratio). */
    const val KEY_EARNED_SCREEN_TIME = "earned_screen_time"

    // ─── screen_time_prefs ─────────────────────────────────────────────────────

    /** Millisecondi di schermo usati oggi. */
    const val KEY_SCREEN_TIME = "today_screen_time"

    /** Data (yyyy-MM-dd) dell'ultimo reset del tempo schermo. */
    const val KEY_LAST_DATE = "last_date"

    /** Package name dell'app attualmente in foreground (o null). */
    const val KEY_CURRENT_APP = "current_app"

    /** Timestamp dell'ultimo evento di cambio finestra (TYPE_WINDOW_STATE_CHANGED). */
    const val KEY_LAST_EVENT_TIME = "last_event_time"

    // ─── App Appearance & Locale ──────────────────────────────────────────────

    /**
     * Modalità tema: 0=Light, 1=Dark, 2=OLED, 3=HighAccessibility.
     */
    const val KEY_THEME_MODE = "theme_mode"

    /** Lingua selezionata (codice ISO es. "en", "it", "fr"). */
    const val KEY_LANGUAGE = "app_language"

    /** Flag: abilita le notifiche dinamiche (Live Updates / Now Bar). */
    const val KEY_DYNAMIC_NOTIFICATIONS = "dynamic_notifications"

    // ─── Step Source Selection ──────────────────────────────────────────────────

    /** Key per memorizzare la fonte dei passi selezionata: "phone" (default) o "health_connect" */
    const val KEY_STEP_SOURCE = "step_source"

    const val STEP_SOURCE_PHONE = "phone"
    const val STEP_SOURCE_HEALTH_CONNECT = "health_connect"

    // ─── Whitelist Toggles ─────────────────────────────────────────────────────

    const val KEY_ALLOW_CAMERA = "allow_camera"
    const val KEY_ALLOW_GALLERY = "allow_gallery"
    const val KEY_ALLOW_MESSAGING = "allow_messaging"
    const val KEY_ALLOW_BROWSER = "allow_browser"
}
