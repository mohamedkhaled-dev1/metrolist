/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.metrolist.android.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Debug-only diagnostics for the failures the Java uncaught handler cannot see.
 *
 * A crash that kills the process from native code, an OOM kill, or an ANR never reaches
 * [CrashHandler.install], so nothing is written and the user has nothing to send. This watchdog
 * does two things instead:
 *
 *  - it records breadcrumbs ("album opened: <id>") to a small ring file, so whatever happened
 *    last is on disk even when the process dies without unwinding;
 *  - it posts a tick to the main looper every second and, when a tick is more than
 *    [STALL_THRESHOLD_MS] late, dumps the main thread's stack into the crash directory. A stall
 *    that long is what the user experiences as "it hangs".
 *
 * Nothing here runs on release builds.
 */
object CrashWatchdog {
    private const val STALL_THRESHOLD_MS = 5_000L
    private const val TICK_MS = 1_000L
    private const val BREADCRUMB_LIMIT = 60

    private val started = java.util.concurrent.atomic.AtomicBoolean(false)
    private val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    private fun dir(context: Context): File =
        File(context.filesDir, "crashes").apply { mkdirs() }

    fun breadcrumb(
        context: Context,
        event: String,
    ) {
        if (!BuildConfig.DEBUG) return
        runCatching {
            val file = File(dir(context), "breadcrumbs.txt")
            val line = "${formatter.format(Date())} $event\n"
            val existing = if (file.exists()) file.readLines().takeLast(BREADCRUMB_LIMIT - 1) else emptyList()
            file.writeText((existing + line.trimEnd()).joinToString("\n", postfix = "\n"))
        }
    }

    fun start(context: Context) {
        if (!BuildConfig.DEBUG) return
        if (!started.compareAndSet(false, true)) return
        val app = context.applicationContext
        val main = Handler(Looper.getMainLooper())
        Thread({
            val lastServed = java.util.concurrent.atomic.AtomicLong(SystemClock.elapsedRealtime())
            while (true) {
                main.post { lastServed.set(SystemClock.elapsedRealtime()) }
                Thread.sleep(TICK_MS)
                val waited = SystemClock.elapsedRealtime() - lastServed.get()
                if (waited >= STALL_THRESHOLD_MS) {
                    runCatching { writeStall(app, waited) }
                    // Do not write the same stall twice while it is still going.
                    Thread.sleep(STALL_THRESHOLD_MS)
                    lastServed.set(SystemClock.elapsedRealtime())
                }
            }
        }, "moka-stall-watchdog").apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY
            start()
        }
    }

    private fun writeStall(
        context: Context,
        waitedMs: Long,
    ) {
        val mainThread =
            Thread.getAllStackTraces().entries
                .firstOrNull { it.key.name == "main" }
                ?: return
        val body =
            buildString {
                appendLine("main thread stalled for ${waitedMs}ms at ${formatter.format(Date())}")
                appendLine("--- main thread stack ---")
                mainThread.value.forEach { appendLine(it) }
                val crumbs = File(dir(context), "breadcrumbs.txt")
                if (crumbs.exists()) {
                    appendLine("--- breadcrumbs ---")
                    append(crumbs.readText())
                }
            }
        File(dir(context), "stall-${System.currentTimeMillis()}.txt").writeText(body)
    }
}
