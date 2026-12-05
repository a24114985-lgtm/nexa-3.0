package com.nexa.assistant.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

enum class AddResult { OK, DUPLICATE, FULL, EMPTY }

/**
 * Stores all app settings, API-key bundles (encrypted) and the daily usage counters.
 * Google resets Gemini daily limits at midnight Pacific Time, so usage days follow that clock.
 */
class SettingsRepo(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("nexa_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<Settings> = _state.asStateFlow()

    // ---------- date helpers ----------
    private fun fmt() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("America/Los_Angeles")
    }

    private fun today(): String = fmt().format(Date())

    private fun cutoff(daysAgo: Int): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"))
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return fmt().format(cal.time)
    }

    // ---------- bundles ----------
    private fun readBundlesRaw(): List<KeyBundle> {
        val raw = sp.getString("bundles", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                KeyBundle(o.getString("id"), o.getString("name"), o.optBoolean("unlimited", false))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun writeBundles(list: List<KeyBundle>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("id", it.id).put("name", it.name).put("unlimited", it.unlimited)) }
        sp.edit().putString("bundles", arr.toString()).apply()
    }

    /** Bundles in order; the default one is created automatically for keys saved by older versions. */
    private fun bundlesFor(keys: List<ApiKey>): List<KeyBundle> {
        val list = readBundlesRaw().toMutableList()
        val needsDefault = keys.any { k -> list.none { it.id == k.bundleId } } || list.isEmpty()
        if (needsDefault && list.none { it.id == DEFAULT_BUNDLE_ID }) {
            list.add(0, KeyBundle(DEFAULT_BUNDLE_ID, "Bundle 1"))
        }
        return list
    }

    fun createBundle(name: String, unlimited: Boolean): String {
        val keys = readKeys()
        val list = bundlesFor(keys).toMutableList()
        val id = UUID.randomUUID().toString()
        list.add(KeyBundle(id, name.trim().ifBlank { "Bundle ${list.size + 1}" }, unlimited))
        writeBundles(list)
        refresh()
        return id
    }

    fun renameBundle(id: String, name: String) {
        val list = bundlesFor(readKeys()).map { if (it.id == id) it.copy(name = name.trim().ifBlank { it.name }) else it }
        writeBundles(list)
        refresh()
    }

    fun deleteBundle(id: String) {
        val keys = readKeys().filter { it.bundleId != id }
        writeKeys(keys)
        writeBundles(bundlesFor(keys).filter { it.id != id })
        refresh()
    }

    // ---------- keys ----------
    private fun readKeys(): List<ApiKey> {
        val raw = sp.getString("keys", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.getJSONObject(i)
                val value = Crypto.decrypt(o.getString("enc")) ?: return@mapNotNull null
                ApiKey(o.getString("id"), o.getString("label"), value, o.optString("bundle", DEFAULT_BUNDLE_ID))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun writeKeys(keys: List<ApiKey>) {
        val arr = JSONArray()
        keys.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("label", it.label)
                    .put("bundle", it.bundleId)
                    .put("enc", Crypto.encrypt(it.value))
            )
        }
        sp.edit().putString("keys", arr.toString()).apply()
    }

    /** Adds one key to a bundle (the default bundle if [bundleId] is null). */
    fun addKey(label: String, value: String, bundleId: String? = null): AddResult {
        val clean = value.trim()
        if (clean.isEmpty()) return AddResult.EMPTY
        val keys = readKeys()
        if (keys.any { it.value == clean }) return AddResult.DUPLICATE
        val bundles = bundlesFor(keys)
        val target = bundles.firstOrNull { it.id == bundleId } ?: bundles.first()
        if (keys.count { it.bundleId == target.id } >= target.capacity) return AddResult.FULL
        if (bundles.none { it.id == target.id } || readBundlesRaw().none { it.id == target.id }) writeBundles(bundles)
        val newKey = ApiKey(
            id = UUID.randomUUID().toString(),
            label = label.trim().ifBlank { "Key ${keys.size + 1}" },
            value = clean,
            bundleId = target.id
        )
        writeKeys(keys + newKey)
        if (keys.isEmpty()) sp.edit().putString("activeKeyId", newKey.id).apply()
        refresh()
        return AddResult.OK
    }

    /** Adds many keys at once (one per line, or separated by spaces/commas). Returns (added, skipped). */
    fun addKeysBulk(bundleId: String, raw: String): Pair<Int, Int> {
        val parts = raw.split('\n', ' ', ',', ';', '\t').map { it.trim() }.filter { it.length >= 20 }
        var added = 0
        var skipped = 0
        for (p in parts) {
            if (addKey("", p, bundleId) == AddResult.OK) added++ else skipped++
        }
        return added to skipped
    }

    fun removeKey(id: String) {
        writeKeys(readKeys().filter { it.id != id })
        refresh()
    }

    // ---------- usage ----------
    private fun readUsageAll(): Map<String, DayUsage> {
        val raw = sp.getString("usage", null) ?: return emptyMap()
        return try {
            val o = JSONObject(raw)
            val out = mutableMapOf<String, DayUsage>()
            val names = o.keys()
            while (names.hasNext()) {
                val k = names.next()
                val u = o.getJSONObject(k)
                out[k] = DayUsage(
                    requests = u.optInt("r", 0),
                    tokens = u.optLong("t", 0L),
                    errors = u.optInt("e", 0),
                    limited = u.optBoolean("l", false)
                )
            }
            out
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun writeUsageAll(map: Map<String, DayUsage>) {
        val o = JSONObject()
        map.forEach { (k, u) ->
            o.put(
                k,
                JSONObject().put("r", u.requests).put("t", u.tokens).put("e", u.errors).put("l", u.limited)
            )
        }
        sp.edit().putString("usage", o.toString()).apply()
    }

    private fun updateUsage(keyId: String, change: (DayUsage) -> DayUsage) {
        val all = readUsageAll().toMutableMap()
        val k = "$keyId|${today()}"
        all[k] = change(all[k] ?: DayUsage())
        val limit = cutoff(14)
        writeUsageAll(all.filterKeys { it.substringAfter('|') >= limit })
        refresh()
    }

    fun recordUsage(keyId: String, tokens: Int) =
        updateUsage(keyId) { it.copy(requests = it.requests + 1, tokens = it.tokens + tokens) }

    fun recordError(keyId: String, limited: Boolean) =
        updateUsage(keyId) { it.copy(errors = it.errors + 1, limited = it.limited || limited) }

    // ---------- load ----------
    private fun load(): Settings {
        val keys = readKeys()
        val bundles = bundlesFor(keys)
        var active = sp.getString("activeKeyId", null)
        if (keys.none { it.id == active }) active = keys.firstOrNull()?.id
        val t = today()
        val usage = readUsageAll()
        val todayMap = keys.associate { it.id to (usage["${it.id}|$t"] ?: DayUsage()) }
        return Settings(
            assistantName = sp.getString("assistantName", "Nexa").orEmpty().ifBlank { "Nexa" },
            userName = sp.getString("userName", "").orEmpty(),
            model = sp.getString("model", DEFAULT_MODEL).orEmpty().ifBlank { DEFAULT_MODEL },
            speedMode = sp.getString("speedMode", "fast").orEmpty(),
            fastPath = sp.getBoolean("fastPath", true),
            aboutMe = sp.getString("aboutMe", "").orEmpty(),
            voiceInstructions = sp.getString("voiceInstructions", "").orEmpty(),
            greeting = sp.getBoolean("greeting", true),
            wakeEnabled = sp.getBoolean("wakeEnabled", false),
            wakeWord = sp.getString("wakeWord", "nexa").orEmpty().ifBlank { "nexa" },
            temperature = sp.getFloat("temperature", 1.0f),
            modelFallback = sp.getBoolean("modelFallback", true),
            maxSteps = sp.getInt("maxSteps", 14),
            personality = sp.getString("personality", "friendly").orEmpty(),
            customInstructions = sp.getString("customInstructions", "").orEmpty(),
            askConfirm = sp.getBoolean("askConfirm", false),
            confirmCaps = sp.getStringSet("confirmCaps", emptySet())?.toSet() ?: emptySet(),
            autoRotate = sp.getBoolean("autoRotate", true),
            theme = sp.getString("theme", "dark").orEmpty(),
            palette = sp.getString("palette", "neon").orEmpty(),
            animations = sp.getBoolean("animations", true),
            haptics = sp.getBoolean("haptics", true),
            ttsRate = sp.getFloat("ttsRate", 1.0f),
            ttsPitch = sp.getFloat("ttsPitch", 1.0f),
            unlocked = sp.getBoolean("unlocked", false),
            fetchedModels = readFetchedModels(),
            dailyLimit = sp.getInt("dailyLimit", 250),
            voiceLang = sp.getString("voiceLang", "en-US").orEmpty().ifBlank { "en-US" },
            speakReplies = sp.getBoolean("speakReplies", true),
            caps = sp.getStringSet("caps", emptySet())?.toSet() ?: emptySet(),
            bundles = bundles,
            keys = keys,
            activeKeyId = active,
            usageToday = todayMap
        )
    }

    fun refresh() {
        _state.value = load()
    }

    /**
     * Keys in the order they should be tried: the active key first, then onward through the bundles
     * in order; keys that already hit today's limit go last.
     */
    fun orderedKeys(): List<ApiKey> {
        val s = _state.value
        val bundleOrder = s.bundles.map { it.id }
        val flat = s.keys.sortedBy { k -> bundleOrder.indexOf(k.bundleId).let { if (it < 0) Int.MAX_VALUE else it } }
        val (fresh, limited) = flat.partition { s.usageToday[it.id]?.limited != true }
        val idx = fresh.indexOfFirst { it.id == s.activeKeyId }
        val rotated = if (idx > 0) fresh.drop(idx) + fresh.take(idx) else fresh
        return rotated + limited
    }

    // ---------- setters ----------
    private fun edit(block: SharedPreferences.Editor.() -> Unit) {
        sp.edit().apply(block).apply()
        refresh()
    }

    fun setAssistantName(v: String) = edit { putString("assistantName", v) }
    fun setUserName(v: String) = edit { putString("userName", v) }
    fun setAboutMe(v: String) = edit { putString("aboutMe", v.take(1500)) }
    fun setVoiceInstructions(v: String) = edit { putString("voiceInstructions", v.take(1500)) }
    fun setGreeting(v: Boolean) = edit { putBoolean("greeting", v) }
    fun setWakeEnabled(v: Boolean) = edit { putBoolean("wakeEnabled", v) }
    fun setWakeWord(v: String) = edit { putString("wakeWord", v.trim().lowercase()) }
    fun setFastPath(v: Boolean) = edit { putBoolean("fastPath", v) }
    fun setModel(v: String) = edit { putString("model", v.trim().removePrefix("models/")) }
    fun setAskConfirm(v: Boolean) = edit { putBoolean("askConfirm", v) }
    fun setAutoRotate(v: Boolean) = edit { putBoolean("autoRotate", v) }
    fun setTheme(v: String) = edit { putString("theme", v) }
    fun setDailyLimit(v: Int) = edit { putInt("dailyLimit", v.coerceIn(1, 1_000_000)) }
    fun setActive(id: String) = edit { putString("activeKeyId", id) }
    fun setVoiceLang(v: String) = edit { putString("voiceLang", v) }
    fun setSpeedMode(v: String) = edit { putString("speedMode", v) }
    fun setTemperature(v: Float) = edit { putFloat("temperature", v.coerceIn(0f, 2f)) }
    fun setModelFallback(v: Boolean) = edit { putBoolean("modelFallback", v) }
    fun setMaxSteps(v: Int) = edit { putInt("maxSteps", v.coerceIn(4, 30)) }
    fun setPersonality(v: String) = edit { putString("personality", v) }
    fun setCustomInstructions(v: String) = edit { putString("customInstructions", v.take(1500)) }
    fun setPalette(v: String) = edit { putString("palette", v) }
    fun setAnimations(v: Boolean) = edit { putBoolean("animations", v) }
    fun setHaptics(v: Boolean) = edit { putBoolean("haptics", v) }
    fun setTtsRate(v: Float) = edit { putFloat("ttsRate", v.coerceIn(0.5f, 2f)) }
    fun setTtsPitch(v: Float) = edit { putFloat("ttsPitch", v.coerceIn(0.5f, 2f)) }
    fun setUnlocked(v: Boolean) = edit { putBoolean("unlocked", v) }
    fun setSpeakReplies(v: Boolean) = edit { putBoolean("speakReplies", v) }

    fun setCap(key: String, on: Boolean) {
        val now = (sp.getStringSet("caps", emptySet()) ?: emptySet()).toMutableSet()
        if (on) now.add(key) else now.remove(key)
        edit { putStringSet("caps", HashSet(now)) }
    }

    fun setConfirmCap(key: String, on: Boolean) {
        val now = (sp.getStringSet("confirmCaps", emptySet()) ?: emptySet()).toMutableSet()
        if (on) now.add(key) else now.remove(key)
        edit { putStringSet("confirmCaps", HashSet(now)) }
    }

    private fun readFetchedModels(): List<ModelOption> {
        val raw = sp.getString("fetchedModels", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                ModelOption(o.getString("id"), o.optString("title", o.getString("id")), o.optString("note", ""))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun setFetchedModels(list: List<ModelOption>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("id", it.id).put("title", it.title).put("note", it.note)) }
        edit { putString("fetchedModels", arr.toString()) }
    }
}
