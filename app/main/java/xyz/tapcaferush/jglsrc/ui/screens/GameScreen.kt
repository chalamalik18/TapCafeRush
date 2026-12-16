package xyz.tapcaferush.jglsrc.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import xyz.tapcaferush.jglsrc.R
import xyz.tapcaferush.jglsrc.game.*
import xyz.tapcaferush.jglsrc.ui.theme.*

@Composable
fun GameScreen(nav: NavHostController, levelId: Int) {
    val repo = cafeRepository()
    val vm: GameViewModel = viewModel { GameViewModel(CafeLevel.fromId(levelId), repo) }
    val state by vm.state.collectAsStateWithLifecycle()
    val level = state.level
    val vibrate by repo.isVibrationEnabled.collectAsStateWithLifecycle(initialValue = false)
    val view = LocalView.current
    var showTable by remember { mutableStateOf(false) }
    LifecycleResumeEffect(vm) {
        onPauseOrDispose { vm.stopAuto() }
    }

    val receipt = state.pending
    val motion = remember(receipt) { Animatable(0f) }
    LaunchedEffect(receipt) {
        if (receipt == null) return@LaunchedEffect
        motion.animateTo(1f, tween(reelDuration(level), easing = LinearEasing))
        vm.reveal(receipt)
        if (vibrate && view.hasWindowFocus() && receipt.turn?.matches?.isNotEmpty() == true) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        }
    }

    Column(
        Modifier.fillMaxSize().background(LevelBackdrops.verticalBrush(level.id)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth().background(Navy).padding(start = 4.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                vm.stopAuto()
                nav.popBackStack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = Ice)
            }
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text(stringResource(R.string.level_number_badge, level.id), color = LevelBackdrops.accentFor(level.id),
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(stringResource(level.titleRes), color = Ice,
                    style = if (LocalConfiguration.current.screenWidthDp < 355) MaterialTheme.typography.titleMedium
                        else MaterialTheme.typography.titleLarge)
            }
            TokenAmount(if (receipt == null) state.balance else state.balance?.minus(state.stake))
        }

        BoxWithConstraints(Modifier.widthIn(max = 510.dp).fillMaxSize()) {
            val boardHeight = minOf(
                maxWidth * (if (level.columns == 3) .96f else .72f),
                (maxHeight - 304.dp).coerceAtLeast(if (level.columns == 3) 186.dp else 164.dp)
            )
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(
                    Modifier.padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("${stringResource(R.string.lines)} · ${localizedNumber(level.lines.size)}",
                        style = MaterialTheme.typography.titleMedium, color = Gold)
                    LineGuide(level, Modifier.size((level.lines.size * 32).dp, 21.dp))
                }
                ReelBoard(
                    level, Modifier.fillMaxWidth().height(boardHeight).testTag("reels"),
                    state.lastTurn, receipt?.turn, progress = { motion.value }
                )
                ResultStrip(state)
                Controls(state, vm)
                TextButton(
                    onClick = {
                        vm.stopAuto()
                        showTable = true
                    },
                    enabled = !state.busy, modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.TableChart, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.rewards), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
    if (showTable) RewardTable(level) { showTable = false }
}

@Composable
private fun ResultStrip(s: GameUiState) {
    val turn = s.lastTurn
    Box(
        Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center
    ) {
        when {
            s.busy -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { Icon(Icons.Default.Star, null, Modifier.size(16.dp), tint = Gold.copy(.65f)) }
            }
            turn == null -> Text(
                stringResource(R.string.home_instructions), color = Mist, textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
            turn.reward == 0L -> Text(stringResource(R.string.no_match), color = Mist,
                style = MaterialTheme.typography.titleMedium)
            else -> {
                val count = remember(turn) { Animatable(0f) }
                LaunchedEffect(turn) { count.animateTo(turn.reward.toFloat(), tween(450)) }
                Row(
                    Modifier.background(Brush.horizontalGradient(listOf(
                        PanelGold.copy(0f), PanelGold.copy(.24f), PanelGold.copy(0f)
                    ))).fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, null, Modifier.size(18.dp), tint = Gold)
                    Text(
                        "+${localizedNumber(count.value.toLong())}", Modifier.padding(horizontal = 10.dp),
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Gold
                    )
                    Image(painterResource(R.drawable.cafe_token), null, Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Default.Star, null, Modifier.size(18.dp), tint = Gold)
                }
            }
        }
    }
}

@Composable
private fun Controls(s: GameUiState, vm: GameViewModel) {
    val auto = s.autoLeft > 0
    val shape = RoundedCornerShape(18.dp)
    val buttonColors = ButtonDefaults.buttonColors(containerColor = PanelGold, contentColor = Midnight)
    if (s.error || s.needsRefill) {
        Button(
            onClick = { if (s.error) vm.reload() else vm.refill() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp), enabled = !s.locked,
            colors = buttonColors, shape = shape
        ) {
            if (s.error) Text(stringResource(R.string.try_again))
            else Text("${stringResource(R.string.refill)} · ${localizedNumber(ReelGame.INITIAL_TOKENS)}",
                textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(color = Navy.copy(.82f), shape = shape, border = BorderStroke(1.dp, Sky.copy(.24f))) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { vm.changeStake(-1) }, enabled = !s.locked && s.stake > ReelGame.stakes.first(),
                    modifier = Modifier.testTag("lower")
                ) { Icon(Icons.Default.Remove, "−") }
                Row(
                    Modifier.weight(1f), horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.stake), color = Mist, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(10.dp))
                    TokenAmount(s.stake.toLong())
                }
                val next = ReelGame.stakes.firstOrNull { it > s.stake }
                FilledTonalIconButton(
                    onClick = { vm.changeStake(1) },
                    enabled = !s.locked && next != null && next <= (s.balance ?: 0L),
                    modifier = Modifier.testTag("raise")
                ) { Icon(Icons.Default.Add, "+") }
            }
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { vm.play(false) }, enabled = s.canPlay,
                shape = shape, colors = buttonColors,
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier.weight(1.45f).heightIn(min = 64.dp).fillMaxHeight().testTag("play")
            ) {
                Icon(Icons.Default.Refresh, null, Modifier.size(26.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.play), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            OutlinedButton(
                onClick = { if (auto) vm.stopAuto() else vm.play(true) },
                enabled = auto || s.canPlay, shape = shape,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Navy.copy(.6f), contentColor = if (auto) Gold else Ice
                ),
                border = BorderStroke(1.dp, if (auto) Gold else Sky.copy(.7f)),
                contentPadding = PaddingValues(6.dp),
                modifier = Modifier.weight(1f).heightIn(min = 64.dp).fillMaxHeight().testTag("series")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(if (auto) R.string.stop else R.string.auto_play),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("×${localizedNumber(if (auto) s.autoLeft else ReelGame.SERIES_SIZE)}",
                        style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun RewardTable(level: CafeLevel, close: () -> Unit) {
    val compact = LocalConfiguration.current.screenHeightDp < 680
    Dialog(onDismissRequest = close) {
        Surface(shape = RoundedCornerShape(24.dp), color = SlateBlue, border = BorderStroke(1.dp, PanelGold)) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(if (compact) 12.dp else 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
            ) {
                Text(stringResource(R.string.rewards), color = Gold, style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.home_instructions), style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center)
                LineGuide(level, Modifier.size((level.lines.size * 38).dp, 26.dp))
                HorizontalDivider()
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(60.dp))
                        for (count in 3..level.columns) {
                            Text("${localizedNumber(count)}×", Modifier.weight(1f), textAlign = TextAlign.Center,
                                color = Sky, fontWeight = FontWeight.Bold)
                        }
                    }
                    for ((symbol, rewards) in level.rewards) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(painterResource(symbol.art), stringResource(symbol.label), Modifier.size(60.dp, if (compact) 36.dp else 44.dp))
                            for (multiplier in rewards) {
                                Text("×${localizedNumber(multiplier)}", Modifier.weight(1f), textAlign = TextAlign.Center,
                                    color = Gold, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                HorizontalDivider()
                Text(stringResource(R.string.reward_rule), color = Mist, textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium)
                Button(
                    onClick = close, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PanelGold, contentColor = Midnight)
                ) { Text(stringResource(R.string.back)) }
            }
        }
    }
}
