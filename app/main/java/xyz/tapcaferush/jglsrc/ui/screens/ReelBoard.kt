package xyz.tapcaferush.jglsrc.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import xyz.tapcaferush.jglsrc.game.*
import xyz.tapcaferush.jglsrc.ui.theme.*

private val reelEasing = CubicBezierEasing(.24f, .08f, .28f, 1f)

internal fun reelDuration(level: CafeLevel) = 800 + 155 * (level.columns - 1)

private fun sampleBoard(level: CafeLevel): Board = List(level.columns) { col ->
    val offsets = if (level.id == 1) listOf(0, 2, 1) else listOf(0, 1, 3, 4, 2)
    List(CafeLevel.ROWS) { row ->
        level.symbols[(offsets[col] + listOf(1, 3, 0)[row]) % level.symbols.size]
    }
}

@Composable
internal fun ReelBoard(
    level: CafeLevel,
    modifier: Modifier,
    last: Turn? = null,
    target: Turn? = null,
    progress: () -> Float = { 0f },
    miniature: Boolean = false
) {
    val board = last?.board ?: remember(level) { sampleBoard(level) }
    val pictures = level.symbols.associateWith { painterResource(it.art) }
    val context = LocalContext.current
    val description = if (miniature) "" else (0 until CafeLevel.ROWS).joinToString(". ") { row ->
        board.joinToString(", ") { column -> context.getString(column[row].label) }
    }
    val radius = if (miniature) 12.dp else 24.dp
    val shape = RoundedCornerShape(radius)
    val metal = remember {
        Brush.linearGradient(listOf(Gold, Color(0xFFA06C29), Color(0xFFFFEDB1), PanelGold, Color(0xFF986129), Gold))
    }
    Box(
        modifier.shadow(if (miniature) 2.dp else 12.dp, shape)
            .background(metal, shape).padding(if (miniature) 1.dp else 3.dp)
            .background(Midnight, RoundedCornerShape(radius - 2.dp))
            .padding(if (miniature) 3.dp else 8.dp)
    ) {
        Canvas(
            Modifier.fillMaxSize().semantics { if (!miniature) contentDescription = description }
        ) {
            val gap = if (miniature) 2.dp.toPx() else 5.dp.toPx()
            val w = (size.width - (level.columns - 1) * gap) / level.columns
            val h = size.height / CafeLevel.ROWS
            val cell = minOf(w, h)
            val artSize = cell * if (miniature) 1f else .93f
            val corners = CornerRadius(minOf(cell * .21f, 14.dp.toPx()))
            val accent = LevelBackdrops.accentFor(level.id)
            val glass = Brush.verticalGradient(listOf(
                accent.copy(.16f), accent.copy(.31f), accent.copy(.21f),
                accent.copy(.31f), accent.copy(.16f)
            ))
            val time = progress() * reelDuration(level)
            repeat(level.columns) { col ->
                val x = col * (w + gap)
                drawRoundRect(glass, Offset(x, 0f), Size(w, size.height), corners)
                drawRoundRect(accent.copy(.22f), Offset(x, 0f), Size(w, size.height), corners, Stroke(1.dp.toPx()))
                for (i in 1 until CafeLevel.ROWS) {
                    drawLine(Midnight.copy(.68f), Offset(x, h*i), Offset(x+w, h*i), gap * .5f)
                    drawLine(accent.copy(.2f), Offset(x, h*i+gap*.3f), Offset(x+w, h*i+gap*.3f), 1f)
                }

                // At each end of the moving strip are exactly the boards of the two turns.
                val distance = 9 + col * 2
                val elapsed = (time / (800 + col * 155)).coerceIn(0f, 1f)
                val travel = if (target == null) 0f else reelEasing.transform(elapsed) * distance
                val shift = travel.toInt()
                val fraction = travel - shift
                clipRect(x, 0f, x+w, size.height) {
                    for (row in -1 until CafeLevel.ROWS) {
                        val index = row - shift
                        val y = (row + fraction) * h
                        if (y + h <= 0f || y >= size.height) continue
                        val symbol = when {
                            index in 0 until CafeLevel.ROWS -> board[col][index]
                            target != null && index + distance in 0 until CafeLevel.ROWS ->
                                target.board[col][index + distance]
                            else -> level.symbols[(col - index).mod(level.symbols.size)]
                        }
                        val highlighted = target == null && last?.matches?.any { it.path.getOrNull(col) == row } == true
                        if (highlighted) {
                            val p = 2.dp.toPx()
                            drawRoundRect(Gold.copy(.25f), Offset(x, y), Size(w, h), corners)
                            drawRoundRect(Gold, Offset(x+p, y+p), Size(w-2*p, h-2*p), corners, Stroke(p))
                        }
                        translate(x + (w - artSize) / 2, y + (h - artSize) / 2) {
                            with(pictures.getValue(symbol)) { draw(Size(artSize, artSize)) }
                        }
                    }
                }
            }
            if (target == null && last != null) {
                for (match in last.matches) {
                    match.path.forEachIndexed { col, row ->
                        if (col > 0) {
                            val x = col * (w + gap) - gap / 2
                            val y = (row + match.path[col-1] + 1) * h / 2
                            val dy = (row - match.path[col-1]) * h * .13f
                            drawLine(Gold, Offset(x-w*.13f, y-dy), Offset(x+w*.13f, y+dy), 2.dp.toPx())
                            glint(x, y, 7.dp.toPx(), Color(0xFFFFF3C5))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LineGuide(level: CafeLevel, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val step = size.width / level.lines.size
        val width = step * .78f
        val height = minOf(size.height, width * .7f)
        for ((i, line) in level.lines.withIndex()) {
            val start = i * step + (step - width) / 2
            val top = center.y - height / 2
            val spacing = width / (line.size - 1)
            for ((col, row) in line.withIndex()) {
                val x = start + col * spacing
                repeat(3) { r ->
                    drawCircle(Mist.copy(.45f), height * .075f, Offset(x, top + r * height / 2))
                }
                val point = Offset(x, top + row * height / 2)
                if (col > 0) {
                    drawLine(Gold, Offset(x - spacing, top + line[col-1] * height / 2), point, height * .12f)
                }
                drawCircle(Gold, height * .11f, point)
            }
        }
    }
}
