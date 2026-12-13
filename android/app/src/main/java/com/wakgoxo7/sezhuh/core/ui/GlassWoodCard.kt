package com.wakgoxo7.sezhuh.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wakgoxo7.sezhuh.core.theme.BrassGold
import com.wakgoxo7.sezhuh.core.theme.CandleGold
import com.wakgoxo7.sezhuh.core.theme.LacquerWood
import com.wakgoxo7.sezhuh.core.theme.StageSurface
import com.wakgoxo7.sezhuh.core.theme.StageSurfaceAlt

@Composable
fun GlassWoodCard(
    modifier: Modifier = Modifier,
    radius: Dp = 18.dp,
    borderColor: Color = BrassGold.copy(alpha = 0.32f),
    elevation: Dp = 12.dp,
    warm: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    val fill = if (warm) {
        Brush.verticalGradient(listOf(LacquerWood, StageSurface))
    } else {
        Brush.verticalGradient(listOf(StageSurfaceAlt, StageSurface))
    }
    Box(
        modifier = modifier
            .shadow(elevation, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(fill)
            .border(1.dp, borderColor, shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val step = 7.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.08f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            drawLine(
                color = CandleGold.copy(alpha = 0.16f),
                start = Offset(0f, 1.5f),
                end = Offset(size.width, 1.5f),
                strokeWidth = 2f
            )
            drawLine(
                color = Color.Black.copy(alpha = 0.45f),
                start = Offset(0f, size.height - 1.5f),
                end = Offset(size.width, size.height - 1.5f),
                strokeWidth = 2f
            )
        }
        content()
    }
}
