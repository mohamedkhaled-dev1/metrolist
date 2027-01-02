/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.android.playback.MusicService

/**
 * The two-hour trial, and nothing else.
 *
 * The clock starts on the first launch and lives in this app's own preferences, so clearing the app
 * data or reinstalling starts it again. That is the honest limit of a client-side trial without a
 * server, and it is the accepted trade: a friend can bypass it, a friend cannot be left holding a
 * player that quietly stopped working.
 */
internal object MokaTrial {
    private const val PREFS = "moka_trial"
    private const val KEY_FIRST_LAUNCH = "first_launch_ms"
    private const val WINDOW_MS = 2L * 60L * 60L * 1000L

    fun isExpired(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val first = prefs.getLong(KEY_FIRST_LAUNCH, 0L)
        if (first == 0L) {
            prefs.edit().putLong(KEY_FIRST_LAUNCH, System.currentTimeMillis()).apply()
            return false
        }
        return System.currentTimeMillis() - first >= WINDOW_MS
    }
}

/**
 * What the trial shows once the two hours are gone: one page, one button.
 *
 * Android does not let an app uninstall itself, so the button opens the system's own uninstall
 * dialog for this package - the closest thing to "removes itself" that the platform allows.
 */
@Composable
internal fun MokaTrialExpiredScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // The player is not composed behind this page, but a service started earlier could still be
    // running, so stop it explicitly.
    LaunchedEffect(Unit) {
        runCatching {
            context.stopService(Intent(context, MusicService::class.java))
        }
    }
    Box(
        modifier = modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            Text(
                text = "MOKA Trial",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "The two hours are over.",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_DELETE, Uri.parse("package:${context.packageName}")),
                        )
                    }
                },
            ) {
                Text("Uninstall MOKA Trial")
            }
        }
    }
}
