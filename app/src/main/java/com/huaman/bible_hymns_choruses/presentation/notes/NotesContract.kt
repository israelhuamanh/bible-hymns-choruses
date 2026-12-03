package com.huaman.bible_hymns_choruses.presentation.notes

import androidx.compose.runtime.Immutable
import com.huaman.bible_hymns_choruses.core.util.DateSortOrder
import com.huaman.bible_hymns_choruses.domain.model.NoteItem
import com.huaman.bible_hymns_choruses.domain.model.VerseSearchMatch

@Immutable
data class NotesUiState(
    val isLoading: Boolean = true,
    val notes: List<NoteItem> = emptyList(),
    val filteredNotes: List<NoteItem> = emptyList(),
    val sortOrder: DateSortOrder = DateSortOrder.NEWEST_FIRST,
    val availableYears: List<Int> = emptyList(),
    val selectedYear: Int? = null,
    val availableMonths: List<Int> = emptyList(),
    val selectedMonth: Int? = null,
    val editingNoteId: Int = 0,
    val editingCreatedAt: Long? = null,
    val draftTitle: String = "",
    val draftContent: String = "",
    val draftImagePaths: List<String> = emptyList(),
    val draftAudioPaths: List<String> = emptyList(),
    val isRecordingAudio: Boolean = false,
    val recordingElapsedSeconds: Int = 0,
    val playingAudioPath: String? = null,
    val playingElapsedSeconds: Int = 0,
    val playingDurationSeconds: Int = 0,
    val previewImagePath: String? = null,
    val isDraftPinned: Boolean = false,
    val isQuickNoteSheetVisible: Boolean = false,
    val isVersePickerSheetVisible: Boolean = false,
    val verseSearchQuery: String = "",
    val isSearchingVerses: Boolean = false,
    val activeBibleVersionId: String = "RVR1960",
    val verseSearchMatches: List<VerseSearchMatch> = emptyList()
)

sealed interface NotesIntent {
    data object PrepareNewNote : NotesIntent
    data class LoadNoteForEdit(val noteId: Int) : NotesIntent
    data class UpdateTitle(val title: String) : NotesIntent
    data class UpdateContent(val content: String) : NotesIntent
    data class AttachImageUri(val uriString: String) : NotesIntent
    data class RemoveImagePath(val path: String) : NotesIntent
    data object StartAudioRecording : NotesIntent
    data object StopAudioRecording : NotesIntent
    data object CancelAudioRecording : NotesIntent
    data class RemoveAudioPath(val path: String) : NotesIntent
    data object PinActiveDraft : NotesIntent
    data object UnpinDraft : NotesIntent
    data class ToggleQuickNoteSheet(val visible: Boolean) : NotesIntent
    data class ToggleVersePickerSheet(val visible: Boolean) : NotesIntent
    data class UpdateVerseSearchQuery(val query: String) : NotesIntent
    data class AppendBibleExcerpt(val reference: String, val verseText: String) : NotesIntent
    data object SaveNote : NotesIntent
    data class DeleteNote(val id: Int) : NotesIntent
    data object UndoDeleteNote : NotesIntent
    data object ToggleSortOrder : NotesIntent
    data class SelectYear(val year: Int?) : NotesIntent
    data class SelectMonth(val month: Int?) : NotesIntent
    data class TogglePlayAudio(val path: String) : NotesIntent
    data class OpenImagePreview(val path: String?) : NotesIntent
}

sealed interface NotesEffect {
    data class ShowMessage(val message: String) : NotesEffect
    data class ShowUndoDelete(val message: String) : NotesEffect
    data object NoteSaved : NotesEffect
}

fun formatBibleExcerptForNote(reference: String, verseText: String): String {
    val cleanRef = reference.trim()
    val cleanText = verseText.trim()
    return if (cleanRef.isEmpty()) {
        "\"$cleanText\""
    } else {
        "$cleanRef\n\"$cleanText\""
    }
}

fun appendBibleExcerptToContent(currentContent: String, formattedExcerpt: String): String {
    if (formattedExcerpt.isBlank()) return currentContent
    return when {
        currentContent.isBlank() -> "$formattedExcerpt\n\n"
        currentContent.endsWith("\n\n") -> "$currentContent$formattedExcerpt\n\n"
        currentContent.endsWith("\n") -> "$currentContent\n$formattedExcerpt\n\n"
        else -> "$currentContent\n\n$formattedExcerpt\n\n"
    }
}
