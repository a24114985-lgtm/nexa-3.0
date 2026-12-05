package com.nexa.assistant.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.nexa.assistant.ui.theme.LocalAnimations
import com.nexa.assistant.ui.theme.LocalPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Particle(val x: Float, val y: Float, val r: Float, val cycles: Int, val phase: Float)

/** Slowly moving glow, a faint grid, a scan line and floating particles behind every screen. */
@Composable
fun FuturisticBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    val cs = MaterialTheme.colorScheme
    val animate = LocalAnimations.current
    val particles = remember {
        val rnd = Random(7)
        List(34) {
            Particle(rnd.nextFloat(), rnd.nextFloat(), 0.8f + rnd.nextFloat() * 1.8f, 1 + rnd.nextInt(2), rnd.nextFloat())
        }
    }
    val transition = rememberInfiniteTransition(label = "bg")
    val phaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(32000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val dark = cs.background.red < 0.5f

    Box(modifier.fillMaxSize().background(cs.background)) {
        Canvas(Modifier.fillMaxSize()) {
            val t = if (animate) phaseState.value else 0.15f
            val w = size.width
            val h = size.height
            val glowAlpha = if (dark) 0.22f else 0.12f

            fun blob(color: Color, offset: Float, radiusFrac: Float, cx: Float, cy: Float, amp: Float) {
                val ang = (2.0 * PI * (t + offset)).toFloat()
                val c = Offset(w * (cx + amp * cos(ang)), h * (cy + amp * sin(ang)))
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(color.copy(alpha = glowAlpha), Color.Transparent),
                        center = c,
                        radius = w * radiusFrac
                    ),
                    radius = w * radiusFrac,
                    center = c
                )
            }
            blob(p.a, 0.0f, 0.75f, 0.15f, 0.18f, 0.10f)
            blob(p.b, 0.33f, 0.80f, 0.90f, 0.55f, 0.12f)
            blob(p.c, 0.66f, 0.70f, 0.30f, 0.95f, 0.10f)

            // faint grid
            val step = 56.dp.toPx()
            val gridColor = (if (dark) Color.White else Color.Black).copy(alpha = if (dark) 0.035f else 0.04f)
            var x = 0f
            while (x < w) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }

            // scan line
            val sy = h * t
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, p.a.copy(alpha = if (dark) 0.10f else 0.06f), Color.Transparent),
                    startY = sy - 70.dp.toPx(),
                    endY = sy + 70.dp.toPx()
                ),
                topLeft = Offset(0f, sy - 70.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(w, 140.dp.toPx())
            )

            // particles
            particles.forEach { q ->
                val px = w * (q.x + 0.025f * sin((2.0 * PI * (t * q.cycles + q.phase)).toFloat()))
                val py = h * (((q.y - t * q.cycles) % 1f + 1f) % 1f)
                drawCircle(
                    color = (if (q.cycles == 1) p.a else p.b).copy(alpha = if (dark) 0.55f else 0.35f),
                    radius = q.r.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }
        content()
    }
}

/** Frosted-glass surface with a soft glowing edge. */
@Composable
fun Modifier.glass(shape: Shape = RoundedCornerShape(22.dp), strong: Boolean = false): Modifier {
    val p = LocalPalette.current
    val cs = MaterialTheme.colorScheme
    val dark = cs.background.red < 0.5f
    val fill = cs.surface.copy(alpha = if (strong) 0.82f else if (dark) 0.58f else 0.78f)
    return this
        .clip(shape)
        .background(fill)
        .border(
            1.dp,
            Brush.linearGradient(listOf(p.a.copy(alpha = 0.55f), p.b.copy(alpha = 0.18f), p.a.copy(alpha = 0.08f))),
            shape
        )
}
