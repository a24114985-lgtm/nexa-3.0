package com.nexa.assistant

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.nexa.assistant.engine.NexaEngine
import org.json.JSONObject

/**
 * A thin window onto the app-wide [NexaEngine]. Screens use this; the real work (chat, voice, tasks,
 * background listening) lives in the engine so it survives when the screen closes.
 */
class MainViewModel(app: Application) : AndroidViewModel(app) {
    val e: NexaEngine = (app as NexaApp).engine

    val repo get() = e.repo
    val settings get() = e.settings
    val voice get() = e.voice
    val messages get() = e.messages
    val activity get() = e.activity
    val sending get() = e.sending
    val talkMode get() = e.talkMode
    val micMode get() = e.micMode
    val confirm get() = e.confirm
    val toast get() = e.toast
    val fetchingModels get() = e.fetchingModels

    fun send(text: String, spoken: Boolean = false) = e.send(text, spoken)
    fun stopAgent() = e.stopAgent()
    fun clearChat() = e.clearChat()
    fun clearActivity() = e.clearActivity()
    fun runDirect(tool: String, args: JSONObject) = e.runDirect(tool, args)
    fun fetchModels() = e.fetchModels()
    fun lockApp() = e.lockApp()
    fun speakText(text: String) = e.speakText(text)
    fun listenOnce() = e.listenOnce()
    fun startTalk() = e.startTalk()
    fun stopTalk() = e.stopTalk()
    fun answerConfirm(ok: Boolean) = e.answerConfirm(ok)
}
