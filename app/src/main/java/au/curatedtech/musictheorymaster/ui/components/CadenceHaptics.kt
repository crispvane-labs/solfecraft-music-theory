package au.curatedtech.musictheorymaster.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalView

val LocalHapticsEnabled = compositionLocalOf { true }

class CadenceHaptics(
    private val view: View,
    private val enabledProvider: () -> Boolean = { true },
) {

    fun keyTap() {
        if (!enabledProvider()) return
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun confirm() {
        if (!enabledProvider()) return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }

    fun reject() {
        if (!enabledProvider()) return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }

    fun tick() {
        if (!enabledProvider()) return
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun subdivisionPulse() {
        if (!enabledProvider()) return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(constant)
    }
}

@Composable
fun rememberCadenceHaptics(): CadenceHaptics {
    val view = LocalView.current
    val enabledState = rememberUpdatedState(LocalHapticsEnabled.current)
    return remember(view) { CadenceHaptics(view) { enabledState.value } }
}
