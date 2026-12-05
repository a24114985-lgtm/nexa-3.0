package com.nexa.assistant

import android.app.Application
import com.nexa.assistant.engine.NexaEngine

/** Holds the one Nexa "brain" for the whole app so it keeps working when the screen is closed. */
class NexaApp : Application() {
    lateinit var engine: NexaEngine
        private set

    override fun onCreate() {
        super.onCreate()
        engine = NexaEngine(this)
        instance = this
    }

    companion object {
        @Volatile
        private var instance: NexaApp? = null

        fun engine(): NexaEngine? = instance?.engine
    }
}
