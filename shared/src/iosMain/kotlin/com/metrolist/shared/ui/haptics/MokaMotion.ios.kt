package com.metrolist.shared.ui.haptics

import androidx.compose.runtime.Composable
import platform.UIKit.UIAccessibility

@Composable
actual fun rememberReduceMotion(): Boolean = UIAccessibility.isReduceMotionEnabled()
