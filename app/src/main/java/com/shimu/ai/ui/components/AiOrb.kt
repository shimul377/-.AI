package com.shimu.ai.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shimu.ai.ui.theme.Blue
import com.shimu.ai.ui.theme.Purple

@Composable
fun AiOrb(size: Dp = 180.dp) {
    val t = rememberInfiniteTransition(label = "orb")
    val pulse by t.animateFloat(
        0.9f, 1.1f,
        infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Canvas(Modifier.size(size)) {
        val c = Offset(this.size.width / 2, this.size.height / 2)
        val r = this.size.minDimension / 2
        drawCircle(Brush.radialGradient(listOf(Purple.copy(alpha = 0.35f), Color.Transparent), c, r), radius = r, center = c)
        drawCircle(Brush.radialGradient(listOf(Blue, Purple, Color(0xFF1E1B4B)), c, r * 0.6f * pulse), radius = r * 0.6f * pulse, center = c)
    }
}
