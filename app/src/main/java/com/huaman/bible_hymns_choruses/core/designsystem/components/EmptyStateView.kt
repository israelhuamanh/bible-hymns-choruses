package com.huaman.bible_hymns_choruses.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing
import com.huaman.bible_hymns_choruses.ui.theme.BiblehymnschorusesTheme

/**
 * Componente reutilizable de estado vacío desacoplado de dominio.
 */
@Composable
fun EmptyStateView(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally
) {
    val textAlign = when (horizontalAlignment) {
        Alignment.Start -> TextAlign.Start
        Alignment.End -> TextAlign.End
        else -> TextAlign.Center
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.xLarge, vertical = AppSpacing.xxLarge),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = textAlign
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = textAlign
        )
        if (actionLabel != null && onActionClick != null) {
            FilledTonalButton(
                onClick = onActionClick,
                shape = AppShapes.button,
                modifier = Modifier.heightIn(min = AppSpacing.primaryButtonHeight)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "EmptyStateView - Light")
@Composable
private fun EmptyStateViewLightPreview() {
    BiblehymnschorusesTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            EmptyStateView(
                icon = Icons.Rounded.SearchOff,
                title = "Sin coincidencias",
                description = "Prueba con otro término o limpia los filtros activos.",
                actionLabel = "Limpiar filtros",
                onActionClick = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "EmptyStateView - Dark")
@Composable
private fun EmptyStateViewDarkPreview() {
    BiblehymnschorusesTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            EmptyStateView(
                icon = Icons.Rounded.SearchOff,
                title = "Sin coincidencias",
                description = "Prueba con otro término o limpia los filtros activos.",
                actionLabel = "Limpiar filtros",
                onActionClick = {}
            )
        }
    }
}
