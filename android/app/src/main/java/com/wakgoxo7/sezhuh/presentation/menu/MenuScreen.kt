package com.wakgoxo7.sezhuh.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wakgoxo7.sezhuh.R
import com.wakgoxo7.sezhuh.core.di.ServiceLocator
import com.wakgoxo7.sezhuh.core.theme.BrassGold
import com.wakgoxo7.sezhuh.core.theme.CandleGold
import com.wakgoxo7.sezhuh.core.theme.StageSurface
import com.wakgoxo7.sezhuh.core.theme.StageSurfaceAlt
import com.wakgoxo7.sezhuh.core.theme.TextMuted
import com.wakgoxo7.sezhuh.core.theme.TextSecondary
import com.wakgoxo7.sezhuh.core.theme.VelvetCrimson
import com.wakgoxo7.sezhuh.core.ui.PrimaryButton
import com.wakgoxo7.sezhuh.core.ui.ScreenScaffold
import com.wakgoxo7.sezhuh.core.ui.SecondaryButton
import com.wakgoxo7.sezhuh.core.ui.StatCard
import com.wakgoxo7.sezhuh.domain.model.formatScore

@Composable
fun MenuRoute(onPlay: () -> Unit, onRules: () -> Unit) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory())
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }
    MenuScreen(state = state, onPlay = onPlay, onRules = onRules)
}

@Composable
private fun MenuScreen(state: MenuUiState, onPlay: () -> Unit, onRules: () -> Unit) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
    }
    val sheetOffset by animateDpAsState(
        targetValue = if (revealed) 0.dp else 48.dp,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "sheetOffset"
    )
    val sheetAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "sheetAlpha"
    )
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val showStats = state.bestScore > 0 && state.longestChain > 0

    ScreenScaffold(
        overlay = Brush.verticalGradient(
            listOf(
                Color(0x330B0B0F),
                Color(0x5E0B0B0F),
                Color(0xCC0B0B0F)
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = stringResource(R.string.cd_prop_cluster),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 18.dp, bottom = 10.dp)
                    .size(74.dp)
                    .alpha(0.55f)
            )
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = stringResource(R.string.cd_emblem),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(124.dp)
                    .shadow(10.dp, RoundedCornerShape(62.dp), ambientColor = Color.Black, spotColor = Color.Black)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = sheetOffset)
                .alpha(sheetAlpha)
                .shadow(18.dp, sheetShape, ambientColor = Color.Black, spotColor = Color.Black)
                .background(
                    Brush.verticalGradient(
                        listOf(StageSurfaceAlt.copy(alpha = 0.96f), StageSurface.copy(alpha = 0.98f))
                    ),
                    sheetShape
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CandleGold.copy(alpha = 0.16f))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(4.dp)
                        .background(BrassGold.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.splash_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = CandleGold,
                    fontSize = 34.sp,
                    letterSpacing = 3.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.menu_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    letterSpacing = 2.4.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (showStats) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            label = stringResource(R.string.best_score),
                            value = formatScore(state.bestScore),
                            accent = CandleGold,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = stringResource(R.string.longest_chain),
                            value = state.longestChain.toString(),
                            accent = VelvetCrimson,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.menu_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.menu_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrimaryButton(
                    text = stringResource(R.string.play),
                    onClick = onPlay,
                    icon = painterResource(R.drawable.ic_play),
                    height = 62.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = stringResource(R.string.rules),
                    onClick = onRules,
                    icon = painterResource(R.drawable.ic_rules),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
