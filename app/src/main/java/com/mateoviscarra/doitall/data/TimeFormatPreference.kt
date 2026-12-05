package com.mateoviscarra.doitall.data

import android.content.Context
import com.mateoviscarra.doitall.widget.HealthWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeFormatPreference {
    private const val PREFS_NAME = "time_format_prefs"
    private const val KEY_USE_24_HOUR = "use_24_hour"

    private val formatter24 = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    private val formatter12 = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
    private val dateTime24 = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' HH:mm", Locale.US)
    private val dateTime12 = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a", Locale.US)

    private val _flow = MutableStateFlow(false)

    @Volatile
    private var initialized = false

    private fun ensureInitialized(context: Context): Boolean {
        val appContext = context.applicationContext
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    _flow.value = prefs.getBoolean(KEY_USE_24_HOUR, false)
                    initialized = true
                }
            }
        }
        return _flow.value
    }

    fun is24Hour(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val value = prefs.getBoolean(KEY_USE_24_HOUR, false)
        _flow.value = value
        initialized = true
        return value
    }

    fun flow(context: Context): StateFlow<Boolean> {
        ensureInitialized(context)
        return _flow.asStateFlow()
    }

    fun setUse24Hour(context: Context, use24Hour: Boolean) {
        val appContext = context.applicationContext
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_USE_24_HOUR, use24Hour)
            .apply()
        initialized = true
        _flow.value = use24Hour
        HealthWidgetProvider.refreshAll(appContext)
    }

    fun formatLocalTime(time: LocalTime, use24Hour: Boolean): String =
        time.format(if (use24Hour) formatter24 else formatter12)

    fun formatTime(hhmm: String, use24Hour: Boolean): String {
        val trimmed = hhmm.trim()
        if (trimmed.isBlank()) return trimmed
        val parsed = runCatching { LocalTime.parse(trimmed) }.getOrNull()
            ?: runCatching { LocalTime.parse(trimmed, DateTimeFormatter.ofPattern("H:mm", Locale.US)) }.getOrNull()
            ?: return trimmed
        return formatLocalTime(parsed, use24Hour)
    }

    fun formatEpochDateTime(epochMillis: Long, use24Hour: Boolean): String {
        return Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .format(if (use24Hour) dateTime24 else dateTime12)
    }
}
