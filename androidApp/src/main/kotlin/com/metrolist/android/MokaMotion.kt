package com.metrolist.android

import android.content.Context
import android.os.SystemClock
import android.view.Choreographer
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import java.io.File

/**
 * MOKA motion: the springs used across the app, in one place so they stay consistent.
 *
 * Interruptible by construction: these are animate*AsState targets, so a new target mid-flight
 * retargets the spring instead of restarting an animation.
 */
internal object MokaSpring {
    fun <T> press() = spring<T>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)

    fun <T> settle() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow)

    fun <T> sheet() = spring<T>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
}

/** Platform feedback, mapped to the closest Android constant rather than a generic vibrate. */
@Composable
internal fun rememberMokaHaptics(): (Boolean) -> Unit {
    val haptics = LocalHapticFeedback.current
    return remember(haptics) {
        { strong ->
            haptics.performHapticFeedback(
                if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
            )
        }
    }
}

/**
 * MOKA frame meter.
 *
 * Debug only. Records frame intervals straight from the Choreographer, keeps a rolling worst-frame
 * list, and writes a short report to filesDir/crashes/frames.txt so the in-app Crash logs button
 * carries real numbers instead of an opinion. Nothing here runs on the main thread beyond a
 * timestamp subtraction; the file write happens on a background thread every few seconds.
 */
internal object MokaFrameMeter {
    private const val BUDGET_MS = 16.67
    private const val FLUSH_EVERY_MS = 5_000L

    private var running = false
    private var lastFrameNanos = 0L
    private var lastFlushMs = 0L
    private var frames = 0L
    private var janky = 0L
    private var worst = 0f
    private val histogram = IntArray(8)
    private var target: File? = null
    private val lock = Any()

    fun start(context: Context) {
        if (running) return
        val dir = File(context.filesDir, "crashes")
        runCatching { dir.mkdirs() }
        target = File(dir, "frames.txt")
        running = true
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    private val frameCallback =
        object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!running) return
                if (lastFrameNanos != 0L) {
                    val deltaMs = (frameTimeNanos - lastFrameNanos) / 1_000_000f
                    frames += 1
                    if (deltaMs > BUDGET_MS) janky += 1
                    if (deltaMs > worst) worst = deltaMs
                    val bucket = ((deltaMs - BUDGET_MS) / 16.67f).toInt().coerceIn(0, 7)
                    synchronized(lock) { histogram[bucket] += 1 }
                }
                lastFrameNanos = frameTimeNanos
                val nowMs = SystemClock.elapsedRealtime()
                if (lastFlushMs == 0L) lastFlushMs = nowMs
                if (nowMs - lastFlushMs >= FLUSH_EVERY_MS) {
                    lastFlushMs = nowMs
                    flush(nowMs)
                }
                Choreographer.getInstance().postFrameCallback(this)
            }
        }

    private fun flush(nowMs: Long) {
        val file = target ?: return
        val snapshot: String
        val total: Long
        val bad: Long
        val peak: Float
        synchronized(lock) {
            total = frames
            bad = janky
            peak = worst
            snapshot =
                histogram.mapIndexed { index, count ->
                    "${index * 16}ms:${count}"
                }.joinToString(" ")
            for (i in histogram.indices) histogram[i] = 0
            frames = 0
            janky = 0
            worst = 0f
        }
        val pct = if (total == 0L) 0f else (bad * 100f / total)
        val line =
            "moka-frames t=${nowMs}ms window=${FLUSH_EVERY_MS}ms frames=$total " +
                "overBudget=$bad (${"%.1f".format(pct)}%) worst=${"%.1f".format(peak)}ms buckets[$snapshot]\n"
        Thread {
            runCatching { file.appendText(line) }
        }.start()
    }
}
