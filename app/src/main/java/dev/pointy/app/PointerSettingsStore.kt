package dev.pointy.app

import android.content.Context
import android.content.SharedPreferences

object PointerSettingsStore {
    const val MIN_TRAIL_DURATION_MS = 250L
    const val MAX_TRAIL_DURATION_MS = 5_000L
    const val DEFAULT_TRAIL_DURATION_MS = 1_000L

    private const val PREFERENCES_NAME = "pointy_settings"
    private const val KEY_TRAIL_DURATION = "trail_duration_ms"
    private const val KEY_APP_FILTER_ENABLED = "app_filter_enabled"
    private const val KEY_ALLOWED_PACKAGES = "allowed_packages"

    private fun preferences(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun trailDurationMillis(context: Context): Long =
        preferences(context).getLong(KEY_TRAIL_DURATION, DEFAULT_TRAIL_DURATION_MS)
            .coerceIn(MIN_TRAIL_DURATION_MS, MAX_TRAIL_DURATION_MS)

    fun setTrailDurationMillis(context: Context, durationMillis: Long) {
        preferences(context).edit()
            .putLong(KEY_TRAIL_DURATION, durationMillis.coerceIn(MIN_TRAIL_DURATION_MS, MAX_TRAIL_DURATION_MS))
            .apply()
    }

    fun isAppFilterEnabled(context: Context): Boolean =
        preferences(context).getBoolean(KEY_APP_FILTER_ENABLED, false)

    fun setAppFilterEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit().putBoolean(KEY_APP_FILTER_ENABLED, enabled).apply()
    }

    fun allowedPackages(context: Context): Set<String> =
        preferences(context).getStringSet(KEY_ALLOWED_PACKAGES, emptySet())?.toSet() ?: emptySet()

    fun setAllowedPackages(context: Context, packages: Set<String>) {
        preferences(context).edit().putStringSet(KEY_ALLOWED_PACKAGES, packages.toSet()).apply()
    }

    fun registerListener(
        context: Context,
        listener: SharedPreferences.OnSharedPreferenceChangeListener
    ) {
        preferences(context).registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterListener(
        context: Context,
        listener: SharedPreferences.OnSharedPreferenceChangeListener
    ) {
        preferences(context).unregisterOnSharedPreferenceChangeListener(listener)
    }
}
