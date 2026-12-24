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

    private companion object {
        const val KEY_ONBOARDING = "onboarding_done"
        const val KEY_THEME = "theme_mode"
        const val KEY_DYNAMIC = "dynamic_color"
        const val KEY_ACCENT = "accent"
        const val KEY_NOTIFICATION = "notification_mode"
    }
}
