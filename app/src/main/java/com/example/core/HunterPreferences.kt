package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hunterDataStore by preferencesDataStore(name = "hunter_ai_prefs")

data class AppPreferences(
    val themeId: String = "hunter_system",
    val reducedMotion: Boolean = false,
    val soundEnabled: Boolean = true,
    val ttsEnabled: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val reminderWorkout: Boolean = true,
    val reminderHydration: Boolean = true,
    val reminderSleep: Boolean = true,
    val reminderHabits: Boolean = true,
    val offlineNoticeDismissed: Boolean = false
)

class HunterPreferences(private val context: Context) {
    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_WORKOUT = booleanPreferencesKey("reminder_workout")
        val REMINDER_HYDRATION = booleanPreferencesKey("reminder_hydration")
        val REMINDER_SLEEP = booleanPreferencesKey("reminder_sleep")
        val REMINDER_HABITS = booleanPreferencesKey("reminder_habits")
        val OFFLINE_NOTICE_DISMISSED = booleanPreferencesKey("offline_notice_dismissed")
    }

    val preferences: Flow<AppPreferences> = context.hunterDataStore.data.map { prefs ->
        AppPreferences(
            themeId = prefs[Keys.THEME_ID] ?: "hunter_system",
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            reminderWorkout = prefs[Keys.REMINDER_WORKOUT] ?: true,
            reminderHydration = prefs[Keys.REMINDER_HYDRATION] ?: true,
            reminderSleep = prefs[Keys.REMINDER_SLEEP] ?: true,
            reminderHabits = prefs[Keys.REMINDER_HABITS] ?: true,
            offlineNoticeDismissed = prefs[Keys.OFFLINE_NOTICE_DISMISSED] ?: false
        )
    }

    suspend fun setThemeId(themeId: String) {
        context.hunterDataStore.edit { it[Keys.THEME_ID] = themeId }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.hunterDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.hunterDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setTtsEnabled(enabled: Boolean) {
        context.hunterDataStore.edit { it[Keys.TTS_ENABLED] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.hunterDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setReminderWorkout(enabled: Boolean) {
        context.hunterDataStore.edit { it[Keys.REMINDER_WORKOUT] = enabled }
    }

    suspend fun setReminderHydration(enabled: Boolean) {
        context.hunterDataStore.edit { it[Keys.REMINDER_HYDRATION] = enabled }
    }

    suspend fun setReminderSleep(enabled: Boolean) {
        context.hunterDataStore.edit { it[Keys.REMINDER_SLEEP] = enabled }
    }

    suspend fun setReminderHabits(enabled: Boolean) {
        context.hunterDataStore.edit { it[Keys.REMINDER_HABITS] = enabled }
    }
}
