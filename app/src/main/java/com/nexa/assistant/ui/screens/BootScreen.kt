package com.nexa.assistant.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexa.assistant.ui.components.FuturisticBackground
import com.nexa.assistant.ui.components.NexaLogo
import com.nexa.assistant.ui.theme.LocalPalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val BOOT_LINES = listOf(
    "Initializing neural core",
    "Calibrating voice engine",
    "Linking device controls",
    "Mapping screen interface",
    "Securing channel",
    "NEXA ONLINE"
)

/** The "system start" sequence shown every time the app opens: a rotating HUD around the logo and a boot log. */
@Composable
fun BootScreen(onDone: () -> Unit) {
    val p = LocalPalette.current
    var shown by remember { mutableIntStateOf(0) }
    val logoIn = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    val t = rememberInfiniteTransition(label = "hud")
    val spin = t.animateFloat(0f, 360f, infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart), label = "spin")
    val spinBack = t.animateFloat(360f, 0f, infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart), label = "spinBack")
    val sweep = t.animateFloat(0f, 360f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "sweep")
    val pulse = t.animateFloat(0f, 1f, infiniteRepeatable(tween(1700, easing = LinearEasing), RepeatMode.Restart), label = "pulse")

    LaunchedEffect(Unit) { logoIn.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(2900, easing = LinearEasing)) }
    LaunchedEffect(Unit) {
        for (i in BOOT_LINES.indices) {
            delay(440)
            shown = i + 1
        }
        delay(450)
        onDone()
    }

    FuturisticBackground {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(Modifier.size(310.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = this.size.minDimension
                    val c = Offset(w / 2f, w / 2f)
                    val vis = logoIn.value

                    // radar sweep
                    rotate(sweep.value, pivot = c) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(Color.Transparent, Color.Transparent, p.a.copy(alpha = 0.32f * vis)),
                                center = c
                            ),
                            radius = w * 0.40f,
                            center = c
                        )
                    }
                    // expanding pulse
                    drawCircle(
                        color = p.a.copy(alpha = (1f - pulse.value) * 0.45f * vis),
                        radius = w * (0.26f + 0.22f * pulse.value),
                        center = c,
                        style = Stroke(w * 0.006f)
                    )
                    // tick ring
                    rotate(spin.value * 0.4f, pivot = c) {
                        for (i in 0 until 72) {
                            val a = (2.0 * PI * i / 72).toFloat()
                            val major = i % 6 == 0
                            val r1 = w * (if (major) 0.465f else 0.480f)
                            val r2 = w * 0.495f
                            drawLine(
                                color = (if (major) p.a else p.b).copy(alpha = (if (major) 0.9f else 0.45f) * vis),
                                start = Offset(c.x + r1 * cos(a), c.y + r1 * sin(a)),
                                end = Offset(c.x + r2 * cos(a), c.y + r2 * sin(a)),
                                strokeWidth = if (major) 3f else 1.5f
                            )
                        }
                    }
                    // rotating arc segments
                    val ringTop = Offset(c.x - w * 0.44f, c.y - w * 0.44f)
                    rotate(spin.value, pivot = c) {
                        for (i in 0 until 3) {
                            drawArc(
                                color = p.a.copy(alpha = 0.85f * vis),
                                startAngle = i * 120f,
                                sweepAngle = 62f,
                                useCenter = false,
                                topLeft = ringTop,
                                size = Size(w * 0.88f, w * 0.88f),
                                style = Stroke(w * 0.012f, cap = StrokeCap.Round)
                            )
                        }
                    }
                    val ring2 = Offset(c.x - w * 0.385f, c.y - w * 0.385f)
                    rotate(spinBack.value, pivot = c) {
                        for (i in 0 until 2) {
                            drawArc(
                                color = p.b.copy(alpha = 0.85f * vis),
                                startAngle = i * 180f + 20f,
                                sweepAngle = 48f,
                                useCenter = false,
                                topLeft = ring2,
                                size = Size(w * 0.77f, w * 0.77f),
                                style = Stroke(w * 0.010f, cap = StrokeCap.Round)
                            )
                        }
                    }
                    // progress arc
                    drawArc(
                        brush = Brush.sweepGradient(listOf(p.a, p.b, p.a), center = c),
                        startAngle = -90f,
                        sweepAngle = 360f * progress.value,
                        useCenter = false,
                        topLeft = Offset(c.x - w * 0.42f, c.y - w * 0.42f),
                        size = Size(w * 0.84f, w * 0.84f),
                        style = Stroke(w * 0.016f, cap = StrokeCap.Round)
                    )
                }
                NexaLogo(
                    logoSize = 168.dp,
                    animated = true,
                    glow = false,
                    modifier = Modifier.graphicsLayer {
                        alpha = logoIn.value
                        scaleX = 0.6f + 0.4f * logoIn.value
                        scaleY = 0.6f + 0.4f * logoIn.value
                    }
                )
            }

            Text(
                "N E X A",
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = p.a,
                modifier = Modifier.alpha(logoIn.value)
            )
            Text(
                "SYSTEM CHECK  ${(progress.value * 100).toInt()}%",
                fontSize = 12.sp,
                letterSpacing = 4.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alpha(logoIn.value)
            )
            Spacer(Modifier.height(22.dp))
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                BOOT_LINES.forEachIndexed { i, line ->
                    if (i < shown) {
                        val last = i == BOOT_LINES.lastIndex
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (last) "▸ " else "✓ ",
                                color = if (last) p.b else p.a,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                            Text(
                                line + if (last) "" else " …",
                                color = if (last) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                fontWeight = if (last) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = p.a,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
