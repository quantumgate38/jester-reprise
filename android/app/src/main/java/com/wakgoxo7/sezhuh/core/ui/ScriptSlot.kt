package com.wakgoxo7.sezhuh.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wakgoxo7.sezhuh.core.theme.BrassGold
import com.wakgoxo7.sezhuh.core.theme.CandleGold
import com.wakgoxo7.sezhuh.core.theme.LacquerWood
import com.wakgoxo7.sezhuh.core.theme.StageSurface
import com.wakgoxo7.sezhuh.core.theme.TextMuted
import com.wakgoxo7.sezhuh.core.theme.TextSecondary

@Composable
fun ScriptSlot(
    index: Int,
    filledArt: Int?,
    cueLine: String?,
    isTarget: Boolean,
    stateText: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val targetColor by animateColorAsState(
        targetValue = if (isTarget) CandleGold else BrassGold.copy(alpha = 0.3f),
        animationSpec = tween(260),
        label = "slotBorder"
    )
    Box(
        modifier = modifier
            .height(88.dp)
            .semantics { stateDescription = stateText },
        contentAlignment = Alignment.Center
    ) {
        if (filledArt != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(LacquerWood, StageSurface)), shape)
                    .border(1.dp, BrassGold.copy(alpha = 0.55f), shape)
                    .padding(4.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(filledArt),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(38.dp)
                    )
                    if (cueLine != null) {
                        Text(
                            text = cueLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 7.sp,
                            lineHeight = 9.sp,
                            letterSpacing = 0.2.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(BrassGold)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f), shape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = targetColor,
                        style = Stroke(
                            width = 1.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(11f, 9f))
                        ),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                }
                Text(
                    text = index.toString(),
                    color = if (isTarget) CandleGold else TextMuted,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
