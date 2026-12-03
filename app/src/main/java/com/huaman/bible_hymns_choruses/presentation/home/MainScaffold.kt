@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.huaman.bible_hymns_choruses.presentation.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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
import com.huaman.bible_hymns_choruses.presentation.notes.NotesScreen
import com.huaman.bible_hymns_choruses.presentation.notes.NotesViewModel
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

    val adaptiveLayoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(
        currentWindowAdaptiveInfo()
    )
    val useFloatingCompactBar = adaptiveLayoutType == NavigationSuiteType.NavigationBar
    val bibleUiState by bibleViewModel.uiState.collectAsStateWithLifecycle()
    val hasBibleSelection = bibleUiState.selectedVerseIds.isNotEmpty()
    var isFloatingBarVisible by rememberSaveable { mutableStateOf(true) }
    var scrollDeltaAccumulator by remember { mutableFloatStateOf(0f) }

    val activeListState = when (activeTab) {
        ActiveAppTab.HOME -> homeListState
        ActiveAppTab.BIBLE -> bibleListState
        ActiveAppTab.SONGS -> songsListState
        ActiveAppTab.BOOKMARKS -> bookmarksListState
    }

    LaunchedEffect(activeTab) {
        isFloatingBarVisible = true
        scrollDeltaAccumulator = 0f
    }

    LaunchedEffect(activeTab, activeListState) {
        snapshotFlow {
            Triple(
                activeListState.firstVisibleItemIndex,
                activeListState.firstVisibleItemScrollOffset,
                activeListState.canScrollForward
            )
        }.collect { (firstIdx, firstOffset, canScrollForward) ->
            if ((firstIdx == 0 && firstOffset == 0) || !canScrollForward) {
                isFloatingBarVisible = true
                scrollDeltaAccumulator = 0f
            }
        }
    }

    val floatingBarNestedScroll = remember(useFloatingCompactBar) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!useFloatingCompactBar) return Offset.Zero
                val dy = available.y
                if (dy == 0f) return Offset.Zero
                if ((scrollDeltaAccumulator > 0f && dy < 0f) || (scrollDeltaAccumulator < 0f && dy > 0f)) {
                    scrollDeltaAccumulator = 0f
                }
                scrollDeltaAccumulator += dy
                if (scrollDeltaAccumulator < -28f) {
                    isFloatingBarVisible = false
                    scrollDeltaAccumulator = 0f
                } else if (scrollDeltaAccumulator > 20f) {
                    isFloatingBarVisible = true
                    scrollDeltaAccumulator = 0f
                }
                return Offset.Zero
            }
        }
    }

    val showFloatingBar = useFloatingCompactBar &&
        isFloatingBarVisible &&
        !(activeTab == ActiveAppTab.BIBLE && hasBibleSelection)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (showFloatingBar) 88.dp else 16.dp)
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
                        layoutType = if (useFloatingCompactBar) {
                            NavigationSuiteType.None
                        } else {
                            adaptiveLayoutType
                        },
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
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(floatingBarNestedScroll)
                        ) {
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

                            AnimatedVisibility(
                                visible = showFloatingBar,
                                enter = fadeIn(animationSpec = tween(180)) +
                                    slideInVertically(
                                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                                    ) { it },
                                exit = fadeOut(animationSpec = tween(150)) +
                                    slideOutVertically(
                                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                                    ) { it },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .zIndex(10f)
                            ) {
                                FloatingTabBar(
                                    activeTab = activeTab,
                                    onSelectTab = selectTab
                                )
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
                        }
                    )
                }
            }
        }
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

@Composable
private fun FloatingTabBar(
    activeTab: ActiveAppTab,
    onSelectTab: (ActiveAppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.98f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp,
        tonalElevation = 2.dp,
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .widthIn(max = 460.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainDestination.entries.forEach { destination ->
                val isSelected = destination.tab == activeTab
                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(durationMillis = 180),
                    label = "FloatingTabPillColor"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(durationMillis = 180),
                    label = "FloatingTabTextColor"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .clip(CircleShape)
                        .semantics {
                            selected = isSelected
                        }
                        .clickable(
                            role = Role.Tab,
                            onClick = { onSelectTab(destination.tab) }
                        )
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = pillColor,
                        modifier = Modifier.matchParentSize()
                    ) {}

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (isSelected) {
                                destination.selectedIcon
                            } else {
                                destination.unselectedIcon
                            },
                            contentDescription = null,
                            tint = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                contentColor
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
