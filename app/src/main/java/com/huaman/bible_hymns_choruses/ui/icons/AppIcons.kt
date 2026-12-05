package com.huaman.bible_hymns_choruses.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Thick-stroke, round-capped icons in the spirit of BitChord / Telegram's modern icon set.
 * Drawn with a unified 2.2px stroke weight and rounded caps/joins so every tab and action
 * reads as a single polished family. Tint is applied by [androidx.compose.material3.Icon].
 */
object AppIcons {

    private const val STROKE = 2.2f
    private val stroke = SolidColor(Color.Black)

    /** Rounded house with pitched roof for Inicio, matching BitChord's stroke family. */
    val Home: ImageVector by lazy {
        ImageVector.Builder(
            name = "app_home",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3.5f, 10.6f)
                lineTo(10.8f, 4.4f)
                curveTo(11.5f, 3.8f, 12.5f, 3.8f, 13.2f, 4.4f)
                lineTo(20.5f, 10.6f)
                moveTo(5.6f, 9.2f)
                verticalLineTo(18.2f)
                curveTo(5.6f, 19.3f, 6.5f, 20.2f, 7.6f, 20.2f)
                horizontalLineTo(16.4f)
                curveTo(17.5f, 20.2f, 18.4f, 19.3f, 18.4f, 18.2f)
                verticalLineTo(9.2f)
                // Soft arched doorway
                moveTo(9.8f, 20.2f)
                verticalLineTo(14.8f)
                curveTo(9.8f, 14.0f, 10.5f, 13.4f, 11.3f, 13.4f)
                horizontalLineTo(12.7f)
                curveTo(13.5f, 13.4f, 14.2f, 14.0f, 14.2f, 14.8f)
                verticalLineTo(20.2f)
            }
        }.build()
    }

    /** Open Bible with softly arched pages and central spine. */
    val Bible: ImageVector by lazy {
        ImageVector.Builder(
            name = "app_bible",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Left page
                moveTo(12f, 6.2f)
                curveTo(10.3f, 4.9f, 7.6f, 4.5f, 4.4f, 4.9f)
                curveTo(3.6f, 5.0f, 3.0f, 5.7f, 3.0f, 6.5f)
                verticalLineTo(17.6f)
                curveTo(3.0f, 18.4f, 3.7f, 19.0f, 4.5f, 18.9f)
                curveTo(7.5f, 18.6f, 10.1f, 19.0f, 12f, 20.2f)
                // Right page
                moveTo(12f, 6.2f)
                curveTo(13.7f, 4.9f, 16.4f, 4.5f, 19.6f, 4.9f)
                curveTo(20.4f, 5.0f, 21.0f, 5.7f, 21.0f, 6.5f)
                verticalLineTo(17.6f)
                curveTo(21.0f, 18.4f, 20.3f, 19.0f, 19.5f, 18.9f)
                curveTo(16.5f, 18.6f, 13.9f, 19.0f, 12f, 20.2f)
                // Center spine
                moveTo(12f, 6.2f)
                verticalLineTo(20.2f)
            }
        }.build()
    }

    /** Beamed eighth notes for Himnos y Coros. */
    val Songs: ImageVector by lazy {
        ImageVector.Builder(
            name = "app_songs",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Left note head
                moveTo(3.8f, 17.5f)
                arcToRelative(2.6f, 2.2f, 0f, isMoreThanHalf = true, isPositiveArc = true, 5.2f, 0f)
                arcToRelative(2.6f, 2.2f, 0f, isMoreThanHalf = true, isPositiveArc = true, -5.2f, 0f)
                // Right note head
                moveTo(14.5f, 15.8f)
                arcToRelative(2.6f, 2.2f, 0f, isMoreThanHalf = true, isPositiveArc = true, 5.2f, 0f)
                arcToRelative(2.6f, 2.2f, 0f, isMoreThanHalf = true, isPositiveArc = true, -5.2f, 0f)
                // Stems & top beam
                moveTo(9.0f, 17.3f)
                verticalLineTo(6.6f)
                lineTo(19.7f, 4.5f)
                verticalLineTo(15.6f)
            }
        }.build()
    }

    /** Rounded bookmark ribbon for Guardados. */
    val Bookmarks: ImageVector by lazy {
        ImageVector.Builder(
            name = "app_bookmarks",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6.2f, 5.6f)
                curveTo(6.2f, 4.4f, 7.2f, 3.5f, 8.4f, 3.5f)
                horizontalLineTo(15.6f)
                curveTo(16.8f, 3.5f, 17.8f, 4.4f, 17.8f, 5.6f)
                verticalLineTo(19.8f)
                curveTo(17.8f, 20.5f, 17.0f, 20.9f, 16.4f, 20.4f)
                lineTo(12.0f, 17.0f)
                lineTo(7.6f, 20.4f)
                curveTo(7.0f, 20.9f, 6.2f, 20.5f, 6.2f, 19.8f)
                close()
            }
        }.build()
    }

    /** Clean rounded note sheet with text lines for Apuntes. */
    val Notes: ImageVector by lazy {
        ImageVector.Builder(
            name = "app_notes",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Rounded page frame
                moveTo(7.0f, 3.6f)
                horizontalLineTo(17.0f)
                curveTo(18.4f, 3.6f, 19.5f, 4.7f, 19.5f, 6.1f)
                verticalLineTo(17.9f)
                curveTo(19.5f, 19.3f, 18.4f, 20.4f, 17.0f, 20.4f)
                horizontalLineTo(7.0f)
                curveTo(5.6f, 20.4f, 4.5f, 19.3f, 4.5f, 17.9f)
                verticalLineTo(6.1f)
                curveTo(4.5f, 4.7f, 5.6f, 3.6f, 7.0f, 3.6f)
                close()
                // Text lines
                moveTo(8.5f, 8.8f)
                horizontalLineTo(15.5f)
                moveTo(8.5f, 12.6f)
                horizontalLineTo(15.5f)
                moveTo(8.5f, 16.4f)
                horizontalLineTo(12.8f)
            }
        }.build()
    }

    /** Thick round magnifying glass matching BitChord's Search icon geometry. */
    val Search: ImageVector by lazy {
        ImageVector.Builder(
            name = "app_search",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Lens
                moveTo(4.6f, 11f)
                arcToRelative(6.4f, 6.4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 12.8f, 0f)
                arcToRelative(6.4f, 6.4f, 0f, isMoreThanHalf = true, isPositiveArc = true, -12.8f, 0f)
                // Handle
                moveTo(15.9f, 15.9f)
                lineTo(20.4f, 20.4f)
            }
        }.build()
    }

    /** Water droplet / liquid glass icon for the Settings toggle. */
    val LiquidGlass: ImageVector by lazy {
        ImageVector.Builder(
            name = "app_liquid_glass",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3.2f)
                curveTo(12f, 3.2f, 5.5f, 10.2f, 5.5f, 14.6f)
                curveTo(5.5f, 18.2f, 8.4f, 21.0f, 12f, 21.0f)
                curveTo(15.6f, 21.0f, 18.5f, 18.2f, 18.5f, 14.6f)
                curveTo(18.5f, 10.2f, 12f, 3.2f, 12f, 3.2f)
                close()
                // Specular highlight arc inside droplet
                moveTo(9.2f, 14.8f)
                curveTo(9.2f, 16.4f, 10.3f, 17.6f, 11.8f, 17.8f)
            }
        }.build()
    }
}
