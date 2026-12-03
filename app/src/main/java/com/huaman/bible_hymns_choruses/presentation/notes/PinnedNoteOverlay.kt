@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.huaman.bible_hymns_choruses.presentation.notes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huaman.bible_hymns_choruses.core.designsystem.components.EmptyStateView
import com.huaman.bible_hymns_choruses.core.designsystem.components.UnifiedSearchBar
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.domain.model.VerseSearchMatch

/**
 * Anchored floating Quick-Note pill (derived from M3 Expressive Small Extended FAB geometry:
 * 56dp height, 16dp CornerLarge shape, primaryContainer / onPrimaryContainer roles).
 * Appears only when the user explicitly pins an active draft while consulting Bible/Songs/Search.
 */
@Composable
fun PinnedNoteFloatingPill(
    visible: Boolean,
    title: String,
    contentPreview: String,
    onOpenQuickSheet: () -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayTitle = title.trim().ifBlank {
        contentPreview.trim().lineSequence().firstOrNull { it.isNotBlank() } ?: "Apunte en progreso"
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
            scaleIn(
                animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                initialScale = 0.85f
            ),
        exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
            scaleOut(
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                targetScale = 0.85f
            ),
        modifier = modifier
    ) {
        Surface(
            shape = AppShapes.card,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            ),
            shadowElevation = 6.dp,
            tonalElevation = 3.dp,
            modifier = Modifier
                .widthIn(min = 184.dp, max = 272.dp)
                .heightIn(min = 56.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(AppShapes.card)
                        .clickable(onClick = onOpenQuickSheet)
                        .semantics {
                            contentDescription = "Apunte anclado: $displayTitle. Toca para editar"
                        }
                        .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AppSpacing.primaryIconSize)
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Apunte anclado · Toca",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                VerticalDivider(
                    modifier = Modifier.height(26.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                )

                IconButton(
                    onClick = onUnpin,
                    modifier = Modifier.size(AppSpacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Desanclar apunte",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(AppSpacing.secondaryIconSize)
                    )
                }
            }
        }
    }
}

/**
 * Quick-access modal bottom sheet opened from [PinnedNoteFloatingPill] so the user can jot
 * thoughts while keeping visual context of the passage behind it, open the verse picker, or jump
 * back to full-screen [NoteEditorScreen].
 */
@Composable
fun QuickNoteModalSheet(
    title: String,
    content: String,
    imageCount: Int,
    audioCount: Int,
    onUpdateTitle: (String) -> Unit,
    onUpdateContent: (String) -> Unit,
    onOpenVersePicker: () -> Unit,
    onOpenFullEditor: () -> Unit,
    onSave: () -> Unit,
    onUnpin: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppShapes.modalSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = AppSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.large),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Apunte rápido",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "Borrador anclado mientras lees",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onOpenFullEditor,
                    modifier = Modifier.size(AppSpacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = "Abrir en pantalla completa",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onSave,
                    shape = AppShapes.button,
                    contentPadding = PaddingValues(horizontal = AppSpacing.medium),
                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                ) {
                    Text("Guardar", style = MaterialTheme.typography.labelLarge)
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )

            // Scrollable editorial inputs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 300.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.large),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
            ) {
                BasicTextField(
                    value = title,
                    onValueChange = onUpdateTitle,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    maxLines = 2,
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (title.isEmpty()) {
                                Text(
                                    text = "Título del apunte",
                                    style = MaterialTheme.typography.titleMedium.copy(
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
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )

                BasicTextField(
                    value = content,
                    onValueChange = onUpdateContent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 24.sp
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (content.isEmpty()) {
                                Text(
                                    text = "Sigue escribiendo tus ideas o cita versículos aquí…",
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                if (imageCount > 0 || audioCount > 0) {
                    val parts = buildList {
                        if (imageCount > 0) add(if (imageCount == 1) "1 imagen" else "$imageCount imágenes")
                        if (audioCount > 0) add(if (audioCount == 1) "1 audio" else "$audioCount audios")
                    }
                    Surface(
                        shape = AppShapes.chip,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "Adjuntos conservados: ${parts.joinToString(" · ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )

            // Bottom quick actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.large),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
            ) {
                FilledTonalButton(
                    onClick = onOpenVersePicker,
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
                    Text("Versículo", style = MaterialTheme.typography.labelLarge)
                }

                Spacer(Modifier.weight(1f))

                TextButton(
                    onClick = onUnpin,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                ) {
                    Text("Desanclar", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/**
 * Modal Bible verse search & insert sheet triggered directly from [NoteEditorScreen] or
 * [QuickNoteModalSheet], powered by offline FTS4 + direct reference routing via [SmartSearchUseCase].
 */
@Composable
fun QuickVersePickerSheet(
    query: String,
    activeVersionId: String,
    isSearching: Boolean,
    matches: List<VerseSearchMatch>,
    onQueryChange: (String) -> Unit,
    onSelectVerse: (reference: String, verseText: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val quickSuggestions = listOf("Juan 3:16", "Salmos 23:1", "Filipenses 4:13", "todo lo sufre", "fe")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = AppShapes.modalSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.large),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Insertar versículo",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Biblia $activeVersionId · Toca un resultado para insertarlo",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(AppSpacing.minTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar buscador de versículos"
                        )
                    }
                }

                UnifiedSearchBar(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = "Cita (Juan 3:16) o palabra clave…",
                    searchContentDescription = "Buscar versículo para insertar en apunte"
                )
            }

            if (isSearching) {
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

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = AppSpacing.large)
            ) {
                if (query.isBlank()) {
                    item(key = "verse_suggestions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.large, vertical = AppSpacing.mediumSmall),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                        ) {
                            Text(
                                text = "Búsquedas rápidas",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)) {
                                items(quickSuggestions, key = { it }) { suggestion ->
                                    SuggestionChip(
                                        onClick = { onQueryChange(suggestion) },
                                        label = {
                                            Text(suggestion, style = MaterialTheme.typography.labelLarge)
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

                    item(key = "verse_empty_hint") {
                        EmptyStateView(
                            icon = Icons.Rounded.Search,
                            title = "Busca cualquier versículo sin salir del apunte",
                            description = "Escribe una cita (ej. Romanos 8:28) o una frase que recuerdes del pasaje."
                        )
                    }
                } else if (!isSearching && matches.isEmpty()) {
                    item(key = "verse_no_results") {
                        EmptyStateView(
                            icon = Icons.Rounded.SearchOff,
                            title = "Sin versículos para \"${query.trim()}\"",
                            description = "Prueba con otra palabra clave o verifica el nombre del libro.",
                            actionLabel = "Limpiar búsqueda",
                            onActionClick = { onQueryChange("") }
                        )
                    }
                } else {
                    itemsIndexed(
                        items = matches,
                        key = { _, item -> item.id }
                    ) { index, match ->
                        val ref = "${match.bookName} ${match.chapter}:${match.verseLabel} ($activeVersionId)"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectVerse(ref, match.text) }
                                .padding(
                                    horizontal = AppSpacing.large,
                                    vertical = AppSpacing.mediumSmall
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${match.bookName} ${match.chapter}:${match.verseLabel}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = match.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                shape = AppShapes.chip,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Insertar",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                        if (index < matches.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = AppSpacing.large),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
            }
        }
    }
}
