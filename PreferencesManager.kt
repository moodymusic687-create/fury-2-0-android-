package com.fury.assistant.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fury.assistant.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "fury_prefs")

class PreferencesManager(private val context: Context) {
    companion object {
        val BACKEND_URL = stringPreferencesKey("backend_url")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val WAKE_WORD_ENABLED = booleanPreferencesKey("wake_word_enabled")
        val WEDNESDAY_IS_TEST = booleanPreferencesKey("wednesday_is_test")
    }

    val backendUrl: Flow<String> = context.dataStore.data.map {
        it[BACKEND_URL] ?: BuildConfig.DEFAULT_BACKEND_URL
    }

    val ttsEnabled: Flow<Boolean> = context.dataStore.data.map {
        it[TTS_ENABLED] ?: true
    }

    val wakeWordEnabled: Flow<Boolean> = context.dataStore.data.map {
        it[WAKE_WORD_ENABLED] ?: false
    }

    val wednesdayIsTest: Flow<Boolean> = context.dataStore.data.map {
        it[WEDNESDAY_IS_TEST] ?: true
    }

    suspend fun setBackendUrl(url: String) {
        context.dataStore.edit { it[BACKEND_URL] = url.trimEnd('/') }
    }

    suspend fun setTtsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[TTS_ENABLED] = enabled }
    }

    suspend fun setWakeWordEnabled(enabled: Boolean) {
        context.dataStore.edit { it[WAKE_WORD_ENABLED] = enabled }
    }

    suspend fun setWednesdayIsTest(isTest: Boolean) {
        context.dataStore.edit { it[WEDNESDAY_IS_TEST] = isTest }
    }
}
