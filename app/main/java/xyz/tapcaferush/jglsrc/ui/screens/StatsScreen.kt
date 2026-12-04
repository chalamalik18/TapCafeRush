package xyz.tapcaferush.jglsrc.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import xyz.tapcaferush.jglsrc.ui.theme.Midnight
import xyz.tapcaferush.jglsrc.ui.theme.PanelGold
import xyz.tapcaferush.jglsrc.R
import xyz.tapcaferush.jglsrc.TapCafeApp
import xyz.tapcaferush.jglsrc.data.LevelStatsSnapshot
import xyz.tapcaferush.jglsrc.game.CafeLevel
import xyz.tapcaferush.jglsrc.ui.theme.LevelBackdrops

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(nav: NavHostController) {
    val repo = (LocalContext.current.applicationContext as TapCafeApp).preferencesRepository
    val all by repo.allLevelsStats.collectAsStateWithLifecycle(
        initialValue = List(CafeLevel.ALL.size) { LevelStatsSnapshot() }
    )
    val bestAny = all.maxOfOrNull { it.bestScore } ?: 0
    val totalShifts = all.sumOf { it.shiftsPlayed }
    val totalServedAll = all.sumOf { it.totalServed }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.statistics)) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SummaryStrip(
                    bestAny = bestAny,
                    totalShifts = totalShifts,
                    totalServed = totalServedAll
                )
            }
            items(
                count = CafeLevel.ALL.size,
                key = { idx -> CafeLevel.ALL[idx].id }
            ) { idx ->
                val level = CafeLevel.ALL[idx]
                val stats = all[idx]
                LevelStatsCard(level = level, stats = stats)
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.accuracy_explanation),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SummaryStrip(bestAny: Int, totalShifts: Int, totalServed: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PanelGold, contentColor = Midnight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.across_all_levels),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            StatLine(stringResource(R.string.best_score_any_level), localizedNumber(bestAny))
            StatLine(stringResource(R.string.total_shifts_finished), localizedNumber(totalShifts))
            StatLine(stringResource(R.string.total_drinks_logged), localizedNumber(totalServed))
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun LevelStatsCard(level: CafeLevel, stats: LevelStatsSnapshot) {
    var expanded by remember(level.id) { mutableStateOf(level.id == 1) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.level_number, level.id),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(level.titleRes),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = stringResource(level.themeLabelRes),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = LevelBackdrops.accentFor(level.id)
                    )
                    Text(
                        text = stringResource(R.string.stats_summary, stats.bestScore, stats.shiftsPlayed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) stringResource(R.string.collapse) else stringResource(R.string.expand)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    DetailRow(stringResource(R.string.shifts_completed), localizedNumber(stats.shiftsPlayed))
                    DetailRow(stringResource(R.string.best_score), localizedNumber(stats.bestScore))
                    DetailRow(stringResource(R.string.total_drinks_served), localizedNumber(stats.totalServed))
                    DetailRow(stringResource(R.string.best_combo_streak), localizedNumber(stats.bestCombo))
                    DetailRow(stringResource(R.string.best_rush_window_points), localizedNumber(stats.bestRushScore))
                    DetailRow(stringResource(R.string.correct_drink_taps), localizedNumber(stats.correctTaps))
                    DetailRow(stringResource(R.string.wrong_drink_taps), localizedNumber(stats.wrongTaps))
                    DetailRow(stringResource(R.string.orders_expired_slow), localizedNumber(stats.expiredOrders))
                    DetailRow(
                        stringResource(R.string.tap_accuracy),
                        if (stats.correctTaps + stats.wrongTaps == 0) {
                            "—"
                        } else {
                            localizedPercent(stats.accuracyPercent / 100.0, 1)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}
