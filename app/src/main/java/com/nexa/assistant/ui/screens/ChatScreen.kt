package com.nexa.assistant.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.assistant.MainViewModel
import com.nexa.assistant.agent.Access
import com.nexa.assistant.data.ChatMessage
import com.nexa.assistant.ui.components.CopyIcon
import com.nexa.assistant.ui.components.ListIcon
import com.nexa.assistant.ui.components.MicIcon
import com.nexa.assistant.ui.components.NexaLogo
import com.nexa.assistant.ui.components.SpeakerIcon
import com.nexa.assistant.ui.components.StopIcon
import com.nexa.assistant.ui.components.accentBrush
import com.nexa.assistant.ui.components.glass
import com.nexa.assistant.ui.theme.LocalHaptics
import com.nexa.assistant.ui.theme.LocalPalette
import com.nexa.assistant.voice.VoiceController
import java.text.DateFormat
import java.util.Date

@Composable
fun ChatScreen(vm: MainViewModel, onNavigate: (String) -> Unit) {
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val hapticsOn = LocalHaptics.current
    val messages by vm.messages.collectAsStateWithLifecycle()
    val sending by vm.sending.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val voiceState by vm.voice.state.collectAsStateWithLifecycle()
    val partial by vm.voice.partial.collectAsStateWithLifecycle()
    val voiceError by vm.voice.error.collectAsStateWithLifecycle()
    val mic by vm.micMode.collectAsStateWithLifecycle()
    val chats by vm.e.chats.collectAsStateWithLifecycle()
    val curId by vm.e.currentChatId.collectAsStateWithLifecycle()
    val listeningNow = voiceState == VoiceController.State.LISTENING && mic != "wake"
    var input by rememberSaveable { mutableStateOf("") }
    var askClear by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) vm.listenOnce()
    }

    LaunchedEffect(messages.size, sending) {
        val count = messages.size + if (sending) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    Column(Modifier.fillMaxSize()) {
        ChatTopBar(
            name = settings.assistantName,
            subtitle = when {
                sending -> "thinking…"
                mic == "wake" -> "waiting for \"Hey ${settings.assistantName}\""
                else -> chats.firstOrNull { it.id == curId }?.title ?: settings.model
            },
            busy = sending,
            waiting = mic == "wake",
            onChats = { onNavigate("chats") },
            onNew = { vm.e.newChat() },
            onClear = { if (messages.isNotEmpty()) askClear = true }
        )

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty()) {
                EmptyState(
                    name = settings.assistantName,
                    userName = settings.userName,
                    onPick = { vm.send(it) }
                )
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(messages, key = { it.id }) { m ->
                        if (m.isAction) ActionChip(m) else MessageBubble(m, onSpeak = { vm.speakText(it) })
                    }
                    if (sending) {
                        item(key = "typing") { TypingBubble() }
                    }
                }
            }
        }

        if (settings.keys.isEmpty()) {
            InfoBanner("Add a Gemini API key to start chatting", "Add key") { onNavigate("keys") }
        } else if (settings.caps.isEmpty()) {
            InfoBanner("Let Nexa control your phone: choose what it may do", "Open") { onNavigate("permissions") }
        }
        if (voiceError != null) {
            InfoBanner(voiceError.orEmpty(), "OK") { vm.voice.clearError() }
        }
        if (listeningNow) {
            Text(
                if (partial.isBlank()) "Listening…" else partial,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
            )
        }
        InputBar(
            name = settings.assistantName,
            value = input,
            sending = sending,
            listening = listeningNow,
            onValueChange = { input = it },
            onSend = {
                if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                vm.send(input)
                input = ""
            },
            onStop = { vm.stopAgent() },
            onMic = {
                if (listeningNow) {
                    vm.voice.stopListening()
                } else if (Access.hasMic(ctx)) {
                    vm.listenOnce()
                } else {
                    micLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                }
            }
        )
    }

    if (askClear) {
        AlertDialog(
            onDismissRequest = { askClear = false },
            title = { Text("Clear chat?") },
            text = { Text("This removes the conversation from this phone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearChat()
                    askClear = false
                }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { askClear = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ChatTopBar(
    name: String,
    subtitle: String,
    busy: Boolean,
    waiting: Boolean,
    onChats: () -> Unit,
    onNew: () -> Unit,
    onClear: () -> Unit
) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .glass(RoundedCornerShape(22.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NexaLogo(logoSize = 44.dp, animated = busy || waiting)
        Spacer(Modifier.size(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(7.dp)
                        .background(if (busy) p.b else if (waiting) p.a else Color(0xFF34D399), CircleShape)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (busy || waiting) p.a else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        IconButton(onClick = onChats) { ListIcon(tint = MaterialTheme.colorScheme.onSurface, iconSize = 22.dp) }
        IconButton(onClick = onNew) { Icon(Icons.Default.Add, contentDescription = "New chat") }
        IconButton(onClick = onClear) { Icon(Icons.Default.Delete, contentDescription = "Clear chat") }
    }
}

@Composable
private fun EmptyState(name: String, userName: String, onPick: (String) -> Unit) {
    val suggestions = listOf(
        "What can you do on my phone?",
        "Set an alarm for 7 am",
        "Open YouTube and search for lo-fi music",
        "What's on my screen right now?"
    )
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        NexaLogo(logoSize = 150.dp, animated = true)
        Spacer(Modifier.height(14.dp))
        Text(
            if (userName.isNotBlank()) "Hi $userName!" else "Hello!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "I'm $name. Tell me what to do.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))
        suggestions.forEach { s ->
            Box(
                Modifier
                    .padding(vertical = 4.dp)
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(16.dp))
                    .clickable { onPick(s) }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) { Text(s) }
        }
    }
}

private val inlineMd = Regex("""\*\*(.+?)\*\*|`([^`]+)`""")

private fun formatMd(src: String, codeBg: Color): AnnotatedString = buildAnnotatedString {
    var inCode = false
    src.lines().forEachIndexed { i, raw ->
        if (raw.trimStart().startsWith("```")) {
            inCode = !inCode
            return@forEachIndexed
        }
        if (i > 0 && length > 0) append("\n")
        if (inCode) {
            withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = codeBg)) {
                append(if (raw.isEmpty()) " " else raw)
            }
            return@forEachIndexed
        }
        val isHeading = raw.startsWith("#")
        var line = if (isHeading) raw.trimStart('#').trim() else raw
        if (!isHeading && (line.startsWith("* ") || line.startsWith("- "))) {
            line = "•  " + line.substring(2)
        }
        val start = length
        var last = 0
        for (m in inlineMd.findAll(line)) {
            append(line.substring(last, m.range.first))
            val bold = m.groups[1]?.value
            val code = m.groups[2]?.value
            if (bold != null) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
            } else if (code != null) {
                withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = codeBg)) { append(code) }
            }
            last = m.range.last + 1
        }
        append(line.substring(last))
        if (isHeading) addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, length)
    }
}

@Composable
private fun ActionChip(m: ChatMessage) {
    val p = LocalPalette.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(visible = visible, enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 }) {
        Row(Modifier.fillMaxWidth().padding(end = 40.dp)) {
            Row(
                Modifier
                    .glass(RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(if (m.ok) p.a else MaterialTheme.colorScheme.error, CircleShape)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    m.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(m: ChatMessage, onSpeak: (String) -> Unit) {
    val clipboard = LocalClipboardManager.current
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val codeBg = Color(0x33888888)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 5 }
    ) {
        val isUser = m.isUser
        val shape = RoundedCornerShape(
            topStart = 22.dp,
            topEnd = 22.dp,
            bottomEnd = if (isUser) 6.dp else 22.dp,
            bottomStart = if (isUser) 22.dp else 6.dp
        )
        val bubbleModifier = when {
            isUser -> Modifier.background(accentBrush(), shape)
            m.isError -> Modifier.background(MaterialTheme.colorScheme.errorContainer, shape)
            else -> Modifier.glass(shape)
        }
        val textColor = when {
            isUser -> Color.White
            m.isError -> MaterialTheme.colorScheme.onErrorContainer
            else -> MaterialTheme.colorScheme.onSurface
        }
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Box(
                Modifier
                    .widthIn(max = 330.dp)
                    .then(bubbleModifier)
            ) {
                SelectionContainer {
                    Text(
                        formatMd(m.text, codeBg),
                        color = textColor,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
            Row(
                Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(m.time)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!isUser && !m.isError) {
                    Spacer(Modifier.size(10.dp))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .clickable { clipboard.setText(AnnotatedString(m.text)) }
                            .padding(4.dp)
                    ) { CopyIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant, iconSize = 16.dp) }
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .clickable { onSpeak(m.text) }
                            .padding(4.dp)
                    ) { SpeakerIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant, iconSize = 16.dp) }
                }
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    val p = LocalPalette.current
    val transition = rememberInfiniteTransition(label = "typing")
    Row(
        Modifier
            .glass(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomEnd = 22.dp, bottomStart = 6.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(3) { i ->
            val a by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(i * 150)
                ),
                label = "dot$i"
            )
            Box(
                Modifier
                    .size(8.dp)
                    .alpha(a)
                    .graphicsLayer(scaleX = 0.7f + 0.5f * a, scaleY = 0.7f + 0.5f * a)
                    .background(if (i == 1) p.b else p.a, CircleShape)
            )
        }
    }
}

@Composable
private fun InfoBanner(text: String, button: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .glass(RoundedCornerShape(16.dp))
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onClick) { Text(button) }
    }
}

@Composable
private fun InputBar(
    name: String,
    value: String,
    sending: Boolean,
    listening: Boolean,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onMic: () -> Unit
) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.ime)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Message $name…") },
            shape = RoundedCornerShape(26.dp),
            maxLines = 5,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                focusedBorderColor = p.a,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        )
        Spacer(Modifier.size(8.dp))

        val mode = when {
            sending -> "stop"
            value.isNotBlank() -> "send"
            else -> "mic"
        }
        val pulse = rememberInfiniteTransition(label = "micPulse")
        val ring by pulse.animateFloat(
            initialValue = 1f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
            label = "ring"
        )
        val scale = if (mode == "mic" && listening) ring else 1f
        val brush = if (mode == "stop") {
            Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFF97316)))
        } else {
            accentBrush()
        }
        Box(
            Modifier
                .padding(bottom = 4.dp)
                .size(50.dp)
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .clip(CircleShape)
                .background(brush)
                .clickable {
                    when (mode) {
                        "stop" -> onStop()
                        "send" -> onSend()
                        else -> onMic()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            when (mode) {
                "stop" -> StopIcon(iconSize = 26.dp)
                "send" -> Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                else -> MicIcon(iconSize = 24.dp)
            }
        }
    }
}
