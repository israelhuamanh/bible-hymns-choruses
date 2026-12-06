package com.huaman.bible_hymns_choruses.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huaman.bible_hymns_choruses.core.designsystem.components.SectionTopBar
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.ui.components.floatingNavBarBottomClearance
import com.huaman.bible_hymns_choruses.core.util.formatShortSpanishDate
import com.huaman.bible_hymns_choruses.domain.model.BookmarkItem
import com.huaman.bible_hymns_choruses.domain.model.BookmarkType
import com.huaman.bible_hymns_choruses.ui.theme.BiblehymnschorusesTheme

@Composable
fun HomeScreen(
    onContinueReading: (bookId: Int, chapter: Int) -> Unit,
    onOpenBible: () -> Unit,
    onOpenSongs: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenBookmarkDetail: (bookmarkId: Int) -> Unit,
    onOpenNotes: () -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreenContent(
        uiState = uiState,
        onContinueReading = onContinueReading,
        onOpenBible = onOpenBible,
        onOpenSongs = onOpenSongs,
        onOpenBookmarks = onOpenBookmarks,
        onOpenBookmarkDetail = onOpenBookmarkDetail,
        onOpenNotes = onOpenNotes,
        onOpenSearch = onOpenSearch,
        listState = listState,
        modifier = modifier
    )
}

@Composable
private fun HomeScreenContent(
    uiState: HomeUiState,
    onContinueReading: (bookId: Int, chapter: Int) -> Unit,
    onOpenBible: () -> Unit,
    onOpenSongs: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenBookmarkDetail: (bookmarkId: Int) -> Unit,
    onOpenNotes: () -> Unit,
    onOpenSearch: () -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = AppSpacing.maxReadingWidth),
            contentPadding = PaddingValues(
                start = AppSpacing.mobileHorizontalMargin,
                end = AppSpacing.mobileHorizontalMargin,
                top = AppSpacing.mediumSmall,
                bottom = floatingNavBarBottomClearance()
            ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xLarge)
        ) {
            // A. Encabezado de bienvenida sobrio con acceso a búsqueda global
            item(key = "home_header") {
                SectionTopBar(
                    title = "Inicio",
                    subtitle = "Biblia, Himnos y Coros",
                    onSearchClick = onOpenSearch
                )
            }

            // B. Continuar leyendo (protagonista con datos reales de DataStore + Room)
            item(key = "continue_reading") {
                ContinueReadingCard(
                    uiState = uiState,
                    onClick = {
                        if (uiState.lastBookName != null) {
                            onContinueReading(uiState.lastBookId, uiState.lastChapter)
                        } else {
                            onOpenBible()
                        }
                    }
                )
            }

            // B2. Herramienta destacada: Cuaderno de Apuntes multimedia
            item(key = "notes_spotlight") {
                NotesSpotlightCard(
                    notesCount = uiState.notesCount,
                    onClick = onOpenNotes
                )
            }

            // C. Accesos principales: Biblia y Cantos
            item(key = "primary_access") {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)) {
                    Text(
                        text = "Explorar",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { heading() }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
                    ) {
                        PrimaryDestinationCard(
                            title = "Biblia",
                            subtitle = if (uiState.totalBooksCount > 0) {
                                "${uiState.totalBooksCount} libros sin conexión"
                            } else {
                                "Lectura de las Escrituras"
                            },
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            iconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = onOpenBible,
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryDestinationCard(
                            title = "Cantos",
                            subtitle = "Himnos y coros",
                            icon = Icons.Rounded.LibraryMusic,
                            iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            iconContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            onClick = onOpenSongs,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // D. Actividad reciente (solo si existen guardados reales)
            if (uiState.recentBookmarks.isNotEmpty()) {
                item(key = "recent_bookmarks") {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.small)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Guardados recientes",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.semantics { heading() }
                            )
                            TextButton(
                                onClick = onOpenBookmarks,
                                modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                            ) {
                                Text(
                                    text = "Ver todos",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Surface(
                            shape = AppShapes.card,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                uiState.recentBookmarks.forEachIndexed { index, bookmark ->
                                    RecentBookmarkRow(
                                        item = bookmark,
                                        onClick = { onOpenBookmarkDetail(bookmark.id) }
                                    )
                                    if (index < uiState.recentBookmarks.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = AppSpacing.medium),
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

        }
    }
}

@Composable
private fun NotesSpotlightCard(
    notesCount: Int,
    onClick: () -> Unit
) {
    val badgeText = when (notesCount) {
        0 -> "Nuevo"
        1 -> "1 apunte"
        else -> "$notesCount apuntes"
    }
    val actionLabel = if (notesCount == 0) "Crear" else "Abrir"

    Surface(
        onClick = onClick,
        shape = AppShapes.card,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
            ) {
                Surface(
                    shape = AppShapes.button,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Cuaderno de Apuntes",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = "Guarda sermones y estudios con notas de voz, fotos y citas bíblicas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = 14.dp,
                            end = 8.dp,
                            top = 6.dp,
                            bottom = 6.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(
    uiState: HomeUiState,
    onClick: () -> Unit
) {
    val hasResolvedBook = !uiState.lastBookName.isNullOrBlank()
    val passageTitle = if (hasResolvedBook) {
        "${uiState.lastBookName} ${uiState.lastChapter}"
    } else {
        "Comienza tu lectura bíblica"
    }
    val supportingText = if (hasResolvedBook && uiState.lastBookChapterCount > 0) {
        "Capítulo ${uiState.lastChapter} de ${uiState.lastBookChapterCount} · Disponible sin conexión"
    } else {
        "Explora los 66 libros de la Biblia en ${uiState.selectedBibleVersionId}"
    }

    Surface(
        onClick = onClick,
        shape = AppShapes.card,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.large),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (hasResolvedBook) "CONTINUAR LEYENDO" else "LECTURA BÍBLICA",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = AppShapes.badge,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Text(
                        text = uiState.selectedBibleVersionId,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(
                            horizontal = AppSpacing.small,
                            vertical = AppSpacing.xSmall
                        )
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)) {
                Text(
                    text = passageTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onClick,
                shape = AppShapes.button,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = AppSpacing.primaryButtonHeight)
            ) {
                Text(
                    text = if (hasResolvedBook) "Continuar lectura" else "Abrir la Biblia",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.width(AppSpacing.small))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(AppSpacing.secondaryIconSize)
                )
            }
        }
    }
}

@Composable
private fun PrimaryDestinationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconContainerColor: Color,
    iconContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = AppShapes.card,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.heightIn(min = 124.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
        ) {
            Surface(
                shape = AppShapes.button,
                color = iconContainerColor,
                contentColor = iconContentColor,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentBookmarkRow(
    item: BookmarkItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = AppSpacing.medium, vertical = AppSpacing.mediumSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
            ) {
                Text(
                    text = item.itemType.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = formatShortSpanishDate(item.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = item.titlePreview,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.contentPreview,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Preview(showBackground = true, name = "HomeScreen - Light")
@Composable
private fun HomeScreenLightPreview() {
    BiblehymnschorusesTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeScreenContent(
                uiState = HomeUiState(
                    isLoading = false,
                    lastBookId = 19,
                    lastBookName = "Salmos",
                    lastChapter = 23,
                    lastBookChapterCount = 150,
                    selectedBibleVersionId = "RVR1960",
                    totalBooksCount = 66,
                    recentBookmarks = listOf(
                        BookmarkItem(
                            id = 1,
                            itemType = BookmarkType.VERSE,
                            referenceId = 1,
                            titlePreview = "Salmos 23:1",
                            contentPreview = "Jehová es mi pastor; nada me faltará.",
                            colorHex = "#B58328",
                            note = null,
                            createdAt = 1_760_000_000_000L
                        )
                    ),
                    notesCount = 2
                ),
                onContinueReading = { _, _ -> },
                onOpenBible = {},
                onOpenSongs = {},
                onOpenBookmarks = {},
                onOpenBookmarkDetail = {},
                onOpenNotes = {},
                onOpenSearch = {},
                listState = rememberLazyListState()
            )
        }
    }
}

@Preview(showBackground = true, name = "HomeScreen - Dark")
@Composable
private fun HomeScreenDarkPreview() {
    BiblehymnschorusesTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeScreenContent(
                uiState = HomeUiState(
                    isLoading = false,
                    lastBookId = 1,
                    lastBookName = "Génesis",
                    lastChapter = 1,
                    lastBookChapterCount = 50,
                    selectedBibleVersionId = "RVC",
                    totalBooksCount = 66,
                    recentBookmarks = emptyList(),
                    notesCount = 0
                ),
                onContinueReading = { _, _ -> },
                onOpenBible = {},
                onOpenSongs = {},
                onOpenBookmarks = {},
                onOpenBookmarkDetail = {},
                onOpenNotes = {},
                onOpenSearch = {},
                listState = rememberLazyListState()
            )
        }
    }
}
