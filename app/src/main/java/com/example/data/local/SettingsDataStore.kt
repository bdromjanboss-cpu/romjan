package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.OutputLanguage
import com.example.data.model.ReaderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readerSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "reader_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val OUTPUT_LANGUAGE = stringPreferencesKey("output_language")
        val TRANSLATE_TO_BENGALI = booleanPreferencesKey("translate_to_bengali")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val PITCH = floatPreferencesKey("pitch")
        val VOLUME = floatPreferencesKey("volume")
        val READ_AUTHOR_PREFIX = booleanPreferencesKey("read_author_prefix")
        val SKIP_DUPLICATES = booleanPreferencesKey("skip_duplicates")
        val READ_SUPER_CHATS = booleanPreferencesKey("read_super_chats")
        val READ_SUPER_CHATS_ONLY = booleanPreferencesKey("read_super_chats_only")
        val READ_MEMBERSHIPS = booleanPreferencesKey("read_memberships")
        val AUTO_START_ON_LIVE = booleanPreferencesKey("auto_start_on_live")
        val CUSTOM_YOUTUBE_API_KEY = stringPreferencesKey("custom_youtube_api_key")
        val HAS_SEEN_WELCOME = booleanPreferencesKey("has_seen_welcome")
    }

    val settingsFlow: Flow<ReaderSettings> = context.readerSettingsDataStore.data.map { prefs ->
        ReaderSettings(
            outputLanguageCode = prefs[Keys.OUTPUT_LANGUAGE] ?: OutputLanguage.BENGALI_BD.code,
            translateToBengali = prefs[Keys.TRANSLATE_TO_BENGALI] ?: true,
            speechRate = prefs[Keys.SPEECH_RATE] ?: 0.92f,
            pitch = prefs[Keys.PITCH] ?: 1.0f,
            volume = prefs[Keys.VOLUME] ?: 1.0f,
            readAuthorPrefix = prefs[Keys.READ_AUTHOR_PREFIX] ?: true,
            skipDuplicates = prefs[Keys.SKIP_DUPLICATES] ?: true,
            readSuperChats = prefs[Keys.READ_SUPER_CHATS] ?: true,
            readSuperChatsOnly = prefs[Keys.READ_SUPER_CHATS_ONLY] ?: false,
            readMemberships = prefs[Keys.READ_MEMBERSHIPS] ?: true,
            autoStartOnLive = prefs[Keys.AUTO_START_ON_LIVE] ?: false,
            customYouTubeApiKey = prefs[Keys.CUSTOM_YOUTUBE_API_KEY] ?: "",
            hasSeenWelcome = prefs[Keys.HAS_SEEN_WELCOME] ?: false
        )
    }

    suspend fun update(transform: (ReaderSettings) -> ReaderSettings) {
        context.readerSettingsDataStore.edit { prefs ->
            val current = ReaderSettings(
                outputLanguageCode = prefs[Keys.OUTPUT_LANGUAGE] ?: OutputLanguage.BENGALI_BD.code,
                translateToBengali = prefs[Keys.TRANSLATE_TO_BENGALI] ?: true,
                speechRate = prefs[Keys.SPEECH_RATE] ?: 0.92f,
                pitch = prefs[Keys.PITCH] ?: 1.0f,
                volume = prefs[Keys.VOLUME] ?: 1.0f,
                readAuthorPrefix = prefs[Keys.READ_AUTHOR_PREFIX] ?: true,
                skipDuplicates = prefs[Keys.SKIP_DUPLICATES] ?: true,
                readSuperChats = prefs[Keys.READ_SUPER_CHATS] ?: true,
                readSuperChatsOnly = prefs[Keys.READ_SUPER_CHATS_ONLY] ?: false,
                readMemberships = prefs[Keys.READ_MEMBERSHIPS] ?: true,
                autoStartOnLive = prefs[Keys.AUTO_START_ON_LIVE] ?: false,
                customYouTubeApiKey = prefs[Keys.CUSTOM_YOUTUBE_API_KEY] ?: "",
                hasSeenWelcome = prefs[Keys.HAS_SEEN_WELCOME] ?: false
            )
            val next = transform(current)
            prefs[Keys.OUTPUT_LANGUAGE] = next.outputLanguageCode
            prefs[Keys.TRANSLATE_TO_BENGALI] = next.translateToBengali
            prefs[Keys.SPEECH_RATE] = next.speechRate
            prefs[Keys.PITCH] = next.pitch
            prefs[Keys.VOLUME] = next.volume
            prefs[Keys.READ_AUTHOR_PREFIX] = next.readAuthorPrefix
            prefs[Keys.SKIP_DUPLICATES] = next.skipDuplicates
            prefs[Keys.READ_SUPER_CHATS] = next.readSuperChats
            prefs[Keys.READ_SUPER_CHATS_ONLY] = next.readSuperChatsOnly
            prefs[Keys.READ_MEMBERSHIPS] = next.readMemberships
            prefs[Keys.AUTO_START_ON_LIVE] = next.autoStartOnLive
            prefs[Keys.CUSTOM_YOUTUBE_API_KEY] = next.customYouTubeApiKey
            prefs[Keys.HAS_SEEN_WELCOME] = next.hasSeenWelcome
        }
    }
}
