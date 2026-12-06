@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.huaman.bible_hymns_choruses.presentation.bookmarks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huaman.bible_hymns_choruses.core.designsystem.components.EmptyStateView
import com.huaman.bible_hymns_choruses.core.designsystem.components.SectionTopBar
import com.huaman.bible_hymns_choruses.core.designsystem.components.SegmentedControl
import com.huaman.bible_hymns_choruses.core.designsystem.components.SegmentedOption
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.ui.components.floatingNavBarBottomClearance
import com.huaman.bible_hymns_choruses.core.util.formatShortSpanishDate
import com.huaman.bible_hymns_choruses.core.util.sharePlainText
import com.huaman.bible_hymns_choruses.core.util.spanishMonthAbbrev
import com.huaman.bible_hymns_choruses.domain.model.BookmarkItem
import com.huaman.bible_hymns_choruses.domain.model.BookmarkType

@Composable
fun BookmarksScreen(
    onOpenBookmarkDetail: (bookmarkId: Int, startInEditMode: Boolean) -> Unit,
    onOpenSongDetail: (Int) -> Unit,
    onOpenBiblePassage: (bookId: Int, chapter: Int, verse: Int) -> Unit,
    onShowSnackbar: (String) -> Unit,
    onShowUndoSnackbar: (message: String, onUndo: () -> Unit) -> Unit,
    onOpenSearch: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    viewModel: BookmarksViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val filterOptions = remember {
        BookmarkFilter.entries.map { filter ->
            SegmentedOption(value = filter, label = filter.label)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is BookmarksEffect.ShowMessage -> onShowSnackbar(effect.message)
                is BookmarksEffect.ShowUndoDelete -> {
                    onShowUndoSnackbar(effect.message) {
                        viewModel.onIntent(BookmarksIntent.UndoDeleteBookmark)
                    }
                }
                is BookmarksEffect.NavigateToBiblePassage -> {
                    onOpenBiblePassage(effect.bookId, effect.chapter, effect.verse)
                }
                is BookmarksEffect.NoteUpdated -> Unit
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
                    .padding(horizontal = AppSpacing.mobileHorizontalMargin, vertical = AppSpacing.mediumSmall),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
            ) {
                SectionTopBar(
                    title = "Guardados",
                    onSearchClick = onOpenSearch
                )

                // Category Filter (Todos / Versículos / Himnos / Coros)
                SegmentedControl(
                    options = filterOptions,
                    selectedValue = uiState.selectedFilter,
                    onSelect = { viewModel.onIntent(BookmarksIntent.SelectFilter(it)) }
                )

                // Date Sort Order + Year & Month Filter Row
                if (uiState.allBookmarks.isNotEmpty()) {
                    val chipColors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    val chipBorder = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = false,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.small),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item(key = "sort_order_chip") {
                            FilterChip(
                                selected = true,
                                onClick = { viewModel.onIntent(BookmarksIntent.ToggleSortOrder) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapVert,
                                        contentDescription = "Ordenar por fecha",
                                        modifier = Modifier.size(AppSpacing.secondaryIconSize)
                                    )
                                },
                                label = {
                                    Text(
                                        text = uiState.sortOrder.label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                shape = AppShapes.chip,
                                colors = chipColors,
                                border = chipBorder
                            )
                        }

                        if (uiState.availableYears.isNotEmpty()) {
                            item(key = "year_all") {
                                val selected = uiState.selectedYear == null
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.onIntent(BookmarksIntent.SelectYear(null)) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = "Todos los años",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    shape = AppShapes.chip,
                                    colors = chipColors,
                                    border = chipBorder
                                )
                            }

                            items(uiState.availableYears, key = { "year_$it" }) { year ->
                                val selected = uiState.selectedYear == year
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        viewModel.onIntent(
                                            BookmarksIntent.SelectYear(if (selected) null else year)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = year.toString(),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    shape = AppShapes.chip,
                                    colors = chipColors,
                                    border = chipBorder
                                )
                            }
                        }

                        if (uiState.availableMonths.size > 1 || uiState.selectedMonth != null) {
                            items(uiState.availableMonths, key = { "month_$it" }) { month ->
                                val selected = uiState.selectedMonth == month
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        viewModel.onIntent(
                                            BookmarksIntent.SelectMonth(if (selected) null else month)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = spanishMonthAbbrev(month),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    shape = AppShapes.chip,
                                    colors = chipColors,
                                    border = chipBorder
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )

            if (uiState.filteredBookmarks.isEmpty() && !uiState.isLoading) {
                val hasActiveFilters = uiState.allBookmarks.isNotEmpty()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        icon = Icons.Rounded.BookmarkBorder,
                        title = if (hasActiveFilters) {
                            "No hay guardados en este filtro"
                        } else {
                            "Aún no tienes guardados"
                        },
                        description = if (hasActiveFilters) {
                            "Prueba con otra categoría o limpia los filtros de fecha."
                        } else {
                            "Toca cualquier versículo, himno o coro para guardarlo aquí y consultarlo sin conexión."
                        },
                        actionLabel = if (hasActiveFilters) "Mostrar todos" else null,
                        onActionClick = if (hasActiveFilters) {
                            {
                                viewModel.onIntent(BookmarksIntent.SelectFilter(BookmarkFilter.ALL))
                                viewModel.onIntent(BookmarksIntent.SelectYear(null))
                                viewModel.onIntent(BookmarksIntent.SelectMonth(null))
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
                        items = uiState.filteredBookmarks,
                        key = { _, item -> item.id }
                    ) { index, item ->
                        BookmarkEditorialRow(
                            item = item,
                            onClick = { onOpenBookmarkDetail(item.id, false) },
                            onEdit = { onOpenBookmarkDetail(item.id, true) },
                            onShare = {
                                sharePlainText(
                                    context = context,
                                    text = buildBookmarkShareText(item),
                                    chooserTitle = "Compartir guardado"
                                )
                            },
                            onDelete = { viewModel.onIntent(BookmarksIntent.DeleteBookmark(item.id)) }
                        )
                        if (index < uiState.filteredBookmarks.lastIndex) {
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

@Composable
private fun BookmarkEditorialRow(
    item: BookmarkItem,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val accentColor = if (item.itemType == BookmarkType.VERSE) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                start = AppSpacing.mobileHorizontalMargin,
                end = AppSpacing.small,
                top = AppSpacing.mediumSmall,
                bottom = AppSpacing.mediumSmall
            )
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .padding(vertical = 2.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accentColor)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = AppSpacing.xSmall),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.itemType.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = accentColor
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatShortSpanishDate(item.createdAt),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(AppSpacing.minTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Más opciones para ${item.titlePreview}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Editar nota") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Compartir") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onShare()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Eliminar",
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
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
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (!item.note.isNullOrBlank()) {
                Surface(
                    shape = AppShapes.chip,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.xSmall)
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = AppSpacing.mediumSmall,
                            vertical = AppSpacing.small
                        ),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Nota personal",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = item.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dedicated full-screen window for viewing and editing a Saved Item (`BookmarkItem`) and its
 * potentially long personal note (`AppRoute.BookmarkDetailRoute`).
 */
@Composable
fun BookmarkDetailScreen(
    bookmarkId: Int,
    startInEditMode: Boolean,
    onNavigateBack: () -> Unit,
    onOpenSongDetail: (Int) -> Unit,
    onOpenBiblePassage: (bookId: Int, chapter: Int, verse: Int) -> Unit,
    onShowSnackbar: (String) -> Unit,
    onShowUndoSnackbar: (message: String, onUndo: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookmarksViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val item = remember(uiState.allBookmarks, bookmarkId) {
        uiState.allBookmarks.firstOrNull { it.id == bookmarkId }
    }

    var isEditingNote by rememberSaveable(bookmarkId, startInEditMode) {
        mutableStateOf(startInEditMode)
    }
    var draftNote by rememberSaveable(bookmarkId, item?.note) {
        mutableStateOf(item?.note.orEmpty())
    }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val hasUnsavedNoteChanges = isEditingNote && item != null && draftNote != item.note.orEmpty()
    val requestExit: () -> Unit = {
        if (hasUnsavedNoteChanges) {
            showDiscardDialog = true
        } else {
            onNavigateBack()
        }
    }

    BackHandler(enabled = hasUnsavedNoteChanges) {
        showDiscardDialog = true
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is BookmarksEffect.ShowMessage -> onShowSnackbar(effect.message)
                is BookmarksEffect.ShowUndoDelete -> {
                    onShowUndoSnackbar(effect.message) {
                        viewModel.onIntent(BookmarksIntent.UndoDeleteBookmark)
                    }
                }
                is BookmarksEffect.NavigateToBiblePassage -> {
                    onOpenBiblePassage(effect.bookId, effect.chapter, effect.verse)
                }
                is BookmarksEffect.NoteUpdated -> {
                    isEditingNote = false
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            shape = AppShapes.dialog,
            title = { Text("¿Descartar cambios?") },
            text = { Text("Los cambios que no guardes en tu nota personal se perderán.") },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardDialog = false },
                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                ) {
                    Text("Seguir editando")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        draftNote = item?.note.orEmpty()
                        isEditingNote = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                ) {
                    Text("Descartar")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = item?.titlePreview ?: "Detalle de guardado",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = requestExit,
                            modifier = Modifier.size(AppSpacing.minTouchTarget)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    },
                    actions = {
                        if (item != null) {
                            IconButton(
                                onClick = { isEditingNote = !isEditingNote },
                                modifier = Modifier.size(AppSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Editar nota personal"
                                )
                            }
                            IconButton(
                                onClick = {
                                    sharePlainText(
                                        context = context,
                                        text = buildBookmarkShareText(item),
                                        chooserTitle = "Compartir guardado"
                                    )
                                },
                                modifier = Modifier.size(AppSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Compartir guardado"
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.onIntent(BookmarksIntent.DeleteBookmark(item.id))
                                    onNavigateBack()
                                },
                                modifier = Modifier.size(AppSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Eliminar guardado"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
            }
        }
    ) { innerPadding ->
        if (item == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(
                    icon = Icons.Rounded.BookmarkBorder,
                    title = "Guardado no encontrado",
                    description = "Este elemento pudo haber sido eliminado."
                )
            }
        } else {
            val accentColor = if (item.itemType == BookmarkType.VERSE) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.primary
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = AppSpacing.maxReadingWidth)
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = AppSpacing.mobileHorizontalMargin,
                            vertical = AppSpacing.medium
                        ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.medium)
                ) {
                    // Saved item content card
                    Surface(
                        shape = AppShapes.card,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppSpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.itemType.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = accentColor
                                )
                                Text(
                                    text = "·",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatShortSpanishDate(item.createdAt),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = item.titlePreview,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = item.contentPreview,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (item.itemType == BookmarkType.VERSE) {
                                FilledTonalButton(
                                    onClick = {
                                        viewModel.onIntent(BookmarksIntent.OpenVerseInBible(item.referenceId))
                                    },
                                    shape = AppShapes.button,
                                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = null,
                                        modifier = Modifier.size(AppSpacing.secondaryIconSize)
                                    )
                                    Spacer(Modifier.width(AppSpacing.small))
                                    Text(
                                        text = "Ir al capítulo completo",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            } else {
                                FilledTonalButton(
                                    onClick = { onOpenSongDetail(item.referenceId) },
                                    shape = AppShapes.button,
                                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LibraryMusic,
                                        contentDescription = null,
                                        modifier = Modifier.size(AppSpacing.secondaryIconSize)
                                    )
                                    Spacer(Modifier.width(AppSpacing.small))
                                    Text(
                                        text = "Abrir canto completo",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    // Personal Note Section
                    Surface(
                        shape = AppShapes.card,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppSpacing.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Nota personal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!isEditingNote) {
                                    TextButton(
                                        onClick = {
                                            draftNote = item.note.orEmpty()
                                            isEditingNote = true
                                        },
                                        modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (item.note.isNullOrBlank()) "Agregar nota" else "Editar nota",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }

                            if (isEditingNote) {
                                OutlinedTextField(
                                    value = draftNote,
                                    onValueChange = { draftNote = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = MaterialTheme.typography.bodyLarge,
                                    label = { Text("Tu reflexión o nota personal") },
                                    placeholder = { Text("Escribe tu nota completa sobre este guardado...") },
                                    minLines = 5,
                                    maxLines = 18,
                                    shape = AppShapes.button,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.small),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            draftNote = item.note.orEmpty()
                                            isEditingNote = false
                                        },
                                        shape = AppShapes.button,
                                        modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                                    ) {
                                        Text(
                                            text = "Cancelar",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.onIntent(
                                                BookmarksIntent.UpdateBookmarkNote(
                                                    id = item.id,
                                                    note = draftNote
                                                )
                                            )
                                        },
                                        shape = AppShapes.button,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = AppSpacing.minTouchTarget)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(AppSpacing.secondaryIconSize)
                                        )
                                        Spacer(Modifier.width(AppSpacing.small))
                                        Text(
                                            text = "Guardar nota",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            } else {
                                if (item.note.isNullOrBlank()) {
                                    Text(
                                        text = "Aún no has escrito una nota personal para este elemento. Pulsa \"Agregar nota\" para añadir una reflexión.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = item.note,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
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

private fun buildBookmarkShareText(item: BookmarkItem): String {
    return buildString {
        append(item.titlePreview)
        append("\n")
        append(item.contentPreview)
        if (!item.note.isNullOrBlank()) {
            append("\n\nNota personal:\n")
            append(item.note)
        }
    }
}
