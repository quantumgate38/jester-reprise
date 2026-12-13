package com.wakgoxo7.sezhuh.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wakgoxo7.sezhuh.core.theme.BackdropBlack
import com.wakgoxo7.sezhuh.core.theme.BrassGold
import com.wakgoxo7.sezhuh.core.theme.CandleGold
import com.wakgoxo7.sezhuh.core.theme.LacquerWood
import com.wakgoxo7.sezhuh.core.theme.TextMuted
import com.wakgoxo7.sezhuh.core.theme.TextPrimary

@Composable
fun PoseFrame(
    caption: String,
    poseArt: Int,
    poseText: String,
    propText: String,
    markText: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    spriteSize: Dp = 62.dp,
    accent: Color = BrassGold
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(listOf(LacquerWood, BackdropBlack)),
                shape
            )
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val notch = 4.dp.toPx()
            val gap = 10.dp.toPx()
            var y = gap
            while (y < size.height - notch) {
                drawRect(
                    color = Color.Black.copy(alpha = 0.55f),
                    topLeft = androidx.compose.ui.geometry.Offset(2f, y),
                    size = androidx.compose.ui.geometry.Size(notch, notch)
                )
                y += gap
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontSize = 9.sp,
                letterSpacing = 1.8.sp,
                maxLines = 1
            )
            Image(
                painter = painterResource(poseArt),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(spriteSize)
            )
            Text(
                text = poseText,
                style = MaterialTheme.typography.labelSmall,
                color = CandleGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = propText,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                maxLines = 1
            )
            Text(
                text = markText,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                maxLines = 1
            )
        }
    }
}
