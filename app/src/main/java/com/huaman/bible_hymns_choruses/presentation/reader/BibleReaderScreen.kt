@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.huaman.bible_hymns_choruses.presentation.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huaman.bible_hymns_choruses.core.designsystem.components.EmptyStateView
import com.huaman.bible_hymns_choruses.core.designsystem.components.ReadingPersonalizationSheet
import com.huaman.bible_hymns_choruses.core.designsystem.components.SegmentedControl
import com.huaman.bible_hymns_choruses.core.designsystem.components.SegmentedOption
import com.huaman.bible_hymns_choruses.core.designsystem.components.UnifiedSearchBar
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.ui.components.floatingNavBarBottomClearance
import com.huaman.bible_hymns_choruses.core.util.sharePlainText
import com.huaman.bible_hymns_choruses.domain.model.BibleBook
import com.huaman.bible_hymns_choruses.domain.model.BibleVerse
import com.huaman.bible_hymns_choruses.domain.model.BibleVersion
import com.huaman.bible_hymns_choruses.domain.model.Testament
import com.huaman.bible_hymns_choruses.ui.theme.GoogleSansFlexFontFamily
import com.huaman.bible_hymns_choruses.ui.theme.ReadingSerifFontFamily
import com.huaman.bible_hymns_choruses.ui.theme.readerBodyTextStyle
import com.huaman.bible_hymns_choruses.ui.theme.readerHeadingTextStyle
import com.huaman.bible_hymns_choruses.ui.theme.readerLabelTextStyle

@Composable
fun BibleReaderScreen(
    initialBookId: Int? = null,
    initialChapter: Int? = null,
    highlightVerse: Int? = null,
    onShowSnackbar: (String) -> Unit,
    onOpenSearch: (() -> Unit)? = null,
    onAppendToPinnedNote: ((reference: String, verseText: String) -> Unit)? = null,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    viewModel: BibleReaderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(initialBookId, initialChapter, highlightVerse) {
        if (initialBookId != null && initialChapter != null) {
            viewModel.onIntent(
                BibleReaderIntent.SelectLocation(
                    bookId = initialBookId,
                    chapter = initialChapter,
                    highlightVerse = highlightVerse
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is BibleReaderEffect.CopyToClipboard -> {
                    clipboardManager.setText(AnnotatedString(effect.text))
                }
                is BibleReaderEffect.ShowMessage -> onShowSnackbar(effect.message)
                is BibleReaderEffect.ScrollToVerse -> {
                    val idx = uiState.verses.indexOfFirst {
                        it.verse <= effect.verseNumber && it.verseEnd >= effect.verseNumber
                    }
                    if (idx >= 0) {
                        // +1 offset for editorial chapter title item at index 0
                        listState.animateScrollToItem(idx + 1)
                    }
                }
            }
        }
    }

    val useSerif = uiState.preferences.useSerifReadingFont

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Encabezado sobrio del lector con jerarquía clara
            BibleReaderTopHeader(
                bookName = uiState.currentBook?.name ?: "Biblia",
                chapter = uiState.currentChapter,
                versionId = uiState.currentVersionId,
                onOpenBookPicker = { viewModel.onIntent(BibleReaderIntent.ToggleBookPicker(true)) },
                onOpenVersionPicker = { viewModel.onIntent(BibleReaderIntent.ToggleVersionPicker(true)) },
                onOpenSearch = onOpenSearch,
                onOpenTypography = { viewModel.onIntent(BibleReaderIntent.ToggleTypographySheet(true)) }
            )

            // Columna de lectura centrada (maxReadingWidth = 640.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = AppSpacing.maxReadingWidth),
                    contentPadding = PaddingValues(
                        start = AppSpacing.large,
                        end = AppSpacing.large,
                        top = AppSpacing.large,
                        bottom = floatingNavBarBottomClearance() + if (uiState.selectedVerseIds.isNotEmpty()) 76.dp else 0.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
                ) {
                    // Cabecera editorial de capítulo
                    if (uiState.currentBook != null) {
                        item(key = "chapter_editorial_header", contentType = "header") {
                            ChapterEditorialHeader(
                                bookName = uiState.currentBook!!.name,
                                chapter = uiState.currentChapter,
                                chapterCount = uiState.currentBook!!.chapterCount,
                                versionId = uiState.currentVersionId,
                                useSerif = useSerif
                            )
                        }
                    }

                    items(
                        items = uiState.verses,
                        key = { it.id },
                        contentType = { "verse" }
                    ) { verse ->
                        val isSelected = verse.id in uiState.selectedVerseIds
                        val isBookmarked = verse.id in uiState.bookmarkedVerseIds
                        val isHighlighted = uiState.highlightedVerseNumber?.let { target ->
                            verse.verse <= target && verse.verseEnd >= target
                        } ?: false

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
                        ) {
                            if (!verse.heading.isNullOrBlank()) {
                                Text(
                                    text = verse.heading,
                                    style = readerHeadingTextStyle(
                                        fontSizeSp = uiState.preferences.fontSizeSp,
                                        bodyFontWeightValue = uiState.preferences.fontWeight,
                                        useSerif = useSerif
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(
                                            start = AppSpacing.small,
                                            end = AppSpacing.small,
                                            top = if (verse.verse == 1) AppSpacing.small else AppSpacing.large,
                                            bottom = AppSpacing.xSmall
                                        )
                                        .semantics { heading() }
                                )
                            }

                            if (!verse.label.isNullOrBlank()) {
                                Text(
                                    text = verse.label,
                                    style = readerLabelTextStyle(
                                        fontSizeSp = uiState.preferences.fontSizeSp,
                                        useSerif = useSerif
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(
                                        start = AppSpacing.small,
                                        end = AppSpacing.small,
                                        bottom = 2.dp
                                    )
                                )
                            }

                            BibleVerseRow(
                                verse = verse,
                                isSelected = isSelected,
                                isBookmarked = isBookmarked,
                                isHighlighted = isHighlighted,
                                fontSizeSp = uiState.preferences.fontSizeSp,
                                fontWeight = uiState.preferences.fontWeight,
                                fontGrade = uiState.preferences.fontGrade,
                                useSerif = useSerif,
                                onClick = { viewModel.onIntent(BibleReaderIntent.ToggleVerseSelection(verse.id)) }
                            )
                        }
                    }

                    // Navegación discreta entre capítulos al finalizar el capítulo
                    if (uiState.verses.isNotEmpty()) {
                        item(key = "chapter_nav_footer", contentType = "footer") {
                            Spacer(Modifier.height(AppSpacing.large))
                            ChapterNavigationFooter(
                                chapter = uiState.currentChapter,
                                chapterCount = uiState.currentBook?.chapterCount ?: 1,
                                hasPrevious = uiState.hasPreviousChapter,
                                hasNext = uiState.hasNextChapter,
                                onPrevious = { viewModel.onIntent(BibleReaderIntent.PreviousChapter) },
                                onNext = { viewModel.onIntent(BibleReaderIntent.NextChapter) }
                            )
                        }
                    }
                }
            }
        }

        // Barra contextual flotante al seleccionar versículos (Copiar / Compartir / Nota / Guardar)
        AnimatedVisibility(
            visible = uiState.selectedVerseIds.isNotEmpty(),
            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                slideInVertically(MaterialTheme.motionScheme.fastSpatialSpec()) { it / 2 },
            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                slideOutVertically(MaterialTheme.motionScheme.fastSpatialSpec()) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    start = AppSpacing.medium,
                    end = AppSpacing.medium,
                    bottom = floatingNavBarBottomClearance()
                )
        ) {
            VerseSelectionActionBar(
                selectedCount = uiState.selectedVerseIds.size,
                onCopy = { viewModel.onIntent(BibleReaderIntent.CopySelectedVerses) },
                onShare = {
                    val book = uiState.currentBook
                    val selected = uiState.verses.filter { it.id in uiState.selectedVerseIds }
                    if (book != null && selected.isNotEmpty()) {
                        val rangeLabel = if (selected.size == 1) {
                            selected.first().verseLabel.ifEmpty { selected.first().verse.toString() }
                        } else {
                            "${selected.first().verse}-${selected.last().verse}"
                        }
                        val header = "${book.name} ${uiState.currentChapter}:$rangeLabel (${uiState.currentVersionId})"
                        val body = selected.joinToString("\n") { v ->
                            val prefix = v.verseLabel.ifEmpty { v.verse.toString() }
                            "$prefix. ${v.text}"
                        }
                        sharePlainText(
                            context = context,
                            text = "$header\n$body",
                            chooserTitle = "Compartir pasaje"
                        )
                        viewModel.onIntent(BibleReaderIntent.ClearSelection)
                    }
                },
                onBookmark = { viewModel.onIntent(BibleReaderIntent.BookmarkSelectedVerses()) },
                onNote = { viewModel.onIntent(BibleReaderIntent.OpenVerseNoteSheet) },
                onAppendToPinnedNote = if (onAppendToPinnedNote != null) {
                    {
                        val book = uiState.currentBook
                        val selected = uiState.verses
                            .filter { it.id in uiState.selectedVerseIds }
                            .sortedBy { it.verse }
                        if (book != null && selected.isNotEmpty()) {
                            val rangeLabel = if (selected.size == 1) {
                                selected.first().verseLabel.ifEmpty { selected.first().verse.toString() }
                            } else {
                                "${selected.first().verse}-${selected.last().verse}"
                            }
                            val reference = "${book.name} ${uiState.currentChapter}:$rangeLabel (${uiState.currentVersionId})"
                            val excerptText = if (selected.size == 1) {
                                selected.first().text
                            } else {
                                selected.joinToString(" ") { v ->
                                    val prefix = v.verseLabel.ifEmpty { v.verse.toString() }
                                    "$prefix. ${v.text}"
                                }
                            }
                            onAppendToPinnedNote(reference, excerptText)
                            viewModel.onIntent(BibleReaderIntent.ClearSelection)
                        }
                    }
                } else {
                    null
                },
                onClear = { viewModel.onIntent(BibleReaderIntent.ClearSelection) }
            )
        }
    }

    // Selector de Libros y Capítulos con búsqueda y SegmentedControl
    if (uiState.isBookPickerVisible) {
        BookChapterPickerSheet(
            books = uiState.books,
            currentBook = uiState.currentBook,
            currentChapter = uiState.currentChapter,
            selectedTestament = uiState.pickerTestament,
            onSelectTestament = { viewModel.onIntent(BibleReaderIntent.SelectPickerTestament(it)) },
            onSelectLocation = { bookId, ch ->
                viewModel.onIntent(BibleReaderIntent.SelectLocation(bookId, ch))
            },
            onDismiss = { viewModel.onIntent(BibleReaderIntent.ToggleBookPicker(false)) }
        )
    }

    // Selector de Versión Bíblica (RVR1960, RVC, TLA)
    if (uiState.isVersionPickerVisible) {
        VersionPickerSheet(
            versions = uiState.versions,
            selectedVersionId = uiState.currentVersionId,
            onSelectVersion = { versionId ->
                viewModel.onIntent(BibleReaderIntent.SelectVersion(versionId))
            },
            onDismiss = { viewModel.onIntent(BibleReaderIntent.ToggleVersionPicker(false)) }
        )
    }

    // Hoja compartida de personalización (tamaño, Sans/Serif, tema y restablecer)
    if (uiState.isTypographySheetVisible) {
        ReadingPersonalizationSheet(
            fontSizeSp = uiState.preferences.fontSizeSp,
            useSerifFont = uiState.preferences.useSerifReadingFont,
            themeMode = uiState.preferences.themeMode,
            liquidGlassEnabled = uiState.preferences.liquidGlassEnabled,
            onUpdateFontSize = { viewModel.onIntent(BibleReaderIntent.UpdateFontSize(it)) },
            onUpdateUseSerifFont = { viewModel.onIntent(BibleReaderIntent.UpdateUseSerifFont(it)) },
            onUpdateThemeMode = { viewModel.onIntent(BibleReaderIntent.UpdateThemeMode(it)) },
            onUpdateLiquidGlassEnabled = { viewModel.onIntent(BibleReaderIntent.UpdateLiquidGlassEnabled(it)) },
            onResetReadingPreferences = { viewModel.onIntent(BibleReaderIntent.ResetReadingPreferences) },
            onDismiss = { viewModel.onIntent(BibleReaderIntent.ToggleTypographySheet(false)) }
        )
    }

    // Hoja de nota personal sobre versículo seleccionado
    if (uiState.isVerseNoteSheetVisible) {
        val selectedVerses = remember(uiState.verses, uiState.selectedVerseIds) {
            uiState.verses.filter { it.id in uiState.selectedVerseIds }
        }
        val bookName = uiState.currentBook?.name ?: "Biblia"
        val verseNums = selectedVerses.map { it.verse }.sorted()
        val rangeLabel = if (verseNums.isEmpty()) "" else if (verseNums.size == 1) {
            selectedVerses.first().verseLabel.ifEmpty { verseNums.first().toString() }
        } else {
            "${verseNums.first()}-${verseNums.last()}"
        }
        val referenceTitle = "$bookName ${uiState.currentChapter}:$rangeLabel (${uiState.currentVersionId})"
        val previewPassage = selectedVerses.joinToString(" ") { it.text }

        VerseNoteSheet(
            referenceTitle = referenceTitle,
            passagePreview = previewPassage,
            onSaveNote = { noteText ->
                viewModel.onIntent(BibleReaderIntent.SaveVerseNote(noteText))
            },
            onDismiss = { viewModel.onIntent(BibleReaderIntent.DismissVerseNoteSheet) }
        )
    }
}

@Composable
private fun BibleReaderTopHeader(
    bookName: String,
    chapter: Int,
    versionId: String,
    onOpenBookPicker: () -> Unit,
    onOpenVersionPicker: () -> Unit,
    onOpenSearch: (() -> Unit)?,
    onOpenTypography: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.mobileHorizontalMargin, vertical = AppSpacing.small),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Navegación principal del pasaje: Libro + Capítulo + Versión
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
            ) {
                Surface(
                    onClick = onOpenBookPicker,
                    shape = AppShapes.button,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = AppSpacing.mediumSmall,
                            end = AppSpacing.small
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
                    ) {
                        Text(
                            text = "$bookName $chapter",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = "Elegir libro y capítulo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(AppSpacing.secondaryIconSize)
                        )
                    }
                }

                Surface(
                    onClick = onOpenVersionPicker,
                    shape = AppShapes.chip,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = AppSpacing.mediumSmall,
                            end = AppSpacing.small
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = versionId,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = "Cambiar versión de la Biblia",
                            modifier = Modifier.size(AppSpacing.secondaryIconSize)
                        )
                    }
                }
            }

            // Acciones secundarias limpias (48.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenSearch != null) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.size(AppSpacing.minTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Buscar en toda la aplicación",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onOpenTypography,
                    modifier = Modifier.size(AppSpacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Personalización de lectura",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
private fun ChapterEditorialHeader(
    bookName: String,
    chapter: Int,
    chapterCount: Int,
    versionId: String,
    useSerif: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = AppSpacing.small,
                end = AppSpacing.small,
                bottom = AppSpacing.medium
            ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
    ) {
        Text(
            text = "${bookName.uppercase()} · $versionId",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Capítulo $chapter",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = if (useSerif) ReadingSerifFontFamily else GoogleSansFlexFontFamily
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = "Capítulo $chapter de $chapterCount",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(AppSpacing.small))
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

@Composable
private fun BibleVerseRow(
    verse: BibleVerse,
    isSelected: Boolean,
    isBookmarked: Boolean,
    isHighlighted: Boolean,
    fontSizeSp: Float,
    fontWeight: Int,
    fontGrade: Int,
    useSerif: Boolean,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            isHighlighted -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
            else -> Color.Transparent
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "VerseContainerColor"
    )

    val bodyStyle = readerBodyTextStyle(
        fontSizeSp = fontSizeSp,
        fontWeightValue = fontWeight,
        fontGradeValue = fontGrade,
        useSerif = useSerif
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.button)
            .semantics { selected = isSelected }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        shape = AppShapes.button,
        color = containerColor,
        border = if (isSelected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = AppSpacing.small, vertical = 6.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
        ) {
            // Indicador lateral sutil en Ámbar para versículos guardados (sin invadir el fondo)
            if (isBookmarked) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.tertiary)
                )
            }

            Text(
                text = buildAnnotatedString {
                    if (verse.verseLabel.isNotEmpty()) {
                        withStyle(
                            SpanStyle(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (fontSizeSp * 0.74f).sp,
                                fontFeatureSettings = "tnum"
                            )
                        ) {
                            append("${verse.verseLabel}  ")
                        }
                    }
                    append(verse.text)
                },
                style = bodyStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            if (isBookmarked) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = "Versículo guardado",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun ChapterNavigationFooter(
    chapter: Int,
    chapterCount: Int,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
    ) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onPrevious,
                enabled = hasPrevious,
                shape = AppShapes.button,
                modifier = Modifier.heightIn(min = AppSpacing.primaryButtonHeight)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = null,
                    modifier = Modifier.size(AppSpacing.secondaryIconSize)
                )
                Spacer(Modifier.width(AppSpacing.xSmall))
                Text("Anterior", style = MaterialTheme.typography.labelLarge)
            }

            Text(
                text = "$chapter / $chapterCount",
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FilledTonalButton(
                onClick = onNext,
                enabled = hasNext,
                shape = AppShapes.button,
                modifier = Modifier.heightIn(min = AppSpacing.primaryButtonHeight)
            ) {
                Text("Siguiente", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(AppSpacing.xSmall))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(AppSpacing.secondaryIconSize)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VerseSelectionActionBar(
    selectedCount: Int,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onBookmark: () -> Unit,
    onNote: () -> Unit,
    onAppendToPinnedNote: (() -> Unit)?,
    onClear: () -> Unit
) {
    Surface(
        shape = AppShapes.card,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp
    ) {
        FlowRow(
            modifier = Modifier.padding(horizontal = AppSpacing.mediumSmall, vertical = AppSpacing.xSmall),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xSmall),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$selectedCount sel.",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = AppSpacing.xSmall)
            )
            IconButton(
                onClick = onCopy,
                modifier = Modifier.size(AppSpacing.minTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copiar versículos",
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onShare,
                modifier = Modifier.size(AppSpacing.minTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "Compartir versículos",
                    modifier = Modifier.size(20.dp)
                )
            }
            if (onAppendToPinnedNote != null) {
                FilledTonalButton(
                    onClick = onAppendToPinnedNote,
                    shape = AppShapes.button,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    contentPadding = PaddingValues(horizontal = AppSpacing.mediumSmall),
                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.NoteAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Al apunte", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
            FilledTonalButton(
                onClick = onNote,
                shape = AppShapes.button,
                contentPadding = PaddingValues(horizontal = AppSpacing.mediumSmall),
                modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
            ) {
                Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nota", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            Button(
                onClick = onBookmark,
                shape = AppShapes.button,
                contentPadding = PaddingValues(horizontal = AppSpacing.mediumSmall),
                modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Guardar", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            IconButton(
                onClick = onClear,
                modifier = Modifier.size(AppSpacing.minTouchTarget)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Cancelar selección")
            }
        }
    }
}

@Composable
private fun BookChapterPickerSheet(
    books: List<BibleBook>,
    currentBook: BibleBook?,
    currentChapter: Int,
    selectedTestament: Testament,
    onSelectTestament: (Testament) -> Unit,
    onSelectLocation: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pickedBook by remember(currentBook) { mutableStateOf(currentBook) }
    var bookSearchQuery by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppShapes.modalSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.78f)
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.large)
                .padding(bottom = AppSpacing.large),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.medium)
        ) {
            Text(
                text = if (pickedBook == null) "Seleccionar libro" else "${pickedBook?.name} · Capítulo",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )

            SegmentedControl(
                options = listOf(
                    SegmentedOption(Testament.AT, "Antiguo"),
                    SegmentedOption(Testament.NT, "Nuevo")
                ),
                selectedValue = selectedTestament,
                onSelect = { testament ->
                    onSelectTestament(testament)
                    pickedBook = null
                }
            )

            if (pickedBook != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${pickedBook?.name} (${pickedBook?.chapterCount} cap.)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = { pickedBook = null },
                        modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                    ) {
                        Text("Cambiar libro", style = MaterialTheme.typography.labelLarge)
                    }
                }

                val chapters = (1..(pickedBook?.chapterCount ?: 1)).toList()
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 56.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.small),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                ) {
                    items(chapters, key = { it }) { ch ->
                        val isCurrent = pickedBook?.id == currentBook?.id && ch == currentChapter
                        Surface(
                            onClick = { onSelectLocation(pickedBook!!.id, ch) },
                            shape = AppShapes.button,
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            contentColor = if (isCurrent) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.height(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ch.toString(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }
                    }
                }
            } else {
                UnifiedSearchBar(
                    query = bookSearchQuery,
                    onQueryChange = { bookSearchQuery = it },
                    placeholder = "Filtrar libro por nombre..."
                )

                val filteredBooks = remember(books, selectedTestament, bookSearchQuery) {
                    val trimmed = bookSearchQuery.trim()
                    if (trimmed.isNotEmpty()) {
                        books.filter { it.name.contains(trimmed, ignoreCase = true) }
                    } else {
                        books.filter { it.testament == selectedTestament }
                    }
                }

                if (filteredBooks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateView(
                            title = "Sin coincidencias",
                            description = "No se encontró ningún libro con \"$bookSearchQuery\".",
                            actionLabel = "Limpiar",
                            onActionClick = { bookSearchQuery = "" }
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 156.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.small),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                    ) {
                        items(filteredBooks, key = { it.id }) { book ->
                            val isCurrent = book.id == currentBook?.id
                            Surface(
                                onClick = {
                                    if (book.chapterCount == 1) {
                                        onSelectLocation(book.id, 1)
                                    } else {
                                        pickedBook = book
                                    }
                                },
                                shape = AppShapes.button,
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                contentColor = if (isCurrent) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = AppSpacing.mediumSmall, vertical = AppSpacing.mediumSmall),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = book.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${book.chapterCount}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun VersionPickerSheet(
    versions: List<BibleVersion>,
    selectedVersionId: String,
    onSelectVersion: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val displayVersions = remember(versions) {
        versions.ifEmpty {
            listOf(
                BibleVersion("RVR1960", "Reina Valera 1960", "Biblia Reina Valera 1960", "", 1),
                BibleVersion("RVC", "Reina Valera Contemporánea", "Reina Valera Contemporánea", "", 2),
                BibleVersion("TLA", "Traducción en Lenguaje Actual", "Traducción en Lenguaje Actual", "", 3)
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = AppShapes.modalSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.xLarge)
                .padding(bottom = AppSpacing.xLarge),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
        ) {
            Text(
                text = "Versión de la Biblia",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )

            displayVersions.forEach { version ->
                val isSelected = version.id == selectedVersionId
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "VersionItemColor"
                )

                Surface(
                    onClick = { onSelectVersion(version.id) },
                    shape = AppShapes.card,
                    color = containerColor,
                    border = if (isSelected) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.medium, vertical = AppSpacing.mediumSmall),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.medium)
                    ) {
                        Surface(
                            shape = AppShapes.badge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                            contentColor = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        ) {
                            Text(
                                text = version.id,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = version.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = "Disponible sin conexión",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Versión seleccionada",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerseNoteSheet(
    referenceTitle: String,
    passagePreview: String,
    onSaveNote: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var noteText by rememberSaveable { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppShapes.modalSheet,
        contentWindowInsets = { WindowInsets.ime },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = AppSpacing.xLarge)
                .padding(bottom = AppSpacing.xLarge),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.medium)
        ) {
            Text(
                text = "Nota del versículo",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )

            Surface(
                shape = AppShapes.card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(AppSpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
                ) {
                    Text(
                        text = referenceTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = passagePreview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                label = { Text("Escribe tu nota sobre este versículo") },
                placeholder = { Text("Reflexión, enseñanza o recordatorio...") },
                minLines = 3,
                maxLines = 6,
                shape = AppShapes.input,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = AppSpacing.primaryButtonHeight)
                ) {
                    Text("Cancelar", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = { onSaveNote(noteText) },
                    shape = AppShapes.button,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = AppSpacing.primaryButtonHeight)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(AppSpacing.secondaryIconSize)
                    )
                    Spacer(Modifier.width(AppSpacing.small))
                    Text(
                        text = "Guardar en Guardados",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
