package app.pockyvps.data

import android.content.Context
import app.pockyvps.service.NotificationMode

enum class ThemeMode { SYSTEM, LIGHT, DARK, AMOLED }

/** Small user preferences, stored in SharedPreferences. */
class Prefs(context: Context) {
    private val prefs = context.getSharedPreferences("pockyvps", Context.MODE_PRIVATE)

    var onboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING, value).apply()

    var themeMode: ThemeMode
        get() = runCatching {
            ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)!!)
        }.getOrDefault(ThemeMode.SYSTEM)
        set(value) = prefs.edit().putString(KEY_THEME, value.name).apply()

    var dynamicColor: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC, true)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC, value).apply()

    var accent: String
        get() = prefs.getString(KEY_ACCENT, "blue") ?: "blue"
        set(value) = prefs.edit().putString(KEY_ACCENT, value).apply()

    var notificationMode: NotificationMode
        get() = runCatching {
            NotificationMode.valueOf(
                prefs.getString(KEY_NOTIFICATION, NotificationMode.MINIMAL.name)!!
            )
        }.getOrDefault(NotificationMode.MINIMAL)
        set(value) = prefs.edit().putString(KEY_NOTIFICATION, value.name).apply()

    /** Total log storage budget across scripts, in megabytes. */
    var logLimitMb: Int
        get() = prefs.getInt(KEY_LOG_LIMIT, 20)
        set(value) = prefs.edit().putInt(KEY_LOG_LIMIT, value).apply()

    var lastUpdateCheckMillis: Long
        get() = prefs.getLong(KEY_LAST_UPDATE_CHECK, 0)
        set(value) = prefs.edit()
            .putLong(KEY_LAST_UPDATE_CHECK, value).apply()

    /** Version the user tapped Later on; do not nag again that day. */
    var dismissedUpdateVersion: String
        get() = prefs.getString(KEY_DISMISSED_UPDATE, "") ?: ""
        set(value) = prefs.edit()
            .putString(KEY_DISMISSED_UPDATE, value).apply()

    var statsEnabled: Boolean
        get() = prefs.getBoolean(KEY_STATS_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_STATS_ENABLED, value).apply()

    var tourSeen: Boolean
        get() = prefs.getBoolean("tour_seen", false)
        set(value) = prefs.edit().putBoolean("tour_seen", value).apply()

    var statsIntervalSeconds: Int
        get() = prefs.getInt(KEY_STATS_INTERVAL, 15)
        set(value) = prefs.edit().putInt(KEY_STATS_INTERVAL, value).apply()

    private companion object {
        const val KEY_ONBOARDING = "onboarding_done"
        const val KEY_THEME = "theme_mode"
        const val KEY_DYNAMIC = "dynamic_color"
        const val KEY_ACCENT = "accent"
        const val KEY_NOTIFICATION = "notification_mode"
        const val KEY_LOG_LIMIT = "log_limit_mb"
        const val KEY_LAST_UPDATE_CHECK = "last_update_check"
        const val KEY_DISMISSED_UPDATE = "dismissed_update"
        const val KEY_STATS_ENABLED = "stats_enabled"
        const val KEY_STATS_INTERVAL = "stats_interval"
    }
}
