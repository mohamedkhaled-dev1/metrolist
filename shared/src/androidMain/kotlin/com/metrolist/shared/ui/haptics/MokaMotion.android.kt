package com.metrolist.shared.ui.haptics

import android.animation.ValueAnimator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberReduceMotion(): Boolean =
    remember {
        // "Remove animations" in the system accessibility settings turns this off.
        runCatching { !ValueAnimator.areAnimatorsEnabled() }.getOrDefault(false)
    }
