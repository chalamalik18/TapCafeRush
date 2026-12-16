package xyz.tapcaferush.jglsrc.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object LevelBackdrops {
    fun verticalBrush(levelId: Int) = Brush.verticalGradient(colorsFor(levelId))
    fun horizontalBrush(levelId: Int) = Brush.horizontalGradient(colorsFor(levelId))

    private fun colorsFor(levelId: Int) = when (levelId) {
        2 -> listOf(Color(0xFF091E2B), Color(0xFF102F3B), Color(0xFF1B4756))
        else -> listOf(Navy, SlateBlue, HarborBlue)
    }

    fun accentFor(levelId: Int) = if (levelId == 2) Seafoam else Sky
}
