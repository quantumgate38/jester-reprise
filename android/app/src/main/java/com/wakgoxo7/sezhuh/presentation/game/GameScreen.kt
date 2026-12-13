package com.wakgoxo7.sezhuh.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wakgoxo7.sezhuh.R
import com.wakgoxo7.sezhuh.core.config.GameConfig
import com.wakgoxo7.sezhuh.core.di.ServiceLocator
import com.wakgoxo7.sezhuh.core.theme.BrassGold
import com.wakgoxo7.sezhuh.core.theme.CandleGold
import com.wakgoxo7.sezhuh.core.theme.FumbleRedText
import com.wakgoxo7.sezhuh.core.theme.StageSurface
import com.wakgoxo7.sezhuh.core.theme.StageSurfaceAlt
import com.wakgoxo7.sezhuh.core.theme.TextMuted
import com.wakgoxo7.sezhuh.core.theme.TextSecondary
import com.wakgoxo7.sezhuh.core.theme.VelvetCrimson
import com.wakgoxo7.sezhuh.core.ui.ClipCard
import com.wakgoxo7.sezhuh.core.ui.ContinuityChip
import com.wakgoxo7.sezhuh.core.ui.GlassWoodCard
import com.wakgoxo7.sezhuh.core.ui.PoseFrame
import com.wakgoxo7.sezhuh.core.ui.PrimaryButton
import com.wakgoxo7.sezhuh.core.ui.ScreenScaffold
import com.wakgoxo7.sezhuh.core.ui.ScriptSlot
import com.wakgoxo7.sezhuh.core.ui.SecondaryButton
import com.wakgoxo7.sezhuh.core.ui.StageArt
import com.wakgoxo7.sezhuh.core.ui.StatCard
import com.wakgoxo7.sezhuh.domain.model.Attribute
import com.wakgoxo7.sezhuh.domain.model.ClipState
import com.wakgoxo7.sezhuh.domain.model.RoundResult
import com.wakgoxo7.sezhuh.domain.model.formatScore

@Composable
fun GameRoute(
    runId: Int,
    onLeave: () -> Unit,
    onFinished: (RoundResult) -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.factory())
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(runId) {
        gameViewModel.beginPerformance(runId)
    }
    LaunchedEffect(Unit) {
        gameViewModel.results.collect { result -> onFinished(result) }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pauseRound() }
    }

    GameScreen(
        state = state,
        onLeave = onLeave,
        onRecall = gameViewModel::recallLast,
        onSelect = gameViewModel::selectClip,
        onFlip = gameViewModel::flipSelected,
        onHint = gameViewModel::useHint,
        onDrop = gameViewModel::dropClip
    )
}

@Composable
private fun GameScreen(
    state: GameUiState,
    onLeave: () -> Unit,
    onRecall: () -> Unit,
    onSelect: (Int) -> Unit,
    onFlip: () -> Unit,
    onHint: () -> Unit,
    onDrop: () -> Unit
) {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.shakeTick) {
        if (state.shakeTick > 0) {
            shake.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = GameConfig.FUMBLE_SHAKE_MS.toInt()
                    0f at 0
                    -10f at 60
                    10f at 140
                    -6f at 220
                    0f at GameConfig.FUMBLE_SHAKE_MS.toInt()
                }
            )
        }
    }
    val shine = remember { Animatable(0f) }
    LaunchedEffect(state.joinTick) {
        if (state.joinTick > 0) {
            shine.snapTo(0f)
            shine.animateTo(1f, tween(400))
            shine.snapTo(0f)
        }
    }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(state.applause) {
        if (state.applause > GameConfig.APPLAUSE_MIN) {
            pop.animateTo(1.2f, tween(110))
            pop.animateTo(1f, tween(150))
        }
    }
    val shownScore by animateIntAsState(
        targetValue = state.score,
        animationSpec = tween(380),
        label = "scoreCount"
    )

    ScreenScaffold(
        overlay = Brush.verticalGradient(
            listOf(
                Color(0xE60B0B0F),
                Color(0xD614100A),
                Color(0xF20B0B0F)
            )
        )
    ) {
        GameHeader(state = state, onLeave = onLeave, onRecall = onRecall)
        FumbleStrip(state = state)
        ScriptRail(state = state, shine = shine.value)
        CutPanel(
            state = state,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .offset(x = shake.value.dp)
        )
        StatStrip(state = state, shownScore = shownScore, pop = pop.value)
        ControlsBlock(
            state = state,
            onSelect = onSelect,
            onFlip = onFlip,
            onHint = onHint,
            onDrop = onDrop
        )
    }
}

@Composable
private fun GameHeader(state: GameUiState, onLeave: () -> Unit, onRecall: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(StageSurface.copy(alpha = 0.9f))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onLeave, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(R.drawable.icon_home),
                contentDescription = stringResource(R.string.cd_leave_performance),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(actTitle(state.actNumber)),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontSize = 10.sp,
                letterSpacing = 1.8.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(
                    R.string.cut_counter,
                    (state.placed.size + 1).coerceAtMost(state.slots),
                    state.slots
                ),
                style = MaterialTheme.typography.titleMedium,
                color = CandleGold,
                maxLines = 1,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        IconButton(
            onClick = onRecall,
            enabled = state.canRecall,
            modifier = Modifier.size(48.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_recall_clip),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(28.dp)
                    .alpha(if (state.canRecall) 1f else 0.35f)
            )
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(BrassGold.copy(alpha = 0.22f))
    )
}

@Composable
private fun FumbleStrip(state: GameUiState) {
    val left = GameConfig.MAX_FUMBLES - state.fumbles
    val fumbleState = stringResource(R.string.sd_fumbles_left, left, GameConfig.MAX_FUMBLES)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .semantics { stateDescription = fumbleState },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until GameConfig.MAX_FUMBLES) {
            val spent = index >= left
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(14.dp)
                    .alpha(if (spent) 0.22f else 1f)
            )
        }
    }
}

@Composable
private fun ScriptRail(state: GameUiState, shine: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            for (index in 0 until state.slots) {
                val clip = state.placed.getOrNull(index)
                ScriptSlot(
                    index = index + 1,
                    filledArt = clip?.let { StageArt.poseArt(it.effectiveClose.pose) },
                    cueLine = clip?.cueLine,
                    isTarget = clip == null && index == state.placed.size,
                    stateText = stringResource(
                        if (clip == null) R.string.sd_slot_empty else R.string.sd_slot_filled,
                        index + 1
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (shine > 0f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val bandWidth = size.width * 0.28f
                val x = (size.width + bandWidth) * shine - bandWidth
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            CandleGold.copy(alpha = 0.32f),
                            Color.Transparent
                        ),
                        startX = x,
                        endX = x + bandWidth
                    )
                )
            }
        }
    }
}

@Composable
private fun CutPanel(state: GameUiState, modifier: Modifier = Modifier) {
    val selected = state.selectedClip
    GlassWoodCard(modifier = modifier.fillMaxWidth(), radius = 20.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.the_cut),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontSize = 10.sp,
                letterSpacing = 3.6.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StateFrame(
                    caption = stringResource(R.string.frame_last),
                    value = state.seamState,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(30.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(BrassGold.copy(alpha = 0.45f))
                    )
                    Image(
                        painter = painterResource(R.drawable.sprite_5),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(24.dp)
                            .background(StageSurfaceAlt, CircleShape)
                    )
                }
                if (selected != null) {
                    StateFrame(
                        caption = stringResource(R.string.frame_next),
                        value = selected.effectiveOpen,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.pick_a_clip),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            if (selected != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (attribute in ATTRIBUTES) {
                        val matched = !state.mismatches.contains(attribute)
                        ContinuityChip(
                            label = stringResource(StageArt.attributeLabel(attribute)),
                            matched = matched,
                            stateText = stringResource(
                                if (matched) R.string.sd_matched else R.string.sd_missed
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StateFrame(caption: String, value: ClipState, modifier: Modifier = Modifier) {
    PoseFrame(
        caption = caption,
        poseArt = StageArt.poseArt(value.pose),
        poseText = stringResource(StageArt.poseLabel(value.pose)),
        propText = stringResource(StageArt.propLabel(value.prop)),
        markText = stringResource(StageArt.markLabel(value.mark)),
        contentDescription = stringResource(R.string.cd_jester_pose),
        modifier = modifier,
        spriteSize = 58.dp
    )
}

@Composable
private fun StatStrip(state: GameUiState, shownScore: Int, pop: Float) {
    val showApplause = state.applause > GameConfig.APPLAUSE_MIN
    val showScore = state.score > 0
    val showClips = state.cutsJoined > 0
    val visible = listOf(showApplause, showScore, showClips).count { it }
    if (visible < 2) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showApplause) {
            StatCard(
                label = stringResource(R.string.applause),
                value = stringResource(R.string.applause_value, state.applause),
                accent = VelvetCrimson,
                height = 58.dp,
                valueSize = 16,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = pop
                        scaleY = pop
                    }
            )
        }
        if (showScore) {
            StatCard(
                label = stringResource(R.string.score),
                value = formatScore(shownScore),
                accent = CandleGold,
                height = 58.dp,
                valueSize = 16,
                modifier = Modifier.weight(1f)
            )
        }
        if (showClips) {
            StatCard(
                label = stringResource(R.string.clips),
                value = state.cutsJoined.toString(),
                accent = BrassGold,
                height = 58.dp,
                valueSize = 16,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ControlsBlock(
    state: GameUiState,
    onSelect: (Int) -> Unit,
    onFlip: () -> Unit,
    onHint: () -> Unit,
    onDrop: () -> Unit
) {
    val shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(StageSurfaceAlt.copy(alpha = 0.95f), StageSurface.copy(alpha = 0.98f))
                ),
                shape
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BrassGold.copy(alpha = 0.3f))
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 12.dp)
        ) {
            if (state.tray.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.pick_a_clip),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = state.tray, key = { clip -> clip.id }) { clip ->
                        ClipCard(
                            cueLine = clip.cueLine,
                            openArt = StageArt.poseArt(clip.effectiveOpen.pose),
                            closeArt = StageArt.poseArt(clip.effectiveClose.pose),
                            selected = clip.id == state.selectedId,
                            hinted = clip.id == state.hintedId,
                            reversible = clip.reversible,
                            stateText = stringResource(
                                if (clip.id == state.selectedId) {
                                    R.string.sd_clip_selected
                                } else {
                                    R.string.sd_clip_idle
                                }
                            ),
                            onClick = { onSelect(clip.id) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.flip),
                    onClick = onFlip,
                    icon = painterResource(R.drawable.ic_flip),
                    enabled = state.canFlip,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.hint_with_count, state.hintsLeft),
                    onClick = onHint,
                    icon = painterResource(R.drawable.ic_hint),
                    enabled = state.canHint,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.game_hint),
                style = MaterialTheme.typography.labelSmall,
                color = if (state.mismatches.isEmpty()) TextSecondary else FumbleRedText,
                fontSize = 10.sp,
                letterSpacing = 1.1.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            PrimaryButton(
                text = stringResource(R.string.drop_clip),
                onClick = onDrop,
                icon = painterResource(R.drawable.ic_join),
                enabled = !state.isBusy && !state.finished && state.tray.isNotEmpty(),
                height = 58.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }
    }
}

private val ATTRIBUTES = listOf(Attribute.POSE, Attribute.PROP, Attribute.MARK)

private fun actTitle(actNumber: Int): Int = when {
    actNumber <= 1 -> R.string.act_one
    actNumber == 2 -> R.string.act_two
    else -> R.string.act_three
}
