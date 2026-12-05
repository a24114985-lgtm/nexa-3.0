package com.nexa.assistant.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.assistant.MainViewModel
import com.nexa.assistant.agent.Capability
import com.nexa.assistant.data.LANGUAGES
import com.nexa.assistant.data.MODELS
import com.nexa.assistant.data.ModelOption
import com.nexa.assistant.data.PERSONALITIES
import com.nexa.assistant.ui.components.ChoiceRow
import com.nexa.assistant.ui.components.GhostButton
import com.nexa.assistant.ui.components.NeonButton
import com.nexa.assistant.ui.components.ScreenHeader
import com.nexa.assistant.ui.components.SectionCard
import com.nexa.assistant.ui.components.SectionLink
import com.nexa.assistant.ui.components.SettingsPage
import com.nexa.assistant.ui.components.SliderRow
import com.nexa.assistant.ui.components.SwitchRow
import com.nexa.assistant.ui.theme.PALETTES
import kotlin.math.roundToInt

// ============================================================ settings home (sections)

@Composable
fun SettingsHome(vm: MainViewModel, onNavigate: (String) -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val onCount = s.caps.size
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Settings")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionLink("Profile & instructions", "Names, personality, about you, how Nexa should behave") { onNavigate("s_profile") }
            SectionLink("AI engine & models", "Speed, creativity, model choice, backup models") { onNavigate("s_ai") }
            SectionLink("API keys & bundles", "${s.keys.size} key(s) in ${s.bundles.size} bundle(s)") { onNavigate("keys") }
            SectionLink("Voice & \"Hey ${s.assistantName}\"", if (s.wakeEnabled) "Always listening is ON" else "Language, speaking, wake word") { onNavigate("s_voice") }
            SectionLink("Permissions & control", "$onCount of ${Capability.values().size} abilities are on") { onNavigate("permissions") }
            SectionLink("Safety & confirmations", if (s.askConfirm) "Asks before every action" else "Fully automatic (you can change this)") { onNavigate("s_safety") }
            SectionLink("Memory", "What Nexa remembers about you") { onNavigate("memory") }
            SectionLink("Appearance", "Theme, colours, animations") { onNavigate("s_look") }
            SectionLink("User guide", "How to use and set up Nexa, in many languages") { onNavigate("guide") }
            SectionLink("Security & data", "Lock the app, clear chats and logs") { onNavigate("s_data") }
            SectionLink("Diagnostics", "Error log you can copy and send for help") { onNavigate("diag") }
            Text(
                "Nexa 3.0.0",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun Field(label: String, value: String, lines: Int = 1, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = lines == 1,
        minLines = lines,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    )
}

// ============================================================ profile

@Composable
fun ProfilePage(vm: MainViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val repo = vm.repo
    var name by remember { mutableStateOf(s.assistantName) }
    var user by remember { mutableStateOf(s.userName) }
    var about by remember { mutableStateOf(s.aboutMe) }
    var personality by remember { mutableStateOf(s.personality) }
    var instr by remember { mutableStateOf(s.customInstructions) }
    var voiceInstr by remember { mutableStateOf(s.voiceInstructions) }

    val dirty = name != s.assistantName || user != s.userName || about != s.aboutMe ||
        personality != s.personality || instr != s.customInstructions || voiceInstr != s.voiceInstructions

    SettingsPage("Profile & instructions", onBack, dirty, onSave = {
        name = name.trim().ifBlank { "Nexa" }
        repo.setAssistantName(name)
        repo.setUserName(user.trim())
        repo.setAboutMe(about)
        repo.setPersonality(personality)
        repo.setCustomInstructions(instr)
        repo.setVoiceInstructions(voiceInstr)
        vm.e.say("Profile and instructions saved")
    }) {
        SectionCard("Names", "What you call the assistant, and what it calls you.") {
            Field("Assistant name", name) { name = it }
            Field("Your name", user) { user = it }
        }
        SectionCard("Personality") {
            PERSONALITIES.chunked(2).forEach { row ->
                ChoiceRow(row.map { it.id to it.title }, personality) { personality = it }
            }
            Text(
                PERSONALITIES.firstOrNull { it.id == personality }?.note.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SectionCard("About you", "Nexa always knows this. Example: \"I live in Islamabad, I work as a student, my mother is Ammi.\"") {
            Field("About you", about, lines = 3) { about = it }
        }
        SectionCard("Standing instructions", "Followed in EVERY chat and voice conversation. Example: \"Always reply in Urdu.\"") {
            Field("Instructions for Nexa", instr, lines = 3) { instr = it }
        }
        SectionCard("Voice instructions", "Only used when you talk to Nexa by voice. Example: \"Speak slowly and keep answers under two sentences.\"") {
            Field("How the voice agent should talk", voiceInstr, lines = 3) { voiceInstr = it }
        }
    }
}

// ============================================================ AI engine

@Composable
private fun ModelRow(m: ModelOption, selected: Boolean, onSelect: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Column {
            Text(m.title, fontWeight = FontWeight.Medium)
            Text(
                m.id + if (m.note.isNotBlank()) "  •  ${m.note}" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AiPage(vm: MainViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val fetching by vm.fetchingModels.collectAsStateWithLifecycle()
    val repo = vm.repo
    var speed by remember { mutableStateOf(s.speedMode) }
    var temp by remember { mutableStateOf(s.temperature) }
    var steps by remember { mutableStateOf(s.maxSteps) }
    var backup by remember { mutableStateOf(s.modelFallback) }
    var fast by remember { mutableStateOf(s.fastPath) }
    var model by remember { mutableStateOf(s.model) }
    var query by remember { mutableStateOf("") }
    var custom by remember { mutableStateOf("") }

    val dirty = speed != s.speedMode || temp != s.temperature || steps != s.maxSteps ||
        backup != s.modelFallback || fast != s.fastPath || model != s.model

    SettingsPage("AI engine & models", onBack, dirty, onSave = {
        repo.setSpeedMode(speed)
        repo.setTemperature(temp)
        repo.setMaxSteps(steps)
        repo.setModelFallback(backup)
        repo.setFastPath(fast)
        if (model.isNotBlank()) repo.setModel(model)
        vm.e.say("AI settings saved")
    }) {
        SectionCard("Speed", "How much Nexa thinks before answering.") {
            ChoiceRow(listOf("fast" to "Fast", "balanced" to "Balanced", "smart" to "Smart"), speed) { speed = it }
            Text(
                when (speed) {
                    "fast" -> "Quickest replies. Best for phone commands."
                    "smart" -> "Thinks longer. Best for hard, multi-step jobs."
                    else -> "The model's own default balance."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SwitchRow(
                "Instant commands",
                "Very simple commands (open an app, torch, volume, call, alarm, battery) run immediately without waiting for the AI.",
                fast
            ) { fast = it }
        }
        SectionCard("Behaviour") {
            SliderRow("Creativity", "%.1f".format(temp), temp, 0f..2f) { temp = (it * 10).roundToInt() / 10f }
            SliderRow("Max steps per task", steps.toString(), steps.toFloat(), 4f..30f, steps = 25) { steps = it.roundToInt() }
            SwitchRow(
                "Use backup models",
                "If a model is busy or at its limit, Nexa quietly tries another one instead of failing.",
                backup
            ) { backup = it }
        }
        SectionCard("Model", "Pick the Gemini model that answers you.") {
            MODELS.forEach { m -> ModelRow(m, model == m.id) { model = m.id } }
            NeonButton(
                if (fetching) "Loading…" else "Fetch ALL models my key can use",
                onClick = { vm.fetchModels() },
                enabled = !fetching,
                modifier = Modifier.fillMaxWidth()
            )
            if (s.fetchedModels.isNotEmpty()) {
                Text("Your key's models (${s.fetchedModels.size})", fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search models") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                s.fetchedModels
                    .filter { query.isBlank() || it.id.contains(query, true) || it.title.contains(query, true) }
                    .take(40)
                    .forEach { m -> ModelRow(m, model == m.id) { model = m.id } }
            }
            Field("Custom model ID (advanced)", custom) {
                custom = it
                if (it.isNotBlank()) model = it.trim()
            }
        }
    }
}

// ============================================================ voice & wake word

@Composable
fun VoicePage(vm: MainViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val s by vm.settings.collectAsStateWithLifecycle()
    val repo = vm.repo
    var lang by remember { mutableStateOf(s.voiceLang) }
    var speak by remember { mutableStateOf(s.speakReplies) }
    var rate by remember { mutableStateOf(s.ttsRate) }
    var pitch by remember { mutableStateOf(s.ttsPitch) }
    var greeting by remember { mutableStateOf(s.greeting) }
    var wake by remember { mutableStateOf(s.wakeEnabled) }
    var wakeWord by remember { mutableStateOf(s.wakeWord) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        val micOk = ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (micOk) {
            vm.e.setWake(true)
            vm.e.say("\"Hey ${s.assistantName}\" is ON")
        } else {
            wake = false
            vm.e.say("Microphone permission was denied")
        }
    }

    val dirty = lang != s.voiceLang || speak != s.speakReplies || rate != s.ttsRate || pitch != s.ttsPitch ||
        greeting != s.greeting || wake != s.wakeEnabled || wakeWord != s.wakeWord

    SettingsPage("Voice & wake word", onBack, dirty, onSave = {
        repo.setVoiceLang(lang)
        repo.setSpeakReplies(speak)
        repo.setTtsRate(rate)
        repo.setTtsPitch(pitch)
        repo.setGreeting(greeting)
        repo.setWakeWord(wakeWord.ifBlank { "nexa" })
        if (wake && !s.wakeEnabled) {
            val need = mutableListOf(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= 33) need.add(Manifest.permission.POST_NOTIFICATIONS)
            val missing = need.filter {
                ContextCompat.checkSelfPermission(ctx, it) != android.content.pm.PackageManager.PERMISSION_GRANTED
            }
            if (missing.isEmpty()) {
                vm.e.setWake(true)
                vm.e.say("\"Hey ${s.assistantName}\" is ON")
            } else launcher.launch(missing.toTypedArray())
        } else if (!wake && s.wakeEnabled) {
            vm.e.setWake(false)
            vm.e.say("\"Hey ${s.assistantName}\" is OFF")
        } else vm.e.say("Voice settings saved")
    }) {
        SectionCard("Language", "Used for listening, speaking and the language Nexa replies in. Buttons stay in English.") {
            LANGUAGES.forEach { l ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { lang = l.tag },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = lang == l.tag, onClick = { lang = l.tag })
                    Text(l.label)
                }
            }
        }
        SectionCard("Speaking") {
            SwitchRow("Speak replies aloud", "Nexa reads answers out loud after you use voice, and always in talk mode.", speak) { speak = it }
            SwitchRow("Spoken greeting", "A short \"Nexa online\" hello when the app opens.", greeting) { greeting = it }
            SliderRow("Voice speed", "%.1fx".format(rate), rate, 0.5f..2f) { rate = (it * 10).roundToInt() / 10f }
            SliderRow("Voice pitch", "%.1f".format(pitch), pitch, 0.5f..2f) { pitch = (it * 10).roundToInt() / 10f }
            GhostButton(
                "Test voice",
                onClick = { vm.speakText("Hello, I am ${s.assistantName}. This is how I sound.") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        SectionCard(
            "Hey ${s.assistantName} (always listening)",
            "Nexa keeps listening in the background and wakes up when it hears the wake word. It uses extra battery and shows a small permanent notification. Some phones beep every few seconds while listening."
        ) {
            SwitchRow("Always listen for the wake word", "Needs the microphone and notifications permission.", wake) { wake = it }
            Field("Wake word", wakeWord) { wakeWord = it }
            GhostButton(
                "Allow background running (battery)",
                onClick = {
                    try {
                        ctx.startActivity(
                            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (e: Exception) {
                        ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Tip: on Realme, Oppo, Xiaomi and Vivo phones also set Nexa to \"Allow background activity / Auto-start\" in the phone's app settings, otherwise the system may stop it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ============================================================ safety

@Composable
fun SafetyPage(vm: MainViewModel, onBack: () -> Unit, onNavigate: (String) -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val repo = vm.repo
    var ask by remember { mutableStateOf(s.askConfirm) }
    var caps by remember { mutableStateOf(s.confirmCaps) }
    val dirty = ask != s.askConfirm || caps != s.confirmCaps

    SettingsPage("Safety & confirmations", onBack, dirty, onSave = {
        repo.setAskConfirm(ask)
        Capability.values().forEach { repo.setConfirmCap(it.key, it.key in caps) }
        vm.e.say("Safety settings saved")
    }) {
        SectionCard("Ask before acting", "You decide how much freedom Nexa has.") {
            SwitchRow(
                "Ask before EVERY action",
                "ON: Nexa shows Allow / Deny before it calls, texts, taps or changes anything (even when you are in another app, it asks in a notification). OFF: fully automatic.",
                ask
            ) { ask = it }
        }
        SectionCard("Or ask only for some abilities", "Used when the switch above is OFF.") {
            Capability.values().forEach { cap ->
                SwitchRow(cap.title, "Ask first before using this.", ask || cap.key in caps) {
                    if (!ask) caps = if (it) caps + cap.key else caps - cap.key
                }
            }
        }
        NeonButton("Permissions & control", onClick = { onNavigate("permissions") }, modifier = Modifier.fillMaxWidth())
    }
}

// ============================================================ appearance

@Composable
fun LookPage(vm: MainViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val repo = vm.repo
    var theme by remember { mutableStateOf(s.theme) }
    var palette by remember { mutableStateOf(s.palette) }
    var anim by remember { mutableStateOf(s.animations) }
    var haptics by remember { mutableStateOf(s.haptics) }
    val dirty = theme != s.theme || palette != s.palette || anim != s.animations || haptics != s.haptics

    SettingsPage("Appearance", onBack, dirty, onSave = {
        repo.setTheme(theme)
        repo.setPalette(palette)
        repo.setAnimations(anim)
        repo.setHaptics(haptics)
        vm.e.say("Appearance saved")
    }) {
        SectionCard("Theme") {
            ChoiceRow(listOf("dark" to "Dark", "light" to "Light", "system" to "System"), theme) { theme = it }
        }
        SectionCard("Colour style") {
            ChoiceRow(PALETTES.take(2).map { it.id to it.name }, palette) { palette = it }
            ChoiceRow(PALETTES.drop(2).map { it.id to it.name }, palette) { palette = it }
        }
        SectionCard("Effects") {
            SwitchRow("Animations", "Moving background, glowing logo and effects. Turn off to save battery.", anim) { anim = it }
            SwitchRow("Haptic feedback", "A small vibration when you tap tabs and send messages.", haptics) { haptics = it }
        }
    }
}

// ============================================================ security & data

@Composable
fun DataPage(vm: MainViewModel, onBack: () -> Unit) {
    var askClear by remember { mutableStateOf(false) }
    var askLock by remember { mutableStateOf(false) }
    var askMemory by remember { mutableStateOf(false) }

    SettingsPage("Security & data", onBack, showSave = false) {
        SectionCard("Lock", "Locks Nexa so the access code is needed again.") {
            NeonButton("Lock app now", onClick = { askLock = true }, danger = true, modifier = Modifier.fillMaxWidth())
        }
        SectionCard("Clear data") {
            GhostButton("Clear this chat", onClick = { askClear = true }, modifier = Modifier.fillMaxWidth())
            GhostButton("Clear activity log", onClick = {
                vm.clearActivity()
                vm.e.say("Activity log cleared")
            }, modifier = Modifier.fillMaxWidth())
            GhostButton("Forget everything Nexa remembers", onClick = { askMemory = true }, modifier = Modifier.fillMaxWidth())
        }
    }

    if (askClear) {
        AlertDialog(
            onDismissRequest = { askClear = false },
            title = { Text("Clear this chat?") },
            text = { Text("This removes the messages of the current chat from this phone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearChat()
                    vm.e.say("Chat cleared")
                    askClear = false
                }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { askClear = false }) { Text("Cancel") } }
        )
    }
    if (askMemory) {
        AlertDialog(
            onDismissRequest = { askMemory = false },
            title = { Text("Forget everything?") },
            text = { Text("All saved memories are deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.e.clearMemories()
                    vm.e.say("Memory cleared")
                    askMemory = false
                }) { Text("Forget") }
            },
            dismissButton = { TextButton(onClick = { askMemory = false }) { Text("Cancel") } }
        )
    }
    if (askLock) {
        AlertDialog(
            onDismissRequest = { askLock = false },
            title = { Text("Lock Nexa?") },
            text = { Text("You will need the access code again.") },
            confirmButton = {
                TextButton(onClick = {
                    askLock = false
                    vm.lockApp()
                }) { Text("Lock") }
            },
            dismissButton = { TextButton(onClick = { askLock = false }) { Text("Cancel") } }
        )
    }
}
