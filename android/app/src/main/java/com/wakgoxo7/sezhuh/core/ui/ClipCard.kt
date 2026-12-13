package com.wakgoxo7.sezhuh.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wakgoxo7.sezhuh.R
import com.wakgoxo7.sezhuh.core.theme.BackdropBlack
import com.wakgoxo7.sezhuh.core.theme.BrassGold
import com.wakgoxo7.sezhuh.core.theme.CandleGold
import com.wakgoxo7.sezhuh.core.theme.InkOnGold
import com.wakgoxo7.sezhuh.core.theme.LacquerWood
import com.wakgoxo7.sezhuh.core.theme.StageSurface
import com.wakgoxo7.sezhuh.core.theme.TextPrimary

@Composable
fun ClipCard(
    cueLine: String,
    openArt: Int,
    closeArt: Int,
    selected: Boolean,
    hinted: Boolean,
    reversible: Boolean,
    stateText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 520f),
        label = "clipScale"
    )
    val borderColor = when {
        selected -> CandleGold
        hinted -> BrassGold
        else -> BrassGold.copy(alpha = 0.26f)
    }
    val borderWidth = if (selected || hinted) 2.dp else 1.dp
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .width(114.dp)
            .height(112.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(if (selected) 10.dp else 4.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .background(
                Brush.verticalGradient(
                    if (selected) listOf(LacquerWood, StageSurface) else listOf(StageSurface, BackdropBlack)
                ),
                shape
            )
            .border(borderWidth, borderColor, shape)
            .clickable(onClick = onClick)
            .semantics { stateDescription = stateText }
            .padding(horizontal = 8.dp, vertical = 7.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(openArt),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(38.dp)
                )
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .height(2.dp)
                        .background(BrassGold.copy(alpha = 0.6f))
                )
                Image(
                    painter = painterResource(closeArt),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(30.dp)
                        .graphicsLayer { alpha = 0.6f }
                )
            }
            Text(
                text = cueLine,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.6.sp,
                maxLines = 3,
                modifier = Modifier.padding(top = 5.dp)
            )
        }
        if (reversible) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(BrassGold, RoundedCornerShape(7.dp))
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_flip),
                    contentDescription = null,
                    tint = InkOnGold,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}
