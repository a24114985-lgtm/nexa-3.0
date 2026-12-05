package com.nexa.assistant.engine

/** Finds the wake word ("Nexa") in what the speech recogniser heard, allowing for small mis-hearings. */
object Wake {
    private val nativeForms = listOf("نیکسا", "نکسا", "نيكسا", "نكسا", "नेक्सा", "नेक्सा")

    private fun lev(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val cur = IntArray(b.length + 1)
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(cur[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            prev = cur
        }
        return prev[b.length]
    }

    /** Returns the words spoken AFTER the wake word (may be empty), or null if the wake word was not heard. */
    fun after(text: String, wake: String): String? {
        val raw = text.trim()
        if (raw.isEmpty()) return null
        val low = raw.lowercase()
        for (n in nativeForms) {
            val i = low.indexOf(n)
            if (i >= 0) return raw.substring(i + n.length).trim().trimStart(',', ' ', '.', '،')
        }
        val w = wake.ifBlank { "nexa" }.lowercase()
        val tokens = low.split(Regex("""[\s,.!?]+""")).filter { it.isNotEmpty() }
        for ((idx, tok) in tokens.withIndex()) {
            val twoWords = tok == "next" && tokens.getOrNull(idx + 1) == "a"
            val hit = tok == w || (w.length >= 4 && tok.length >= 4 && lev(tok, w) <= 1) || twoWords
            if (hit) return tokens.drop(idx + (if (twoWords) 2 else 1)).joinToString(" ")
        }
        return null
    }
}
