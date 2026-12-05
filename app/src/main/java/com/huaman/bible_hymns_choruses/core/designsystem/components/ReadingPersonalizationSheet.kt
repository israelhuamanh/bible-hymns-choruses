@file:OptIn(ExperimentalMaterial3Api::class)

package com.huaman.bible_hymns_choruses.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huaman.bible_hymns_choruses.core.datastore.ThemeMode
import com.huaman.bible_hymns_choruses.core.datastore.UserPreferences
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.ui.components.isGlassSupported
import com.huaman.bible_hymns_choruses.ui.icons.AppIcons
import com.huaman.bible_hymns_choruses.ui.theme.BiblehymnschorusesTheme
import com.huaman.bible_hymns_choruses.ui.theme.readerBodyTextStyle
import com.huaman.bible_hymns_choruses.ui.theme.readerHeadingTextStyle
import kotlin.math.roundToInt

/**
 * Hoja compartida de personalización de lectura (usada en [BibleReaderScreen] y [SongDetailScreen]).
 * Permite ajustar tamaño (14..30sp), familia tipográfica (Sans Serif / Serif), tema (Sistema / Claro / Oscuro),
 * barra inferior Liquid Glass y restablecer las preferencias de lectura.
 */
@Composable
fun ReadingPersonalizationSheet(
    fontSizeSp: Float,
    useSerifFont: Boolean,
    themeMode: ThemeMode,
    onUpdateFontSize: (Float) -> Unit,
    onUpdateUseSerifFont: (Boolean) -> Unit,
    onUpdateThemeMode: (ThemeMode) -> Unit,
    onResetReadingPreferences: () -> Unit,
    onDismiss: () -> Unit,
    liquidGlassEnabled: Boolean = false,
    onUpdateLiquidGlassEnabled: ((Boolean) -> Unit)? = null,
    previewHeading: String = "Salmos 119:105",
    previewText: String = "Lámpara es a mis pies tu palabra, y lumbrera a mi camino."
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = AppShapes.modalSheet,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        ReadingPersonalizationContent(
            fontSizeSp = fontSizeSp,
            useSerifFont = useSerifFont,
            themeMode = themeMode,
            liquidGlassEnabled = liquidGlassEnabled,
            onUpdateFontSize = onUpdateFontSize,
            onUpdateUseSerifFont = onUpdateUseSerifFont,
            onUpdateThemeMode = onUpdateThemeMode,
            onUpdateLiquidGlassEnabled = onUpdateLiquidGlassEnabled,
            onResetReadingPreferences = onResetReadingPreferences,
            previewHeading = previewHeading,
            previewText = previewText
        )
    }
}

@Composable
private fun ReadingPersonalizationContent(
    fontSizeSp: Float,
    useSerifFont: Boolean,
    themeMode: ThemeMode,
    liquidGlassEnabled: Boolean = false,
    onUpdateFontSize: (Float) -> Unit,
    onUpdateUseSerifFont: (Boolean) -> Unit,
    onUpdateThemeMode: (ThemeMode) -> Unit,
    onUpdateLiquidGlassEnabled: ((Boolean) -> Unit)? = null,
    onResetReadingPreferences: () -> Unit,
    previewHeading: String,
    previewText: String
) {
    val canReset = fontSizeSp.roundToInt() != UserPreferences.DEFAULT_FONT_SIZE_SP.roundToInt() ||
        useSerifFont != UserPreferences.DEFAULT_USE_SERIF_FONT

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.xLarge)
            .padding(bottom = AppSpacing.xLarge),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.large)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Personalización de lectura",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            TextButton(
                onClick = onResetReadingPreferences,
                enabled = canReset,
                modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(AppSpacing.secondaryIconSize)
                )
                Spacer(Modifier.width(AppSpacing.xSmall))
                Text(
                    text = "Restablecer",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Vista previa realista del texto de lectura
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
                    text = previewHeading,
                    style = readerHeadingTextStyle(
                        fontSizeSp = fontSizeSp,
                        useSerif = useSerifFont
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = previewText,
                    style = readerBodyTextStyle(
                        fontSizeSp = fontSizeSp,
                        useSerif = useSerifFont
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Tamaño de letra (14..30sp)
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tamaño de letra",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${fontSizeSp.roundToInt()} sp",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xSmall)
            ) {
                IconButton(
                    onClick = { onUpdateFontSize((fontSizeSp - 1f).coerceAtLeast(14f)) },
                    enabled = fontSizeSp > 14f,
                    modifier = Modifier.size(AppSpacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TextDecrease,
                        contentDescription = "Reducir tamaño de letra"
                    )
                }

                Slider(
                    value = fontSizeSp.coerceIn(14f, 30f),
                    onValueChange = onUpdateFontSize,
                    valueRange = 14f..30f,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { onUpdateFontSize((fontSizeSp + 1f).coerceAtMost(30f)) },
                    enabled = fontSizeSp < 30f,
                    modifier = Modifier.size(AppSpacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TextIncrease,
                        contentDescription = "Aumentar tamaño de letra"
                    )
                }
            }
        }

        // Familia tipográfica (Sans Serif / Serif)
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.small)) {
            Text(
                text = "Tipografía de lectura",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            SegmentedControl(
                options = listOf(
                    SegmentedOption(value = false, label = "Sans Serif"),
                    SegmentedOption(value = true, label = "Serif")
                ),
                selectedValue = useSerifFont,
                onSelect = onUpdateUseSerifFont
            )
        }

        // Tema de la aplicación (Sistema / Claro / Oscuro)
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.small)) {
            Text(
                text = "Apariencia",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            SegmentedControl(
                options = listOf(
                    SegmentedOption(ThemeMode.SYSTEM, "Sistema", Icons.Rounded.BrightnessAuto),
                    SegmentedOption(ThemeMode.LIGHT, "Claro", Icons.Rounded.LightMode),
                    SegmentedOption(ThemeMode.DARK, "Oscuro", Icons.Rounded.DarkMode)
                ),
                selectedValue = themeMode,
                onSelect = onUpdateThemeMode
            )
        }

        // Barra inferior Liquid Glass (opcional, desactivado por defecto)
        if (onUpdateLiquidGlassEnabled != null) {
            val glassSupported = remember { isGlassSupported() }
            Surface(
                shape = AppShapes.card,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.cardPadding, vertical = AppSpacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.medium)
                ) {
                    Icon(
                        imageVector = AppIcons.LiquidGlass,
                        contentDescription = null,
                        tint = if (glassSupported) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        },
                        modifier = Modifier.size(24.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Barra Liquid Glass",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (glassSupported) {
                                "Efecto cristal estilo iOS en la barra inferior. Desactívalo si notas poca fluidez."
                            } else {
                                "Requiere Android 12 o superior."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = liquidGlassEnabled && glassSupported,
                        onCheckedChange = onUpdateLiquidGlassEnabled,
                        enabled = glassSupported
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "ReadingPersonalization - Light")
@Composable
private fun ReadingPersonalizationLightPreview() {
    BiblehymnschorusesTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ReadingPersonalizationContent(
                fontSizeSp = 19f,
                useSerifFont = true,
                themeMode = ThemeMode.LIGHT,
                onUpdateFontSize = {},
                onUpdateUseSerifFont = {},
                onUpdateThemeMode = {},
                onResetReadingPreferences = {},
                previewHeading = "Salmos 119:105",
                previewText = "Lámpara es a mis pies tu palabra, y lumbrera a mi camino."
            )
        }
    }
}

@Preview(showBackground = true, name = "ReadingPersonalization - Dark")
@Composable
private fun ReadingPersonalizationDarkPreview() {
    BiblehymnschorusesTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ReadingPersonalizationContent(
                fontSizeSp = 18f,
                useSerifFont = false,
                themeMode = ThemeMode.DARK,
                onUpdateFontSize = {},
                onUpdateUseSerifFont = {},
                onUpdateThemeMode = {},
                onResetReadingPreferences = {},
                previewHeading = "Salmos 119:105",
                previewText = "Lámpara es a mis pies tu palabra, y lumbrera a mi camino."
            )
        }
    }
}
