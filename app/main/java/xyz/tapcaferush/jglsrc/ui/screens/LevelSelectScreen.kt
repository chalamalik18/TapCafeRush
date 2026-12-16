package xyz.tapcaferush.jglsrc.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import xyz.tapcaferush.jglsrc.R
import xyz.tapcaferush.jglsrc.game.CafeLevel
import xyz.tapcaferush.jglsrc.navigation.Routes
import xyz.tapcaferush.jglsrc.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CafePage(nav: NavHostController, title: Int, content: @Composable ColumnScope.() -> Unit) {
    val balance by cafeRepository().balance.collectAsStateWithLifecycle(initialValue = null)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(title), style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
                actions = { TokenAmount(balance, Modifier.padding(end = 16.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 540.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp), content = content
            )
        }
    }
}

@Composable
fun LevelSelectScreen(nav: NavHostController) {
    val compact = LocalConfiguration.current.screenHeightDp < 690
    CafePage(nav, R.string.levels) {
        CafeLevel.ALL.forEach { level ->
            val accent = LevelBackdrops.accentFor(level.id)
            Surface(
                shape = RoundedCornerShape(24.dp), shadowElevation = 5.dp,
                border = BorderStroke(1.dp, accent.copy(.35f))
            ) {
                Column(
                    Modifier.fillMaxWidth().background(LevelBackdrops.horizontalBrush(level.id)).padding(if (compact) 11.dp else 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.level_number_badge, level.id), Modifier.weight(1f),
                            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = Gold
                        )
                        Text(
                            "${level.columns} × ${CafeLevel.ROWS}", color = accent,
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        stringResource(level.titleRes), Modifier.fillMaxWidth(), color = Ice,
                        style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(if (compact) 6.dp else 14.dp))
                    ReelBoard(level, Modifier.height(if (compact) 76.dp else 112.dp).aspectRatio(level.columns / 3f), miniature = true)
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = if (compact) 7.dp else 14.dp),
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${stringResource(R.string.lines)} · ${localizedNumber(level.lines.size)}",
                            color = Ice, style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(10.dp))
                        LineGuide(level, Modifier.size((level.lines.size * 29).dp, 21.dp))
                    }
                    Button(
                        onClick = { nav.navigate(Routes.game(level.id)) { launchSingleTop = true } },
                        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PanelGold, contentColor = Midnight)
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.start_this_level), style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}
