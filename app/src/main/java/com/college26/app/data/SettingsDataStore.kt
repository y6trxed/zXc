package com.college26.app.data

import android.content.Context
import androidx.datastore.preferences.core.BooleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.runtime.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

/**
 * Ключи настроек приложения (хранятся в DataStore Preferences).
 */
object SettingsKeys {
    val NotificationsEnabled = booleanPreferencesKey("notifications_enabled")
    val NotifyLessonStart5Min = booleanPreferencesKey("notify_lesson_start_5min")
    val NotifyLessonEnd1Min = booleanPreferencesKey("notify_lesson_end_1min")
    val NotifyBreakStarted = booleanPreferencesKey("notify_break_started")
    val NotifyNextLessonStarted = booleanPreferencesKey("notify_next_lesson_started")
    val TimeFormat24h = booleanPreferencesKey("time_format_24h")
    val WidgetEnabled = booleanPreferencesKey("widget_enabled")
}

/**
 * Репозиторий настроек на основе DataStore Preferences.
 * Единственный источник правды для пользовательских настроек.
 */
class SettingsDataStore(private val context: Context) {

    private val dataStore = context.preferencesDataStore(name = "college_settings")

    private fun <T> Flow<T>.safe() =
        this.catch { emptyFlow<T>() }

    val notificationsEnabled: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.NotificationsEnabled] ?: false }.safe()

    val notifyLessonStart5Min: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.NotifyLessonStart5Min] ?: true }.safe()

    val notifyLessonEnd1Min: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.NotifyLessonEnd1Min] ?: true }.safe()

    val notifyBreakStarted: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.NotifyBreakStarted] ?: true }.safe()

    val notifyNextLessonStarted: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.NotifyNextLessonStarted] ?: true }.safe()

    val timeFormat24h: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.TimeFormat24h] ?: true }.safe()

    val widgetEnabled: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.WidgetEnabled] ?: true }.safe()

    /** Сохранить значение булевой настройки. */
    suspend fun setBoolean(key: BooleanPreferencesKey, value: Boolean) {
        dataStore.edit { settings ->
            settings[key] = value
        }
    }

    companion object {
        @Volatile private var instance: SettingsDataStore? = null
        fun get(context: Context): SettingsDataStore {
            return instance ?: synchronized(this) {
                instance ?: SettingsDataStore(context.applicationContext).also { instance = it }
            }
        }
    }
}

/** Расширение для удобного доступа к репозиторию настроек из любого Context. */
val Context.settingsDataStore: SettingsDataStore
    get() = SettingsDataStore.get(this)
