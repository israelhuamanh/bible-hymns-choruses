@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.huaman.bible_hymns_choruses.presentation.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huaman.bible_hymns_choruses.core.designsystem.components.EmptyStateView
import com.huaman.bible_hymns_choruses.core.designsystem.components.SegmentedControl
import com.huaman.bible_hymns_choruses.core.designsystem.components.SegmentedOption
import com.huaman.bible_hymns_choruses.core.designsystem.components.UnifiedSearchBar
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.data.repository.SmartQueryRouter
import com.huaman.bible_hymns_choruses.domain.model.DirectShortcut
import com.huaman.bible_hymns_choruses.domain.model.SongSummary
import com.huaman.bible_hymns_choruses.domain.model.SongType
import com.huaman.bible_hymns_choruses.domain.model.VerseSearchMatch
import java.text.Normalizer

@Composable
fun GlobalSearchScreen(
    initialQuery: String = "",
    onNavigateBack: () -> Unit,
    onOpenBiblePassage: (bookId: Int, chapter: Int, highlightVerse: Int?) -> Unit,
    onOpenSongDetail: (songId: Int) -> Unit,
    onAppendToPinnedNote: ((reference: String, verseText: String) -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val tabOptions = remember {
        SearchTab.entries.map { tab ->
            SegmentedOption(value = tab, label = tab.label)
        }
    }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank() && uiState.query.isBlank()) {
            viewModel.onIntent(SearchIntent.UpdateQuery(initialQuery))
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = AppSpacing.maxReadingWidth)
            ) {
                // Top Search Bar Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = AppSpacing.small,
                            end = AppSpacing.mobileHorizontalMargin,
                            top = AppSpacing.mediumSmall,
                            bottom = AppSpacing.small
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(AppSpacing.minTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }

                    UnifiedSearchBar(
                        query = uiState.query,
                        onQueryChange = { viewModel.onIntent(SearchIntent.UpdateQuery(it)) },
                        placeholder = "Cita (Juan 3:16), #104 o palabra...",
                        onSearch = { keyboardController?.hide() },
                        focusRequester = focusRequester,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Scope Selector (Todo, Biblia, Himnos, Coros)
                SegmentedControl(
                    options = tabOptions,
                    selectedValue = uiState.selectedTab,
                    onSelect = { viewModel.onIntent(SearchIntent.SelectTab(it)) },
                    modifier = Modifier.padding(
                        horizontal = AppSpacing.mobileHorizontalMargin,
                        vertical = AppSpacing.small
                    )
                )

                if (uiState.isSearching) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                } else {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                }

                val showBible = uiState.selectedTab == SearchTab.ALL || uiState.selectedTab == SearchTab.BIBLE
                val showHymns = uiState.selectedTab == SearchTab.ALL || uiState.selectedTab == SearchTab.HYMNS
                val showChoruses = uiState.selectedTab == SearchTab.ALL || uiState.selectedTab == SearchTab.CHORUSES
                val hasVisibleTabMatches =
                    (showBible && uiState.result.bibleMatches.isNotEmpty()) ||
                        (showHymns && uiState.result.hymnMatches.isNotEmpty()) ||
                        (showChoruses && uiState.result.chorusMatches.isNotEmpty())
                val otherCategoriesCount =
                    (if (!showBible) uiState.result.bibleMatches.size else 0) +
                        (if (!showHymns) uiState.result.hymnMatches.size else 0) +
                        (if (!showChoruses) uiState.result.chorusMatches.size else 0)
                val hasVisibleResults = uiState.result.shortcuts.isNotEmpty() || hasVisibleTabMatches

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = AppSpacing.xxLarge)
                ) {
                    // Quick suggestion chips + initial state when query is empty
                    if (uiState.query.isBlank()) {
                        item(key = "suggestions_section") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = AppSpacing.mobileHorizontalMargin,
                                        vertical = AppSpacing.medium
                                    ),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                            ) {
                                Text(
                                    text = "Búsquedas sugeridas",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)) {
                                    items(uiState.recentQueries, key = { it }) { suggestion ->
                                        SuggestionChip(
                                            onClick = { viewModel.onIntent(SearchIntent.UpdateQuery(suggestion)) },
                                            label = {
                                                Text(
                                                    text = suggestion,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            },
                                            shape = AppShapes.chip,
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                labelColor = MaterialTheme.colorScheme.onSurface
                                            ),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "initial_empty_state") {
                            EmptyStateView(
                                icon = Icons.Rounded.Search,
                                title = "Busca en la Biblia, himnos y coros",
                                description = "Escribe una cita bíblica (Juan 3:16), un número (#104) o cualquier palabra clave sin conexión."
                            )
                        }
                    } else if (!uiState.isSearching && !hasVisibleResults) {
                        item(key = "no_results_empty_state") {
                            val trimmedQuery = uiState.query.trim()
                            val hasOtherResults = uiState.selectedTab != SearchTab.ALL && otherCategoriesCount > 0
                            EmptyStateView(
                                icon = Icons.Rounded.SearchOff,
                                title = if (hasOtherResults) {
                                    "Sin resultados en ${uiState.selectedTab.label}"
                                } else {
                                    "Sin resultados para \"$trimmedQuery\""
                                },
                                description = if (hasOtherResults) {
                                    "Hay $otherCategoriesCount coincidencia(s) en otras categorías para \"$trimmedQuery\"."
                                } else {
                                    "Revisa la ortografía o prueba con una cita bíblica, un número de canto o una palabra clave distinta."
                                },
                                actionLabel = if (hasOtherResults) "Ver en Todo" else "Limpiar búsqueda",
                                onActionClick = {
                                    if (hasOtherResults) {
                                        viewModel.onIntent(SearchIntent.SelectTab(SearchTab.ALL))
                                    } else {
                                        viewModel.onIntent(SearchIntent.ClearQuery)
                                    }
                                }
                            )
                        }
                    }

                    // 1. Direct Shortcuts FIRST (Bible Reference or Song #)
                    if (uiState.result.shortcuts.isNotEmpty()) {
                        item(key = "shortcuts_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = AppSpacing.mobileHorizontalMargin,
                                        end = AppSpacing.mobileHorizontalMargin,
                                        top = AppSpacing.medium,
                                        bottom = AppSpacing.small
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Acceso directo",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        items(
                            items = uiState.result.shortcuts,
                            key = { sc ->
                                when (sc) {
                                    is DirectShortcut.BiblePassage -> "sc_bible_${sc.bookId}_${sc.chapter}_${sc.startVerse}"
                                    is DirectShortcut.SongMatch -> "sc_song_${sc.song.id}"
                                }
                            }
                        ) { shortcut ->
                            DirectShortcutCard(
                                shortcut = shortcut,
                                onOpenBiblePassage = onOpenBiblePassage,
                                onOpenSongDetail = onOpenSongDetail,
                                modifier = Modifier.padding(
                                    horizontal = AppSpacing.mobileHorizontalMargin,
                                    vertical = AppSpacing.xSmall
                                )
                            )
                        }
                    }

                    // 2. Tabbed FTS4 Results with Highlighted Terms
                    if (showBible && uiState.result.bibleMatches.isNotEmpty()) {
                        item(key = "header_bible") {
                            SearchSectionHeader(
                                title = "Biblia ${uiState.activeVersionId}",
                                count = uiState.result.bibleMatches.size
                            )
                        }
                        itemsIndexed(
                            items = uiState.result.bibleMatches,
                            key = { _, item -> "v_${item.id}" }
                        ) { index, match ->
                            BibleSearchResultRow(
                                match = match,
                                query = uiState.query,
                                onClick = { onOpenBiblePassage(match.bookId, match.chapter, match.verse) },
                                onAppendToPinnedNote = if (onAppendToPinnedNote != null) {
                                    {
                                        val verseDisplay = match.verseLabel.ifEmpty { match.verse.toString() }
                                        val ref = "${match.bookName} ${match.chapter}:$verseDisplay (${uiState.activeVersionId})"
                                        onAppendToPinnedNote(ref, match.text)
                                    }
                                } else {
                                    null
                                }
                            )
                            if (index < uiState.result.bibleMatches.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = AppSpacing.mobileHorizontalMargin),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    if (showHymns && uiState.result.hymnMatches.isNotEmpty()) {
                        item(key = "header_hymns") {
                            SearchSectionHeader(
                                title = "Himnos",
                                count = uiState.result.hymnMatches.size
                            )
                        }
                        itemsIndexed(
                            items = uiState.result.hymnMatches,
                            key = { _, song -> "h_${song.id}" }
                        ) { index, song ->
                            SongSearchResultRow(
                                song = song,
                                query = uiState.query,
                                onClick = { onOpenSongDetail(song.id) }
                            )
                            if (index < uiState.result.hymnMatches.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = AppSpacing.mobileHorizontalMargin),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    if (showChoruses && uiState.result.chorusMatches.isNotEmpty()) {
                        item(key = "header_choruses") {
                            SearchSectionHeader(
                                title = "Coros",
                                count = uiState.result.chorusMatches.size
                            )
                        }
                        itemsIndexed(
                            items = uiState.result.chorusMatches,
                            key = { _, song -> "c_${song.id}" }
                        ) { index, song ->
                            SongSearchResultRow(
                                song = song,
                                query = uiState.query,
                                onClick = { onOpenSongDetail(song.id) }
                            )
                            if (index < uiState.result.chorusMatches.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = AppSpacing.mobileHorizontalMargin),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionHeader(
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = AppSpacing.mobileHorizontalMargin,
                end = AppSpacing.mobileHorizontalMargin,
                top = AppSpacing.large,
                bottom = AppSpacing.small
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "$title · $count",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DirectShortcutCard(
    shortcut: DirectShortcut,
    onOpenBiblePassage: (Int, Int, Int?) -> Unit,
    onOpenSongDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when (shortcut) {
        is DirectShortcut.BiblePassage -> {
            Surface(
                onClick = { onOpenBiblePassage(shortcut.bookId, shortcut.chapter, shortcut.startVerse) },
                shape = AppShapes.card,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(AppSpacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val refLabel = if (shortcut.startVerse != null) {
                            "${shortcut.bookName} ${shortcut.chapter}:${shortcut.startVerse}"
                        } else {
                            "${shortcut.bookName} ${shortcut.chapter}"
                        }
                        Text(
                            text = refLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (shortcut.previewText.isNotBlank()) {
                            Text(
                                text = shortcut.previewText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        is DirectShortcut.SongMatch -> {
            val song = shortcut.song
            Surface(
                onClick = { onOpenSongDetail(song.id) },
                shape = AppShapes.card,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(AppSpacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
                ) {
                    Icon(
                        imageVector = if (song.type == SongType.HYMN) {
                            Icons.Rounded.LibraryMusic
                        } else {
                            Icons.Rounded.Lyrics
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${songTypeSingular(song.type)} #${song.number} · ${song.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!song.tonality.isNullOrBlank()) {
                            Text(
                                text = song.tonality,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BibleSearchResultRow(
    match: VerseSearchMatch,
    query: String,
    onClick: () -> Unit,
    onAppendToPinnedNote: (() -> Unit)? = null
) {
    val highlightColor = MaterialTheme.colorScheme.primary
    val verseDisplay = match.verseLabel.ifEmpty { match.verse.toString() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                start = AppSpacing.mobileHorizontalMargin,
                end = if (onAppendToPinnedNote != null) AppSpacing.small else AppSpacing.mobileHorizontalMargin,
                top = AppSpacing.mediumSmall,
                bottom = AppSpacing.mediumSmall
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
        ) {
            Text(
                text = "${match.bookName} ${match.chapter}:$verseDisplay",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = highlightTerms(match.text, query, highlightColor),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (onAppendToPinnedNote != null) {
            IconButton(
                onClick = onAppendToPinnedNote,
                modifier = Modifier.size(AppSpacing.minTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.NoteAdd,
                    contentDescription = "Insertar versículo en apunte anclado",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SongSearchResultRow(
    song: SongSummary,
    query: String,
    onClick: () -> Unit
) {
    val highlightColor = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = AppSpacing.mobileHorizontalMargin,
                vertical = AppSpacing.mediumSmall
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
    ) {
        Text(
            text = "#${song.number}",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.widthIn(min = 44.dp)
        )

        Text(
            text = highlightTerms(song.title, query, highlightColor),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (!song.tonality.isNullOrBlank()) {
            Surface(
                shape = AppShapes.chip,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            ) {
                Text(
                    text = song.tonality,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = AppSpacing.small, vertical = 3.dp)
                )
            }
        }
    }
}

private fun songTypeSingular(type: SongType): String = when (type) {
    SongType.HYMN -> "Himno"
    SongType.CHORUS -> "Coro"
}

/**
 * Highlights query tokens in [text] using clean typographic emphasis (SemiBold + primary color),
 * mapping normalized character offsets safely back to original [text] indices.
 */
private fun highlightTerms(
    text: String,
    rawQuery: String,
    highlightColor: Color
): AnnotatedString {
    val tokens = SmartQueryRouter.normalizeText(rawQuery)
        .split(" ")
        .filter { it.length >= 2 }
    if (tokens.isEmpty() || text.isEmpty()) return AnnotatedString(text)

    // Build normalized text alongside a map from normalized char index -> original text index
    val normalizedBuilder = StringBuilder(text.length)
    val indexMap = IntArray(text.length * 2)
    var normLen = 0

    for (origIdx in text.indices) {
        val decomposed = Normalizer.normalize(text[origIdx].toString(), Normalizer.Form.NFD)
        for (c in decomposed) {
            if (Character.getType(c) == Character.NON_SPACING_MARK.toInt()) continue
            val lower = c.lowercaseChar()
            if (lower.isLetterOrDigit() || lower == ' ') {
                if (normLen < indexMap.size) {
                    normalizedBuilder.append(lower)
                    indexMap[normLen] = origIdx
                    normLen++
                }
            }
        }
    }

    val normText = normalizedBuilder.toString()
    if (normText.isEmpty()) return AnnotatedString(text)

    return buildAnnotatedString {
        append(text)
        tokens.forEach { token ->
            var startIdx = 0
            while (startIdx < normText.length) {
                val found = normText.indexOf(token, startIdx)
                if (found < 0) break
                val matchLastNormIdx = (found + token.length - 1).coerceAtMost(normLen - 1)
                val origStart = indexMap[found].coerceIn(0, text.length)
                val origEnd = (indexMap[matchLastNormIdx] + 1).coerceIn(origStart, text.length)
                if (origStart < origEnd) {
                    addStyle(
                        SpanStyle(
                            color = highlightColor,
                            fontWeight = FontWeight.SemiBold
                        ),
                        start = origStart,
                        end = origEnd
                    )
                }
                startIdx = found + token.length
            }
        }
    }
}
