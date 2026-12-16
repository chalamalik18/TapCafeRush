package xyz.tapcaferush.jglsrc.game

enum class CafeSymbol { BEANS, TAKEAWAY, LATTE, ESPRESSO, GOLD_CUP }

class CafeLevel private constructor(
    val id: Int,
    val columns: Int,
    // Each row starts at three adjacent matches.
    val rewards: Map<CafeSymbol, List<Int>>
) {
    val symbols = rewards.keys.toList()
    val lines = buildList {
        repeat(ROWS) { row -> add(List(columns) { row }) }
        if (columns == 5) {
            add(listOf(0, 1, 2, 1, 0))
            add(listOf(2, 1, 0, 1, 2))
        }
    }

    companion object {
        const val ROWS = 3
        val ALL = listOf(
            CafeLevel(1, 3, mapOf(
                CafeSymbol.BEANS to listOf(2),
                CafeSymbol.TAKEAWAY to listOf(4),
                CafeSymbol.LATTE to listOf(6),
                CafeSymbol.ESPRESSO to listOf(8)
            )),
            CafeLevel(2, 5, mapOf(
                CafeSymbol.BEANS to listOf(2, 5, 12),
                CafeSymbol.TAKEAWAY to listOf(2, 6, 16),
                CafeSymbol.LATTE to listOf(3, 7, 20),
                CafeSymbol.ESPRESSO to listOf(4, 9, 25),
                CafeSymbol.GOLD_CUP to listOf(5, 12, 35)
            ))
        )

        fun fromId(id: Int) = ALL.firstOrNull { it.id == id } ?: ALL.first()
    }
}
