@file:OptIn(ExperimentalMaterial3Api::class)

package com.huaman.bible_hymns_choruses.presentation.songs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huaman.bible_hymns_choruses.core.designsystem.components.EmptyStateView
import com.huaman.bible_hymns_choruses.core.designsystem.components.ReadingPersonalizationSheet
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.core.util.sharePlainText
import com.huaman.bible_hymns_choruses.domain.model.SongDetail
import com.huaman.bible_hymns_choruses.domain.model.SongStanzaBlock
import com.huaman.bible_hymns_choruses.domain.model.SongType
import com.huaman.bible_hymns_choruses.ui.theme.BiblehymnschorusesTheme
import com.huaman.bible_hymns_choruses.ui.theme.readerBodyTextStyle

@Composable
fun SongDetailScreen(
    songId: Int,
    onNavigateBack: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SongDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(songId) {
        viewModel.onIntent(SongDetailIntent.LoadSong(songId))
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SongDetailEffect.CopyToClipboard -> {
                    clipboardManager.setText(AnnotatedString(effect.text))
                }
                is SongDetailEffect.ShowMessage -> onShowSnackbar(effect.message)
            }
        }
    }

    SongDetailContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onToggleBookmark = { viewModel.onIntent(SongDetailIntent.ToggleBookmark) },
        onCopyLyrics = { viewModel.onIntent(SongDetailIntent.CopyLyrics) },
        onShareLyrics = { song ->
            val typeSingular = song.type.singularLabel()
            val formatted = "$typeSingular #${song.number} - ${song.title}\n\n${song.rawLyrics}"
            sharePlainText(
                context = context,
                text = formatted,
                chooserTitle = "Compartir canto"
            )
        },
        onOpenPersonalization = { viewModel.onIntent(SongDetailIntent.ToggleTypographySheet(true)) },
        modifier = modifier
    )

    if (uiState.isTypographySheetVisible) {
        ReadingPersonalizationSheet(
            fontSizeSp = uiState.preferences.fontSizeSp,
            useSerifFont = uiState.preferences.useSerifReadingFont,
            themeMode = uiState.preferences.themeMode,
            liquidGlassEnabled = uiState.preferences.liquidGlassEnabled,
            onUpdateFontSize = { viewModel.onIntent(SongDetailIntent.UpdateFontSize(it)) },
            onUpdateUseSerifFont = { viewModel.onIntent(SongDetailIntent.UpdateUseSerifFont(it)) },
            onUpdateThemeMode = { viewModel.onIntent(SongDetailIntent.UpdateThemeMode(it)) },
            onUpdateLiquidGlassEnabled = { viewModel.onIntent(SongDetailIntent.UpdateLiquidGlassEnabled(it)) },
            onResetReadingPreferences = { viewModel.onIntent(SongDetailIntent.ResetReadingPreferences) },
            onDismiss = { viewModel.onIntent(SongDetailIntent.ToggleTypographySheet(false)) },
            previewHeading = uiState.song?.title ?: "Himno #1",
            previewText = uiState.song?.blocks?.firstOrNull()?.lines?.take(2)?.joinToString("\n")
                ?: "Santo, Santo, Santo, Señor Omnipotente,\nsiempre el labio mío loores te dará."
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SongDetailContent(
    uiState: SongDetailUiState,
    onNavigateBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onCopyLyrics: () -> Unit,
    onShareLyrics: (SongDetail) -> Unit,
    onOpenPersonalization: () -> Unit,
    modifier: Modifier = Modifier
) {
    val song = uiState.song
    var isMoreMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (song != null) "${song.type.singularLabel()} #${song.number}" else "",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.size(AppSpacing.minTouchTarget)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    },
                    actions = {
                        if (song != null) {
                            IconButton(
                                onClick = onToggleBookmark,
                                modifier = Modifier.size(AppSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = if (uiState.isBookmarked) {
                                        Icons.Rounded.Bookmark
                                    } else {
                                        Icons.Rounded.BookmarkBorder
                                    },
                                    contentDescription = if (uiState.isBookmarked) {
                                        "Quitar de guardados"
                                    } else {
                                        "Guardar en favoritos"
                                    },
                                    tint = if (uiState.isBookmarked) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }

                            IconButton(
                                onClick = onOpenPersonalization,
                                modifier = Modifier.size(AppSpacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Personalización de lectura",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Box {
                                IconButton(
                                    onClick = { isMoreMenuExpanded = true },
                                    modifier = Modifier.size(AppSpacing.minTouchTarget)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "Más opciones",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                DropdownMenu(
                                    expanded = isMoreMenuExpanded,
                                    onDismissRequest = { isMoreMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Compartir canto") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Share, contentDescription = null)
                                        },
                                        onClick = {
                                            isMoreMenuExpanded = false
                                            onShareLyrics(song)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Copiar letra") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                                        },
                                        onClick = {
                                            isMoreMenuExpanded = false
                                            onCopyLyrics()
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cargando canto…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            song == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        icon = Icons.Rounded.MusicNote,
                        title = "Canto no encontrado",
                        description = "No pudimos cargar la letra de este canto.",
                        actionLabel = "Volver",
                        onActionClick = onNavigateBack
                    )
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = AppSpacing.maxReadingWidth)
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(
                            start = AppSpacing.large,
                            end = AppSpacing.large,
                            top = AppSpacing.xLarge,
                            bottom = AppSpacing.xxLarge + AppSpacing.large
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.large)
                    ) {
                        // Cabecera musical editorial: metadatos + título protagonista
                        item(key = "song_editorial_header") {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.small),
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.small),
                                    itemVerticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = AppShapes.badge,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ) {
                                        Text(
                                            text = "${song.type.singularLabel().uppercase()} #${song.number}",
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(
                                                horizontal = AppSpacing.small + 2.dp,
                                                vertical = AppSpacing.xSmall
                                            )
                                        )
                                    }

                                    if (!song.tonality.isNullOrBlank()) {
                                        Surface(
                                            shape = AppShapes.badge,
                                            color = MaterialTheme.colorScheme.tertiaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(
                                                    horizontal = AppSpacing.small + 2.dp,
                                                    vertical = AppSpacing.xSmall
                                                ),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MusicNote,
                                                    contentDescription = "Tonalidad",
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = song.tonality,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }
                                    }

                                    if (!song.category.isNullOrBlank()) {
                                        Surface(
                                            shape = AppShapes.badge,
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ) {
                                            Text(
                                                text = song.category,
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(
                                                    horizontal = AppSpacing.small + 2.dp,
                                                    vertical = AppSpacing.xSmall
                                                )
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.semantics { heading() }
                                )

                                if (!song.subtitleEn.isNullOrBlank()) {
                                    Text(
                                        text = song.subtitleEn,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontStyle = FontStyle.Italic
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(Modifier.height(AppSpacing.xSmall))
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }

                        // Estrofas y CORO con jerarquía musical diferenciada
                        itemsIndexed(
                            items = song.blocks,
                            key = { idx, block -> "${idx}_${block.label}" }
                        ) { _, block ->
                            SongStanzaView(
                                block = block,
                                fontSizeSp = uiState.preferences.fontSizeSp,
                                fontWeight = uiState.preferences.fontWeight,
                                fontGrade = uiState.preferences.fontGrade,
                                useSerif = uiState.preferences.useSerifReadingFont
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SongStanzaView(
    block: SongStanzaBlock,
    fontSizeSp: Float,
    fontWeight: Int,
    fontGrade: Int,
    useSerif: Boolean
) {
    val bodyStyle = readerBodyTextStyle(
        fontSizeSp = fontSizeSp,
        fontWeightValue = fontWeight,
        fontGradeValue = fontGrade,
        useSerif = useSerif
    )

    if (block.isChorus) {
        // Bloque CORO con énfasis musical sobrio: barra lateral Índigo + contenedor suave
        Surface(
            shape = AppShapes.card,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(AppSpacing.cardPadding),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                ) {
                    Text(
                        text = block.label.ifBlank { "CORO" }.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = block.lines.joinToString("\n"),
                        style = bodyStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    } else {
        // Estrofa abierta directamente sobre el papel cálido para lectura sin fatiga
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppSpacing.xSmall),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall),
            verticalAlignment = Alignment.Top
        ) {
            if (block.label.isNotBlank()) {
                Text(
                    text = block.label,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .width(24.dp)
                        .padding(top = 3.dp)
                )
            }
            Text(
                text = block.lines.joinToString("\n"),
                style = bodyStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun SongType.singularLabel(): String = when (this) {
    SongType.HYMN -> "Himno"
    SongType.CHORUS -> "Coro"
}

@Preview(showBackground = true, name = "SongDetail - Light")
@Composable
private fun SongDetailLightPreview() {
    BiblehymnschorusesTheme(darkTheme = false) {
        SongDetailContent(
            uiState = SongDetailUiState(
                isLoading = false,
                isBookmarked = true,
                song = SongDetail(
                    id = 1,
                    type = SongType.HYMN,
                    number = 1,
                    title = "Santo, Santo, Santo",
                    subtitleEn = "Holy, Holy, Holy",
                    tonality = "Re Mayor (D)",
                    category = "Adoración",
                    rawLyrics = "",
                    blocks = listOf(
                        SongStanzaBlock(
                            label = "1",
                            isChorus = false,
                            lines = listOf(
                                "Santo, Santo, Santo, Señor Omnipotente,",
                                "siempre el labio mío loores te dará."
                            )
                        ),
                        SongStanzaBlock(
                            label = "CORO",
                            isChorus = true,
                            lines = listOf(
                                "Santo, Santo, Santo, te adoro reverente,",
                                "Dios en tres personas, bendita Trinidad."
                            )
                        )
                    )
                )
            ),
            onNavigateBack = {},
            onToggleBookmark = {},
            onCopyLyrics = {},
            onShareLyrics = {},
            onOpenPersonalization = {}
        )
    }
}

@Preview(showBackground = true, name = "SongDetail - Dark")
@Composable
private fun SongDetailDarkPreview() {
    BiblehymnschorusesTheme(darkTheme = true) {
        SongDetailContent(
            uiState = SongDetailUiState(
                isLoading = false,
                isBookmarked = false,
                song = SongDetail(
                    id = 2,
                    type = SongType.CHORUS,
                    number = 104,
                    title = "Hay una fuente en mí",
                    subtitleEn = null,
                    tonality = "Sol Mayor (G)",
                    category = "Alabanza",
                    rawLyrics = "",
                    blocks = listOf(
                        SongStanzaBlock(
                            label = "",
                            isChorus = true,
                            lines = listOf(
                                "Hay una fuente en mí que está brotando,",
                                "que está fluyendo dentro de mí."
                            )
                        )
                    )
                )
            ),
            onNavigateBack = {},
            onToggleBookmark = {},
            onCopyLyrics = {},
            onShareLyrics = {},
            onOpenPersonalization = {}
        )
    }
}
