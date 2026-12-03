package com.huaman.bible_hymns_choruses.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huaman.bible_hymns_choruses.core.datastore.UserPreferencesRepository
import com.huaman.bible_hymns_choruses.domain.usecase.GetBibleBooksUseCase
import com.huaman.bible_hymns_choruses.domain.usecase.ManageBookmarksUseCase
import com.huaman.bible_hymns_choruses.domain.usecase.ManageNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel de la pantalla Inicio.
 * Reutiliza exclusivamente fuentes de datos reales: preferencias de lectura en DataStore,
 * catálogo de libros bíblicos en Room, guardados recientes y conteo real de apuntes.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
    getBibleBooksUseCase: GetBibleBooksUseCase,
    manageBookmarksUseCase: ManageBookmarksUseCase,
    manageNotesUseCase: ManageNotesUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        userPreferencesRepository.userPreferencesFlow,
        getBibleBooksUseCase(),
        manageBookmarksUseCase.observeAll(),
        manageNotesUseCase.observeAll()
    ) { prefs, books, bookmarks, notes ->
        val currentBook = books.firstOrNull { it.id == prefs.lastBookId }
        val safeChapter = if (currentBook != null && currentBook.chapterCount > 0) {
            prefs.lastChapter.coerceIn(1, currentBook.chapterCount)
        } else {
            prefs.lastChapter.coerceAtLeast(1)
        }
        HomeUiState(
            isLoading = false,
            lastBookId = prefs.lastBookId,
            lastBookName = currentBook?.name,
            lastChapter = safeChapter,
            lastBookChapterCount = currentBook?.chapterCount ?: 0,
            selectedBibleVersionId = prefs.selectedBibleVersionId,
            totalBooksCount = books.size,
            recentBookmarks = bookmarks.take(MAX_RECENT_BOOKMARKS),
            notesCount = notes.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    private companion object {
        const val MAX_RECENT_BOOKMARKS = 3
    }
}
