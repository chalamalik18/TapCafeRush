package xyz.tapcaferush.jglsrc.game

import kotlin.random.Random

// Column first, with row zero at the top. Line paths use the same coordinates.
typealias Board = List<List<CafeSymbol>>

data class Match(val path: List<Int>, val multiplier: Int)

data class Turn(val board: Board, val matches: List<Match>, val reward: Long)

object ReelGame {
    const val INITIAL_TOKENS = 1_000L
    const val SERIES_SIZE = 10
    val stakes = listOf(10, 20, 50, 100, 200)

    fun draw(level: CafeLevel, stake: Int, random: Random = Random.Default): Turn {
        val board = List(level.columns) {
            List(CafeLevel.ROWS) { level.symbols.random(random) }
        }
        return evaluate(level, stake, board)
    }

    fun evaluate(level: CafeLevel, stake: Int, board: Board): Turn {
        require(stake in stakes)
        require(board.size == level.columns && board.all { it.size == CafeLevel.ROWS })
        val matches = level.lines.mapNotNull { line ->
            val first = board[0][line[0]]
            val length = line.indices.firstOrNull { board[it][line[it]] != first } ?: line.size
            if (length < 3) null
            else Match(line.take(length), level.rewards.getValue(first)[length - 3])
        }
        return Turn(board, matches, stake.toLong() * matches.sumOf { it.multiplier })
    }
}
