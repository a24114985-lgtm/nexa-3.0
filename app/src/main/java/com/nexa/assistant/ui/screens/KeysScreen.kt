package com.nexa.assistant.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.assistant.MainViewModel
import com.nexa.assistant.data.AddResult
import com.nexa.assistant.data.ApiKey
import com.nexa.assistant.data.KeyBundle
import com.nexa.assistant.ui.components.GhostButton
import com.nexa.assistant.ui.components.NeonButton
import com.nexa.assistant.ui.components.ScreenHeader
import com.nexa.assistant.ui.components.SectionCard
import com.nexa.assistant.ui.components.SwitchRow
import com.nexa.assistant.ui.components.glass
import com.nexa.assistant.ui.theme.LocalPalette
import java.text.NumberFormat

const val AI_STUDIO_KEY_URL = "https://aistudio.google.com/apikey"

@Composable
fun KeysScreen(vm: MainViewModel, onBack: () -> Unit) {
    val p = LocalPalette.current
    val s by vm.settings.collectAsStateWithLifecycle()
    val uri = LocalUriHandler.current
    val repo = vm.repo
    val say = { m: String -> vm.e.say(m) }

    var addKeyTo by remember { mutableStateOf<KeyBundle?>(null) }
    var addManyTo by remember { mutableStateOf<KeyBundle?>(null) }
    var renameBundle by remember { mutableStateOf<KeyBundle?>(null) }
    var deleteBundle by remember { mutableStateOf<KeyBundle?>(null) }
    var deleteKey by remember { mutableStateOf<ApiKey?>(null) }
    var newBundleName by remember { mutableStateOf("") }
    var newBundleUnlimited by remember { mutableStateOf(false) }
    var dialogLabel by remember { mutableStateOf("") }
    var dialogKey by remember { mutableStateOf("") }
    var dialogMany by remember { mutableStateOf("") }
    var dialogName by remember { mutableStateOf("") }
    var limitText by remember(s.dailyLimit) { mutableStateOf(s.dailyLimit.toString()) }
    var expanded by remember { mutableStateOf(setOf<String>()) }

    val totalRequests = s.usageToday.values.sumOf { it.requests }
    val totalTokens = s.usageToday.values.sumOf { it.tokens }
    val fraction = if (s.dailyLimit > 0) (totalRequests.toFloat() / s.dailyLimit).coerceIn(0f, 1f) else 0f
    val animated by animateFloatAsState(fraction, tween(500), label = "usage")
    val nf = NumberFormat.getInstance()
    val activeBundle = s.keys.firstOrNull { it.id == s.activeKeyId }?.bundleId

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("API keys & bundles", onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(
                "Today's usage",
                "Counted inside the app. Google resets daily limits at midnight Pacific Time."
            ) {
                Text(
                    "${nf.format(totalRequests)} requests  •  ${nf.format(totalTokens)} tokens",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { animated },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = if (fraction > 0.85f) MaterialTheme.colorScheme.error else p.a,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    "${(fraction * 100).toInt()}% of your daily request budget (${nf.format(s.dailyLimit)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = limitText,
                        onValueChange = { limitText = it.filter { c -> c.isDigit() }.take(7) },
                        label = { Text("Daily request budget") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    NeonButton("Set", onClick = {
                        val v = limitText.toIntOrNull()
                        if (v != null && v > 0) {
                            repo.setDailyLimit(v)
                            say("Daily budget set to ${nf.format(v)}")
                        } else say("Enter a number above 0")
                    })
                }
            }

            SectionCard(
                "Key bundles",
                "A bundle holds up to 10 keys. When every key in a bundle is used up, Nexa moves on to the next bundle automatically. An \"unlimited\" bundle has no 10-key limit."
            ) {
                OutlinedTextField(
                    value = newBundleName,
                    onValueChange = { newBundleName = it },
                    label = { Text("New bundle name (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                SwitchRow("Unlimited bundle", "No limit of 10 keys.", newBundleUnlimited) { newBundleUnlimited = it }
                NeonButton("Create bundle", onClick = {
                    repo.createBundle(newBundleName, newBundleUnlimited)
                    say("Bundle created")
                    newBundleName = ""
                    newBundleUnlimited = false
                }, modifier = Modifier.fillMaxWidth())
            }

            if (s.keys.isEmpty() && s.bundles.isEmpty()) {
                Text("No bundles yet. Create one above, then add your keys.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            s.bundles.forEach { b ->
                val keys = s.keys.filter { it.bundleId == b.id }
                val full = !b.unlimited && keys.size >= b.capacity
                val allLimited = keys.isNotEmpty() && keys.all { s.usageToday[it.id]?.limited == true }
                val isActive = b.id == activeBundle
                val open = b.id in expanded || (expanded.isEmpty() && isActive)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .glass(RoundedCornerShape(24.dp))
                        .background(if (isActive) p.a.copy(alpha = 0.08f) else Color.Transparent)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                expanded = if (open) expanded - b.id else (if (expanded.isEmpty()) setOf(b.id) else expanded + b.id)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(b.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                (if (b.unlimited) "${keys.size} keys (unlimited)" else "${keys.size} / ${b.capacity} keys") +
                                    when {
                                        isActive -> "  •  IN USE"
                                        allLimited -> "  •  USED UP TODAY"
                                        full -> "  •  FULL"
                                        else -> ""
                                    },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (allLimited) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            renameBundle = b
                            dialogName = b.name
                        }) { Icon(Icons.Default.Edit, contentDescription = "Rename bundle") }
                        IconButton(onClick = { deleteBundle = b }) { Icon(Icons.Default.Delete, contentDescription = "Delete bundle") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GhostButton(
                            if (full) "Bundle full" else "Add key",
                            onClick = {
                                if (full) say("This bundle is full (${b.capacity}/${b.capacity}). Create another bundle.")
                                else {
                                    addKeyTo = b
                                    dialogLabel = ""
                                    dialogKey = ""
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        GhostButton(
                            "Add many",
                            onClick = {
                                if (full) say("This bundle is full (${b.capacity}/${b.capacity}). Create another bundle.")
                                else {
                                    addManyTo = b
                                    dialogMany = ""
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (open) {
                        if (keys.isEmpty()) {
                            Text("No keys in this bundle yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        keys.forEach { k ->
                            val usage = s.usageToday[k.id]
                            val keyActive = k.id == s.activeKeyId
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .glass(RoundedCornerShape(16.dp))
                                    .background(if (keyActive) p.a.copy(alpha = 0.12f) else Color.Transparent)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(k.label + if (keyActive) "  •  ACTIVE" else "", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            k.masked,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { deleteKey = k }) { Icon(Icons.Default.Delete, contentDescription = "Delete key") }
                                }
                                Text(
                                    "Today: ${usage?.requests ?: 0} requests, ${nf.format(usage?.tokens ?: 0L)} tokens" +
                                        if ((usage?.errors ?: 0) > 0) ", ${usage?.errors} errors" else "",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (usage?.limited == true) {
                                    Text(
                                        "Hit its limit today.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                if (!keyActive) {
                                    TextButton(onClick = {
                                        repo.setActive(k.id)
                                        say("Now using \"${k.label}\"")
                                    }) { Text("Use this key now") }
                                }
                            }
                        }
                    }
                }
            }

            GhostButton(
                "Get a free key from AI Studio",
                onClick = { uri.openUri(AI_STUDIO_KEY_URL) },
                modifier = Modifier.fillMaxWidth()
            )

            SectionCard("Behaviour") {
                SwitchRow(
                    "Switch keys automatically",
                    "When a key hits its limit, try the next key (and the next bundle) instead of stopping.",
                    s.autoRotate
                ) {
                    repo.setAutoRotate(it)
                    say(if (it) "Automatic key switching is ON" else "Automatic key switching is OFF")
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    addKeyTo?.let { b ->
        AlertDialog(
            onDismissRequest = { addKeyTo = null },
            title = { Text("Add key to \"${b.name}\"") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dialogLabel, onValueChange = { dialogLabel = it },
                        label = { Text("Name (optional)") }, singleLine = true, shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = dialogKey, onValueChange = { dialogKey = it },
                        label = { Text("Paste API key") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(), shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = dialogKey.trim().length >= 20,
                    onClick = {
                        when (repo.addKey(dialogLabel, dialogKey, b.id)) {
                            AddResult.OK -> say("Key added to \"${b.name}\"")
                            AddResult.DUPLICATE -> say("That key is already added")
                            AddResult.FULL -> say("This bundle is full. Create another bundle.")
                            AddResult.EMPTY -> say("Paste a key first")
                        }
                        addKeyTo = null
                    }
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { addKeyTo = null }) { Text("Cancel") } }
        )
    }

    addManyTo?.let { b ->
        AlertDialog(
            onDismissRequest = { addManyTo = null },
            title = { Text("Add many keys to \"${b.name}\"") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paste your keys, one per line. Extra keys beyond the bundle's limit are skipped.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = dialogMany, onValueChange = { dialogMany = it },
                        label = { Text("Keys") }, minLines = 4, shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = dialogMany.isNotBlank(),
                    onClick = {
                        val (added, skipped) = repo.addKeysBulk(b.id, dialogMany)
                        say("Added $added key(s)" + if (skipped > 0) ", skipped $skipped" else "")
                        addManyTo = null
                    }
                ) { Text("Add all") }
            },
            dismissButton = { TextButton(onClick = { addManyTo = null }) { Text("Cancel") } }
        )
    }

    renameBundle?.let { b ->
        AlertDialog(
            onDismissRequest = { renameBundle = null },
            title = { Text("Rename bundle") },
            text = {
                OutlinedTextField(value = dialogName, onValueChange = { dialogName = it }, singleLine = true, shape = RoundedCornerShape(14.dp))
            },
            confirmButton = {
                TextButton(onClick = {
                    repo.renameBundle(b.id, dialogName)
                    say("Bundle renamed")
                    renameBundle = null
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { renameBundle = null }) { Text("Cancel") } }
        )
    }

    deleteBundle?.let { b ->
        AlertDialog(
            onDismissRequest = { deleteBundle = null },
            title = { Text("Delete \"${b.name}\"?") },
            text = { Text("The bundle and all keys inside it are removed from this phone. Your keys on Google's side are not deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    repo.deleteBundle(b.id)
                    say("Bundle deleted")
                    deleteBundle = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteBundle = null }) { Text("Cancel") } }
        )
    }

    deleteKey?.let { k ->
        AlertDialog(
            onDismissRequest = { deleteKey = null },
            title = { Text("Delete \"${k.label}\"?") },
            text = { Text("The key is removed from this phone. Your key on Google's side is not deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    repo.removeKey(k.id)
                    say("Key deleted")
                    deleteKey = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteKey = null }) { Text("Cancel") } }
        )
    }
}
