package com.taxicaja.app.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val DATA_STORE_NAME = "user_preferences"

private val Context.dataStore by preferencesDataStore(DATA_STORE_NAME)

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val USER_ROLE = stringPreferencesKey("user_role")
        val TAX_PERCENT = intPreferencesKey("tax_percent")
        val MAINTENANCE_PERCENT = intPreferencesKey("maintenance_percent")
        val SAVINGS_PERCENT = intPreferencesKey("savings_percent")
        val DEFAULT_VEHICLE = stringPreferencesKey("default_vehicle")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            role = prefs[Keys.USER_ROLE] ?: UserRole.DRIVER,
            taxPercent = prefs[Keys.TAX_PERCENT] ?: 10,
            maintenancePercent = prefs[Keys.MAINTENANCE_PERCENT] ?: 5,
            savingsPercent = prefs[Keys.SAVINGS_PERCENT] ?: 5,
            defaultVehicleId = prefs[Keys.DEFAULT_VEHICLE] ?: "default",
            dailyReminderEnabled = prefs[Keys.DAILY_REMINDER] ?: true
        )
    }

    suspend fun updateRole(role: String) {
        updatePreference(Keys.USER_ROLE, role)
    }

    suspend fun updatePercentages(tax: Int, maintenance: Int, savings: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TAX_PERCENT] = tax
            prefs[Keys.MAINTENANCE_PERCENT] = maintenance
            prefs[Keys.SAVINGS_PERCENT] = savings
        }
    }

    suspend fun updateDailyReminder(enabled: Boolean) {
        updatePreference(Keys.DAILY_REMINDER, enabled)
    }

    private suspend fun <T> updatePreference(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { prefs ->
            prefs[key] = value
        }
    }
}

data class UserPreferences(
    val role: String,
    val taxPercent: Int,
    val maintenancePercent: Int,
    val savingsPercent: Int,
    val defaultVehicleId: String,
    val dailyReminderEnabled: Boolean
)

object UserRole {
    const val DRIVER = "driver"
    const val OWNER = "owner"
}
