package com.nexa.assistant.agent

import org.json.JSONObject

/**
 * Understands simple, very common commands locally so they run instantly without waiting for the AI.
 * Anything it does not clearly understand returns null and goes to Gemini as usual.
 */
object FastPath {
    data class Cmd(val tool: String, val args: JSONObject)

    private val torch = Regex("""^(?:please )?(?:turn|switch) (on|off) (?:the |my )?(?:flash ?light|torch)$""")
    private val torch2 = Regex("""^(?:flash ?light|torch) (on|off)$""")
    private val battery = Regex("""^(?:what(?:'s| is) )?(?:my |the )?battery(?: level| percentage| status)?$""")
    private val clock = Regex("""^(?:what(?:'s| is) )?(?:the )?(?:current )?(time|date)(?: now| today)?$""")
    private val volume = Regex("""^(?:set )?(?:the )?(media |ring |alarm |notification )?volume (?:to )?(\d{1,3})(?: ?%| percent)?$""")
    private val openRx = Regex("""^(?:please )?(?:open|launch|start) (?:the )?(.{2,30}?)(?: app)?$""")
    private val openUrdu = Regex("""^(.{2,30}?) (?:kholo|khol do|khol dein|open karo|chalao|chala do)$""")
    private val call = Regex("""^(?:please )?(?:call|dial|phone) (.{2,30})$""")
    private val scroll = Regex("""^scroll (up|down)$""")
    private val alarm = Regex("""^set (?:an )?alarm (?:for |at )?(\d{1,2})(?::(\d{2}))? ?(am|pm)?$""")
    private val timer = Regex("""^(?:set )?(?:a )?timer (?:for )?(\d{1,3}) ?(second|seconds|sec|minute|minutes|min|hour|hours)$""")

    fun parse(raw: String): Cmd? {
        val t = raw.trim().lowercase().trimEnd('.', '!', '?', ' ').replace(Regex("""\s+"""), " ")
        if (t.isEmpty() || t.length > 60) return null
        val joiners = listOf(" and ", " then ", " after ", " also ", " aur ", " phir ")
        val simple = joiners.none { t.contains(it) }

        torch.matchEntire(t)?.let { return Cmd("set_flashlight", JSONObject().put("on", it.groupValues[1] == "on")) }
        torch2.matchEntire(t)?.let { return Cmd("set_flashlight", JSONObject().put("on", it.groupValues[1] == "on")) }
        if (battery.matches(t) || t == "battery") return Cmd("get_battery", JSONObject())
        clock.matchEntire(t)?.let { return Cmd("get_datetime", JSONObject()) }
        volume.matchEntire(t)?.let {
            val stream = it.groupValues[1].trim().ifBlank { "media" }
            val pct = it.groupValues[2].toInt()
            if (pct in 0..100) return Cmd("set_volume", JSONObject().put("percent", pct).put("stream", stream))
        }
        when (t) {
            "go back", "back" -> return Cmd("press_key", JSONObject().put("action", "back"))
            "go home", "home", "go to home screen" -> return Cmd("press_key", JSONObject().put("action", "home"))
            "take a screenshot", "screenshot", "take screenshot" -> return Cmd("press_key", JSONObject().put("action", "screenshot"))
            "open recents", "recent apps", "show recent apps" -> return Cmd("press_key", JSONObject().put("action", "recents"))
            "lock the screen", "lock screen", "lock my phone" -> return Cmd("press_key", JSONObject().put("action", "lock_screen"))
            "end call", "hang up", "end the call" -> return Cmd("end_call", JSONObject())
            "answer the call", "answer call", "pick up" -> return Cmd("answer_call", JSONObject())
            "open camera", "open the camera" -> return Cmd("open_camera", JSONObject())
        }
        scroll.matchEntire(t)?.let { return Cmd("scroll", JSONObject().put("direction", it.groupValues[1])) }
        alarm.matchEntire(t)?.let {
            var h = it.groupValues[1].toInt()
            val m = it.groupValues[2].ifBlank { "0" }.toInt()
            val ap = it.groupValues[3]
            if (ap == "pm" && h < 12) h += 12
            if (ap == "am" && h == 12) h = 0
            if (h in 0..23 && m in 0..59) return Cmd("set_alarm", JSONObject().put("hour", h).put("minute", m))
        }
        timer.matchEntire(t)?.let {
            val n = it.groupValues[1].toInt()
            val unit = it.groupValues[2]
            val secs = when {
                unit.startsWith("h") -> n * 3600
                unit.startsWith("m") -> n * 60
                else -> n
            }
            return Cmd("set_timer", JSONObject().put("seconds", secs))
        }
        if (simple) {
            call.matchEntire(t)?.let { return Cmd("make_call", JSONObject().put("target", it.groupValues[1])) }
            openRx.matchEntire(t)?.let { return Cmd("open_app", JSONObject().put("app_name", it.groupValues[1])) }
            openUrdu.matchEntire(t)?.let { return Cmd("open_app", JSONObject().put("app_name", it.groupValues[1])) }
        }
        return null
    }
}
