package xyz.tapcaferush.jglsrc.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import xyz.tapcaferush.jglsrc.R
import xyz.tapcaferush.jglsrc.data.LevelStatsSnapshot
import xyz.tapcaferush.jglsrc.game.CafeLevel
import xyz.tapcaferush.jglsrc.ui.theme.*

@Composable
fun StatsScreen(nav: NavHostController) {
    val stats by cafeRepository().allLevelsStats.collectAsStateWithLifecycle(
        initialValue = CafeLevel.ALL.map { LevelStatsSnapshot() }
    )
    CafePage(nav, R.string.statistics) {
        StatsCard(
            stringResource(R.string.across_all_levels),
            LevelStatsSnapshot(
                stats.sumOf { it.turns }, stats.sumOf { it.matches },
                stats.maxOf { it.bestReward }, stats.sumOf { it.totalReward }
            )
        )
        CafeLevel.ALL.forEachIndexed { index, level ->
            StatsCard(
                stringResource(R.string.level_number, level.id) + " · " + stringResource(level.titleRes),
                stats[index], LevelBackdrops.accentFor(level.id)
            )
        }
    }
}

@Composable
private fun StatsCard(title: String, stats: LevelStatsSnapshot, accent: Color? = null) {
    val ink = if (accent == null) Midnight else Ice
    Surface(
        color = if (accent == null) PanelGold else SlateBlue,
        shape = RoundedCornerShape(22.dp), border = accent?.let { BorderStroke(1.dp, it.copy(.32f)) }
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent ?: ink)
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = ink.copy(.18f))
            for ((label, value) in listOf(
                R.string.turns to stats.turns, R.string.matches to stats.matches,
                R.string.best_reward to stats.bestReward, R.string.total_reward to stats.totalReward
            )) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(label), Modifier.weight(1f), color = ink.copy(.88f))
                    Text(localizedNumber(value), fontWeight = FontWeight.Bold, color = ink)
                }
            }
        }
    }
}
