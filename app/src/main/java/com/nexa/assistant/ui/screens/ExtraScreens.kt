package com.nexa.assistant.ui.screens

import android.os.Build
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.assistant.MainViewModel
import com.nexa.assistant.agent.Access
import com.nexa.assistant.agent.Capability
import com.nexa.assistant.ui.components.GhostButton
import com.nexa.assistant.ui.components.NeonButton
import com.nexa.assistant.ui.components.ScreenHeader
import com.nexa.assistant.ui.components.SectionCard
import com.nexa.assistant.ui.components.glass
import com.nexa.assistant.ui.theme.LocalPalette
import com.nexa.assistant.util.saveTextToDownloads
import com.nexa.assistant.util.shareText
import java.text.DateFormat
import java.util.Date

// ============================================================ memory

@Composable
fun MemoryScreen(vm: MainViewModel, onBack: () -> Unit) {
    val items by vm.e.memories.collectAsStateWithLifecycle()
    val s by vm.settings.collectAsStateWithLifecycle()
    var text by remember { mutableStateOf("") }
    val df = DateFormat.getDateInstance(DateFormat.MEDIUM)

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Memory", onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(
                "What Nexa remembers",
                if ("memory" in s.caps) "Nexa saves lasting facts you tell it (names, preferences) and uses them in every chat. You can add or delete anything."
                else "Memory is switched OFF, so nothing is saved or used. Turn it on in Settings > Permissions & control."
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Add something to remember") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp)
                )
                NeonButton("Remember this", onClick = {
                    if (vm.e.addMemory(text)) {
                        vm.e.say("Saved to memory")
                        text = ""
                    } else vm.e.say("Too short, or already remembered")
                }, enabled = text.isNotBlank(), modifier = Modifier.fillMaxWidth())
            }
            if (items.isEmpty()) {
                Text("Nothing saved yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items.reversed().forEach { m ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .glass(RoundedCornerShape(18.dp))
                        .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(m.text)
                        Text(
                            df.format(Date(m.time)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        vm.e.deleteMemory(m.id)
                        vm.e.say("Forgotten")
                    }) { Icon(Icons.Default.Delete, contentDescription = "Forget") }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ============================================================ guide

@Composable
fun GuideScreen(vm: MainViewModel, onBack: () -> Unit) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val translation by vm.e.translation.collectAsStateWithLifecycle()
    val translating by vm.e.translating.collectAsStateWithLifecycle()
    var code by remember { mutableStateOf("en") }
    var other by remember { mutableStateOf("") }

    val shownText: String = translation?.text ?: guideText(code)
    val shownName: String = translation?.language ?: GUIDE_LANGS.first { it.first == code }.second
    val fileName = "Nexa-guide-" + (translation?.language ?: code).replace(' ', '-') + ".txt"

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("User guide", onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard("Choose a language") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GUIDE_LANGS.forEach { (c, label) ->
                        val on = translation == null && code == c
                        Box(
                            Modifier
                                .weight(1f)
                                .glass(RoundedCornerShape(14.dp))
                                .background(if (on) p.a.copy(alpha = 0.22f) else androidx.compose.ui.graphics.Color.Transparent)
                                .clickable {
                                    code = c
                                    vm.e.clearTranslation()
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, color = if (on) p.a else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                Text(
                    "Need another language? Type it and Nexa will translate the guide for you (uses your API key).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = other,
                        onValueChange = { other = it },
                        label = { Text("e.g. Punjabi, Arabic, Turkish") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    NeonButton(
                        if (translating) "…" else "Translate",
                        onClick = { vm.e.translateGuide(other, guideText("en")) },
                        enabled = other.isNotBlank() && !translating
                    )
                }
            }

            SectionCard("Save or share ($shownName)") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonButton("Save to Downloads", onClick = {
                        if (saveTextToDownloads(ctx, fileName, shownText)) vm.e.say("Saved in Downloads: $fileName")
                        else {
                            vm.e.say("Could not save here, opening share instead")
                            shareText(ctx, "Nexa User Guide", shownText)
                        }
                    }, modifier = Modifier.weight(1f))
                    GhostButton("Share", onClick = { shareText(ctx, "Nexa User Guide", shownText) }, modifier = Modifier.weight(1f))
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Text(shownText, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ============================================================ diagnostics

@Composable
fun DiagnosticsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val logs by vm.e.logs.collectAsStateWithLifecycle()
    val s by vm.settings.collectAsStateWithLifecycle()
    val mic by vm.micMode.collectAsStateWithLifecycle()

    val info = buildString {
        append("Nexa 3.0.0  |  Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})  |  ${Build.MANUFACTURER} ${Build.MODEL}\n")
        append("Model: ${s.model}  |  speed: ${s.speedMode}  |  keys: ${s.keys.size} in ${s.bundles.size} bundle(s)\n")
        append("Accessibility: ${Access.accessibilityOn(ctx)}  |  notification access: ${Access.notificationAccessOn(ctx)}  |  mic: ${Access.hasMic(ctx)}\n")
        append("Abilities on: ${Capability.values().filter { it.key in s.caps }.joinToString { it.key }.ifBlank { "none" }}\n")
        append("Wake word: ${s.wakeEnabled}  |  mic mode: $mic")
    }
    val all = info + "\n\n" + (if (logs.isEmpty()) "(no log lines yet)" else logs.joinToString("\n"))

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Diagnostics", onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard("Send this when something does not work", "Tap Copy, then paste it in a message.") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonButton("Copy all", onClick = {
                        clipboard.setText(AnnotatedString(all))
                        vm.e.say("Copied")
                    }, modifier = Modifier.weight(1f))
                    GhostButton("Clear", onClick = {
                        vm.e.clearLogs()
                        vm.e.say("Log cleared")
                    }, modifier = Modifier.weight(1f))
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Text(info, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                if (logs.isEmpty()) {
                    Text("(no log lines yet)", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                } else {
                    logs.reversed().forEach {
                        Text(it, fontFamily = FontFamily.Monospace, fontSize = 11.sp, modifier = Modifier.padding(vertical = 1.dp))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
