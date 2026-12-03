package com.huaman.bible_hymns_choruses.presentation.home

import androidx.compose.runtime.Immutable
import com.huaman.bible_hymns_choruses.core.datastore.UserPreferences
import com.huaman.bible_hymns_choruses.domain.model.BookmarkItem

@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val lastBookId: Int = 1,
    val lastBookName: String? = null,
    val lastChapter: Int = 1,
    val lastBookChapterCount: Int = 0,
    val selectedBibleVersionId: String = UserPreferences.DEFAULT_BIBLE_VERSION_ID,
    val totalBooksCount: Int = 0,
    val recentBookmarks: List<BookmarkItem> = emptyList(),
    val notesCount: Int = 0
)
