package com.example.schooldiary.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Расширение для создания DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "school_diary_prefs")

/**
 * Репозиторий для локального сохранения и загрузки данных дневника.
 */
class DiaryRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val stateKey = stringPreferencesKey("diary_state_json")

    /**
     * Поток актуального состояния дневника.
     */
    val diaryStateFlow: Flow<DiaryState> = context.dataStore.data.map { preferences ->
        val rawJson = preferences[stateKey]
        if (rawJson.isNullOrBlank()) {
            DiaryState()
        } else {
            runCatching { json.decodeFromString<DiaryState>(rawJson) }
                .getOrDefault(DiaryState())
        }
    }

    /**
     * Однократное чтение состояния (удобно для виджета).
     */
    suspend fun getState(): DiaryState {
        return diaryStateFlow.first()
    }

    /**
     * Сохранение нового состояния дневника.
     */
    suspend fun saveState(state: DiaryState) {
        context.dataStore.edit { preferences ->
            preferences[stateKey] = json.encodeToString(state)
        }
    }
}
