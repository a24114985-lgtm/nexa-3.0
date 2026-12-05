package com.nexa.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.assistant.MainViewModel
import com.nexa.assistant.data.ChatMeta
import com.nexa.assistant.ui.components.NeonButton
import com.nexa.assistant.ui.components.ScreenHeader
import com.nexa.assistant.ui.components.glass
import com.nexa.assistant.ui.theme.LocalPalette
import java.text.DateFormat
import java.util.Date

@Composable
fun ChatsScreen(vm: MainViewModel, onOpened: () -> Unit, onBack: () -> Unit) {
    val p = LocalPalette.current
    val chats by vm.e.chats.collectAsStateWithLifecycle()
    val current by vm.e.currentChatId.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<ChatMeta?>(null) }
    var renameTarget by remember { mutableStateOf<ChatMeta?>(null) }
    var renameText by remember { mutableStateOf("") }
    val df = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Your chats", onBack)
        Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            NeonButton("New chat", onClick = {
                vm.e.newChat()
                onOpened()
            }, modifier = Modifier.fillMaxWidth())
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chats, key = { it.id }) { c ->
                val isCurrent = c.id == current
                Row(
                    Modifier
                        .fillMaxWidth()
                        .glass(RoundedCornerShape(18.dp))
                        .background(if (isCurrent) p.a.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable {
                            vm.e.openChat(c.id)
                            onOpened()
                        }
                        .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .background(if (isCurrent) p.a else MaterialTheme.colorScheme.outline, CircleShape)
                    )
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        Text(c.title, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(
                            "${c.count} messages  •  ${df.format(Date(c.updated))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        renameTarget = c
                        renameText = c.title
                    }) { Icon(Icons.Default.Edit, contentDescription = "Rename") }
                    IconButton(onClick = { deleteTarget = c }) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
                }
            }
        }
    }

    deleteTarget?.let { c ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete this chat?") },
            text = { Text("\"${c.title}\" will be removed from this phone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.e.deleteChat(c.id)
                    vm.e.say("Chat deleted")
                    deleteTarget = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
    renameTarget?.let { c ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename chat") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.e.renameChat(c.id, renameText)
                    vm.e.say("Chat renamed")
                    renameTarget = null
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } }
        )
    }
}
