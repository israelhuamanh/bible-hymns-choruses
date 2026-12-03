@file:OptIn(ExperimentalMaterial3Api::class)

package com.huaman.bible_hymns_choruses.presentation.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.huaman.bible_hymns_choruses.R
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppShapes
import com.huaman.bible_hymns_choruses.core.designsystem.tokens.AppSpacing

@Immutable
private data class RealAppFeature(
    val icon: ImageVector,
    val title: String,
    val description: String
)

private val REAL_APP_FEATURES = listOf(
    RealAppFeature(
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        title = "Biblia sin conexión (RVR1960, RVC y TLA)",
        description = "Los 66 libros con subtítulos, cambio instantáneo de versión y lectura personalizable."
    ),
    RealAppFeature(
        icon = Icons.Rounded.LibraryMusic,
        title = "Himnos y Coros «Melodías Celestiales»",
        description = "222 himnos y 240 coros con filtro por tonalidad, búsqueda por número o letra y estrofas claras."
    ),
    RealAppFeature(
        icon = Icons.Rounded.Search,
        title = "Búsqueda universal, Guardados y Apuntes",
        description = "Encuentra citas («Juan 3:16»), números («104») o palabras clave, guarda favoritos y toma apuntes."
    )
)

/**
 * Brief, single-step first-run onboarding sheet aligned with the Papel Cálido & Índigo Sacro
 * design system, supporting vertical scrolling for large text scales and compact screens.
 */
@Composable
fun FirstLaunchOnboardingSheet(
    onComplete: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onComplete,
        shape = AppShapes.modalSheet,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = AppSpacing.maxReadingWidth)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = AppSpacing.xLarge)
                    .padding(bottom = AppSpacing.xLarge),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.medium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.medium)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_app_logo),
                        contentDescription = "Logo Biblia, Himnos y Coros",
                        modifier = Modifier.size(56.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Biblia, Himnos y Coros",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Todo disponible 100% sin conexión",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall)) {
                    REAL_APP_FEATURES.forEach { feature ->
                        Surface(
                            shape = AppShapes.card,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = AppSpacing.medium,
                                        vertical = AppSpacing.mediumSmall
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.medium)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = feature.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = feature.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = feature.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(AppSpacing.xSmall))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.mediumSmall),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onComplete,
                        shape = AppShapes.button,
                        contentPadding = PaddingValues(horizontal = AppSpacing.medium),
                        modifier = Modifier.heightIn(min = AppSpacing.minTouchTarget)
                    ) {
                        Text(
                            text = "Omitir",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = onComplete,
                        shape = AppShapes.button,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = AppSpacing.minTouchTarget)
                    ) {
                        Text(
                            text = "Comenzar",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(AppSpacing.small))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(AppSpacing.secondaryIconSize)
                        )
                    }
                }
            }
        }
    }
}
