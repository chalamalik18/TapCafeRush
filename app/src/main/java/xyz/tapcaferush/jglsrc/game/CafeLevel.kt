package xyz.tapcaferush.jglsrc.game

import androidx.annotation.StringRes
import xyz.tapcaferush.jglsrc.R

data class CafeLevel(
    val id: Int,
    @StringRes val titleRes: Int,
    @StringRes val themeLabelRes: Int,
    @StringRes val taglineRes: Int,
    val targetOrders: Int,
    val baseOrderMs: Float,
    val rushIntervalMs: Float,
    val rushDurationMs: Float,
    val rushScoreMult: Float,
    val rushOrderFactor: Float,
    val wrongPenalty: Int,
    val vipChance: Float
) {
    companion object {
        val ALL: List<CafeLevel> = listOf(
            CafeLevel(
                id = 1,
                titleRes = R.string.level_1_title,
                themeLabelRes = R.string.level_1_theme,
                taglineRes = R.string.level_1_description,
                targetOrders = 12,
                baseOrderMs = 5_400f,
                rushIntervalMs = 42_000f,
                rushDurationMs = 11_000f,
                rushScoreMult = 1.1f,
                rushOrderFactor = 0.68f,
                wrongPenalty = 2,
                vipChance = 0.11f
            ),
            CafeLevel(
                id = 2,
                titleRes = R.string.level_2_title,
                themeLabelRes = R.string.level_2_theme,
                taglineRes = R.string.level_2_description,
                targetOrders = 15,
                baseOrderMs = 4_700f,
                rushIntervalMs = 38_000f,
                rushDurationMs = 10_500f,
                rushScoreMult = 1.12f,
                rushOrderFactor = 0.64f,
                wrongPenalty = 3,
                vipChance = 0.13f
            ),
            CafeLevel(
                id = 3,
                titleRes = R.string.level_3_title,
                themeLabelRes = R.string.level_3_theme,
                taglineRes = R.string.level_3_description,
                targetOrders = 18,
                baseOrderMs = 4_100f,
                rushIntervalMs = 33_000f,
                rushDurationMs = 10_000f,
                rushScoreMult = 1.14f,
                rushOrderFactor = 0.58f,
                wrongPenalty = 4,
                vipChance = 0.14f
            ),
            CafeLevel(
                id = 4,
                titleRes = R.string.level_4_title,
                themeLabelRes = R.string.level_4_theme,
                taglineRes = R.string.level_4_description,
                targetOrders = 22,
                baseOrderMs = 3_500f,
                rushIntervalMs = 28_000f,
                rushDurationMs = 9_200f,
                rushScoreMult = 1.16f,
                rushOrderFactor = 0.54f,
                wrongPenalty = 5,
                vipChance = 0.16f
            ),
            CafeLevel(
                id = 5,
                titleRes = R.string.level_5_title,
                themeLabelRes = R.string.level_5_theme,
                taglineRes = R.string.level_5_description,
                targetOrders = 26,
                baseOrderMs = 2_950f,
                rushIntervalMs = 24_000f,
                rushDurationMs = 8_400f,
                rushScoreMult = 1.18f,
                rushOrderFactor = 0.48f,
                wrongPenalty = 6,
                vipChance = 0.18f
            ),
            CafeLevel(
                id = 6,
                titleRes = R.string.level_6_title,
                themeLabelRes = R.string.level_6_theme,
                taglineRes = R.string.level_6_description,
                targetOrders = 32,
                baseOrderMs = 2_500f,
                rushIntervalMs = 20_000f,
                rushDurationMs = 7_500f,
                rushScoreMult = 1.22f,
                rushOrderFactor = 0.44f,
                wrongPenalty = 8,
                vipChance = 0.22f
            )
        )

        fun fromId(id: Int): CafeLevel = ALL.find { it.id == id } ?: ALL.first()
    }
}
