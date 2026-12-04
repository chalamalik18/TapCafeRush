package xyz.tapcaferush.jglsrc.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object LevelBackdrops {
    fun verticalBrush(levelId: Int): Brush = Brush.verticalGradient(colorsFor(levelId))

    fun horizontalBrush(levelId: Int): Brush = Brush.horizontalGradient(colorsFor(levelId))

    fun colorsFor(levelId: Int): List<Color> = when (levelId) {
        1 -> listOf(Navy, SlateBlue, HarborBlue)
        2 -> listOf(Color(0xFF091E2B), Color(0xFF102F3B), Color(0xFF1B4756))
        3 -> listOf(Color(0xFF0D182B), Color(0xFF1D2C43), Color(0xFF2E4058))
        4 -> listOf(Color(0xFF131830), Color(0xFF232C4D), Color(0xFF383E68))
        5 -> listOf(Midnight, Color(0xFF0D243D), Color(0xFF12394E))
        else -> listOf(Color(0xFF091126), Color(0xFF152343), Color(0xFF253764))
    }

    fun accentFor(levelId: Int): Color = when (levelId) {
        1 -> Sky
        2 -> Seafoam
        3 -> Color(0xFFC1D9EC)
        4 -> Periwinkle
        5 -> Color(0xFF7EDFF7)
        else -> Color(0xFFA8BBFF)
    }
}
