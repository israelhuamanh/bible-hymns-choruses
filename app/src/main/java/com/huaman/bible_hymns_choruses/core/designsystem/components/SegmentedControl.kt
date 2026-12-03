package com.huaman.bible_hymns_choruses.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.ui.theme.BiblehymnschorusesTheme

@Immutable
data class SegmentedOption<T>(
    val value: T,
    val label: String,
    val icon: ImageVector? = null
)

/**
 * Control segmentado reutilizable construido sobre [SingleChoiceSegmentedButtonRow] de Material 3.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SegmentedControl(
    options: List<SegmentedOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth()
    ) {
        options.forEachIndexed { index, option ->
            val selected = option.value == selectedValue
            SegmentedButton(
                selected = selected,
                onClick = { onSelect(option.value) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = options.size,
                    baseShape = AppShapes.button
                ),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    activeBorderColor = MaterialTheme.colorScheme.outline,
                    inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                icon = {
                    if (option.icon != null) {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            modifier = Modifier.size(AppSpacing.secondaryIconSize)
                        )
                    }
                },
                modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
            ) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "SegmentedControl - Light")
@Composable
private fun SegmentedControlLightPreview() {
    BiblehymnschorusesTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(AppSpacing.medium)) {
                SegmentedControl(
                    options = listOf(
                        SegmentedOption("SYSTEM", "Sistema", Icons.Rounded.BrightnessAuto),
                        SegmentedOption("LIGHT", "Claro", Icons.Rounded.LightMode),
                        SegmentedOption("DARK", "Oscuro", Icons.Rounded.DarkMode)
                    ),
                    selectedValue = "SYSTEM",
                    onSelect = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "SegmentedControl - Dark")
@Composable
private fun SegmentedControlDarkPreview() {
    BiblehymnschorusesTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(AppSpacing.medium)) {
                SegmentedControl(
                    options = listOf(
                        SegmentedOption("SYSTEM", "Sistema", Icons.Rounded.BrightnessAuto),
                        SegmentedOption("LIGHT", "Claro", Icons.Rounded.LightMode),
                        SegmentedOption("DARK", "Oscuro", Icons.Rounded.DarkMode)
                    ),
                    selectedValue = "DARK",
                    onSelect = {}
                )
            }
        }
    }
}
