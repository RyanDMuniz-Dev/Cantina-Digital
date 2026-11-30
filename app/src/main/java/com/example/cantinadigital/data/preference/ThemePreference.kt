package com.example.cantinadigital.data.preference

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.emptyPreferences
import com.example.cantinadigital.data.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.datastore by preferencesDataStore(
    name = "cantina_preferences"
)

@Singleton
class ThemePreference @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private companion object {
        val THEME_MODE_KEY = stringPreferencesKey("themeMode")
    }

    private val datastore: DataStore<Preferences>
        get() = context.datastore

    val themeMode: Flow<ThemeMode> = datastore.data
        .catch { exception ->
            if (exception is androidx.datastore.core.IOException)
                emit(emptyPreferences())
            else
                throw exception
        }
        .map { preferences ->
            val savedTheme = preferences[THEME_MODE_KEY]

            savedTheme ?.let { value ->
                runCatching {
                    ThemeMode.valueOf(value)
                }.getOrNull()
            } ?: ThemeMode.SYSTEM
        }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        datastore.edit { preferences ->
            preferences[THEME_MODE_KEY] = themeMode.name
        }
    }

}