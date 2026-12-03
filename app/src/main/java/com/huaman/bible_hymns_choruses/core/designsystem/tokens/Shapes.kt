package com.huaman.bible_hymns_choruses.core.designsystem.tokens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Escala coherente de formas y radios del sistema de diseño.
 */
object AppShapes {
    val chip = RoundedCornerShape(8.dp)
    val badge = RoundedCornerShape(8.dp)
    val button = RoundedCornerShape(12.dp)
    val input = RoundedCornerShape(12.dp)
    val card = RoundedCornerShape(16.dp)
    val modalSheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val dialog = RoundedCornerShape(24.dp)

    val materialShapes = Shapes(
        extraSmall = chip,
        small = button,
        medium = card,
        large = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(24.dp)
    )
}
