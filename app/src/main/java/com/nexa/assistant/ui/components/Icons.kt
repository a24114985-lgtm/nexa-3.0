package com.nexa.assistant.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MicIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.08f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.37f, h * 0.10f),
            size = Size(w * 0.26f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.13f)
        )
        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.25f, h * 0.26f),
            size = Size(w * 0.50f, h * 0.44f),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawLine(tint, Offset(w * 0.5f, h * 0.70f), Offset(w * 0.5f, h * 0.86f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.36f, h * 0.88f), Offset(w * 0.64f, h * 0.88f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun StopIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.27f, w * 0.27f),
            size = Size(w * 0.46f, w * 0.46f),
            cornerRadius = CornerRadius(w * 0.08f)
        )
    }
}

/** Little sound-wave bars, used for the "talk" button. */
@Composable
fun WaveIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val heights = listOf(0.25f, 0.55f, 0.8f, 0.55f, 0.25f)
        heights.forEachIndexed { i, f ->
            val x = w * (0.16f + i * 0.17f)
            drawLine(
                tint,
                Offset(x, h * (0.5f - f / 2f)),
                Offset(x, h * (0.5f + f / 2f)),
                strokeWidth = w * 0.09f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun ChatIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.085f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.18f),
            size = Size(w * 0.72f, h * 0.50f),
            cornerRadius = CornerRadius(w * 0.16f),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawLine(tint, Offset(w * 0.34f, h * 0.68f), Offset(w * 0.28f, h * 0.84f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.28f, h * 0.84f), Offset(w * 0.5f, h * 0.68f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawCircle(tint, radius = w * 0.04f, center = Offset(w * 0.34f, h * 0.43f))
        drawCircle(tint, radius = w * 0.04f, center = Offset(w * 0.50f, h * 0.43f))
        drawCircle(tint, radius = w * 0.04f, center = Offset(w * 0.66f, h * 0.43f))
    }
}

@Composable
fun SlidersIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.085f
        val rows = listOf(0.26f to 0.34f, 0.50f to 0.68f, 0.74f to 0.46f)
        rows.forEach { (yf, kf) ->
            drawLine(tint, Offset(w * 0.14f, h * yf), Offset(w * 0.86f, h * yf), strokeWidth = stroke, cap = StrokeCap.Round)
            drawCircle(Color(0xFF05060A), radius = w * 0.10f, center = Offset(w * kf, h * yf))
            drawCircle(tint, radius = w * 0.10f, center = Offset(w * kf, h * yf), style = Stroke(stroke))
        }
    }
}

@Composable
fun ClockIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.085f
        drawCircle(tint, radius = w * 0.34f, center = Offset(w / 2f, h / 2f), style = Stroke(stroke))
        drawLine(tint, Offset(w / 2f, h / 2f), Offset(w / 2f, h * 0.30f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w / 2f, h / 2f), Offset(w * 0.65f, h * 0.58f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun GearIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w / 2f, h / 2f)
        val stroke = w * 0.085f
        drawCircle(tint, radius = w * 0.20f, center = c, style = Stroke(stroke))
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0)
            val dx = Math.cos(a).toFloat()
            val dy = Math.sin(a).toFloat()
            drawLine(
                tint,
                Offset(c.x + dx * w * 0.30f, c.y + dy * w * 0.30f),
                Offset(c.x + dx * w * 0.40f, c.y + dy * w * 0.40f),
                strokeWidth = stroke * 1.25f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun CopyIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 18.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val stroke = w * 0.09f
        drawRoundRect(
            tint, Offset(w * 0.30f, w * 0.30f), Size(w * 0.52f, w * 0.52f),
            CornerRadius(w * 0.08f), style = Stroke(stroke)
        )
        drawRoundRect(
            tint, Offset(w * 0.16f, w * 0.16f), Size(w * 0.52f, w * 0.52f),
            CornerRadius(w * 0.08f), style = Stroke(stroke)
        )
    }
}

@Composable
fun SpeakerIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 18.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val stroke = w * 0.09f
        drawRoundRect(tint, Offset(w * 0.14f, w * 0.38f), Size(w * 0.18f, w * 0.24f), CornerRadius(w * 0.03f))
        drawLine(tint, Offset(w * 0.32f, w * 0.38f), Offset(w * 0.52f, w * 0.20f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.32f, w * 0.62f), Offset(w * 0.52f, w * 0.80f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.52f, w * 0.20f), Offset(w * 0.52f, w * 0.80f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawArc(
            tint, -45f, 90f, false, Offset(w * 0.46f, w * 0.30f), Size(w * 0.40f, w * 0.40f),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun ListIcon(modifier: Modifier = Modifier, tint: Color = Color.White, iconSize: Dp = 24.dp) {
    Canvas(modifier.size(iconSize)) {
        val w = this.size.width
        val stroke = w * 0.085f
        listOf(0.28f, 0.50f, 0.72f).forEach { y ->
            drawCircle(tint, radius = w * 0.045f, center = Offset(w * 0.20f, w * y))
            drawLine(tint, Offset(w * 0.34f, w * y), Offset(w * 0.84f, w * y), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}

/** Clean line icons for the Control Center tiles. */
@Composable
fun Glyph(name: String, tint: Color, glyphSize: Dp = 26.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(glyphSize)) {
        val w = this.size.width
        val sw = w * 0.085f
        val st = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (name) {
            "torch" -> {
                val head = Path().apply {
                    moveTo(w * 0.30f, w * 0.10f); lineTo(w * 0.70f, w * 0.10f)
                    lineTo(w * 0.62f, w * 0.40f); lineTo(w * 0.38f, w * 0.40f); close()
                }
                drawPath(head, tint, style = st)
                drawRoundRect(tint, Offset(w * 0.38f, w * 0.40f), Size(w * 0.24f, w * 0.50f), CornerRadius(w * 0.06f), style = st)
                drawLine(tint, Offset(w * 0.5f, w * 0.52f), Offset(w * 0.5f, w * 0.62f), strokeWidth = sw, cap = StrokeCap.Round)
            }
            "shot" -> {
                val m = w * 0.16f
                val a = w * 0.24f
                listOf(
                    Triple(Offset(m, m), Offset(m + a, m), Offset(m, m + a)),
                    Triple(Offset(w - m, m), Offset(w - m - a, m), Offset(w - m, m + a)),
                    Triple(Offset(m, w - m), Offset(m + a, w - m), Offset(m, w - m - a)),
                    Triple(Offset(w - m, w - m), Offset(w - m - a, w - m), Offset(w - m, w - m - a))
                ).forEach { (c, h, v) ->
                    drawLine(tint, c, h, strokeWidth = sw, cap = StrokeCap.Round)
                    drawLine(tint, c, v, strokeWidth = sw, cap = StrokeCap.Round)
                }
                drawCircle(tint, radius = w * 0.07f, center = Offset(w / 2f, w / 2f))
            }
            "lock" -> {
                drawArc(tint, 180f, 180f, false, Offset(w * 0.32f, w * 0.14f), Size(w * 0.36f, w * 0.36f), style = st)
                drawLine(tint, Offset(w * 0.32f, w * 0.32f), Offset(w * 0.32f, w * 0.46f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.68f, w * 0.32f), Offset(w * 0.68f, w * 0.46f), strokeWidth = sw, cap = StrokeCap.Round)
                drawRoundRect(tint, Offset(w * 0.22f, w * 0.46f), Size(w * 0.56f, w * 0.40f), CornerRadius(w * 0.08f), style = st)
                drawCircle(tint, radius = w * 0.05f, center = Offset(w * 0.5f, w * 0.64f))
            }
            "bell" -> {
                drawArc(tint, 180f, 180f, false, Offset(w * 0.28f, w * 0.16f), Size(w * 0.44f, w * 0.44f), style = st)
                drawLine(tint, Offset(w * 0.28f, w * 0.38f), Offset(w * 0.20f, w * 0.68f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, w * 0.38f), Offset(w * 0.80f, w * 0.68f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.20f, w * 0.68f), Offset(w * 0.80f, w * 0.68f), strokeWidth = sw, cap = StrokeCap.Round)
                drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.5f, w * 0.82f))
            }
            "bolt" -> {
                val bolt = Path().apply {
                    moveTo(w * 0.58f, w * 0.08f); lineTo(w * 0.26f, w * 0.56f); lineTo(w * 0.48f, w * 0.56f)
                    lineTo(w * 0.40f, w * 0.92f); lineTo(w * 0.76f, w * 0.40f); lineTo(w * 0.54f, w * 0.40f); close()
                }
                drawPath(bolt, tint)
            }
            "home" -> {
                val roof = Path().apply {
                    moveTo(w * 0.12f, w * 0.48f); lineTo(w * 0.5f, w * 0.14f); lineTo(w * 0.88f, w * 0.48f)
                }
                drawPath(roof, tint, style = st)
                val body = Path().apply {
                    moveTo(w * 0.24f, w * 0.42f); lineTo(w * 0.24f, w * 0.84f)
                    lineTo(w * 0.76f, w * 0.84f); lineTo(w * 0.76f, w * 0.42f)
                }
                drawPath(body, tint, style = st)
            }
            "back" -> {
                val chev = Path().apply {
                    moveTo(w * 0.62f, w * 0.20f); lineTo(w * 0.32f, w * 0.50f); lineTo(w * 0.62f, w * 0.80f)
                }
                drawPath(chev, tint, style = st)
            }
            "recents" -> {
                drawRoundRect(tint, Offset(w * 0.30f, w * 0.16f), Size(w * 0.48f, w * 0.48f), CornerRadius(w * 0.08f), style = st)
                drawRoundRect(tint, Offset(w * 0.20f, w * 0.34f), Size(w * 0.48f, w * 0.48f), CornerRadius(w * 0.08f), style = st)
            }
            "camera" -> {
                drawRoundRect(tint, Offset(w * 0.12f, w * 0.28f), Size(w * 0.76f, w * 0.54f), CornerRadius(w * 0.10f), style = st)
                drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.5f, w * 0.55f), style = st)
                drawLine(tint, Offset(w * 0.38f, w * 0.20f), Offset(w * 0.62f, w * 0.20f), strokeWidth = sw, cap = StrokeCap.Round)
            }
            else -> drawCircle(tint, radius = w * 0.3f, style = st)
        }
    }
}
