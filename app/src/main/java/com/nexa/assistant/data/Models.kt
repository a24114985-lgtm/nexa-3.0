package com.nexa.assistant.data

const val DEFAULT_MODEL = "gemini-3.8-flash"
const val ACCESS_CODE = "asad.net"

data class ModelOption(val id: String, val title: String, val note: String)

/** Built-in choices. "Fetch all models" in Settings adds everything your key can use. */
val MODELS = listOf(
    ModelOption("gemini-3.8-flash", "Gemini 3.8 Flash", "Smartest free Flash model (recommended)"),
    ModelOption("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite", "Lighter and faster"),
    ModelOption("gemini-3.1-flash-lite", "Gemini 3.1 Flash-Lite", "Lightest, quick replies"),
    ModelOption("gemini-4-hydrogen", "Gemini 4 Hydrogen", "Newest generation, free tier"),
    ModelOption("gemini-flash-latest", "Flash (always latest)", "Google's moving alias to the newest Flash"),
    ModelOption("gemini-flash-lite-latest", "Flash-Lite (always latest)", "Moving alias to the newest Flash-Lite")
)

data class Language(val tag: String, val label: String)

val LANGUAGES = listOf(
    Language("en-US", "English"),
    Language("ur-PK", "Urdu (اردو)"),
    Language("hi-IN", "Hindi (हिन्दी)"),
    Language("ar-SA", "Arabic (العربية)"),
    Language("es-ES", "Spanish (Español)"),
    Language("fr-FR", "French (Français)")
)

data class Personality(val id: String, val title: String, val note: String, val prompt: String)

val PERSONALITIES = listOf(
    Personality("friendly", "Friendly", "Warm and casual", "Be warm, friendly and natural."),
    Personality("professional", "Professional", "Polished and precise", "Be polished, precise and businesslike."),
    Personality("concise", "Ultra-short", "Shortest possible answers", "Answer in as few words as possible. One sentence when you can."),
    Personality("playful", "Playful", "A little humour", "Be upbeat and lightly humorous, but never at the cost of clarity.")
)

const val BUNDLE_CAPACITY = 10
const val DEFAULT_BUNDLE_ID = "default"

/** A bundle holds up to 10 API keys (or any number if [unlimited]). When one bundle is used up, the next one takes over. */
data class KeyBundle(val id: String, val name: String, val unlimited: Boolean = false) {
    val capacity: Int get() = if (unlimited) Int.MAX_VALUE else BUNDLE_CAPACITY
}

data class ApiKey(val id: String, val label: String, val value: String, val bundleId: String = DEFAULT_BUNDLE_ID) {
    val masked: String
        get() = if (value.length <= 8) "••••" else value.take(4) + "••••••••" + value.takeLast(4)
}

data class DayUsage(
    val requests: Int = 0,
    val tokens: Long = 0L,
    val errors: Int = 0,
    val limited: Boolean = false
)

data class Settings(
    val assistantName: String = "Nexa",
    val userName: String = "",
    val model: String = DEFAULT_MODEL,
    val speedMode: String = "fast",
    val fastPath: Boolean = true,
    val aboutMe: String = "",
    val voiceInstructions: String = "",
    val greeting: Boolean = true,
    val wakeEnabled: Boolean = false,
    val wakeWord: String = "nexa",
    val temperature: Float = 1.0f,
    val modelFallback: Boolean = true,
    val maxSteps: Int = 14,
    val personality: String = "friendly",
    val customInstructions: String = "",
    val askConfirm: Boolean = false,
    val confirmCaps: Set<String> = emptySet(),
    val autoRotate: Boolean = true,
    val theme: String = "dark",
    val palette: String = "neon",
    val animations: Boolean = true,
    val haptics: Boolean = true,
    val dailyLimit: Int = 250,
    val voiceLang: String = "en-US",
    val speakReplies: Boolean = true,
    val ttsRate: Float = 1.0f,
    val ttsPitch: Float = 1.0f,
    val caps: Set<String> = emptySet(),
    val unlocked: Boolean = false,
    val fetchedModels: List<ModelOption> = emptyList(),
    val bundles: List<KeyBundle> = emptyList(),
    val keys: List<ApiKey> = emptyList(),
    val activeKeyId: String? = null,
    val usageToday: Map<String, DayUsage> = emptyMap()
)

data class ChatMessage(
    val id: String,
    val role: String,
    val text: String,
    val time: Long,
    val isError: Boolean = false,
    val kind: String = "text",
    val ok: Boolean = true
) {
    val isUser: Boolean get() = role == "user"
    val isAction: Boolean get() = kind == "action"
}

data class ActivityEntry(
    val id: String,
    val time: Long,
    val title: String,
    val detail: String,
    val ok: Boolean
)

data class ConfirmRequest(val title: String, val detail: String)

data class Conversation(
    val id: String,
    val title: String,
    val created: Long,
    val updated: Long,
    val messages: List<ChatMessage>
)

data class ChatMeta(val id: String, val title: String, val updated: Long, val count: Int)

data class MemoryItem(val id: String, val text: String, val time: Long)

const val DEFAULT_CHAT_TITLE = "New chat"
