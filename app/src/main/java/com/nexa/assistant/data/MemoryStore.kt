package com.nexa.assistant.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Things Nexa remembers about the user (names, preferences...). The user can read and delete all of it. */
class MemoryStore(context: Context) {
    private val file = File(context.applicationContext.filesDir, "memory.json")

    fun load(): List<MemoryItem> {
        return try {
            if (!file.exists()) return emptyList()
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                MemoryItem(o.getString("id"), o.getString("text"), o.optLong("time", 0L))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(list: List<MemoryItem>) {
        try {
            val arr = JSONArray()
            list.takeLast(300).forEach {
                arr.put(JSONObject().put("id", it.id).put("text", it.text).put("time", it.time))
            }
            file.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }
}
