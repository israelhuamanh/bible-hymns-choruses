@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.huaman.bible_hymns_choruses.ui.components

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.huaman.bible_hymns_choruses.ui.components.floatingtabbar.FloatingTabBar
import com.huaman.bible_hymns_choruses.ui.components.floatingtabbar.FloatingTabBarDefaults
import com.huaman.bible_hymns_choruses.ui.components.floatingtabbar.FloatingTabBarScrollConnection

private val INLINE_GUTTER = 28.dp
private val INLINE_SPACING = 14.dp
private val INLINE_LIFT = 7.dp

/**
 * iOS 26 Liquid Glass navigation bar powered by [FloatingTabBar] and [Modifier.liquidGlass].
 *
 * Expanded, all tabs (including Search as the last tab) sit inside one unified refracting glass
 * pill with a lifted lens selection pill. Scrolling down collapses the bar inline into just the
 * active tab circle and the standalone Search glass circle; scrolling back up expands it.
 */
@Composable
fun GlassNavBar(
    tabs: List<BottomTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    scrollConnection: FloatingTabBarScrollConnection,
    modifier: Modifier = Modifier,
    onActiveTabTap: () -> Unit = {},
) {
    val pillShape = remember { RoundedCornerShape(percent = 50) }
    val contentColor = glassContentColor()
    val selectedColor = contentColor
    val unselectedColor = contentColor.copy(alpha = 0.65f)
    val haptics = LocalHapticFeedback.current
    val currentOnTabSelected by rememberUpdatedState(onTabSelected)
    val currentOnActiveTabTap by rememberUpdatedState(onActiveTabTap)

    val standaloneIndex = tabs.lastIndex
    val glassSurface: @Composable () -> Modifier = { Modifier.liquidGlass(shape = pillShape) }

    FloatingTabBar(
        selectedTabKey = selectedIndex,
        scrollConnection = scrollConnection,
        modifier = modifier
            .windowInsetsPadding(floatingBarInsets)
            .padding(horizontal = NAV_BAR_GUTTER)
            .padding(bottom = NAV_BAR_LIFT)
            .fillMaxWidth(),
        tabBarContentModifier = glassSurface,
        colors = FloatingTabBarDefaults.colors(
            backgroundColor = Color.Transparent,
            accessoryBackgroundColor = Color.Transparent,
            indicatorColor = glassIndicatorColor(),
        ),
        elevations = FloatingTabBarDefaults.elevations(
            inlineElevation = 0.dp,
            expandedElevation = 0.dp,
        ),
        sizes = FloatingTabBarDefaults.sizes(
            tabBarContentPadding = PaddingValues(PILL_INSET),
            tabExpandedContentPadding = PaddingValues(vertical = TAB_VERTICAL_PADDING),
            inlineComponentSpacing = INLINE_SPACING,
            inlineBarPadding = PaddingValues(
                start = INLINE_GUTTER - NAV_BAR_GUTTER,
                end = INLINE_GUTTER - NAV_BAR_GUTTER,
                bottom = INLINE_LIFT,
            ),
        ),
        contentKey = remember(selectedIndex, tabs, contentColor) {
            listOf(selectedIndex, tabs, contentColor)
        },
        mergeStandaloneWhenExpanded = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = index == selectedIndex
            val tint = if (isSelected) selectedColor else unselectedColor
            val onClick = {
                if (isSelected) {
                    currentOnActiveTabTap()
                } else {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    currentOnTabSelected(index)
                }
            }
            val title: @Composable () -> Unit = {
                Spacer(Modifier.height(TAB_ICON_LABEL_GAP))
                Text(
                    text = tab.label,
                    style = tabLabelStyle(),
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val icon: @Composable () -> Unit = {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = tint,
                    modifier = Modifier.size(TAB_ICON_SIZE),
                )
            }
            if (index == standaloneIndex) {
                standaloneTab(
                    key = index,
                    title = title,
                    icon = icon,
                    onClick = onClick,
                )
            } else {
                tab(
                    key = index,
                    title = title,
                    icon = icon,
                    onClick = onClick,
                )
            }
        }
    }
}
