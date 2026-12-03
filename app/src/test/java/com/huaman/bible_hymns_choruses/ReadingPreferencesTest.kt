package com.huaman.bible_hymns_choruses

import com.huaman.bible_hymns_choruses.core.datastore.UserPreferences
import com.huaman.bible_hymns_choruses.ui.theme.GoogleSansFlexFontFamily
import com.huaman.bible_hymns_choruses.ui.theme.ReadingSerifFontFamily
import com.huaman.bible_hymns_choruses.ui.theme.readerBodyTextStyle
import com.huaman.bible_hymns_choruses.ui.theme.readerHeadingTextStyle
import com.huaman.bible_hymns_choruses.ui.theme.readerLabelTextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Unit tests verifying Serif / Sans Serif typography switching, font size clamping (14..30sp),
 * and default reading preferences.
 */
class ReadingPreferencesTest {

    @Test
    fun defaultPreferences_useSansSerifAnd18sp() {
        val prefs = UserPreferences()
        assertEquals(18f, prefs.fontSizeSp, 0.001f)
        assertEquals(400, prefs.fontWeight)
        assertEquals(0, prefs.fontGrade)
        assertFalse(prefs.useSerifReadingFont)
    }

    @Test
    fun readerStyles_switchBetweenSansSerifAndSerifFontFamily() {
        val sansBody = readerBodyTextStyle(fontSizeSp = 18f, useSerif = false)
        val serifBody = readerBodyTextStyle(fontSizeSp = 18f, useSerif = true)
        val serifHeading = readerHeadingTextStyle(fontSizeSp = 18f, useSerif = true)
        val serifLabel = readerLabelTextStyle(fontSizeSp = 18f, useSerif = true)

        assertEquals(GoogleSansFlexFontFamily, sansBody.fontFamily)
        assertEquals(ReadingSerifFontFamily, serifBody.fontFamily)
        assertEquals(ReadingSerifFontFamily, serifHeading.fontFamily)
        assertEquals(ReadingSerifFontFamily, serifLabel.fontFamily)
    }

    @Test
    fun readerBodyTextStyle_clampsFontSizeWithin14To30sp() {
        assertEquals(14f, readerBodyTextStyle(fontSizeSp = 8f).fontSize.value, 0.001f)
        assertEquals(30f, readerBodyTextStyle(fontSizeSp = 42f).fontSize.value, 0.001f)
        assertEquals(30f * 1.58f, readerBodyTextStyle(fontSizeSp = 30f).lineHeight.value, 0.01f)
    }
}
