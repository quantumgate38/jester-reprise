package com.wakgoxo7.sezhuh.presentation.rules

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.wakgoxo7.sezhuh.core.theme.InkOnGold
import com.wakgoxo7.sezhuh.core.theme.TextMuted
import com.wakgoxo7.sezhuh.core.theme.TextPrimary
import com.wakgoxo7.sezhuh.core.theme.TextSecondary
import com.wakgoxo7.sezhuh.core.ui.ContinuityChip
import com.wakgoxo7.sezhuh.core.ui.GlassWoodCard
import com.wakgoxo7.sezhuh.core.ui.ScreenScaffold
import com.wakgoxo7.sezhuh.core.ui.SecondaryButton
import com.wakgoxo7.sezhuh.core.ui.StageArt
import com.wakgoxo7.sezhuh.domain.model.Attribute
import com.wakgoxo7.sezhuh.domain.model.RuleStep

@Composable
fun RulesRoute(onMenu: () -> Unit) {
    val rulesViewModel: RulesViewModel = viewModel(factory = ServiceLocator.factory())
    val state by rulesViewModel.state.collectAsStateWithLifecycle()
    RulesPanel(state = state, onMenu = onMenu)
}

@Composable
private fun RulesPanel(state: RulesUiState, onMenu: () -> Unit) {
    ScreenScaffold(
        overlay = Brush.verticalGradient(
            listOf(Color(0xEE0B0B0F), Color(0xCC1E1A14), Color(0xF20B0B0F))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .border(1.dp, BrassGold.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.headlineMedium,
                color = CandleGold,
                fontSize = 23.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (step in state.steps) {
                    RuleCard(step = step, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExampleStrip(
                    title = stringResource(R.string.rules_valid),
                    marks = state.cleanSeam,
                    modifier = Modifier.weight(1f)
                )
                ExampleStrip(
                    title = stringResource(R.string.rules_broken),
                    marks = state.brokenSeam,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RuleCard(step: RuleStep, modifier: Modifier = Modifier) {
    GlassWoodCard(modifier = modifier.fillMaxWidth(), radius = 14.dp, elevation = 6.dp) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(BrassGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = step.order.toString(),
                    color = InkOnGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Image(
                painter = painterResource(StageArt.poseArt(step.pose)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .size(40.dp)
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(ruleTitle(step.order)),
                    style = MaterialTheme.typography.labelSmall,
                    color = CandleGold,
                    fontSize = 12.sp,
                    letterSpacing = 1.4.sp,
                    maxLines = 1
                )
                Text(
                    text = stringResource(ruleBody(step.order)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 3
                )
            }
        }
    }
}

@Composable
private fun ExampleStrip(title: String, marks: List<Boolean>, modifier: Modifier = Modifier) {
    val labels = listOf(Attribute.POSE, Attribute.PROP, Attribute.MARK)
    GlassWoodCard(modifier = modifier, radius = 12.dp, elevation = 4.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (index in labels.indices) {
                    val matched = marks.getOrElse(index) { true }
                    ContinuityChip(
                        label = stringResource(StageArt.attributeLabel(labels[index])),
                        matched = matched,
                        stateText = stringResource(
                            if (matched) R.string.sd_matched else R.string.sd_missed
                        ),
                        height = 30,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun ruleTitle(order: Int): Int = when (order) {
    1 -> R.string.rule_one_title
    2 -> R.string.rule_two_title
    3 -> R.string.rule_three_title
    else -> R.string.rule_four_title
}

private fun ruleBody(order: Int): Int = when (order) {
    1 -> R.string.rule_one_body
    2 -> R.string.rule_two_body
    3 -> R.string.rule_three_body
    else -> R.string.rule_four_body
}
