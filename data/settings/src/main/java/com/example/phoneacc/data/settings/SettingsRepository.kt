package com.example.phoneacc.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.preferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val DATASTORE_NAME = "phoneacc_settings"

val Context.settingsDataStore by preferencesDataStore(name = DATASTORE_NAME)

data class UserSettings(
    val darkTheme: Boolean = false,
    val dynamicColor: Boolean = true,
    val overlayEnabled: Boolean = false,
    val accessibilityGranted: Boolean = false,
    val microphoneGranted: Boolean = false,
    val screenCaptureGranted: Boolean = false,
    val vadTimeoutMs: Long = 3000,
    val ocrEnabled: Boolean = false,
    val synonyms: Map<String, String> = emptyMap()
)

class SettingsRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    val settings: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            overlayEnabled = prefs[Keys.OVERLAY_ENABLED] ?: false,
            accessibilityGranted = prefs[Keys.ACCESSIBILITY_GRANTED] ?: false,
            microphoneGranted = prefs[Keys.MIC_GRANTED] ?: false,
            screenCaptureGranted = prefs[Keys.SCREEN_CAPTURE_GRANTED] ?: false,
            vadTimeoutMs = (prefs[Keys.VAD_TIMEOUT]?.toLong() ?: 3000L),
            ocrEnabled = prefs[Keys.OCR_ENABLED] ?: false,
            synonyms = prefs[Keys.SYNONYMS_JSON]?.let { json.decodeFromString(it) } ?: emptyMap()
        )
    }

    suspend fun updateDarkTheme(enabled: Boolean) = update { it.copy(darkTheme = enabled) }
    suspend fun updateDynamicColor(enabled: Boolean) = update { it.copy(dynamicColor = enabled) }
    suspend fun updateOverlay(enabled: Boolean) = update { it.copy(overlayEnabled = enabled) }
    suspend fun updateAccessibility(granted: Boolean) = update { it.copy(accessibilityGranted = granted) }
    suspend fun updateMicrophone(granted: Boolean) = update { it.copy(microphoneGranted = granted) }
    suspend fun updateScreenCapture(granted: Boolean) = update { it.copy(screenCaptureGranted = granted) }
    suspend fun updateVadTimeout(timeout: Long) = update { it.copy(vadTimeoutMs = timeout) }
    suspend fun updateOcrEnabled(enabled: Boolean) = update { it.copy(ocrEnabled = enabled) }
    suspend fun updateSynonyms(synonyms: Map<String, String>) = update { it.copy(synonyms = synonyms) }

    private suspend fun update(transform: (UserSettings) -> UserSettings) {
        context.settingsDataStore.edit { prefs ->
            val current = settingsFromPreferences(prefs)
            val updated = transform(current)
            prefs[Keys.DARK_THEME] = updated.darkTheme
            prefs[Keys.DYNAMIC_COLOR] = updated.dynamicColor
            prefs[Keys.OVERLAY_ENABLED] = updated.overlayEnabled
            prefs[Keys.ACCESSIBILITY_GRANTED] = updated.accessibilityGranted
            prefs[Keys.MIC_GRANTED] = updated.microphoneGranted
            prefs[Keys.SCREEN_CAPTURE_GRANTED] = updated.screenCaptureGranted
            prefs[Keys.VAD_TIMEOUT] = updated.vadTimeoutMs.toFloat()
            prefs[Keys.OCR_ENABLED] = updated.ocrEnabled
            prefs[Keys.SYNONYMS_JSON] = json.encodeToString(updated.synonyms)
        }
    }

    private fun settingsFromPreferences(prefs: Preferences): UserSettings = UserSettings(
        darkTheme = prefs[Keys.DARK_THEME] ?: false,
        dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
        overlayEnabled = prefs[Keys.OVERLAY_ENABLED] ?: false,
        accessibilityGranted = prefs[Keys.ACCESSIBILITY_GRANTED] ?: false,
        microphoneGranted = prefs[Keys.MIC_GRANTED] ?: false,
        screenCaptureGranted = prefs[Keys.SCREEN_CAPTURE_GRANTED] ?: false,
        vadTimeoutMs = (prefs[Keys.VAD_TIMEOUT]?.toLong() ?: 3000L),
        ocrEnabled = prefs[Keys.OCR_ENABLED] ?: false,
        synonyms = prefs[Keys.SYNONYMS_JSON]?.let { runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrDefault(emptyMap()) }
            ?: emptyMap()
    )

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val ACCESSIBILITY_GRANTED = booleanPreferencesKey("accessibility_granted")
        val MIC_GRANTED = booleanPreferencesKey("mic_granted")
        val SCREEN_CAPTURE_GRANTED = booleanPreferencesKey("screen_capture")
        val VAD_TIMEOUT = floatPreferencesKey("vad_timeout")
        val OCR_ENABLED = booleanPreferencesKey("ocr_enabled")
        val SYNONYMS_JSON = preferencesKey<String>("synonyms")
    }
}
