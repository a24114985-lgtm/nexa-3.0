package com.nexa.assistant.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.nexa.assistant.R
import com.nexa.assistant.ui.theme.LocalAnimations
import com.nexa.assistant.ui.theme.LocalPalette

/** The Nexa logo with a glowing, slowly rotating energy frame around it when [animated] is true. */
@Composable
fun NexaLogo(logoSize: Dp, modifier: Modifier = Modifier, animated: Boolean = false, glow: Boolean = true) {
    val p = LocalPalette.current
    val live = animated && LocalAnimations.current
    val transition = rememberInfiniteTransition(label = "logo")
    val spin = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "spin"
    )
    val pulse = transition.animateFloat(
        initialValue = 0.965f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(modifier.size(logoSize), contentAlignment = Alignment.Center) {
        if (glow) {
            Canvas(Modifier.fillMaxSize()) {
                val w = this.size.minDimension
                val c = Offset(w / 2f, w / 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(p.a.copy(alpha = if (live) 0.32f else 0.18f), p.b.copy(alpha = 0.10f), Color.Transparent),
                        center = c,
                        radius = w / 2f
                    ),
                    radius = w / 2f
                )
                val frame = w * 0.80f
                val tl = Offset((w - frame) / 2f, (w - frame) / 2f)
                rotate(if (live) spin.value else 40f, pivot = c) {
                    drawRoundRect(
                        brush = Brush.sweepGradient(
                            listOf(Color.Transparent, p.a, p.b, Color.Transparent, Color.Transparent),
                            center = c
                        ),
                        topLeft = tl,
                        size = Size(frame, frame),
                        cornerRadius = CornerRadius(frame * 0.24f),
                        style = Stroke(w * 0.022f)
                    )
                }
            }
        }
        Image(
            painter = painterResource(R.drawable.nexa_logo),
            contentDescription = "Nexa",
            modifier = Modifier
                .fillMaxSize(if (glow) 0.74f else 1f)
                .graphicsLayer {
                    val s = if (live) pulse.value else 1f
                    scaleX = s
                    scaleY = s
                }
        )
    }
}
