package com.wakgoxo7.sezhuh.presentation.gameover

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wakgoxo7.sezhuh.R
import com.wakgoxo7.sezhuh.core.di.ServiceLocator
import com.wakgoxo7.sezhuh.core.theme.BrassGold
import com.wakgoxo7.sezhuh.core.theme.CandleGold
import com.wakgoxo7.sezhuh.core.theme.FumbleRedText
import com.wakgoxo7.sezhuh.core.theme.InkOnGold
import com.wakgoxo7.sezhuh.core.theme.TextMuted
import com.wakgoxo7.sezhuh.core.theme.TextPrimary
import com.wakgoxo7.sezhuh.core.theme.TextSecondary
import com.wakgoxo7.sezhuh.core.theme.VelvetCrimson
import com.wakgoxo7.sezhuh.core.ui.ContinuityChip
import com.wakgoxo7.sezhuh.core.ui.GlassWoodCard
import com.wakgoxo7.sezhuh.core.ui.PoseFrame
import com.wakgoxo7.sezhuh.core.ui.PrimaryButton
import com.wakgoxo7.sezhuh.core.ui.ScreenScaffold
import com.wakgoxo7.sezhuh.core.ui.SecondaryButton
import com.wakgoxo7.sezhuh.core.ui.StageArt
import com.wakgoxo7.sezhuh.core.ui.StatCard
import com.wakgoxo7.sezhuh.domain.model.Attribute
import com.wakgoxo7.sezhuh.domain.model.ClipState
import com.wakgoxo7.sezhuh.domain.model.Outcome
import com.wakgoxo7.sezhuh.domain.model.Pose
import com.wakgoxo7.sezhuh.domain.model.RoundResult
import com.wakgoxo7.sezhuh.domain.model.formatScore

@Composable
fun GameOverRoute(
    result: RoundResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory())
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(result) {
        gameOverViewModel.load()
    }
    GameOverScreen(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverScreen(
    result: RoundResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val won = result.outcome == Outcome.CURTAIN_CALL
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(result) {
        revealed = true
    }
    val rise by animateFloatAsState(
        targetValue = if (revealed) 0f else 32f,
        animationSpec = tween(460, easing = FastOutSlowInEasing),
        label = "resultRise"
    )
    val fade by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(460, easing = FastOutSlowInEasing),
        label = "resultFade"
    )
    val finalScore by animateIntAsState(
        targetValue = if (revealed) result.score else 0,
        animationSpec = tween(900),
        label = "finalScore"
    )
    val heroArt = if (won) StageArt.poseArt(Pose.BOW) else StageArt.poseArt(Pose.KNEEL)
    val accent = if (won) CandleGold else FumbleRedText

    ScreenScaffold(
        overlay = Brush.verticalGradient(
            if (won) {
                listOf(Color(0xF00B0B0F), Color(0xD920180A), Color(0xF50B0B0F))
            } else {
                listOf(Color(0xF00B0B0F), Color(0xD9230A12), Color(0xF50B0B0F))
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .offset(y = rise.dp)
                .alpha(fade),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(if (won) R.string.curtain_call else R.string.heckled_off),
                style = if (won) {
                    MaterialTheme.typography.displaySmall
                } else {
                    MaterialTheme.typography.headlineMedium
                },
                color = accent,
                fontSize = if (won) 36.sp else 26.sp,
                textAlign = TextAlign.Center,
                maxLines = 2
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(210.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                if (won) BrassGold.copy(alpha = 0.34f) else VelvetCrimson.copy(alpha = 0.40f),
                                Color.Transparent
                            )
                        )
                    )
                    if (won) {
                        drawArc(
                            color = BrassGold.copy(alpha = 0.7f),
                            startAngle = 160f,
                            sweepAngle = 220f,
                            useCenter = false,
                            style = Stroke(width = 3f),
                            topLeft = androidx.compose.ui.geometry.Offset(14f, 14f),
                            size = Size(size.width - 28f, size.height - 28f)
                        )
                    }
                }
                Image(
                    painter = painterResource(heroArt),
                    contentDescription = stringResource(R.string.cd_jester_pose),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(if (won) 158.dp else 136.dp)
                )
                if (result.newRecord) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .graphicsLayer { alpha = fade }
                            .background(BrassGold, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.new_record),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkOnGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (!won && result.brokenSeam != null) {
                BrokenSeamCard(
                    from = result.brokenSeam.from,
                    to = result.brokenSeam.to,
                    missed = result.brokenSeam.missed
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (state.bestScore > 0 && state.longestChain > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.best_score),
                        value = formatScore(state.bestScore),
                        accent = CandleGold,
                        height = 64.dp,
                        valueSize = 18,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.longest_chain),
                        value = state.longestChain.toString(),
                        accent = VelvetCrimson,
                        height = 64.dp,
                        valueSize = 18,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            GlassWoodCard(modifier = Modifier.fillMaxWidth(), radius = 16.dp) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    BreakdownRow(
                        label = stringResource(R.string.cuts_joined),
                        value = result.cutsJoined.toString()
                    )
                    BreakdownRow(
                        label = stringResource(R.string.best_applause),
                        value = stringResource(R.string.applause_value, result.bestApplause)
                    )
                    BreakdownRow(
                        label = stringResource(R.string.act_bonus),
                        value = formatScore(result.actBonus)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .height(1.dp)
                            .background(BrassGold.copy(alpha = 0.3f))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.final_score),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = formatScore(finalScore),
                            color = CandleGold,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                icon = painterResource(R.drawable.ic_flip),
                height = 60.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            fontSize = 11.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun BrokenSeamCard(from: ClipState, to: ClipState, missed: Set<Attribute>) {
    val reason = when {
        missed.size > 1 -> R.string.reason_seam
        missed.contains(Attribute.POSE) -> R.string.reason_pose
        missed.contains(Attribute.PROP) -> R.string.reason_prop
        missed.contains(Attribute.MARK) -> R.string.reason_mark
        else -> R.string.reason_none
    }
    GlassWoodCard(modifier = Modifier.fillMaxWidth(), radius = 16.dp, warm = true) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SeamFrame(
                    caption = stringResource(R.string.frame_last),
                    value = from,
                    modifier = Modifier.weight(1f)
                )
                SeamFrame(
                    caption = stringResource(R.string.frame_next),
                    value = to,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (attribute in listOf(Attribute.POSE, Attribute.PROP, Attribute.MARK)) {
                    val matched = !missed.contains(attribute)
                    ContinuityChip(
                        label = stringResource(StageArt.attributeLabel(attribute)),
                        matched = matched,
                        stateText = stringResource(
                            if (matched) R.string.sd_matched else R.string.sd_missed
                        ),
                        height = 34,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(reason),
                style = MaterialTheme.typography.labelSmall,
                color = FumbleRedText,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SeamFrame(caption: String, value: ClipState, modifier: Modifier = Modifier) {
    PoseFrame(
        caption = caption,
        poseArt = StageArt.poseArt(value.pose),
        poseText = stringResource(StageArt.poseLabel(value.pose)),
        propText = stringResource(StageArt.propLabel(value.prop)),
        markText = stringResource(StageArt.markLabel(value.mark)),
        contentDescription = null,
        modifier = modifier,
        spriteSize = 46.dp,
        accent = TextMuted
    )
}
