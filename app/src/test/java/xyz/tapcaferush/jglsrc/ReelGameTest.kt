package xyz.tapcaferush.jglsrc

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test
import xyz.tapcaferush.jglsrc.game.CafeLevel
import xyz.tapcaferush.jglsrc.game.CafeSymbol.*
import xyz.tapcaferush.jglsrc.game.ReelGame

class ReelGameTest {
    private val first = CafeLevel.fromId(1)
    private val second = CafeLevel.fromId(2)

    @Test fun boardUsesOnlySymbolsFromSelectedLevel() {
        assertEquals(listOf(3, 5), CafeLevel.ALL.map { it.columns })
        assertFalse(GOLD_CUP in first.symbols)
        assertTrue(GOLD_CUP in second.symbols)
        for (level in CafeLevel.ALL) {
            val board = ReelGame.draw(level, 10, Random(45)).board
            assertEquals(level.columns, board.size)
            assertTrue(board.all { it.size == 3 && it.all(level.symbols::contains) })
        }
    }

    @Test fun threeHorizontalLinesAddTogether() {
        val board = List(3) { listOf(BEANS, LATTE, ESPRESSO) }
        val turn = ReelGame.evaluate(first, 20, board)
        assertEquals(listOf(2, 6, 8), turn.matches.map { it.multiplier })
        assertEquals(320L, turn.reward)
    }

    @Test fun matchingSuffixOrGapDoesNotPay() {
        val board = listOf(BEANS, LATTE, LATTE, LATTE, LATTE).map { symbol -> List(3) { symbol } }
        assertEquals(0L, ReelGame.evaluate(second, 200, board).reward)
        val gap = listOf(BEANS, BEANS, LATTE, BEANS, BEANS).map { symbol -> List(3) { symbol } }
        assertEquals(0L, ReelGame.evaluate(second, 200, gap).reward)
    }

    @Test fun longestPrefixOnlyOnBothBentLines() {
        val board = listOf(
            listOf(ESPRESSO, BEANS, ESPRESSO),
            listOf(BEANS, ESPRESSO, LATTE),
            listOf(ESPRESSO, LATTE, ESPRESSO),
            listOf(LATTE, ESPRESSO, BEANS),
            listOf(ESPRESSO, TAKEAWAY, LATTE)
        )
        val turn = ReelGame.evaluate(second, 50, board)
        assertEquals(listOf(listOf(0,1,2,1,0), listOf(2,1,0,1)), turn.matches.map { it.path })
        assertEquals(50L * (25 + 9), turn.reward)
    }

    @Test fun everyRewardAndStakeScalesExactlyOnce() {
        val expected = listOf(
            listOf(listOf(2), listOf(4), listOf(6), listOf(8)),
            listOf(listOf(2,5,12), listOf(2,6,16), listOf(3,7,20), listOf(4,9,25), listOf(5,12,35))
        )
        for (level in CafeLevel.ALL) {
            for ((index, symbol) in level.symbols.withIndex()) {
                for (length in 3..level.columns) {
                    val other = level.symbols.first { it != symbol }
                    val board = List(level.columns) { i -> List(3) { if (i < length) symbol else other } }
                    for (stake in ReelGame.stakes) {
                        val turn = ReelGame.evaluate(level, stake, board)
                        val multiplier = expected[level.id - 1][index][length - 3]
                        assertEquals(stake.toLong() * level.lines.size * multiplier, turn.reward)
                        assertTrue(turn.matches.all { it.path.size == length })
                    }
                }
            }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidStakeIsRejected() {
        ReelGame.draw(first, -10)
    }
}
