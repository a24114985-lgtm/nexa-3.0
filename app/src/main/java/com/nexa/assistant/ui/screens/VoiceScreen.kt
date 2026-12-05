package com.nexa.assistant.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.assistant.MainViewModel
import com.nexa.assistant.agent.Access
import com.nexa.assistant.ui.components.NeonButton
import com.nexa.assistant.ui.components.NexaLogo
import com.nexa.assistant.ui.components.ScreenHeader
import com.nexa.assistant.ui.components.glass
import com.nexa.assistant.ui.theme.LocalPalette
import com.nexa.assistant.voice.VoiceController
import kotlin.math.abs
import kotlin.math.sin

/** Hands-free "talk mode": listen, think, act, speak, listen again - like a live conversation. */
@Composable
fun VoiceScreen(vm: MainViewModel) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val state by vm.voice.state.collectAsStateWithLifecycle()
    val partial by vm.voice.partial.collectAsStateWithLifecycle()
    val level by vm.voice.level.collectAsStateWithLifecycle()
    val error by vm.voice.error.collectAsStateWithLifecycle()
    val talk by vm.talkMode.collectAsStateWithLifecycle()
    val sending by vm.sending.collectAsStateWithLifecycle()
    val mic by vm.micMode.collectAsStateWithLifecycle()
    val messages by vm.messages.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) vm.startTalk()
    }
    fun begin() {
        if (Access.hasMic(ctx)) vm.startTalk() else micLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
    }

    LaunchedEffect(Unit) { begin() }
    DisposableEffect(Unit) { onDispose { vm.e.leaveVoiceScreen() } }

    val lastUserIndex = messages.indexOfLast { it.isUser }
    val recent = if (lastUserIndex >= 0) messages.drop(lastUserIndex + 1) else emptyList()
    val actions = recent.filter { it.isAction }.takeLast(4)
    val reply = messages.lastOrNull { !it.isUser && !it.isAction && !it.isError }?.text.orEmpty()
    val listening = state == VoiceController.State.LISTENING && mic != "wake"
    val speaking = state == VoiceController.State.SPEAKING

    val label = when {
        sending -> "Working on it…"
        listening -> "Listening…"
        speaking -> "Speaking…  (tap the orb to interrupt)"
        talk -> "Ready"
        mic == "wake" -> "Say \"Hey ${settings.assistantName}\" or tap the orb"
        else -> "Tap the orb to start talking"
    }

    val boost = if (listening) level else if (speaking) 0.55f else if (sending) 0.3f else 0f
    val scale by animateFloatAsState(1f + boost * 0.20f, tween(140), label = "orb")
    val glow by animateFloatAsState(if (listening || speaking || sending) 1f else 0.4f, tween(400), label = "glow")

    val t = rememberInfiniteTransition(label = "wave")
    val wavePhase = t.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "wavePhase"
    )

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenHeader("Talk with ${settings.assistantName}")
        Spacer(Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = p.a, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(14.dp))

        Box(
            Modifier
                .size(250.dp)
                .clickable {
                    if (!talk) {
                        begin()
                    } else if (speaking) {
                        vm.voice.stopSpeaking()
                        vm.startTalk()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension / 2f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(p.a.copy(alpha = 0.34f * glow), p.b.copy(alpha = 0.16f * glow), Color.Transparent),
                        center = c,
                        radius = r
                    ),
                    radius = r
                )
                // rings that breathe with your voice
                for (i in 1..3) {
                    val rr = r * (0.58f + 0.12f * i + 0.10f * boost * i)
                    drawCircle(
                        color = (if (i % 2 == 0) p.b else p.a).copy(alpha = 0.16f * glow / i),
                        radius = rr,
                        center = c,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(2f)
                    )
                }
            }
            NexaLogo(
                logoSize = 150.dp,
                animated = listening || speaking || sending,
                modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale)
            )
        }

        Spacer(Modifier.height(8.dp))
        // live sound bars
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(36.dp)
        ) {
            val bars = 21
            val gap = size.width / (bars + 1)
            val active = if (listening) level else if (speaking) 0.6f else if (sending) 0.25f else 0.05f
            for (i in 0 until bars) {
                val shape = 0.35f + 0.65f * abs(sin(i * 0.55f + wavePhase.value))
                val hgt = (size.height * (0.12f + 0.88f * active * shape)).coerceAtLeast(3f)
                val x = gap * (i + 1)
                drawLine(
                    brush = Brush.verticalGradient(listOf(p.a, p.b)),
                    start = Offset(x, size.height / 2f - hgt / 2f),
                    end = Offset(x, size.height / 2f + hgt / 2f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        if (partial.isNotBlank()) {
            Text(
                partial,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (error != null) {
            Text(
                error.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (actions.isNotEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                actions.forEach { a ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .glass(RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .background(if (a.ok) p.a else MaterialTheme.colorScheme.error, CircleShape)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(a.text, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = 10.dp)
        ) {
            if (reply.isNotBlank() && partial.isBlank()) {
                Text(
                    reply,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (talk) {
                NeonButton(
                    "End conversation",
                    onClick = {
                        vm.stopAgent()
                        vm.stopTalk()
                    },
                    danger = true,
                    modifier = Modifier.weight(1f)
                )
            } else {
                NeonButton("Start talking", onClick = { begin() }, modifier = Modifier.weight(1f))
            }
        }
    }
}
