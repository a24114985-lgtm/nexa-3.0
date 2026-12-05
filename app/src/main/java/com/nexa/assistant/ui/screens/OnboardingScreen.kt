package com.nexa.assistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nexa.assistant.MainViewModel
import com.nexa.assistant.ui.components.FuturisticBackground
import com.nexa.assistant.ui.components.GhostButton
import com.nexa.assistant.ui.components.NeonButton
import com.nexa.assistant.ui.components.NexaLogo
import com.nexa.assistant.ui.components.glass

@Composable
fun OnboardingScreen(vm: MainViewModel, onSkip: () -> Unit) {
    val uri = LocalUriHandler.current
    var key by rememberSaveable { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }

    FuturisticBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NexaLogo(logoSize = 150.dp, animated = true)
            Spacer(Modifier.height(10.dp))
            Text("Welcome to Nexa", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                "Your AI assistant for your whole phone, powered by Google Gemini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .glass(RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "To start you need a free Gemini API key:\n1. Tap the button and sign in with Google\n2. Create an API key and copy it\n3. Paste it below",
                    style = MaterialTheme.typography.bodyMedium
                )
                GhostButton("Get a free API key", onClick = { uri.openUri(AI_STUDIO_KEY_URL) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    label = { Text("Paste your API key") },
                    singleLine = true,
                    visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = { TextButton(onClick = { show = !show }) { Text(if (show) "Hide" else "Show") } },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                NeonButton(
                    "Start",
                    onClick = { vm.repo.addKey("Key 1", key) },
                    enabled = key.trim().length >= 20,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            TextButton(onClick = onSkip) { Text("Skip for now") }
            Text(
                "Your key is encrypted and stays on this phone.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
