package xyz.tapcaferush.jglsrc.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import xyz.tapcaferush.jglsrc.R
import xyz.tapcaferush.jglsrc.navigation.Routes
import xyz.tapcaferush.jglsrc.ui.theme.*

@Composable
fun HomeScreen(nav: NavHostController) {
    val balance by cafeRepository().balance.collectAsStateWithLifecycle(initialValue = null)
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Midnight, HarborBlue, Navy))),
        contentAlignment = Alignment.Center
    ) {
        val compact = maxHeight < 700.dp
        val narrow = maxWidth < 355.dp
        Column(
            Modifier.widthIn(max = 490.dp).fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = if (narrow) 16.dp else 22.dp)
                .padding(top = 62.dp, bottom = if (compact) 16.dp else 62.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp), color = SlateBlue, shadowElevation = 10.dp,
                border = BorderStroke(1.dp, Sky.copy(.2f))
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CafeHero(compact)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        buildAnnotatedString {
                            append("Tap Cafe ")
                            withStyle(SpanStyle(color = Gold)) { append("Rush") }
                        },
                        textAlign = TextAlign.Center, color = Ice,
                        style = MaterialTheme.typography.displayLarge, fontSize = if (narrow) 32.sp else 40.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.home_instructions), color = Mist,
                        textAlign = TextAlign.Center, style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(if (compact) 10.dp else 20.dp))
                    Surface(color = Navy, shape = RoundedCornerShape(18.dp)) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.tokens), Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium, color = Ice
                            )
                            TokenAmount(balance, large = true)
                        }
                    }
                }
            }
            Spacer(Modifier.height(if (compact) 14.dp else 24.dp))
            Button(
                onClick = { nav.navigate(Routes.LEVELS) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                contentPadding = PaddingValues(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PanelGold, contentColor = Midnight)
            ) {
                Icon(Icons.Default.PlayArrow, null, Modifier.size(26.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.choose_level_play), style = MaterialTheme.typography.titleLarge,
                    fontSize = if (narrow) 16.sp else 18.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { nav.navigate(Routes.STATS) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                border = BorderStroke(1.dp, Sky.copy(.6f))
            ) {
                Icon(Icons.Outlined.Leaderboard, null)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.per_level_statistics), style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
        }
        IconButton(
            onClick = { nav.navigate(Routes.SETTINGS) },
            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
        ) {
            Icon(Icons.Outlined.Settings, stringResource(R.string.settings), tint = Ice)
        }
    }
}
