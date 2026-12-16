package xyz.tapcaferush.jglsrc.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import xyz.tapcaferush.jglsrc.R
import xyz.tapcaferush.jglsrc.TapCafeApp
import xyz.tapcaferush.jglsrc.game.CafeLevel
import xyz.tapcaferush.jglsrc.game.CafeSymbol
import xyz.tapcaferush.jglsrc.ui.theme.*

internal val CafeLevel.titleRes get() = if (id == 1) R.string.level_1_title else R.string.level_2_title
internal val CafeSymbol.art get() = when (this) {
    CafeSymbol.BEANS -> R.drawable.cafe_beans
    CafeSymbol.TAKEAWAY -> R.drawable.cafe_takeaway
    CafeSymbol.LATTE -> R.drawable.cafe_latte
    CafeSymbol.ESPRESSO -> R.drawable.cafe_espresso
    CafeSymbol.GOLD_CUP -> R.drawable.cafe_gold
}

internal val CafeSymbol.label get() = when (this) {
    CafeSymbol.BEANS -> R.string.beans
    CafeSymbol.TAKEAWAY -> R.string.takeaway
    CafeSymbol.LATTE -> R.string.latte
    CafeSymbol.ESPRESSO -> R.string.espresso
    CafeSymbol.GOLD_CUP -> R.string.gold_cup
}

@Composable
internal fun cafeRepository() = (LocalContext.current.applicationContext as TapCafeApp).preferencesRepository

@Composable
internal fun TokenAmount(amount: Long?, modifier: Modifier = Modifier, large: Boolean = false) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Image(
            painterResource(R.drawable.cafe_token), stringResource(R.string.tokens),
            Modifier.size(if (large) 32.dp else 25.dp)
        )
        Text(
            amount?.let { localizedNumber(it) } ?: "—",
            color = Gold, fontWeight = FontWeight.Black,
            style = if (large) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge
        )
    }
}

internal fun DrawScope.glint(cx: Float, cy: Float, radius: Float, tint: Color) {
    drawPath(Path().apply {
        moveTo(cx, cy - radius)
        quadraticTo(cx, cy, cx + radius * .82f, cy)
        quadraticTo(cx, cy, cx, cy + radius)
        quadraticTo(cx, cy, cx - radius * .82f, cy)
        quadraticTo(cx, cy, cx, cy - radius)
    }, tint)
}

@Composable
internal fun CafeHero(compact: Boolean) {
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(if (compact) 116.dp else 180.dp),
        contentAlignment = Alignment.Center
    ) {
        val scale = minOf(maxWidth / 300.dp, maxHeight / 158.dp)
        Canvas(Modifier.fillMaxSize()) {
            val r = minOf(size.width * .32f, size.height * .48f)
            drawCircle(Brush.radialGradient(listOf(Sky.copy(.25f), Color.Transparent), center, r * 1.4f), r * 1.4f)
            drawCircle(Gold.copy(.33f), r, style = Stroke(1.dp.toPx()))
            drawCircle(Gold.copy(.13f), r * .93f, style = Stroke(1.dp.toPx()))
            for (sign in listOf(-1, 1)) {
                glint(center.x + sign * r * 1.24f, center.y - r * .25f, r * .12f, Gold)
                glint(center.x + sign * r * .79f, center.y - r * .8f, r * .075f, Ice)
                glint(center.x + sign * r * 1.4f, center.y + r * .39f, r * .06f, Gold)
            }
        }
        Image(painterResource(CafeSymbol.TAKEAWAY.art), null, Modifier.offset((-61).dp * scale, (-9).dp).size(109.dp * scale))
        Image(painterResource(CafeSymbol.LATTE.art), null, Modifier.offset(62.dp * scale, (-7).dp).size(108.dp * scale))
        Image(painterResource(CafeSymbol.ESPRESSO.art), null, Modifier.offset(y = 14.dp * scale).size(134.dp * scale))
        Image(painterResource(CafeSymbol.BEANS.art), null, Modifier.offset(58.dp * scale, 54.dp * scale).size(54.dp * scale))
    }
}
