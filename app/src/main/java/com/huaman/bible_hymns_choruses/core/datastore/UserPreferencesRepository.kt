package com.huaman.bible_hymns_choruses.core.datastore

import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Offline-first user preferences model persisted via Jetpack DataStore:
 * - Last read Bible book ID and chapter number
 * - Reader & lyric font size (sp)
 * - Google Sans Flex variable axes: font weight (`wght`: 400..700) and grade (`GRAD`: -50..150)
 * - Theme preference (SYSTEM, LIGHT, DARK)
 * - Last active navigation tab (BIBLE, SONGS, BOOKMARKS)
 * - First-time onboarding completion state (`hasCompletedOnboarding`)
 */
@Immutable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Immutable
enum class ActiveAppTab {
    HOME,
    BIBLE,
    SONGS,
    BOOKMARKS;

    companion object {
        /**
         * Mapeo retrocompatible desde DataStore.
         * Valores antiguos como "NOTES" o desconocidos se resuelven de forma segura a [HOME].
         */
        fun fromStoredName(raw: String?): ActiveAppTab = when (raw) {
            HOME.name -> HOME
            BIBLE.name -> BIBLE
            SONGS.name -> SONGS
            BOOKMARKS.name -> BOOKMARKS
            else -> HOME
        }
    }
}

@Immutable
data class UserPreferences(
    val selectedBibleVersionId: String = DEFAULT_BIBLE_VERSION_ID,
    val lastBookId: Int = 1,          // Génesis
    val lastChapter: Int = 1,         // Capítulo 1
    val fontSizeSp: Float = DEFAULT_FONT_SIZE_SP,      // 14f .. 30f
    val fontWeight: Int = DEFAULT_FONT_WEIGHT,         // Google Sans Flex Weight (400..700)
    val fontGrade: Int = DEFAULT_FONT_GRADE,           // Google Sans Flex Grade (-50..150)
    val useSerifReadingFont: Boolean = DEFAULT_USE_SERIF_FONT,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val lastActiveTab: ActiveAppTab = ActiveAppTab.HOME,
    val hasCompletedOnboarding: Boolean = false,
    val liquidGlassEnabled: Boolean = false
) {
    companion object {
        const val DEFAULT_BIBLE_VERSION_ID = "RVR1960"
        const val DEFAULT_FONT_SIZE_SP = 18f
        const val DEFAULT_FONT_WEIGHT = 400
        const val DEFAULT_FONT_GRADE = 0
        const val DEFAULT_USE_SERIF_FONT = false
    }
}

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val SELECTED_BIBLE_VERSION_ID = stringPreferencesKey("selected_bible_version_id")
        val LAST_BOOK_ID = intPreferencesKey("last_book_id")
        val LAST_CHAPTER = intPreferencesKey("last_chapter")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val FONT_WEIGHT = intPreferencesKey("font_weight")
        val FONT_GRADE = intPreferencesKey("font_grade")
        val USE_SERIF_READING_FONT = booleanPreferencesKey("use_serif_reading_font")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_ACTIVE_TAB = stringPreferencesKey("last_active_tab")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val LIQUID_GLASS_ENABLED = booleanPreferencesKey("liquid_glass_enabled")
    }

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            val tabName = prefs[Keys.LAST_ACTIVE_TAB]
            val versionId = prefs[Keys.SELECTED_BIBLE_VERSION_ID]
                ?.takeIf { it.isNotBlank() }
                ?: UserPreferences.DEFAULT_BIBLE_VERSION_ID

            UserPreferences(
                selectedBibleVersionId = versionId,
                lastBookId = (prefs[Keys.LAST_BOOK_ID] ?: 1).coerceIn(1, 66),
                lastChapter = (prefs[Keys.LAST_CHAPTER] ?: 1).coerceAtLeast(1),
                fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: UserPreferences.DEFAULT_FONT_SIZE_SP).coerceIn(14f, 30f),
                fontWeight = (prefs[Keys.FONT_WEIGHT] ?: UserPreferences.DEFAULT_FONT_WEIGHT).coerceIn(300, 700),
                fontGrade = (prefs[Keys.FONT_GRADE] ?: UserPreferences.DEFAULT_FONT_GRADE).coerceIn(-50, 150),
                useSerifReadingFont = prefs[Keys.USE_SERIF_READING_FONT] ?: UserPreferences.DEFAULT_USE_SERIF_FONT,
                themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM),
                lastActiveTab = ActiveAppTab.fromStoredName(tabName),
                hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
                liquidGlassEnabled = prefs[Keys.LIQUID_GLASS_ENABLED] ?: false
            )
        }

    suspend fun completeOnboarding() {
        dataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = true
        }
    }

    suspend fun updateSelectedBibleVersion(versionId: String) {
        dataStore.edit { prefs ->
            prefs[Keys.SELECTED_BIBLE_VERSION_ID] = versionId
        }
    }

    suspend fun updateLastReadingPosition(bookId: Int, chapter: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_BOOK_ID] = bookId.coerceIn(1, 66)
            prefs[Keys.LAST_CHAPTER] = chapter.coerceAtLeast(1)
        }
    }

    suspend fun updateTypographySettings(
        fontSizeSp: Float? = null,
        fontWeight: Int? = null,
        fontGrade: Int? = null,
        useSerifReadingFont: Boolean? = null
    ) {
        dataStore.edit { prefs ->
            fontSizeSp?.let { prefs[Keys.FONT_SIZE_SP] = it.coerceIn(14f, 30f) }
            fontWeight?.let { prefs[Keys.FONT_WEIGHT] = it.coerceIn(300, 700) }
            fontGrade?.let { prefs[Keys.FONT_GRADE] = it.coerceIn(-50, 150) }
            useSerifReadingFont?.let { prefs[Keys.USE_SERIF_READING_FONT] = it }
        }
    }

    /**
     * Restablece únicamente las preferencias tipográficas de lectura (tamaño, grosor, grado y familia Serif)
     * sin alterar versión bíblica, libro/capítulo actual, tema global ni datos del usuario.
     */
    suspend fun resetReadingPreferences() {
        dataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE_SP] = UserPreferences.DEFAULT_FONT_SIZE_SP
            prefs[Keys.FONT_WEIGHT] = UserPreferences.DEFAULT_FONT_WEIGHT
            prefs[Keys.FONT_GRADE] = UserPreferences.DEFAULT_FONT_GRADE
            prefs[Keys.USE_SERIF_READING_FONT] = UserPreferences.DEFAULT_USE_SERIF_FONT
        }
    }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateLastActiveTab(tab: ActiveAppTab) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_ACTIVE_TAB] = tab.name
        }
    }

    suspend fun updateLiquidGlassEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.LIQUID_GLASS_ENABLED] = enabled
        }
    }
}
