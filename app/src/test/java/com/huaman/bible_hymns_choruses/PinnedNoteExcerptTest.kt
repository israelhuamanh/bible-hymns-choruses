package com.huaman.bible_hymns_choruses

import com.huaman.bible_hymns_choruses.presentation.notes.appendBibleExcerptToContent
import com.huaman.bible_hymns_choruses.presentation.notes.formatBibleExcerptForNote
import org.junit.Assert.assertEquals
import org.junit.Test

class PinnedNoteExcerptTest {

    @Test
    fun formatBibleExcerptForNote_includesReferenceAndQuotedText() {
        val formatted = formatBibleExcerptForNote(
            reference = "Juan 3:16 (RVR1960)",
            verseText = "Porque de tal manera amó Dios al mundo..."
        )
        assertEquals(
            "Juan 3:16 (RVR1960)\n\"Porque de tal manera amó Dios al mundo...\"",
            formatted
        )
    }

    @Test
    fun appendBibleExcerptToContent_preservesParagraphSpacingAcrossDraftStates() {
        val excerpt = formatBibleExcerptForNote("Salmos 23:1 (RVR1960)", "Jehová es mi pastor; nada me faltará.")

        assertEquals(
            "$excerpt\n\n",
            appendBibleExcerptToContent("", excerpt)
        )
        assertEquals(
            "Idea principal\n\n$excerpt\n\n",
            appendBibleExcerptToContent("Idea principal", excerpt)
        )
        assertEquals(
            "Idea principal\n\n$excerpt\n\n",
            appendBibleExcerptToContent("Idea principal\n", excerpt)
        )
        assertEquals(
            "Idea principal\n\n$excerpt\n\n",
            appendBibleExcerptToContent("Idea principal\n\n", excerpt)
        )
    }
}
