@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.huaman.bible_hymns_choruses.presentation.notes

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huaman.bible_hymns_choruses.core.designsystem.components.EmptyStateView
import com.huaman.bible_hymns_choruses.core.designsystem.components.SectionTopBar
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.core.util.formatShortSpanishDate
import com.huaman.bible_hymns_choruses.core.util.spanishMonthAbbrev
import com.huaman.bible_hymns_choruses.domain.model.NoteItem
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun NotesScreen(
    onOpenNoteEditor: (noteId: Int) -> Unit,
    onShowSnackbar: (String) -> Unit,
    onShowUndoSnackbar: (message: String, onUndo: () -> Unit) -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    viewModel: NotesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is NotesEffect.ShowMessage -> onShowSnackbar(effect.message)
                is NotesEffect.ShowUndoDelete -> {
                    onShowUndoSnackbar(effect.message) {
                        viewModel.onIntent(NotesIntent.UndoDeleteNote)
                    }
                }
                is NotesEffect.NoteSaved -> Unit
            }
        }
    }

    val notesSubtitle = when (val total = uiState.notes.size) {
        0 -> null
        1 -> "1 apunte guardado sin conexión"
        else -> "$total apuntes guardados sin conexión"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (uiState.notes.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { onOpenNoteEditor(0) },
                    shape = AppShapes.card,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            text = "Nuevo apunte",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                        title = "Apuntes",
                        subtitle = notesSubtitle,
                        navigationIcon = if (onNavigateBack != null) {
                            {
                                IconButton(
                                    onClick = onNavigateBack,
                                    modifier = Modifier.size(AppSpacing.minTouchTarget)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Volver"
                                    )
                                }
                            }
                        } else {
                            null
                        }
                    )

                    // Date Sort Order + Year & Month Filter Row
                    if (uiState.notes.isNotEmpty()) {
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
                            item(key = "notes_sort_order_chip") {
                                FilterChip(
                                    selected = true,
                                    onClick = { viewModel.onIntent(NotesIntent.ToggleSortOrder) },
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
                                item(key = "notes_year_all") {
                                    val selected = uiState.selectedYear == null
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.onIntent(NotesIntent.SelectYear(null)) },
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

                                items(uiState.availableYears, key = { "notes_year_$it" }) { year ->
                                    val selected = uiState.selectedYear == year
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            viewModel.onIntent(
                                                NotesIntent.SelectYear(if (selected) null else year)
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
                                items(uiState.availableMonths, key = { "notes_month_$it" }) { month ->
                                    val selected = uiState.selectedMonth == month
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            viewModel.onIntent(
                                                NotesIntent.SelectMonth(if (selected) null else month)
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

                if (uiState.isDraftPinned) {
                    val pinnedTitle = uiState.draftTitle.trim().ifBlank {
                        uiState.draftContent.trim().lineSequence().firstOrNull { it.isNotBlank() }
                            ?: "Apunte en progreso"
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        ),
                        shape = AppShapes.button,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = AppSpacing.mobileHorizontalMargin,
                                vertical = AppSpacing.small
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = AppSpacing.mediumSmall,
                                    end = AppSpacing.xSmall,
                                    top = 4.dp,
                                    bottom = 4.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureInPictureAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(AppSpacing.secondaryIconSize)
                            )
                            Text(
                                text = "Anclado: $pinnedTitle",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { onOpenNoteEditor(uiState.editingNoteId) },
                                modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                            ) {
                                Text("Continuar", style = MaterialTheme.typography.labelLarge)
                            }
                            IconButton(
                                onClick = { viewModel.onIntent(NotesIntent.UnpinDraft) },
                                modifier = Modifier.size(AppSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Desanclar apunte",
                                    modifier = Modifier.size(AppSpacing.secondaryIconSize)
                                )
                            }
                        }
                    }
                }

                if (uiState.filteredNotes.isEmpty() && !uiState.isLoading) {
                    val hasActiveDateFilter = uiState.notes.isNotEmpty()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateView(
                            icon = Icons.Rounded.EditNote,
                            title = if (hasActiveDateFilter) {
                                "No hay apuntes en este filtro de fecha"
                            } else {
                                "Aún no tienes apuntes"
                            },
                            description = if (hasActiveDateFilter) {
                                "Prueba con otro año o mes para ver tus apuntes guardados."
                            } else {
                                "Crea apuntes con título, texto, grabaciones de voz e imágenes sin conexión."
                            },
                            actionLabel = if (hasActiveDateFilter) {
                                "Ver todos los apuntes"
                            } else {
                                "Crear primer apunte"
                            },
                            onActionClick = {
                                if (hasActiveDateFilter) {
                                    viewModel.onIntent(NotesIntent.SelectYear(null))
                                    viewModel.onIntent(NotesIntent.SelectMonth(null))
                                } else {
                                    onOpenNoteEditor(0)
                                }
                            }
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(
                            start = AppSpacing.mobileHorizontalMargin,
                            end = AppSpacing.mobileHorizontalMargin,
                            top = AppSpacing.small,
                            bottom = 96.dp
                        )
                    ) {
                        itemsIndexed(
                            items = uiState.filteredNotes,
                            key = { _, note -> note.id }
                        ) { _, note ->
                            NoteEditorialRow(
                                note = note,
                                playingAudioPath = uiState.playingAudioPath,
                                playingElapsedSeconds = uiState.playingElapsedSeconds,
                                playingDurationSeconds = uiState.playingDurationSeconds,
                                onClick = { onOpenNoteEditor(note.id) },
                                onToggleAudio = { path -> viewModel.onIntent(NotesIntent.TogglePlayAudio(path)) },
                                onPreviewImage = { path -> viewModel.onIntent(NotesIntent.OpenImagePreview(path)) },
                                onDelete = { viewModel.onIntent(NotesIntent.DeleteNote(note.id)) }
                            )
                        }
                    }
                }
            }
        }
    }

    val previewPath = uiState.previewImagePath
    if (previewPath != null) {
        ProportionalImagePreviewDialog(
            filePath = previewPath,
            onDismiss = { viewModel.onIntent(NotesIntent.OpenImagePreview(null)) }
        )
    }
}

/**
 * Editorial full-screen canvas for creating or editing an Apunte (`AppRoute.NoteEditorRoute`),
 * with borderless title/body writing surface, keyboard-attached multimedia accessory toolbar,
 * and unsaved-changes confirmation guard.
 */
@Composable
fun NoteEditorScreen(
    noteId: Int,
    onNavigateBack: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    onPinDraft: (() -> Unit)? = null,
    viewModel: NotesViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDiscardDialog by remember { mutableStateOf(false) }

    val originalNote = remember(uiState.notes, noteId) {
        if (noteId == 0) null else uiState.notes.firstOrNull { it.id == noteId }
    }
    val hasUnsavedChanges = if (noteId == 0) {
        uiState.draftTitle.isNotBlank() ||
            uiState.draftContent.isNotBlank() ||
            uiState.draftImagePaths.isNotEmpty() ||
            uiState.draftAudioPaths.isNotEmpty() ||
            uiState.isRecordingAudio
    } else {
        originalNote != null && uiState.editingNoteId == noteId && (
            uiState.draftTitle != originalNote.title ||
                uiState.draftContent != originalNote.content ||
                uiState.draftImagePaths != originalNote.imagePaths ||
                uiState.draftAudioPaths != originalNote.audioPaths ||
                uiState.isRecordingAudio
            )
    }

    val shouldWarnOnExit = hasUnsavedChanges && !uiState.isDraftPinned

    val exitWithoutSaving: () -> Unit = {
        if (uiState.isRecordingAudio) {
            viewModel.onIntent(NotesIntent.CancelAudioRecording)
        }
        viewModel.onIntent(NotesIntent.UnpinDraft)
        onNavigateBack()
    }
    val requestExit: () -> Unit = {
        if (shouldWarnOnExit) {
            showDiscardDialog = true
        } else if (uiState.isDraftPinned) {
            onNavigateBack()
        } else {
            exitWithoutSaving()
        }
    }

    BackHandler(enabled = shouldWarnOnExit) {
        showDiscardDialog = true
    }

    LaunchedEffect(noteId) {
        if (noteId == 0) {
            viewModel.onIntent(NotesIntent.PrepareNewNote)
        } else {
            viewModel.onIntent(NotesIntent.LoadNoteForEdit(noteId))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is NotesEffect.ShowMessage -> onShowSnackbar(effect.message)
                is NotesEffect.ShowUndoDelete -> onShowSnackbar(effect.message)
                is NotesEffect.NoteSaved -> onNavigateBack()
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onIntent(NotesIntent.AttachImageUri(uri.toString()))
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onIntent(NotesIntent.StartAudioRecording)
        } else {
            onShowSnackbar("Permiso de micrófono requerido para grabar notas de voz")
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            shape = AppShapes.dialog,
            title = { Text("¿Descartar cambios?") },
            text = { Text("Los cambios que no guardes en este apunte se perderán.") },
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
                        exitWithoutSaving()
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

    val displayTimestamp = remember(uiState.editingCreatedAt, noteId) {
        uiState.editingCreatedAt ?: System.currentTimeMillis()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (noteId == 0) "Nuevo apunte" else "Editar apunte",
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
                        if (onPinDraft != null) {
                            IconButton(
                                onClick = {
                                    viewModel.onIntent(NotesIntent.PinActiveDraft)
                                    onPinDraft()
                                },
                                modifier = Modifier.size(AppSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureInPictureAlt,
                                    contentDescription = "Anclar apunte como acceso flotante",
                                    tint = if (uiState.isDraftPinned) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                        TextButton(
                            onClick = { viewModel.onIntent(NotesIntent.SaveNote) },
                            modifier = Modifier
                                .padding(end = AppSpacing.xSmall)
                                .heightIn(min = AppSpacing.minTouchTarget)
                        ) {
                            Text(
                                text = "Guardar",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = AppSpacing.maxReadingWidth)
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = AppSpacing.large,
                            vertical = AppSpacing.medium
                        ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
                ) {
                    Text(
                        text = formatShortSpanishDate(displayTimestamp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Open borderless title field (editorial notebook canvas)
                    BasicTextField(
                        value = uiState.draftTitle,
                        onValueChange = { viewModel.onIntent(NotesIntent.UpdateTitle(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        singleLine = false,
                        maxLines = 3,
                        decorationBox = { innerTextField ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (uiState.draftTitle.isEmpty()) {
                                    Text(
                                        text = "Título del apunte",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    )

                    // Open borderless body writing canvas
                    BasicTextField(
                        value = uiState.draftContent,
                        onValueChange = { viewModel.onIntent(NotesIntent.UpdateContent(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 25.sp
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        decorationBox = { innerTextField ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (uiState.draftContent.isEmpty()) {
                                    Text(
                                        text = "Empieza a escribir tus ideas, bosquejos o reflexiones…",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            lineHeight = 25.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    // Responsive Images Section
                    if (uiState.draftImagePaths.isNotEmpty()) {
                        Spacer(Modifier.height(AppSpacing.xSmall))
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.small)) {
                            Text(
                                text = "Imágenes (${uiState.draftImagePaths.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
                            ) {
                                items(uiState.draftImagePaths, key = { it }) { path ->
                                    ResponsiveImageThumbnail(
                                        filePath = path,
                                        onClick = { viewModel.onIntent(NotesIntent.OpenImagePreview(path)) },
                                        onRemove = { viewModel.onIntent(NotesIntent.RemoveImagePath(path)) }
                                    )
                                }
                            }
                        }
                    }

                    // Multiple Voice Recordings Section
                    if (uiState.draftAudioPaths.isNotEmpty()) {
                        Spacer(Modifier.height(AppSpacing.xSmall))
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.small)) {
                            Text(
                                text = "Grabaciones de voz (${uiState.draftAudioPaths.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            uiState.draftAudioPaths.forEachIndexed { index, audioPath ->
                                AudioAttachmentRow(
                                    index = index + 1,
                                    filePath = audioPath,
                                    isPlaying = uiState.playingAudioPath == audioPath,
                                    playingElapsedSeconds = uiState.playingElapsedSeconds,
                                    playingDurationSeconds = uiState.playingDurationSeconds,
                                    onTogglePlay = { viewModel.onIntent(NotesIntent.TogglePlayAudio(audioPath)) },
                                    onRemove = { viewModel.onIntent(NotesIntent.RemoveAudioPath(audioPath)) }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(AppSpacing.large))
                }
            }

            // Keyboard-attached accessory toolbar (always accessible while writing)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = AppSpacing.maxReadingWidth)
                                .horizontalScroll(rememberScrollState())
                                .padding(
                                    horizontal = AppSpacing.mobileHorizontalMargin,
                                    vertical = AppSpacing.small
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
                        ) {
                            if (uiState.isRecordingAudio) {
                                FilledTonalButton(
                                    onClick = { viewModel.onIntent(NotesIntent.StopAudioRecording) },
                                    shape = AppShapes.button,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    ),
                                    contentPadding = PaddingValues(horizontal = AppSpacing.mediumSmall),
                                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stop,
                                        contentDescription = null,
                                        modifier = Modifier.size(AppSpacing.secondaryIconSize)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Detener (${formatDurationSeconds(uiState.recordingElapsedSeconds)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                FilledTonalButton(
                                    onClick = {
                                        val hasMicPerm = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasMicPerm) {
                                            viewModel.onIntent(NotesIntent.StartAudioRecording)
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    shape = AppShapes.button,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    contentPadding = PaddingValues(horizontal = AppSpacing.mediumSmall),
                                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(AppSpacing.secondaryIconSize)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Audio",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = {
                                    imagePickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = AppShapes.button,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                contentPadding = PaddingValues(horizontal = AppSpacing.mediumSmall),
                                modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(AppSpacing.secondaryIconSize)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Imagen",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }

                            FilledTonalButton(
                                onClick = { viewModel.onIntent(NotesIntent.ToggleVersePickerSheet(true)) },
                                shape = AppShapes.button,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                contentPadding = PaddingValues(horizontal = AppSpacing.mediumSmall),
                                modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(AppSpacing.secondaryIconSize)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Versículo",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }

                            val attachmentCount = uiState.draftImagePaths.size + uiState.draftAudioPaths.size
                            if (attachmentCount > 0) {
                                Text(
                                    text = if (attachmentCount == 1) "1 adjunto" else "$attachmentCount adjuntos",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    modifier = Modifier.padding(start = AppSpacing.xSmall)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val previewPath = uiState.previewImagePath
    if (previewPath != null) {
        ProportionalImagePreviewDialog(
            filePath = previewPath,
            onDismiss = { viewModel.onIntent(NotesIntent.OpenImagePreview(null)) }
        )
    }
}

@Composable
private fun NoteEditorialRow(
    note: NoteItem,
    playingAudioPath: String?,
    playingElapsedSeconds: Int,
    playingDurationSeconds: Int,
    onClick: () -> Unit,
    onToggleAudio: (String) -> Unit,
    onPreviewImage: (String) -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        shape = AppShapes.card,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = AppSpacing.medium,
                    end = AppSpacing.xSmall,
                    top = AppSpacing.mediumSmall,
                    bottom = AppSpacing.mediumSmall
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatShortSpanishDate(note.createdAt),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (note.imagePaths.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = note.imagePaths.size.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (note.audioPaths.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = note.audioPaths.size.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = note.title.ifBlank { "Apunte sin título" },
                    style = MaterialTheme.typography.titleMedium,
                    color = if (note.title.isNotBlank()) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(AppSpacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Más opciones para ${note.title.ifBlank { "apunte" }}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Abrir y editar") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onClick()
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

        if (note.content.isNotBlank()) {
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = AppSpacing.mediumSmall)
            )
        }

        if (note.imagePaths.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.small),
                contentPadding = PaddingValues(end = AppSpacing.mediumSmall)
            ) {
                items(note.imagePaths, key = { it }) { path ->
                    ResponsiveImageThumbnail(
                        filePath = path,
                        onClick = { onPreviewImage(path) },
                        onRemove = null
                    )
                }
            }
        }

        if (note.audioPaths.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(end = AppSpacing.mediumSmall),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                note.audioPaths.forEachIndexed { index, audioPath ->
                    AudioAttachmentRow(
                        index = index + 1,
                        filePath = audioPath,
                        isPlaying = playingAudioPath == audioPath,
                        playingElapsedSeconds = playingElapsedSeconds,
                        playingDurationSeconds = playingDurationSeconds,
                        onTogglePlay = { onToggleAudio(audioPath) },
                        onRemove = null
                    )
                }
            }
        }
    }
    }
}

/**
 * Responsive image thumbnail proportional to window width so images never take over the screen,
 * adapting across compact phones, foldables, and tablets.
 */
@Composable
private fun ResponsiveImageThumbnail(
    filePath: String,
    onClick: () -> Unit,
    onRemove: (() -> Unit)?
) {
    val windowSize = LocalWindowInfo.current.containerSize
    val windowWidthDp = with(LocalDensity.current) { windowSize.width.toDp() }
    val thumbWidth: Dp = (windowWidthDp * 0.34f).coerceIn(112.dp, 180.dp)
    val thumbHeight: Dp = (thumbWidth * 0.78f).coerceIn(88.dp, 140.dp)

    val imageBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = filePath) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeFile(filePath, opts)?.asImageBitmap()
            }.getOrNull()
        }
    }

    Box(
        modifier = Modifier
            .width(thumbWidth)
            .height(thumbHeight)
            .clip(AppShapes.button)
            .clickable(onClick = onClick)
    ) {
        val bmp = imageBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "Ver imagen",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (onRemove != null) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(AppSpacing.minTouchTarget)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Quitar imagen",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Proportional responsive image viewer dialog so the user can inspect any attached image clearly
 * without occupying the entire window.
 */
@Composable
private fun ProportionalImagePreviewDialog(
    filePath: String,
    onDismiss: () -> Unit
) {
    val windowSize = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val windowWidthDp = with(density) { windowSize.width.toDp() }
    val windowHeightDp = with(density) { windowSize.height.toDp() }
    val maxDialogWidth = (windowWidthDp * 0.86f).coerceIn(260.dp, 560.dp)
    val maxDialogHeight = (windowHeightDp * 0.62f).coerceIn(240.dp, 620.dp)

    val imageBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = filePath) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                BitmapFactory.decodeFile(filePath)?.asImageBitmap()
            }.getOrNull()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppShapes.dialog,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 2.dp,
            shadowElevation = 6.dp,
            modifier = Modifier
                .widthIn(max = maxDialogWidth)
                .heightIn(max = maxDialogHeight)
        ) {
            Box(modifier = Modifier.padding(AppSpacing.mediumSmall)) {
                val bmp = imageBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Vista previa de imagen",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(AppShapes.card)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(AppSpacing.minTouchTarget)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cerrar vista previa",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioAttachmentRow(
    index: Int,
    filePath: String,
    isPlaying: Boolean,
    playingElapsedSeconds: Int,
    playingDurationSeconds: Int,
    onTogglePlay: () -> Unit,
    onRemove: (() -> Unit)?
) {
    val file = File(filePath)
    val sizeKb = (file.length() / 1024L).coerceAtLeast(1L)

    Surface(
        shape = AppShapes.button,
        color = if (isPlaying) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isPlaying) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.small, vertical = AppSpacing.xSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
        ) {
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier.size(AppSpacing.minTouchTarget)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isPlaying) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (isPlaying) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Detener audio" else "Reproducir audio",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Nota de voz #$index",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isPlaying) {
                        "Reproduciendo ${formatDurationSeconds(playingElapsedSeconds)} / ${formatDurationSeconds(playingDurationSeconds)}"
                    } else {
                        "Toca para escuchar · $sizeKb KB"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (onRemove != null) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(AppSpacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Eliminar grabación",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatDurationSeconds(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
}
