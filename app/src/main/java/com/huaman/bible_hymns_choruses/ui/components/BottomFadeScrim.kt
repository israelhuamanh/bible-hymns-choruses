package com.huaman.bible_hymns_choruses.ui.components

import androidx.compose.animation.core.EaseInCubic
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val FADE_HEIGHT = 148.dp
private const val STOPS = 16

/** Approximate visual height of [FloatingBottomBar] / expanded [GlassNavBar]. */
internal val FLOATING_NAV_BAR_HEIGHT = 64.dp

/** Extra breathing room above the floating bar when scrolled to the bottom of a tab. */
private val FLOATING_NAV_BAR_EXTRA_CLEARANCE = 20.dp

/**
 * Total bottom `contentPadding` required by main-tab scrollable lists so the last item
 * scrolls completely clear above the floating navigation bar (and system gesture/nav bar).
 */
@Composable
fun floatingNavBarBottomClearance(): Dp {
    val inset = floatingBarInsets.asPaddingValues().calculateBottomPadding()
    return inset + NAV_BAR_LIFT + FLOATING_NAV_BAR_HEIGHT + FLOATING_NAV_BAR_EXTRA_CLEARANCE
}

/**
 * Soft 16-stop cubic-eased bottom gradient placed behind the floating navigation bar,
 * inspired by BitChord's `BottomFadeScrim`. Keeps scrolled content from cutting abruptly
 * behind the bar without paying any per-frame GPU blur cost.
 */
@Composable
fun BottomFadeScrim(
    modifier: Modifier = Modifier,
    pageColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
) {
    val inset = floatingBarInsets.asPaddingValues().calculateBottomPadding()
    val height = inset + FADE_HEIGHT

    val brush = remember(pageColor) {
        Brush.verticalGradient(
            colorStops = Array(STOPS) { i ->
                val t = i / (STOPS - 1f)
                t to pageColor.copy(alpha = EaseInCubic.transform(t))
            },
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(brush),
    )
}
