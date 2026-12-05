package com.nexa.assistant.ui.screens

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.BatteryManager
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexa.assistant.MainViewModel
import com.nexa.assistant.ui.components.Glyph
import com.nexa.assistant.ui.components.ScreenHeader
import com.nexa.assistant.ui.components.SectionCard
import com.nexa.assistant.ui.components.SliderRow
import com.nexa.assistant.ui.components.accentBrush
import com.nexa.assistant.ui.components.glass
import com.nexa.assistant.ui.theme.LocalPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.roundToInt

private fun streamFraction(am: AudioManager, stream: Int): Float {
    val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
    return am.getStreamVolume(stream).toFloat() / max
}

/** Instant controls that do not need the AI: tap and it happens. */
@Composable
fun ControlScreen(vm: MainViewModel) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val am = remember { ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    var torch by remember { mutableStateOf(false) }
    var media by remember { mutableFloatStateOf(streamFraction(am, AudioManager.STREAM_MUSIC)) }
    var ring by remember { mutableFloatStateOf(streamFraction(am, AudioManager.STREAM_RING)) }
    var alarm by remember { mutableFloatStateOf(streamFraction(am, AudioManager.STREAM_ALARM)) }
    var brightness by remember { mutableFloatStateOf(0.5f) }
    var battery by remember { mutableStateOf("…") }
    var batteryPct by remember { mutableFloatStateOf(0f) }
    var apps by remember { mutableStateOf<List<String>>(emptyList()) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.Default) {
            val pm = ctx.packageManager
            val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(main, 0).map { it.loadLabel(pm).toString() }.distinct().sortedBy { it.lowercase() }
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            if (i != null) {
                val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                val status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                if (level >= 0 && scale > 0) {
                    batteryPct = level.toFloat() / scale
                    battery = "${(batteryPct * 100).roundToInt()}%" + if (charging) "  •  charging" else ""
                }
            }
            delay(4000)
        }
    }

    fun act(tool: String, vararg kv: Pair<String, Any>) {
        val o = JSONObject()
        kv.forEach { o.put(it.first, it.second) }
        vm.runDirect(tool, o)
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Control center")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Battery", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(battery, fontSize = 28.sp, fontWeight = FontWeight.Black, color = p.a)
                LinearProgressIndicator(
                    progress = { batteryPct },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = if (batteryPct < 0.2f) MaterialTheme.colorScheme.error else p.a,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            SectionCard("Quick tiles", "Tap to run instantly. Items marked * need Screen control (Accessibility).") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Tile("torch", if (torch) "Torch ON" else "Torch", torch, Modifier.weight(1f)) {
                        torch = !torch
                        act("set_flashlight", "on" to torch)
                    }
                    Tile("shot", "Screenshot *", false, Modifier.weight(1f)) { act("press_key", "action" to "screenshot") }
                    Tile("lock", "Lock *", false, Modifier.weight(1f)) { act("press_key", "action" to "lock_screen") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Tile("bell", "Notifications *", false, Modifier.weight(1f)) { act("press_key", "action" to "notifications") }
                    Tile("bolt", "Quick settings *", false, Modifier.weight(1f)) { act("press_key", "action" to "quick_settings") }
                    Tile("home", "Home *", false, Modifier.weight(1f)) { act("press_key", "action" to "home") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Tile("back", "Back *", false, Modifier.weight(1f)) { act("press_key", "action" to "back") }
                    Tile("recents", "Recents *", false, Modifier.weight(1f)) { act("press_key", "action" to "recents") }
                    Tile("camera", "Camera", false, Modifier.weight(1f)) { act("open_camera") }
                }
            }

            SectionCard("Sound & screen") {
                SliderRow("Media volume", "${(media * 100).roundToInt()}%", media, 0f..1f, onFinished = {
                    act("set_volume", "percent" to (media * 100).roundToInt(), "stream" to "media")
                }) { media = it }
                SliderRow("Ring volume", "${(ring * 100).roundToInt()}%", ring, 0f..1f, onFinished = {
                    act("set_volume", "percent" to (ring * 100).roundToInt(), "stream" to "ring")
                }) { ring = it }
                SliderRow("Alarm volume", "${(alarm * 100).roundToInt()}%", alarm, 0f..1f, onFinished = {
                    act("set_volume", "percent" to (alarm * 100).roundToInt(), "stream" to "alarm")
                }) { alarm = it }
                SliderRow("Brightness", "${(brightness * 100).roundToInt()}%", brightness, 0.01f..1f, onFinished = {
                    act("set_brightness", "percent" to (brightness * 100).roundToInt())
                }) { brightness = it }
            }

            SectionCard("Phone settings") {
                val items = listOf(
                    "wifi" to "Wi-Fi", "bluetooth" to "Bluetooth", "display" to "Display",
                    "sound" to "Sound", "battery" to "Battery", "location" to "Location",
                    "airplane" to "Airplane", "nfc" to "NFC", "main" to "All settings"
                )
                items.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (id, label) ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .glass(RoundedCornerShape(14.dp))
                                    .clickable { act("open_settings", "section" to id) }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) { Text(label, style = MaterialTheme.typography.labelLarge) }
                        }
                    }
                }
            }

            SectionCard("Apps", "Tap an app to open it.") {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search apps") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                val shown = apps.filter { query.isBlank() || it.contains(query, ignoreCase = true) }.take(40)
                shown.forEach { name ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { act("open_app", "app_name" to name) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .background(accentBrush(), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.size(12.dp))
                        Text(name, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                if (apps.isEmpty()) Text("Loading apps…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun Tile(glyph: String, label: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    Column(
        modifier
            .glass(RoundedCornerShape(16.dp))
            .background(if (on) p.a.copy(alpha = 0.25f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Glyph(glyph, tint = if (on) p.a else MaterialTheme.colorScheme.onSurface, glyphSize = 26.dp)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = if (on) p.a else MaterialTheme.colorScheme.onSurface
        )
    }
}
