package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

private val Context.billCollectDataStore: DataStore<Preferences> by preferencesDataStore(name = "bill_collect_prefs")

data class AppSettings(
    val language: String = "bn", // "bn" or "en"
    val appLockEnabled: Boolean = false,
    val hasPinSet: Boolean = false,
    val fingerprintEnabled: Boolean = false,
    val autoLockMinutes: Int = 15, // 10, 15, 30, 60, or custom
    val lockOnBackground: Boolean = false,
    val remindersEnabled: Boolean = true,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val darkMode: Boolean = false,
    val lastBackgroundTimestamp: Long = 0L
) {
    val isBn: Boolean get() = language == "bn"
}

class PreferencesManager(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val FINGERPRINT_ENABLED = booleanPreferencesKey("fingerprint_enabled")
        val AUTO_LOCK_MINUTES = intPreferencesKey("auto_lock_minutes")
        val LOCK_ON_BACKGROUND = booleanPreferencesKey("lock_on_background")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LAST_BG_TIME = longPreferencesKey("last_background_timestamp")
    }

    val settingsFlow: Flow<AppSettings> = context.billCollectDataStore.data.map { prefs ->
        AppSettings(
            language = prefs[Keys.LANGUAGE] ?: "bn",
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            hasPinSet = !prefs[Keys.PIN_HASH].isNullOrEmpty(),
            fingerprintEnabled = prefs[Keys.FINGERPRINT_ENABLED] ?: false,
            autoLockMinutes = (prefs[Keys.AUTO_LOCK_MINUTES] ?: 15).coerceAtLeast(1),
            lockOnBackground = prefs[Keys.LOCK_ON_BACKGROUND] ?: false,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            reminderHour = (prefs[Keys.REMINDER_HOUR] ?: 9).coerceIn(0, 23),
            reminderMinute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            lastBackgroundTimestamp = prefs[Keys.LAST_BG_TIME] ?: 0L
        )
    }

    suspend fun getSettingsSnapshot(): AppSettings = settingsFlow.first()

    suspend fun setLanguage(language: String) {
        context.billCollectDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setPin(pin: String, enableLock: Boolean = true) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hash = hashPin(pin, salt)
        context.billCollectDataStore.edit { prefs ->
            prefs[Keys.PIN_SALT] = salt
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.APP_LOCK_ENABLED] = enableLock
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.billCollectDataStore.data.first()
        val storedHash = prefs[Keys.PIN_HASH] ?: return false
        val storedSalt = prefs[Keys.PIN_SALT] ?: return false
        return MessageDigest.isEqual(
            storedHash.toByteArray(Charsets.UTF_8),
            hashPin(pin, storedSalt).toByteArray(Charsets.UTF_8)
        )
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.billCollectDataStore.edit { it[Keys.APP_LOCK_ENABLED] = enabled }
    }

    suspend fun setFingerprintEnabled(enabled: Boolean) {
        context.billCollectDataStore.edit { it[Keys.FINGERPRINT_ENABLED] = enabled }
    }

    suspend fun setAutoLockMinutes(minutes: Int) {
        context.billCollectDataStore.edit { it[Keys.AUTO_LOCK_MINUTES] = minutes.coerceIn(1, 720) }
    }

    suspend fun setLockOnBackground(enabled: Boolean) {
        context.billCollectDataStore.edit { it[Keys.LOCK_ON_BACKGROUND] = enabled }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.billCollectDataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.billCollectDataStore.edit {
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.billCollectDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLastBackgroundTimestamp(timestamp: Long) {
        context.billCollectDataStore.edit { it[Keys.LAST_BG_TIME] = timestamp }
    }

    suspend fun restoreFromBackup(
        language: String,
        remindersEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        autoLockMinutes: Int,
        lockOnBackground: Boolean,
        darkMode: Boolean
    ) {
        context.billCollectDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language
            prefs[Keys.REMINDERS_ENABLED] = remindersEnabled
            prefs[Keys.REMINDER_HOUR] = reminderHour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = reminderMinute.coerceIn(0, 59)
            prefs[Keys.AUTO_LOCK_MINUTES] = autoLockMinutes.coerceIn(1, 720)
            prefs[Keys.LOCK_ON_BACKGROUND] = lockOnBackground
            prefs[Keys.DARK_MODE] = darkMode
        }
    }

    private fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$pin:bill_collect_v1".toByteArray(Charsets.UTF_8)
        return Base64.encodeToString(digest.digest(input), Base64.NO_WRAP)
    }
}
