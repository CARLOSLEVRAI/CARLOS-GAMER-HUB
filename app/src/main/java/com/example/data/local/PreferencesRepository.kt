package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "carlos_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val OLED_BLACK = booleanPreferencesKey("oled_black")
        val NOTIFY_GAMING = booleanPreferencesKey("notify_gaming")
        val NOTIFY_HARDWARE = booleanPreferencesKey("notify_hardware")
        val NOTIFY_FREE_GAMES = booleanPreferencesKey("notify_free_games")
        val NOTIFY_DEALS = booleanPreferencesKey("notify_deals")
        val NOTIFY_CRACK_WATCH = booleanPreferencesKey("notify_crack_watch")
        val LAST_NEWS_SYNC = longPreferencesKey("last_news_sync")
        val LAST_HARDWARE_SYNC = longPreferencesKey("last_hardware_sync")
        val LAST_CRACK_SYNC = longPreferencesKey("last_crack_sync")
        val LAST_DEALS_SYNC = longPreferencesKey("last_deals_sync")
        val LAST_GAMES_SYNC = longPreferencesKey("last_games_sync")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val BIO = stringPreferencesKey("bio")
        val PROFILE_PIC_URI = stringPreferencesKey("profile_pic_uri")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            oledBlack = prefs[Keys.OLED_BLACK] ?: true,
            notifyGamingNews = prefs[Keys.NOTIFY_GAMING] ?: true,
            notifyHardwareNews = prefs[Keys.NOTIFY_HARDWARE] ?: true,
            notifyFreeGames = prefs[Keys.NOTIFY_FREE_GAMES] ?: true,
            notifyDeals = prefs[Keys.NOTIFY_DEALS] ?: true,
            notifyCrackWatch = prefs[Keys.NOTIFY_CRACK_WATCH] ?: false,
            lastNewsSync = prefs[Keys.LAST_NEWS_SYNC] ?: 0L,
            lastHardwareSync = prefs[Keys.LAST_HARDWARE_SYNC] ?: 0L,
            lastCrackSync = prefs[Keys.LAST_CRACK_SYNC] ?: 0L,
            lastDealsSync = prefs[Keys.LAST_DEALS_SYNC] ?: 0L,
            lastGamesSync = prefs[Keys.LAST_GAMES_SYNC] ?: 0L,
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Commander",
            bio = prefs[Keys.BIO] ?: "",
            profilePicUri = prefs[Keys.PROFILE_PIC_URI] ?: ""
        )
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = if (code == "ar") "ar" else "en" }
    }

    suspend fun setOledBlack(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OLED_BLACK] = enabled }
    }

    suspend fun setNotifyGaming(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_GAMING] = enabled }
    }

    suspend fun setNotifyHardware(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_HARDWARE] = enabled }
    }

    suspend fun setNotifyFreeGames(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_FREE_GAMES] = enabled }
    }

    suspend fun setNotifyDeals(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_DEALS] = enabled }
    }

    suspend fun setNotifyCrackWatch(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_CRACK_WATCH] = enabled }
    }

    suspend fun updateLastSync(
        news: Long? = null,
        hardware: Long? = null,
        crack: Long? = null,
        deals: Long? = null,
        games: Long? = null
    ) {
        context.dataStore.edit { prefs ->
            news?.let { prefs[Keys.LAST_NEWS_SYNC] = it }
            hardware?.let { prefs[Keys.LAST_HARDWARE_SYNC] = it }
            crack?.let { prefs[Keys.LAST_CRACK_SYNC] = it }
            deals?.let { prefs[Keys.LAST_DEALS_SYNC] = it }
            games?.let { prefs[Keys.LAST_GAMES_SYNC] = it }
        }
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { prefs ->
            val trimmed = name.trim().take(40)
            prefs[Keys.DISPLAY_NAME] = trimmed.ifEmpty { "Commander" }
        }
    }

    suspend fun setBio(bio: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BIO] = bio.trim().take(200)
        }
    }

    suspend fun setProfilePicUri(uri: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_PIC_URI] = uri
        }
    }
}
