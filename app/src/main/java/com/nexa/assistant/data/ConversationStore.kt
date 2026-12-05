package com.nexa.assistant.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class LoadedChats(val chats: List<Conversation>, val currentId: String)

/** Keeps several chats on the phone. Also imports the single chat saved by older versions. */
class ConversationStore(context: Context) {
    private val dir = context.applicationContext.filesDir
    private val file = File(dir, "chats.json")
    private val legacy = File(dir, "chat.json")

    private fun msgToJson(m: ChatMessage) = JSONObject()
        .put("id", m.id).put("role", m.role).put("text", m.text).put("time", m.time)
        .put("err", m.isError).put("kind", m.kind).put("ok", m.ok)

    private fun msgFromJson(o: JSONObject) = ChatMessage(
        id = o.getString("id"),
        role = o.getString("role"),
        text = o.getString("text"),
        time = o.getLong("time"),
        isError = o.optBoolean("err", false),
        kind = o.optString("kind", "text"),
        ok = o.optBoolean("ok", true)
    )

    private fun newChat(): Conversation {
        val now = System.currentTimeMillis()
        return Conversation(UUID.randomUUID().toString(), DEFAULT_CHAT_TITLE, now, now, emptyList())
    }

    fun load(): LoadedChats {
        try {
            if (file.exists()) {
                val root = JSONObject(file.readText())
                val arr = root.getJSONArray("chats")
                val chats = (0 until arr.length()).map { i ->
                    val c = arr.getJSONObject(i)
                    val ms = c.getJSONArray("messages")
                    Conversation(
                        c.getString("id"),
                        c.optString("title", DEFAULT_CHAT_TITLE),
                        c.optLong("created", 0L),
                        c.optLong("updated", 0L),
                        (0 until ms.length()).map { msgFromJson(ms.getJSONObject(it)) }
                    )
                }
                if (chats.isNotEmpty()) {
                    val cur = root.optString("current")
                    return LoadedChats(chats, if (chats.any { it.id == cur }) cur else chats.first().id)
                }
            } else if (legacy.exists()) {
                val arr = JSONArray(legacy.readText())
                val msgs = (0 until arr.length()).map { msgFromJson(arr.getJSONObject(it)) }
                val first = msgs.firstOrNull { it.isUser }?.text?.take(32) ?: DEFAULT_CHAT_TITLE
                val now = System.currentTimeMillis()
                val c = Conversation(UUID.randomUUID().toString(), first, now, now, msgs)
                return LoadedChats(listOf(c), c.id)
            }
        } catch (e: Exception) {
            // fall through to a fresh chat
        }
        val c = newChat()
        return LoadedChats(listOf(c), c.id)
    }

    fun create(): Conversation = newChat()

    fun save(chats: List<Conversation>, currentId: String) {
        try {
            val arr = JSONArray()
            chats.takeLast(60).forEach { c ->
                val ms = JSONArray()
                c.messages.takeLast(300).forEach { ms.put(msgToJson(it)) }
                arr.put(
                    JSONObject()
                        .put("id", c.id).put("title", c.title)
                        .put("created", c.created).put("updated", c.updated)
                        .put("messages", ms)
                )
            }
            file.writeText(JSONObject().put("current", currentId).put("chats", arr).toString())
        } catch (_: Exception) {
        }
    }
}
