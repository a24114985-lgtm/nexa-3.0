package com.nexa.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nexa.assistant.ui.components.BottomBar
import com.nexa.assistant.ui.components.FuturisticBackground
import com.nexa.assistant.ui.components.ToastHost
import com.nexa.assistant.ui.screens.ActivityScreen
import com.nexa.assistant.ui.screens.AiPage
import com.nexa.assistant.ui.screens.ChatsScreen
import com.nexa.assistant.ui.screens.DataPage
import com.nexa.assistant.ui.screens.DiagnosticsScreen
import com.nexa.assistant.ui.screens.GuideScreen
import com.nexa.assistant.ui.screens.LookPage
import com.nexa.assistant.ui.screens.MemoryScreen
import com.nexa.assistant.ui.screens.ProfilePage
import com.nexa.assistant.ui.screens.SafetyPage
import com.nexa.assistant.ui.screens.SettingsHome
import com.nexa.assistant.ui.screens.VoicePage
import com.nexa.assistant.ui.screens.BootScreen
import com.nexa.assistant.ui.screens.ChatScreen
import com.nexa.assistant.ui.screens.ControlScreen
import com.nexa.assistant.ui.screens.KeysScreen
import com.nexa.assistant.ui.screens.LockScreen
import com.nexa.assistant.ui.screens.OnboardingScreen
import com.nexa.assistant.ui.screens.PermissionsScreen
import com.nexa.assistant.ui.screens.VoiceScreen
import com.nexa.assistant.ui.theme.NexaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { NexaRoot() }
    }

    override fun onStart() {
        super.onStart()
        NexaApp.engine()?.onAppStart()
    }

    override fun onStop() {
        NexaApp.engine()?.onAppStop()
        super.onStop()
    }
}

@Composable
fun NexaRoot() {
    val vm: MainViewModel = viewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    var bootDone by rememberSaveable { mutableStateOf(false) }
    var skipped by rememberSaveable { mutableStateOf(false) }

    NexaTheme(settings.theme, settings.palette, settings.animations, settings.haptics) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val phase = when {
                !bootDone -> "boot"
                !settings.unlocked -> "lock"
                settings.keys.isEmpty() && !skipped -> "onboarding"
                else -> "main"
            }
            AnimatedContent(
                targetState = phase,
                transitionSpec = { fadeIn(tween(350)) togetherWith fadeOut(tween(250)) },
                label = "phase"
            ) { target ->
                when (target) {
                    "boot" -> BootScreen(onDone = { bootDone = true })
                    "lock" -> LockScreen(onUnlock = { vm.repo.setUnlocked(true) })
                    "onboarding" -> OnboardingScreen(vm, onSkip = { skipped = true })
                    else -> MainShell(vm)
                }
            }
        }
    }
}

@Composable
private fun MainShell(vm: MainViewModel) {
    val confirm by vm.confirm.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf("chat") }
    var sub by rememberSaveable { mutableStateOf("") }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    BackHandler(enabled = sub.isNotEmpty() || tab != "chat") {
        if (sub.isNotEmpty()) sub = "" else tab = "chat"
    }

    fun navigate(target: String) {
        tab = if (target == "chats") "chat" else "settings"
        sub = target
    }

    LaunchedEffect(Unit) { vm.e.greetOnce() }

    FuturisticBackground {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Box(Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = if (sub.isNotEmpty()) sub else tab,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 28 }) togetherWith fadeOut(tween(120))
                    },
                    label = "tab"
                ) { target ->
                    when (target) {
                        "keys" -> KeysScreen(vm, onBack = { sub = "" })
                        "permissions" -> PermissionsScreen(vm, onBack = { sub = "" })
                        "chats" -> ChatsScreen(vm, onOpened = { sub = "" }, onBack = { sub = "" })
                        "memory" -> MemoryScreen(vm, onBack = { sub = "" })
                        "guide" -> GuideScreen(vm, onBack = { sub = "" })
                        "diag" -> DiagnosticsScreen(vm, onBack = { sub = "" })
                        "s_profile" -> ProfilePage(vm, onBack = { sub = "" })
                        "s_ai" -> AiPage(vm, onBack = { sub = "" })
                        "s_voice" -> VoicePage(vm, onBack = { sub = "" })
                        "s_safety" -> SafetyPage(vm, onBack = { sub = "" }, onNavigate = { navigate(it) })
                        "s_look" -> LookPage(vm, onBack = { sub = "" })
                        "s_data" -> DataPage(vm, onBack = { sub = "" })
                        "talk" -> VoiceScreen(vm)
                        "control" -> ControlScreen(vm)
                        "activity" -> ActivityScreen(vm)
                        "settings" -> SettingsHome(vm, onNavigate = { navigate(it) })
                        else -> ChatScreen(vm, onNavigate = { navigate(it) })
                    }
                }
                ToastHost(vm.toast, Modifier.align(androidx.compose.ui.Alignment.BottomCenter))
            }
            AnimatedVisibility(visible = !imeVisible) {
                BottomBar(selected = tab) {
                    tab = it
                    sub = ""
                }
            }
        }
    }

    confirm?.let { c ->
        AlertDialog(
            onDismissRequest = { vm.answerConfirm(false) },
            title = { Text(c.title) },
            text = { Text(c.detail) },
            confirmButton = { TextButton(onClick = { vm.answerConfirm(true) }) { Text("Allow") } },
            dismissButton = { TextButton(onClick = { vm.answerConfirm(false) }) { Text("Deny") } }
        )
    }
}
