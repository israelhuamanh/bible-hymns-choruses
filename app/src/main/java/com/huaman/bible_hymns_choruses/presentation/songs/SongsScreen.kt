package com.huaman.bible_hymns_choruses.presentation.songs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huaman.bible_hymns_choruses.core.designsystem.components.EmptyStateView
import com.huaman.bible_hymns_choruses.core.designsystem.components.SectionTopBar
import com.huaman.bible_hymns_choruses.core.designsystem.components.SegmentedControl
import com.huaman.bible_hymns_choruses.core.designsystem.components.SegmentedOption
import com.huaman.bible_hymns_choruses.core.designsystem.components.UnifiedSearchBar
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.ui.components.floatingNavBarBottomClearance
import com.huaman.bible_hymns_choruses.domain.model.SongSummary
import com.huaman.bible_hymns_choruses.domain.model.SongType

@Composable
fun SongsScreen(
    onNavigateToDetail: (Int) -> Unit,
    onShowSnackbar: (String) -> Unit,
    onOpenSearch: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    viewModel: SongsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SongsEffect.NavigateToSongDetail -> onNavigateToDetail(effect.songId)
                is SongsEffect.ShowMessage -> onShowSnackbar(effect.message)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = AppSpacing.maxReadingWidth)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = AppSpacing.mobileHorizontalMargin,
                        vertical = AppSpacing.mediumSmall
                    ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
            ) {
                SectionTopBar(
                    title = "Cantos",
                    subtitle = "Melodías Celestiales",
                    onSearchClick = onOpenSearch
                )

                SegmentedControl(
                    options = listOf(
                        SegmentedOption(SongType.HYMN, SongType.HYMN.label, Icons.Rounded.LibraryMusic),
                        SegmentedOption(SongType.CHORUS, SongType.CHORUS.label, Icons.Rounded.Lyrics)
                    ),
                    selectedValue = uiState.selectedType,
                    onSelect = { type -> viewModel.onIntent(SongsIntent.SelectType(type)) }
                )

                UnifiedSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = { viewModel.onIntent(SongsIntent.UpdateSearchQuery(it)) },
                    placeholder = "Número, título o letra...",
                    onSearch = {
                        val directNumber = uiState.searchQuery.trim().removePrefix("#").toIntOrNull()
                        if (directNumber != null) {
                            val exactMatch = uiState.displayedSongs.firstOrNull { it.number == directNumber }
                            if (exactMatch != null) {
                                onNavigateToDetail(exactMatch.id)
                            }
                        }
                    }
                )

                if (uiState.availableTonalities.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
                    ) {
                        items(uiState.availableTonalities, key = { it }) { tonality ->
                            val selected = uiState.selectedTonality == tonality
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.onIntent(SongsIntent.SelectTonality(tonality)) },
                                label = {
                                    Text(
                                        text = tonality,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                shape = AppShapes.chip
                            )
                        }
                    }
                }

                // Indicador discreto de estado (repertorio completo vs resultados filtrados)
                val hasActiveFilters = uiState.searchQuery.isNotBlank() || uiState.selectedTonality != null
                if (!uiState.isLoading && uiState.allSongsForType.isNotEmpty()) {
                    val count = uiState.displayedSongs.size
                    val typeLabel = uiState.selectedType.label.lowercase()
                    Text(
                        text = if (hasActiveFilters) {
                            "$count resultado(s) en $typeLabel"
                        } else {
                            "$count $typeLabel disponibles"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Lista editorial limpia o estado vacío reutilizable
            if (!uiState.isLoading && uiState.displayedSongs.isEmpty()) {
                val isCatalogEmpty = uiState.allSongsForType.isEmpty()
                val hasActiveFilters = uiState.searchQuery.isNotBlank() || uiState.selectedTonality != null
                val typeLabel = uiState.selectedType.label.lowercase()
                val title = if (isCatalogEmpty) {
                    "Sin $typeLabel disponibles"
                } else {
                    "No se encontraron $typeLabel"
                }
                val description = when {
                    isCatalogEmpty ->
                        "El catálogo de $typeLabel aún no tiene elementos cargados."
                    uiState.searchQuery.isNotBlank() && uiState.selectedTonality != null ->
                        "No hay coincidencias para \"${uiState.searchQuery.trim()}\" en tonalidad ${uiState.selectedTonality}."
                    uiState.searchQuery.isNotBlank() ->
                        "No hay coincidencias para \"${uiState.searchQuery.trim()}\"."
                    uiState.selectedTonality != null ->
                        "No hay $typeLabel registrados en tonalidad ${uiState.selectedTonality}."
                    else ->
                        "No hay $typeLabel que coincidan con la selección actual."
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        icon = if (isCatalogEmpty) Icons.Rounded.LibraryMusic else Icons.Rounded.SearchOff,
                        title = title,
                        description = description,
                        actionLabel = if (hasActiveFilters) "Limpiar filtros" else null,
                        onActionClick = if (hasActiveFilters) {
                            {
                                if (uiState.searchQuery.isNotBlank()) {
                                    viewModel.onIntent(SongsIntent.UpdateSearchQuery(""))
                                }
                                if (uiState.selectedTonality != null) {
                                    viewModel.onIntent(SongsIntent.SelectTonality(null))
                                }
                            }
                        } else {
                            null
                        }
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = floatingNavBarBottomClearance())
                ) {
                    itemsIndexed(
                        items = uiState.displayedSongs,
                        key = { _, song -> song.id },
                        contentType = { _, _ -> "song_row" }
                    ) { index, song ->
                        SongEditorialRow(
                            song = song,
                            onClick = { onNavigateToDetail(song.id) }
                        )
                        if (index < uiState.displayedSongs.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = AppSpacing.mobileHorizontalMargin),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SongEditorialRow(
    song: SongSummary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(
                horizontal = AppSpacing.mobileHorizontalMargin,
                vertical = AppSpacing.mediumSmall
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
    ) {
        Surface(
            shape = AppShapes.badge,
            color = if (song.type == SongType.HYMN) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.tertiaryContainer
            },
            contentColor = if (song.type == SongType.HYMN) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onTertiaryContainer
            },
            modifier = Modifier.widthIn(min = 44.dp)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = AppSpacing.small, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = song.number.toString(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!song.subtitleEn.isNullOrBlank()) {
                Text(
                    text = song.subtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val metadata = listOfNotNull(
                song.tonality?.takeIf { it.isNotBlank() },
                song.category?.takeIf { it.isNotBlank() }
            ).joinToString(" · ")
            if (metadata.isNotEmpty()) {
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
