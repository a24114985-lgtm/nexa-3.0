package com.nexa.assistant.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.nexa.assistant.ui.theme.LocalHaptics
import com.nexa.assistant.ui.theme.LocalPalette

data class NavItem(val id: String, val label: String)

val NAV_ITEMS = listOf(
    NavItem("chat", "Chat"),
    NavItem("talk", "Talk"),
    NavItem("control", "Control"),
    NavItem("activity", "Log"),
    NavItem("settings", "Settings")
)

@Composable
fun BottomBar(selected: String, onSelect: (String) -> Unit) {
    val p = LocalPalette.current
    val haptic = LocalHapticFeedback.current
    val hapticsOn = LocalHaptics.current
    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(Color.Transparent, p.a.copy(alpha = 0.6f), p.b.copy(alpha = 0.4f), Color.Transparent)))
        )
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NAV_ITEMS.forEach { item ->
                val on = item.id == selected
                val tint = animateColorAsState(
                    if (on) p.a else MaterialTheme.colorScheme.onSurfaceVariant, tween(220), label = "navTint"
                )
                val scale = animateFloatAsState(
                    if (on) 1.12f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "navScale"
                )
                val pill = animateColorAsState(
                    if (on) p.a.copy(alpha = 0.16f) else Color.Transparent, tween(220), label = "navPill"
                )
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(pill.value)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(item.id)
                        }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.graphicsLayer(scaleX = scale.value, scaleY = scale.value)) {
                        when (item.id) {
                            "chat" -> ChatIcon(tint = tint.value, iconSize = 24.dp)
                            "talk" -> WaveIcon(tint = tint.value, iconSize = 24.dp)
                            "control" -> SlidersIcon(tint = tint.value, iconSize = 24.dp)
                            "activity" -> ClockIcon(tint = tint.value, iconSize = 24.dp)
                            else -> GearIcon(tint = tint.value, iconSize = 24.dp)
                        }
                    }
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = tint.value
                    )
                }
            }
        }
    }
}
