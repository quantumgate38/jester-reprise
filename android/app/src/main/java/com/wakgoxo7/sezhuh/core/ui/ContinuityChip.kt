package com.wakgoxo7.sezhuh.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wakgoxo7.sezhuh.R
import com.wakgoxo7.sezhuh.core.theme.BrassGold
import com.wakgoxo7.sezhuh.core.theme.CandleGold
import com.wakgoxo7.sezhuh.core.theme.FumbleRed
import com.wakgoxo7.sezhuh.core.theme.FumbleRedText
import com.wakgoxo7.sezhuh.core.theme.LacquerWood

@Composable
fun ContinuityChip(
    label: String,
    matched: Boolean,
    stateText: String,
    modifier: Modifier = Modifier,
    height: Int = 38
) {
    val borderColor by animateColorAsState(
        targetValue = if (matched) BrassGold else FumbleRed,
        animationSpec = tween(180),
        label = "chipBorder"
    )
    val contentColor = if (matched) CandleGold else FumbleRedText
    val fill = if (matched) LacquerWood else FumbleRed.copy(alpha = 0.16f)
    val shape = RoundedCornerShape(19.dp)
    Row(
        modifier = modifier
            .height(height.dp)
            .background(fill, shape)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 8.dp)
            .semantics { stateDescription = stateText },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(
                if (matched) R.drawable.ic_check else R.drawable.ic_close
            ),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            maxLines = 1
        )
    }
}
