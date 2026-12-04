package xyz.tapcaferush.jglsrc.ui.screens

import android.app.Application
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import kotlin.math.ceil
import xyz.tapcaferush.jglsrc.ui.theme.PanelGold
import xyz.tapcaferush.jglsrc.R
import xyz.tapcaferush.jglsrc.TapCafeApp
import xyz.tapcaferush.jglsrc.game.CafeLevel
import xyz.tapcaferush.jglsrc.game.Drink
import xyz.tapcaferush.jglsrc.game.GameBanner
import xyz.tapcaferush.jglsrc.game.GameUiState
import xyz.tapcaferush.jglsrc.game.GameViewModel
import xyz.tapcaferush.jglsrc.game.TrailDot
import xyz.tapcaferush.jglsrc.navigation.Routes
import xyz.tapcaferush.jglsrc.ui.theme.Gold
import xyz.tapcaferush.jglsrc.ui.theme.LevelBackdrops
import xyz.tapcaferush.jglsrc.ui.theme.Midnight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(nav: NavHostController, levelId: Int) {
    val app = LocalContext.current.applicationContext as Application
    val prefs = (LocalContext.current.applicationContext as TapCafeApp).preferencesRepository
    val vibrationOn by prefs.isVibrationEnabled.collectAsStateWithLifecycle(initialValue = true)
    val view = LocalView.current
    val vm: GameViewModel = viewModel(
        factory = GameViewModel.Factory(app, levelId)
    )
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.startLoop()
    }

    DisposableEffect(Unit) {
        onDispose {
            vm.stopLoop()
            vm.commitSession()
        }
    }

    val lid = state.level.id
    val finalLevelId = CafeLevel.ALL.last().id
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.live_shift),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(state.level.themeLabelRes),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = LevelBackdrops.accentFor(lid)
                        )
                        Text(
                            text = stringResource(R.string.level_heading, state.level.id, stringResource(state.level.titleRes)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LevelBackdrops.colorsFor(lid).first(),
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            DrinkDock(state = state) { drink ->
                if (vibrationOn) {
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                }
                vm.onSelect(drink)
            }
        },
        containerColor = LevelBackdrops.colorsFor(lid).first(),
        contentColor = MaterialTheme.colorScheme.onBackground
    ) { padding ->
        val grad = LevelBackdrops.verticalBrush(lid)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(grad)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoalStrip(state = state)
                RushStripCompact(state = state)
                FeverStrip(state = state)

                AnimatedVisibility(
                    visible = state.actionBanner != null,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(160))
                ) {
                    Surface(
                        tonalElevation = 3.dp,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.actionBanner?.localizedText().orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                TrailRow(trail = state.trail)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetricChip(stringResource(R.string.score), localizedNumber(state.score), Modifier.weight(1f))
                    MetricChip(stringResource(R.string.combo), localizedNumber(state.combo), Modifier.weight(1f))
                    MetricChip("×", localizedNumber(state.multiplier, 2), Modifier.weight(1f))
                    MetricChip(stringResource(R.string.done), localizedNumber(state.ordersServedSession), Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetricChip(stringResource(R.string.tips), localizedNumber(state.tips), Modifier.weight(1f))
                    MetricChip(
                        title = stringResource(R.string.fever),
                        value = if (state.feverTimeLeftMs > 0f) {
                            stringResource(R.string.seconds_short, ceil(state.feverTimeLeftMs / 1000.0).toInt())
                        } else {
                            "—"
                        },
                        modifier = Modifier.weight(1f),
                        emphasize = state.feverTimeLeftMs > 0f
                    )
                }

                OrderTicketCard(state = state)
            }
        }
    }

    if (state.isLevelComplete) {
        val lid = state.level.id
        AlertDialog(
            titleContentColor = Gold,
            onDismissRequest = { },
            title = {
                Text(
                    text = stringResource(
                        if (lid < finalLevelId) R.string.level_cleared else R.string.final_level_cleared
                    ),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.you_finished_this_shift),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.shift_summary, state.score, state.tips, state.peakCombo),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.shift_orders_summary, state.rushScoreSession, state.ordersServedSession, state.level.targetOrders),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = {
                            nav.popBackStack(Routes.HOME, inclusive = false)
                        }
                    ) {
                        Text(stringResource(R.string.main_menu))
                    }
                    if (lid < finalLevelId) {
                        TextButton(
                            onClick = {
                                val next = lid + 1
                                nav.navigate(Routes.game(next)) {
                                    popUpTo("game/$lid") { inclusive = true }
                                }
                            }
                        ) {
                            Text(stringResource(R.string.next_level))
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun TrailRow(trail: List<TrailDot>) {
    if (trail.isEmpty()) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.last_serves),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        trail.forEach { dot ->
            val (label, tint) = when (dot) {
                TrailDot.HIT -> "✓" to MaterialTheme.colorScheme.primary
                TrailDot.WRONG -> "✗" to MaterialTheme.colorScheme.error
                TrailDot.SLOW -> "⏱" to MaterialTheme.colorScheme.tertiary
            }
            AssistChip(
                onClick = {},
                enabled = false,
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    disabledContainerColor = tint.copy(alpha = 0.16f),
                    disabledLabelColor = tint.copy(alpha = 0.95f)
                ),
                border = AssistChipDefaults.assistChipBorder(
                    enabled = false,
                    borderColor = tint.copy(alpha = 0.35f)
                )
            )
        }
    }
}

@Composable
private fun FeverStrip(state: GameUiState) {
    if (state.feverTimeLeftMs <= 0f) return
    val frac = (state.feverTimeLeftMs / 11_000f).coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.fever_bonus_scoring),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.seconds_short, ceil(state.feverTimeLeftMs / 1000.0).toInt()),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { frac },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
private fun DrinkDock(
    state: GameUiState,
    onDrinkTap: (Drink) -> Unit
) {
    val enabled = !state.paused && !state.isLevelComplete
    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 12.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.drink_bar),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.isVipOrder) {
                    AssistChip(
                        onClick = {},
                        enabled = false,
                        label = { Text(stringResource(R.string.vip_ticket)) },
                        colors = AssistChipDefaults.assistChipColors(
                            disabledContainerColor = Gold.copy(alpha = 0.12f),
                            disabledLabelColor = Gold
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DrinkTile(
                    emoji = "☕",
                    label = stringResource(R.string.coffee),
                    modifier = Modifier.weight(1f),
                    container = MaterialTheme.colorScheme.primaryContainer,
                    content = MaterialTheme.colorScheme.onPrimaryContainer,
                    enabled = enabled,
                    highlight = state.currentOrder == Drink.COFFEE,
                    onPick = { onDrinkTap(Drink.COFFEE) }
                )
                DrinkTile(
                    emoji = "🥛",
                    label = stringResource(R.string.latte),
                    modifier = Modifier.weight(1f),
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    content = MaterialTheme.colorScheme.onSecondaryContainer,
                    enabled = enabled,
                    highlight = state.currentOrder == Drink.LATTE,
                    onPick = { onDrinkTap(Drink.LATTE) }
                )
            }
            DrinkTile(
                emoji = "🍵",
                label = stringResource(R.string.tea),
                modifier = Modifier.fillMaxWidth(),
                container = MaterialTheme.colorScheme.tertiaryContainer,
                content = MaterialTheme.colorScheme.onTertiaryContainer,
                enabled = enabled,
                highlight = state.currentOrder == Drink.TEA,
                onPick = { onDrinkTap(Drink.TEA) }
            )
        }
    }
}

@Composable
private fun DrinkTile(
    emoji: String,
    label: String,
    modifier: Modifier = Modifier,
    container: Color,
    content: Color,
    enabled: Boolean,
    highlight: Boolean,
    onPick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val borderMod = if (highlight) {
        Modifier.border(2.5.dp, Color.White.copy(alpha = 0.85f), shape)
    } else {
        Modifier
    }
    Button(
        onClick = onPick,
        enabled = enabled,
        modifier = modifier
            .height(52.dp)
            .then(borderMod),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = 0.45f),
            disabledContentColor = content.copy(alpha = 0.55f)
        ),
        contentPadding = PaddingValues(vertical = 6.dp, horizontal = 4.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = emoji, fontSize = 20.sp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun GoalStrip(state: GameUiState) {
    val target = state.level.targetOrders
    val done = state.ordersServedSession.coerceAtMost(target)
    val frac = (done.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = PanelGold,
            contentColor = Midnight
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = stringResource(R.string.goal_progress, done, target),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { frac },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = Midnight,
                trackColor = Midnight.copy(alpha = 0.20f)
            )
        }
    }
}

@Composable
private fun RushStripCompact(state: GameUiState) {
    if (state.isRush) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.rush_remaining, ceil(state.rushTimeLeftMs / 1000.0).toInt()),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                val rushFrac =
                    (state.rushTimeLeftMs / state.level.rushDurationMs).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { rushFrac },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                        .height(6.dp),
                    color = MaterialTheme.colorScheme.error,
                    trackColor = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.25f)
                )
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.next_rush),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatCountdown(state.nextRushInMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            val rushCountdownFrac =
                (state.nextRushInMs / state.level.rushIntervalMs).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { rushCountdownFrac },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
private fun MetricChip(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    emphasize: Boolean = false
) {
    Card(
        modifier = modifier.heightIn(min = 48.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (emphasize) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
            }
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (emphasize) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OrderTicketCard(state: GameUiState) {
    val patiencePct = (state.orderProgress * 100f).toInt().coerceIn(0, 100)
    val shape = RoundedCornerShape(18.dp)
    val vipBorder = if (state.isVipOrder) {
        Modifier.border(2.dp, Gold, shape)
    } else {
        Modifier
    }
    Card(
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .then(vipBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            AnimatedContent(
                targetState = state.currentOrder to state.isVipOrder,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(140))
                },
                label = "orderAnim"
            ) { (drink, vip) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = drinkEmoji(drink),
                        fontSize = 40.sp,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = drinkTitle(drink),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (vip) {
                                Spacer(modifier = Modifier.padding(4.dp))
                                Surface(
                                    color = Gold.copy(alpha = 0.9f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "VIP",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = Midnight,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.patience),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = localizedPercent(patiencePct / 100.0),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (patiencePct <= 28) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
            LinearProgressIndicator(
                progress = { state.orderProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(9.dp)
                    .clip(RoundedCornerShape(6.dp)),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                color = if (patiencePct <= 28) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }
    }
}

@Composable
private fun drinkTitle(drink: Drink): String = when (drink) {
    Drink.COFFEE -> stringResource(R.string.velvet_espresso)
    Drink.LATTE -> stringResource(R.string.cloud_latte)
    Drink.TEA -> stringResource(R.string.sunrise_iced_tea)
}

private fun drinkEmoji(drink: Drink): String = when (drink) {
    Drink.COFFEE -> "☕"
    Drink.LATTE -> "🥛"
    Drink.TEA -> "🍵"
}

@Composable
private fun formatCountdown(ms: Float): String {
    val total = ceil(ms / 1000.0).toInt().coerceAtLeast(0)
    val m = total / 60
    val s = total % 60
    return if (m > 0) {
        stringResource(R.string.minutes_seconds_short, m, s)
    } else {
        stringResource(R.string.seconds_short, s)
    }
}

@Composable
private fun GameBanner.localizedText(): String {
    val main = if (points == null) stringResource(message) else stringResource(message, points)
    val parts = mutableListOf(main)
    for (bonus in bonuses) parts.add(stringResource(bonus))
    return parts.joinToString(" · ")
}
