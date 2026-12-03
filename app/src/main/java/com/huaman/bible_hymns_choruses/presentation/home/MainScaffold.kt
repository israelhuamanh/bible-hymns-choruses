@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.huaman.bible_hymns_choruses.presentation.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.huaman.bible_hymns_choruses.core.datastore.ActiveAppTab
import com.huaman.bible_hymns_choruses.core.datastore.ThemeMode
import com.huaman.bible_hymns_choruses.core.datastore.UserPreferences
import com.huaman.bible_hymns_choruses.core.datastore.UserPreferencesRepository
import com.huaman.bible_hymns_choruses.core.navigation.AppRoute
import com.huaman.bible_hymns_choruses.presentation.bookmarks.BookmarkDetailScreen
import com.huaman.bible_hymns_choruses.presentation.bookmarks.BookmarksScreen
import com.huaman.bible_hymns_choruses.presentation.bookmarks.BookmarksViewModel
import com.huaman.bible_hymns_choruses.presentation.notes.NoteEditorScreen
import com.huaman.bible_hymns_choruses.presentation.notes.NotesEffect
import com.huaman.bible_hymns_choruses.presentation.notes.NotesIntent
import com.huaman.bible_hymns_choruses.presentation.notes.NotesScreen
import com.huaman.bible_hymns_choruses.presentation.notes.NotesViewModel
import com.huaman.bible_hymns_choruses.presentation.notes.PinnedNoteFloatingPill
import com.huaman.bible_hymns_choruses.presentation.notes.QuickNoteModalSheet
import com.huaman.bible_hymns_choruses.presentation.notes.QuickVersePickerSheet
import com.huaman.bible_hymns_choruses.presentation.onboarding.FirstLaunchOnboardingSheet
import com.huaman.bible_hymns_choruses.presentation.reader.BibleReaderIntent
import com.huaman.bible_hymns_choruses.presentation.reader.BibleReaderScreen
import com.huaman.bible_hymns_choruses.presentation.reader.BibleReaderViewModel
import com.huaman.bible_hymns_choruses.presentation.search.GlobalSearchScreen
import com.huaman.bible_hymns_choruses.presentation.songs.SongDetailScreen
import com.huaman.bible_hymns_choruses.presentation.songs.SongsScreen
import com.huaman.bible_hymns_choruses.presentation.songs.SongsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class MainAppViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    val preferences: StateFlow<UserPreferences> = userPreferencesRepository.userPreferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferences(hasCompletedOnboarding = true)
        )

    val showOnboarding: StateFlow<Boolean> = userPreferencesRepository.userPreferencesFlow
        .map { !it.hasCompletedOnboarding }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )

    val themeMode: StateFlow<ThemeMode> = userPreferencesRepository.userPreferencesFlow
        .map { it.themeMode }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ThemeMode.SYSTEM
        )

    val initialActiveTab: StateFlow<ActiveAppTab?> = userPreferencesRepository.userPreferencesFlow
        .map<UserPreferences, ActiveAppTab?> { it.lastActiveTab }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    fun setActiveTab(tab: ActiveAppTab) {
        viewModelScope.launch {
            userPreferencesRepository.updateLastActiveTab(tab)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            userPreferencesRepository.completeOnboarding()
        }
    }
}

private enum class MainDestination(
    val tab: ActiveAppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(
        tab = ActiveAppTab.HOME,
        label = "Inicio",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BIBLE(
        tab = ActiveAppTab.BIBLE,
        label = "Biblia",
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
    ),
    SONGS(
        tab = ActiveAppTab.SONGS,
        label = "Cantos",
        selectedIcon = Icons.Rounded.LibraryMusic,
        unselectedIcon = Icons.Outlined.LibraryMusic
    ),
    BOOKMARKS(
        tab = ActiveAppTab.BOOKMARKS,
        label = "Guardados",
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder
    )
}

@Composable
fun MainScaffold(
    modifier: Modifier = Modifier,
    appViewModel: MainAppViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    val showOnboarding by appViewModel.showOnboarding.collectAsStateWithLifecycle()

    val homeViewModel: HomeViewModel = hiltViewModel()
    val bibleViewModel: BibleReaderViewModel = hiltViewModel()
    val songsViewModel: SongsViewModel = hiltViewModel()
    val bookmarksViewModel: BookmarksViewModel = hiltViewModel()
    val notesViewModel: NotesViewModel = hiltViewModel()

    val notesUiState by notesViewModel.uiState.collectAsStateWithLifecycle()
    val bibleUiState by bibleViewModel.uiState.collectAsStateWithLifecycle()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination
    val isOnMainTabs = currentDestination == null || currentDestination.hasRoute<AppRoute.BibleReaderRoute>()
    val isOnNotesOrEditorRoute = currentDestination != null && (
        currentDestination.hasRoute<AppRoute.NotesRoute>() ||
            currentDestination.hasRoute<AppRoute.NoteEditorRoute>()
        )

    val homeListState = rememberLazyListState()
    val bibleListState = rememberLazyListState()
    val songsListState = rememberLazyListState()
    val bookmarksListState = rememberLazyListState()
    val notesListState = rememberLazyListState()

    val initialActiveTab by appViewModel.initialActiveTab.collectAsStateWithLifecycle()
    val resolvedInitialTab = initialActiveTab
    if (resolvedInitialTab == null) {
        Box(modifier = modifier.fillMaxSize())
        return
    }

    var activeTab by rememberSaveable { mutableStateOf(resolvedInitialTab) }
    var visitedTabs by remember { mutableStateOf(setOf(resolvedInitialTab)) }

    LaunchedEffect(activeTab) {
        if (activeTab !in visitedTabs) {
            visitedTabs = visitedTabs + activeTab
        }
        appViewModel.setActiveTab(activeTab)
    }

    val selectTab: (ActiveAppTab) -> Unit = remember(hapticFeedback) {
        { targetTab ->
            if (targetTab != activeTab) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                activeTab = targetTab
            }
        }
    }

    val openGlobalSearch: () -> Unit = remember(navController) {
        {
            navController.navigate(AppRoute.GlobalSearchRoute()) {
                launchSingleTop = true
            }
        }
    }

    val showSnackbar: (String) -> Unit = remember(snackbarHostState) {
        { msg ->
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    val showUndoSnackbar: (String, () -> Unit) -> Unit = remember(snackbarHostState) {
        { msg, onUndo ->
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = msg,
                    actionLabel = "Deshacer",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    onUndo()
                }
            }
        }
    }

    if (showOnboarding) {
        FirstLaunchOnboardingSheet(
            onComplete = { appViewModel.completeOnboarding() }
        )
    }

    val navItemColors = NavigationSuiteDefaults.itemColors(
        navigationBarItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        navigationRailItemColors = NavigationRailItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        navigationDrawerItemColors = NavigationDrawerItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.BibleReaderRoute(),
                enterTransition = { fadeIn(animationSpec = tween(140)) },
                exitTransition = { fadeOut(animationSpec = tween(100)) },
                popEnterTransition = { fadeIn(animationSpec = tween(140)) },
                popExitTransition = { fadeOut(animationSpec = tween(100)) }
            ) {
                composable<AppRoute.BibleReaderRoute> {
                    BackHandler(enabled = activeTab != ActiveAppTab.HOME) {
                        activeTab = ActiveAppTab.HOME
                    }

                    NavigationSuiteScaffold(
                        navigationSuiteItems = {
                            MainDestination.entries.forEach { destination ->
                                val selected = destination.tab == activeTab
                                item(
                                    selected = selected,
                                    onClick = { selectTab(destination.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) {
                                                destination.selectedIcon
                                            } else {
                                                destination.unselectedIcon
                                            },
                                            contentDescription = destination.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = destination.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = navItemColors
                                )
                            }
                        },
                        navigationSuiteColors = NavigationSuiteDefaults.colors(
                            navigationBarContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            navigationBarContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            navigationRailContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            navigationRailContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            navigationDrawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            navigationDrawerContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (ActiveAppTab.HOME in visitedTabs) {
                                KeepAliveTabContainer(isActive = activeTab == ActiveAppTab.HOME) {
                                    HomeScreen(
                                        onContinueReading = { bookId, chapter ->
                                            bibleViewModel.onIntent(
                                                BibleReaderIntent.SelectLocation(
                                                    bookId = bookId,
                                                    chapter = chapter
                                                )
                                            )
                                            activeTab = ActiveAppTab.BIBLE
                                        },
                                        onOpenBible = { selectTab(ActiveAppTab.BIBLE) },
                                        onOpenSongs = { selectTab(ActiveAppTab.SONGS) },
                                        onOpenBookmarks = { selectTab(ActiveAppTab.BOOKMARKS) },
                                        onOpenBookmarkDetail = { bookmarkId ->
                                            navController.navigate(
                                                AppRoute.BookmarkDetailRoute(
                                                    bookmarkId = bookmarkId,
                                                    startInEditMode = false
                                                )
                                            ) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenNotes = {
                                            navController.navigate(AppRoute.NotesRoute) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenSearch = openGlobalSearch,
                                        listState = homeListState,
                                        viewModel = homeViewModel
                                    )
                                }
                            }

                            if (ActiveAppTab.BIBLE in visitedTabs) {
                                KeepAliveTabContainer(isActive = activeTab == ActiveAppTab.BIBLE) {
                                    BibleReaderScreen(
                                        onShowSnackbar = showSnackbar,
                                        onOpenSearch = openGlobalSearch,
                                        onAppendToPinnedNote = if (notesUiState.isDraftPinned) {
                                            { reference, verseText ->
                                                notesViewModel.onIntent(
                                                    NotesIntent.AppendBibleExcerpt(reference, verseText)
                                                )
                                                showSnackbar("Cita agregada a tu apunte anclado")
                                            }
                                        } else {
                                            null
                                        },
                                        listState = bibleListState,
                                        viewModel = bibleViewModel
                                    )
                                }
                            }

                            if (ActiveAppTab.SONGS in visitedTabs) {
                                KeepAliveTabContainer(isActive = activeTab == ActiveAppTab.SONGS) {
                                    SongsScreen(
                                        onNavigateToDetail = { songId ->
                                            navController.navigate(AppRoute.SongDetailRoute(songId)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onShowSnackbar = showSnackbar,
                                        onOpenSearch = openGlobalSearch,
                                        listState = songsListState,
                                        viewModel = songsViewModel
                                    )
                                }
                            }

                            if (ActiveAppTab.BOOKMARKS in visitedTabs) {
                                KeepAliveTabContainer(isActive = activeTab == ActiveAppTab.BOOKMARKS) {
                                    BookmarksScreen(
                                        onOpenBookmarkDetail = { bookmarkId, startInEditMode ->
                                            navController.navigate(
                                                AppRoute.BookmarkDetailRoute(
                                                    bookmarkId = bookmarkId,
                                                    startInEditMode = startInEditMode
                                                )
                                            ) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenSongDetail = { songId ->
                                            navController.navigate(AppRoute.SongDetailRoute(songId)) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onOpenBiblePassage = { bookId, chapter, verse ->
                                            bibleViewModel.onIntent(
                                                BibleReaderIntent.SelectLocation(
                                                    bookId = bookId,
                                                    chapter = chapter,
                                                    highlightVerse = verse
                                                )
                                            )
                                            activeTab = ActiveAppTab.BIBLE
                                        },
                                        onShowSnackbar = showSnackbar,
                                        onShowUndoSnackbar = showUndoSnackbar,
                                        onOpenSearch = openGlobalSearch,
                                        listState = bookmarksListState,
                                        viewModel = bookmarksViewModel
                                    )
                                }
                            }
                        }
                    }
                }

                composable<AppRoute.NotesRoute> {
                    NotesScreen(
                        onOpenNoteEditor = { noteId ->
                            navController.navigate(AppRoute.NoteEditorRoute(noteId)) {
                                launchSingleTop = true
                            }
                        },
                        onShowSnackbar = showSnackbar,
                        onShowUndoSnackbar = showUndoSnackbar,
                        onNavigateBack = { navController.popBackStack() },
                        listState = notesListState,
                        viewModel = notesViewModel
                    )
                }

                composable<AppRoute.BookmarkDetailRoute> { entry ->
                    val route = entry.toRoute<AppRoute.BookmarkDetailRoute>()
                    BookmarkDetailScreen(
                        bookmarkId = route.bookmarkId,
                        startInEditMode = route.startInEditMode,
                        onNavigateBack = { navController.popBackStack() },
                        onOpenSongDetail = { songId ->
                            navController.navigate(AppRoute.SongDetailRoute(songId)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenBiblePassage = { bookId, chapter, verse ->
                            bibleViewModel.onIntent(
                                BibleReaderIntent.SelectLocation(
                                    bookId = bookId,
                                    chapter = chapter,
                                    highlightVerse = verse
                                )
                            )
                            activeTab = ActiveAppTab.BIBLE
                            navController.popBackStack()
                        },
                        onShowSnackbar = showSnackbar,
                        onShowUndoSnackbar = showUndoSnackbar,
                        viewModel = bookmarksViewModel
                    )
                }

                composable<AppRoute.NoteEditorRoute> { entry ->
                    val route = entry.toRoute<AppRoute.NoteEditorRoute>()
                    NoteEditorScreen(
                        noteId = route.noteId,
                        onNavigateBack = { navController.popBackStack() },
                        onShowSnackbar = showSnackbar,
                        onPinDraft = {
                            activeTab = ActiveAppTab.BIBLE
                            navController.popBackStack<AppRoute.BibleReaderRoute>(inclusive = false)
                            showSnackbar("Apunte anclado · Toca la píldora para seguir escribiendo")
                        },
                        viewModel = notesViewModel
                    )
                }

                composable<AppRoute.SongDetailRoute> { entry ->
                    val route = entry.toRoute<AppRoute.SongDetailRoute>()
                    SongDetailScreen(
                        songId = route.songId,
                        onNavigateBack = { navController.popBackStack() },
                        onShowSnackbar = showSnackbar
                    )
                }

                composable<AppRoute.GlobalSearchRoute> { entry ->
                    val route = entry.toRoute<AppRoute.GlobalSearchRoute>()
                    GlobalSearchScreen(
                        initialQuery = route.initialQuery,
                        onNavigateBack = { navController.popBackStack() },
                        onOpenBiblePassage = { bookId, chapter, verse ->
                            bibleViewModel.onIntent(
                                BibleReaderIntent.SelectLocation(
                                    bookId = bookId,
                                    chapter = chapter,
                                    highlightVerse = verse
                                )
                            )
                            activeTab = ActiveAppTab.BIBLE
                            navController.popBackStack()
                        },
                        onOpenSongDetail = { songId ->
                            navController.navigate(AppRoute.SongDetailRoute(songId)) {
                                launchSingleTop = true
                            }
                        },
                        onAppendToPinnedNote = if (notesUiState.isDraftPinned) {
                            { reference, verseText ->
                                notesViewModel.onIntent(
                                    NotesIntent.AppendBibleExcerpt(reference, verseText)
                                )
                                showSnackbar("Versículo insertado en tu apunte anclado")
                            }
                        } else {
                            null
                        }
                    )
                }
            }

            // Optional floating Quick-Note pill (hidden on Notes/Editor routes and while selecting verses)
            val isBibleSelectionActive =
                isOnMainTabs && activeTab == ActiveAppTab.BIBLE && bibleUiState.selectedVerseIds.isNotEmpty()
            val showFloatingPinnedPill = notesUiState.isDraftPinned &&
                !isOnNotesOrEditorRoute &&
                !isBibleSelectionActive &&
                !notesUiState.isQuickNoteSheetVisible &&
                !notesUiState.isVersePickerSheetVisible

            PinnedNoteFloatingPill(
                visible = showFloatingPinnedPill,
                title = notesUiState.draftTitle,
                contentPreview = notesUiState.draftContent,
                onOpenQuickSheet = { notesViewModel.onIntent(NotesIntent.ToggleQuickNoteSheet(true)) },
                onUnpin = {
                    notesViewModel.onIntent(NotesIntent.UnpinDraft)
                    showSnackbar("Apunte desanclado")
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(
                        end = 16.dp,
                        bottom = if (isOnMainTabs) 92.dp else 16.dp
                    )
                    .zIndex(8f)
            )
        }
    }

    LaunchedEffect(notesViewModel, isOnNotesOrEditorRoute) {
        if (!isOnNotesOrEditorRoute) {
            notesViewModel.effects.collect { effect ->
                if (effect is NotesEffect.ShowMessage) {
                    showSnackbar(effect.message)
                }
            }
        }
    }

    if (notesUiState.isQuickNoteSheetVisible) {
        QuickNoteModalSheet(
            title = notesUiState.draftTitle,
            content = notesUiState.draftContent,
            imageCount = notesUiState.draftImagePaths.size,
            audioCount = notesUiState.draftAudioPaths.size,
            onUpdateTitle = { notesViewModel.onIntent(NotesIntent.UpdateTitle(it)) },
            onUpdateContent = { notesViewModel.onIntent(NotesIntent.UpdateContent(it)) },
            onOpenVersePicker = { notesViewModel.onIntent(NotesIntent.ToggleVersePickerSheet(true)) },
            onOpenFullEditor = {
                notesViewModel.onIntent(NotesIntent.ToggleQuickNoteSheet(false))
                navController.navigate(AppRoute.NoteEditorRoute(notesUiState.editingNoteId)) {
                    launchSingleTop = true
                }
            },
            onSave = { notesViewModel.onIntent(NotesIntent.SaveNote) },
            onUnpin = {
                notesViewModel.onIntent(NotesIntent.UnpinDraft)
                showSnackbar("Apunte desanclado")
            },
            onDismiss = { notesViewModel.onIntent(NotesIntent.ToggleQuickNoteSheet(false)) }
        )
    }

    if (notesUiState.isVersePickerSheetVisible) {
        QuickVersePickerSheet(
            query = notesUiState.verseSearchQuery,
            activeVersionId = notesUiState.activeBibleVersionId,
            isSearching = notesUiState.isSearchingVerses,
            matches = notesUiState.verseSearchMatches,
            onQueryChange = { notesViewModel.onIntent(NotesIntent.UpdateVerseSearchQuery(it)) },
            onSelectVerse = { reference, verseText ->
                notesViewModel.onIntent(NotesIntent.AppendBibleExcerpt(reference, verseText))
                showSnackbar("Versículo insertado en el apunte")
            },
            onDismiss = { notesViewModel.onIntent(NotesIntent.ToggleVersePickerSheet(false)) }
        )
    }
}

@Composable
private fun KeepAliveTabContainer(
    isActive: Boolean,
    content: @Composable () -> Unit
) {
    val alpha by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "KeepAliveTabAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(if (isActive) 1f else 0f)
            .graphicsLayer { this.alpha = alpha }
            .focusProperties { canFocus = isActive }
            .then(
                if (!isActive) {
                    Modifier
                        .clearAndSetSemantics { hideFromAccessibility() }
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                } else {
                    Modifier
                }
            )
    ) {
        content()
    }
}
