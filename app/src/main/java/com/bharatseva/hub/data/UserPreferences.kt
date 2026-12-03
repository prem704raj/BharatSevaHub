package com.bharatseva.hub.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.localPreferences by preferencesDataStore(name = "bharatseva_preferences")

data class UserSettings(
    val acceptedDisclaimer: Boolean = false,
    val language: String = "en",
    val theme: String = "system",
    val state: String = "central"
)

@Singleton
class UserPreferences @Inject constructor(@ApplicationContext private val context: Context) {
    private val accepted = booleanPreferencesKey("disclaimer_accepted")
    private val language = stringPreferencesKey("language")
    private val theme = stringPreferencesKey("theme")
    private val state = stringPreferencesKey("state")
    private val bundledLanguages: Set<String> by lazy {
        runCatching { context.assets.list("translations")?.toSet().orEmpty() }.getOrDefault(emptySet())
    }

    val settings: Flow<UserSettings> = context.localPreferences.data.map { p ->
        UserSettings(
            acceptedDisclaimer = p[accepted] ?: false,
            language = AppLanguages.resolve(p[language], bundledLanguages),
            theme = p[theme] ?: "system",
            state = p[state]?.takeIf { it in Jurisdictions.all } ?: "central"
        )
    }

    suspend fun acceptDisclaimer() { context.localPreferences.edit { it[accepted] = true } }
    suspend fun setLanguage(value: String) { if (value in AppLanguages.available(bundledLanguages)) context.localPreferences.edit { it[language] = value } }
    suspend fun setTheme(value: String) { if (value in listOf("system", "light", "dark")) context.localPreferences.edit { it[theme] = value } }
    suspend fun setState(value: String) { if (value in Jurisdictions.all) context.localPreferences.edit { it[state] = value } }
}
