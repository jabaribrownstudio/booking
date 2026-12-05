package com.jabaribrownstudio.admin

import android.app.Application

class StudioApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // If the app ever crashes, keep the error so the next start can show it (so it can be fixed).
        val old = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try { java.io.File(filesDir, "crash.txt").writeText(android.util.Log.getStackTraceString(e).take(3500)) } catch (x: Exception) { }
            old?.uncaughtException(t, e)
        }
        // Opening the encrypted store is slow; do it in the background so the first screen isn't held up.
        Thread { Store.get(this); Push.ensure(this) }.start()
    }
}
