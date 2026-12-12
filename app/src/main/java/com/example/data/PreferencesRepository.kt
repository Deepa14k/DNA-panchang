package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.CalendarTradition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.panchangDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "panchang_preferences"
)

data class UserPreferences(
    val cityId: String = "delhi",
    val tradition: CalendarTradition = CalendarTradition.PURNIMANTA,
    val language: AppLanguage = AppLanguage.ENGLISH
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val TRADITION = stringPreferencesKey("tradition")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val preferencesFlow: Flow<UserPreferences> = context.panchangDataStore.data.map { prefs ->
        val cityId = prefs[Keys.CITY_ID] ?: "delhi"
        val tradition = prefs[Keys.TRADITION]?.let {
            runCatching { CalendarTradition.valueOf(it) }.getOrNull()
        } ?: CalendarTradition.PURNIMANTA
        val language = prefs[Keys.LANGUAGE]?.let {
            runCatching { AppLanguage.valueOf(it) }.getOrNull()
        } ?: AppLanguage.ENGLISH
        UserPreferences(cityId = cityId, tradition = tradition, language = language)
    }

    suspend fun setCityId(cityId: String) {
        context.panchangDataStore.edit { it[Keys.CITY_ID] = cityId }
        com.example.widget.DnaWidgetUpdater.refreshAll(context)
    }

    suspend fun setTradition(tradition: CalendarTradition) {
        context.panchangDataStore.edit { it[Keys.TRADITION] = tradition.name }
        com.example.widget.DnaWidgetUpdater.refreshAll(context)
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.panchangDataStore.edit { it[Keys.LANGUAGE] = language.name }
        com.example.widget.DnaWidgetUpdater.refreshAll(context)
    }
}
