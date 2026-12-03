package com.huaman.bible_hymns_choruses

import com.huaman.bible_hymns_choruses.core.datastore.ActiveAppTab
import com.huaman.bible_hymns_choruses.core.datastore.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests verifying backwards-compatible persistence of [ActiveAppTab]
 * and default [ActiveAppTab.HOME] destination for fresh installations.
 */
class ActiveAppTabPersistenceTest {

    @Test
    fun defaultPreferences_startsOnHome() {
        assertEquals(ActiveAppTab.HOME, UserPreferences().lastActiveTab)
    }

    @Test
    fun fromStoredName_restoresAllValidTabs() {
        assertEquals(ActiveAppTab.HOME, ActiveAppTab.fromStoredName("HOME"))
        assertEquals(ActiveAppTab.BIBLE, ActiveAppTab.fromStoredName("BIBLE"))
        assertEquals(ActiveAppTab.SONGS, ActiveAppTab.fromStoredName("SONGS"))
        assertEquals(ActiveAppTab.BOOKMARKS, ActiveAppTab.fromStoredName("BOOKMARKS"))
    }

    @Test
    fun fromStoredName_fallsBackSafelyForLegacyAndUnknownValues() {
        assertEquals(ActiveAppTab.HOME, ActiveAppTab.fromStoredName("NOTES"))
        assertEquals(ActiveAppTab.HOME, ActiveAppTab.fromStoredName(null))
        assertEquals(ActiveAppTab.HOME, ActiveAppTab.fromStoredName(""))
        assertEquals(ActiveAppTab.HOME, ActiveAppTab.fromStoredName("UNKNOWN_TAB"))
    }
}
